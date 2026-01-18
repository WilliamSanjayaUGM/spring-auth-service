package com.learn.groceries_auth.api.dto;

public record UserLdap(String uid, String email, String cn, boolean emailVerified) {
}
