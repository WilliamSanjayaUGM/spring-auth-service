package com.learn.groceries_auth.api.dto;

public record ReCaptchaRequest(String secret, String response, String remoteIp) {

}
