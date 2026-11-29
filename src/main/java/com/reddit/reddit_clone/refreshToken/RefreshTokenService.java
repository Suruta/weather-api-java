package com.reddit.reddit_clone.refreshToken;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reddit.reddit_clone.exception.SpringRedditException;
import com.reddit.reddit_clone.user.User;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
@Transactional
public class RefreshTokenService {
	private final RefreshTokenRepository refreshTokenRepository;

	public RefreshToken generateRefreshToken(User user) {
		RefreshToken refreshToken = new RefreshToken();
		refreshToken.setToken(UUID.randomUUID().toString());
		refreshToken.setCreatedDate(Instant.now());
		refreshToken.setUser(user);

		return refreshTokenRepository.save(refreshToken);
	}

	public RefreshToken validateRefreshToken(String token) {
		return refreshTokenRepository.findByToken(token)
			.orElseThrow(() -> new SpringRedditException("invalid refresh token: " + token));
	}

	public void deleteRefreshToken(String token) {
		refreshTokenRepository.deleteByToken(token);
	}
}












