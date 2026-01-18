package com.learn.groceries_auth.api.rest;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.learn.groceries_auth.api.dto.EmailNotif;
import com.learn.groceries_auth.api.dto.UserLdap;
import com.learn.groceries_auth.api.dto.UserRequest;
import com.learn.groceries_auth.config.JwtUtils;
import com.learn.groceries_auth.service.EmailEventProducer;
import com.learn.groceries_auth.service.LdapUserService;
import com.learn.groceries_auth.service.OAuthService;
import com.learn.groceries_auth.service.RedisAttemptService;
import com.learn.groceries_auth.service.RedisVerifyEmailService;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/v1/auth/")
@RequiredArgsConstructor
@Slf4j
public class AuthRest {
	private final LdapUserService ldapUserService;
	private final RedisVerifyEmailService verifyEmailService;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtils jwtUtils;
	private final RedisAttemptService attemptService;
	private final OAuthService oAuthService;
	
	private final EmailEventProducer emailEventProducer;
	//----------------------------------key for redis----------------------
	private static final String SIGNUP_PREFIX= "signup:fail:";
	private static final String RESEND_PREFIX= "resend:attempt:";
	
	@PostMapping("signup")
	public ResponseEntity<String> signUp(@Valid @RequestBody UserRequest userRequest,
            HttpServletRequest request) {
		log.info("message from requestMessage {}",request.getRemoteAddr());
		String identifier=request.getRemoteAddr();	    
		try {
			// Your Signup Logic
//			String passByCript=passwordEncoder.encode(userRequest.password());  //since now using LDAP, ldap will hash it internally
			ldapUserService.registerUser(userRequest.email(), userRequest.password(), userRequest.username().trim().toLowerCase());
			
			String authToken=generateEmailVerificationToken(userRequest.email());						
			EmailNotif emailNotif=emailEventProducer.createEmail(authToken, userRequest.email(), userRequest.username());
			verifyEmailService.markUnverified(userRequest.email());		//trigger redis
//			attemptService.clearAttempts(identifier, SIGNUP_PREFIX);
			//Create event new user created
			return ResponseEntity.status(HttpStatus.CREATED).body("Signup Success");
		}catch(LDAPException e) {
			attemptService.recordFailedAttempt(identifier, SIGNUP_PREFIX);
			log.error("error message LDAP",e);
			if (e.getResultCode() == ResultCode.ENTRY_ALREADY_EXISTS) {
	            return ResponseEntity.status(409).body("Email or Username is already registered.");
	        }
	        return ResponseEntity.status(500).body("Internal Server Error");
		}
	}
	
	@GetMapping("step-up")
	public void stepUp(@RequestParam String reason,HttpServletRequest request, HttpServletResponse response) 
			throws IOException {
		oAuthService.stepUp(reason, request, response);	    
	}
	
	@GetMapping("step-up/callback")
	public void stepUpCallback(@RequestParam String code,@RequestParam String state,
			HttpServletResponse response) throws IOException {
	    oAuthService.stepUpCallback(code, state, response);
	}
	
	@GetMapping("verify-email")
	public ResponseEntity<String> verifyEmail(@RequestParam("token") String token){
		String email;
	    try {
	    	if(!jwtUtils.hasClaim(token,"verify")) {
	    		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid verification token");
	    	}
	    	
	    	if (jwtUtils.isTokenExpired(token)) {
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Token expired");
	        }
	        email = jwtUtils.extractUsername(token); // email stored in 'sub'
	    } catch (Exception e) {
	    	log.warn("Invalid token structure", e);
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Malformed token");
	    }
	    
	    // 1. Redis short-circuit: check if Redis says already verified or expired
	    if (!verifyEmailService.isEmailVerificationPending(email)) {
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email already verified or token expired");
	    }
	    
	    // 2. LDAP lookup (filtered, single call)
		Optional<UserLdap> userLdap=ldapUserService.findUnverifiedByEmail(email);
		if(userLdap.isEmpty()) {
			verifyEmailService.deleteVerificationFlag(email); // Clean up Redis if needed
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found or already verified");
		}
		
		// 3. Redis mark + LDAP persist
		verifyEmailService.markVerified(email);	// Update Redis immediately (optimistic)
		try {
			ldapUserService.markEmailAsVerified(email);	// Persist to LDAP
			verifyEmailService.deleteVerificationFlag(email);	// Cleanup
			return ResponseEntity.ok("Email verification successful");
		} catch (LDAPException e) {
			log.error("error message LDAPException verified email",e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to update verification status");
		}
	}
	
	//Ensures token is used for verification only (verify:true)
	private String generateEmailVerificationToken(String email) {
		Map<String, Object> claims = new HashMap<>();
	    claims.put("verify", true); // mark as email verification
	    List<GrantedAuthority> authorities = List.of();
	    //below email is as username
		UserDetails userDetails=new User(email, null, authorities);
		return jwtUtils.generateToken(userDetails,claims);
	}
	
	@PostMapping("resend-verification")
	public ResponseEntity<String> resendVerificationEmail(@RequestParam("email") String email,
			@RequestParam(value = "g-recaptcha-response", required = false) String recaptchaToken,
            HttpServletRequest request) {
		// Rate-limit protection
		String identifier=request.getRemoteAddr();
		attemptService.recordFailedAttempt(identifier,RESEND_PREFIX);
		
		email = email.toLowerCase().trim();
	    Optional<UserLdap> userLdap = ldapUserService.findUnverifiedByEmail(email);

	    if (userLdap.isEmpty()) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
	    }
	    if (userLdap.get().emailVerified()) {
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email already verified");
	    }
	    if (!verifyEmailService.canResend(email)) {
	        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("Please wait before resending");
	    }
	    
	    // Generate a new email verification token
	    String verifyToken = generateEmailVerificationToken(email);
	    
	    EmailNotif emailNotif=emailEventProducer.createEmail(verifyToken, email, userLdap.get().uid());
	    verifyEmailService.markResent(email);
	    attemptService.clearAttempts(identifier,RESEND_PREFIX);
	    return ResponseEntity.ok("Verification email resent");
	}
}
