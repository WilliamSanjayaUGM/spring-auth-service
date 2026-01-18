package com.learn.groceries_auth.config;

import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.SignatureException;

@Component
public class JwtUtils {
	@Value("${spring.auth.jwtSigningKey}")
	private String jwtSigningKey;
	//	private String jwtSigningKey="secret";
	
	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}
	
	public Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}
	
	public boolean hasClaim(String token, String claimName) {
		final Claims claims=extractAllClaims(token);
		return claims.get(claimName)!=null;
	}
	private <T> T extractClaim(String token, Function<Claims,T> claimsResolver) {
		final Claims claims=extractAllClaims(token);
		return claimsResolver.apply(claims);
	}
	
	private Claims extractAllClaims(String token) {
		try {
//			SecretKey secret=Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSigningKey));
			return Jwts.parser().verifyWith(getSignInKey()).build()
					.parseSignedClaims(token).getPayload();
//			return Jwts.parser().setSigningKey(secret).build().parseClaimsJws(token).getBody();
		}catch(SignatureException e) {
			throw new JwtException("Invalid JWT Signature");
		}catch(JwtException e) {
			throw new JwtException("Invalid JWT");
		}
	}
	
	public boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}
	
	public String generateToken(UserDetails userDetails) {
		Map<String,Object> claims=new HashMap<>();
		return createToken(claims,userDetails);
	}
	
	public String generateToken(UserDetails userDetails, Map<String,Object> claims) {
		return createToken(claims,userDetails);
	}
	
	private String createToken(Map<String,Object> claims, UserDetails userDetails) {
//		return Jwts.builder().setClaims(claims)
//				.setSubject(userDetails.getUsername())
//				.claim("authorities",userDetails.getAuthorities())
//				.setIssuedAt(new Date(System.currentTimeMillis()))
//				.setExpiration(new Date(System.currentTimeMillis()+ TimeUnit.HOURS.toMillis(243)))
//				.signWith(SignatureAlgorithm.HS256,jwtSigningKey).compact();
		
		return Jwts.builder().claims(claims)
				.subject(userDetails.getUsername())
				.issuedAt(new Date(System.currentTimeMillis()))
				.expiration(new Date(System.currentTimeMillis()+ TimeUnit.HOURS.toMillis(243)))
				.signWith(getSignInKey())
				.compact();
	}
	
	private SecretKey getSignInKey() {
		byte[] bytes=Base64.getDecoder().decode(jwtSigningKey);
		return new SecretKeySpec(bytes, "HmacSHA256");
	}
}
