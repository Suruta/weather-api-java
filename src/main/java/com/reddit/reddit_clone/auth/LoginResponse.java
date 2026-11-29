package com.reddit.reddit_clone.auth;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@Builder 
@AllArgsConstructor 
@NoArgsConstructor 
public class LoginResponse {
	private String username;
	private String token;
	private String refreshToken;
	private Instant expiresAt;
}