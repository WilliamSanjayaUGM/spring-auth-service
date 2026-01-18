package com.learn.groceries_auth.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
		@NotBlank @Size(min = 4, max=35) String username,
		@Email String email,
		@NotBlank @Size(min = 8, max = 20) String password) {

}
