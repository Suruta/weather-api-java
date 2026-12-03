package com.reddit.reddit_clone.security;

import java.util.Optional;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;

// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.security.authentication.AuthenticationProvider;
// import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import com.reddit.reddit_clone.exception.SpringRedditException;
import com.reddit.reddit_clone.user.User;
import com.reddit.reddit_clone.user.UserRepository;
import com.reddit.reddit_clone.jwt.UserDetailsImpl;

import lombok.AllArgsConstructor;

@Configuration
@AllArgsConstructor
public class ApplicationConfig {
	private final UserRepository userRepository;

	@Bean
	UserDetailsService userDetails() {
		return username -> {
			Optional<User> user = userRepository.findByUsername(username);
			user.orElseThrow(() -> new SpringRedditException("Username does not exist"));
			return new UserDetailsImpl(user.get());
		};
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}
}
















