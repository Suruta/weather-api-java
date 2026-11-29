package com.reddit.reddit_clone.auth;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.authentication.AnonymousAuthenticationProvider;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.reddit.reddit_clone.exception.SpringRedditException;
import com.reddit.reddit_clone.jwt.JwtService;
import com.reddit.reddit_clone.jwt.JwtServiceImpl;
import com.reddit.reddit_clone.jwt.UserDetailsImpl;
import com.reddit.reddit_clone.mail.MailService;
import com.reddit.reddit_clone.mail.NotificationEmail;
import com.reddit.reddit_clone.refreshToken.RefreshToken;
import com.reddit.reddit_clone.refreshToken.RefreshTokenRequest;
import com.reddit.reddit_clone.refreshToken.RefreshTokenService;
import com.reddit.reddit_clone.user.Role;
import com.reddit.reddit_clone.user.User;
import com.reddit.reddit_clone.user.UserRepository;

// import com.reddit.reddit_clone.auth.VerificationToken;
// import com.reddit.reddit_clone.auth.VerificationTokenRepository;
// import com.reddit.reddit_clone.auth.RegisterRequest;
// import com.reddit.reddit_clone.auth.LoginRequest;
// import com.reddit.reddit_clone.auth.LoginResponse;

import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService {

	private final PasswordEncoder passwordEncoder;
	private final UserRepository userRepository;
	private final VerificationTokenRepository verificationTokenRepository;
	private final MailService mailService;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final JwtServiceImpl jwtServiceImpl;
	private final RefreshTokenService refreshTokenService;

	@Transactional
	public void signup(RegisterRequest registerRequest) {
		User user = new User();
		user.setUsername(registerRequest.getUsername());
		user.setEmail(registerRequest.getEmail());
		user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
		user.setCreated(Instant.now());
		user.setEnabled(false);
		user.setRole(Role.USER);

		userRepository.save(user);

		String token = generateVerificationToken(user);
		mailService.sendMail(new NotificationEmail("Please activate your account",
			user.getEmail(), "Thank you for signing up to Spring Reddit, " +
			"please click on the below url to activate your account: \n" +
			"http://localhost:8080/api/v1/auth/accountVerification/" + token
		));
	}

	@Transactional
	public LoginResponse login(LoginRequest loginRequest) {
		authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

		User user = userRepository.findByUsername(loginRequest.getUsername())
			.orElseThrow(() -> new SpringRedditException("User not found by username: " + loginRequest.getUsername()));

		if (!user.isEnabled()) {
			throw new SpringRedditException("User not enabled");
		}

		UserDetails userDetails = UserDetailsImpl.builder().user(user).build();
		String jwtToken = jwtService.generateToken(userDetails);

		return LoginResponse.builder()
			.username(user.getUsername())
			.token(jwtToken)
			.refreshToken(refreshTokenService.generateRefreshToken(user).getToken())
			.expiresAt(Instant.now().plusMillis(jwtServiceImpl.getjwtExpirationDate()))
			.build();
	}

	@Transactional
	public void verifyAccount(String token) {
		Optional<VerificationToken> verificationToken = verificationTokenRepository.findByToken(token);
		verificationToken.orElseThrow(() -> new SpringRedditException("Invalid token"));

		fetchUserAndEnable(verificationToken.get());
	}

	@Transactional(readOnly = true)
	public LoginResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {
		RefreshToken refreshToken = refreshTokenService.validateRefreshToken(refreshTokenRequest.getRefreshToken());

		User user = refreshToken.getUser();
		if (!user.isEnabled()) {
			throw new SpringRedditException("User not enabled");
		}
		
		if (!user.getUsername()
				.equals(refreshTokenRequest.getUsername())) {
			throw new SpringRedditException("Refresh token does not belong to this user: " + refreshTokenRequest.getUsername());
		}

		UserDetails userDetails = UserDetailsImpl.builder().user(user).build();
		String jwtToken = jwtService.generateToken(userDetails);

		return LoginResponse.builder()
			.username(user.getUsername())
			.token(jwtToken)
			.refreshToken(refreshTokenRequest.getRefreshToken())
			.expiresAt(Instant.now().plusMillis(jwtServiceImpl.getjwtExpirationDate()))
			.build();
	}

	@Transactional(readOnly = true)
	public User getCurrentUser() {
		String username = getAuthenticatedUsername();
		User user = userRepository.findByUsername(username)
			.orElseThrow(() -> new SpringRedditException("User not found: " + username));
		return user;
	}

	private String getAuthenticatedUsername() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
			throw new SpringRedditException("No authenticated user");
		}
		return authentication.getName();
	}

	private String generateVerificationToken(User user) {
		String token = UUID.randomUUID().toString();
		VerificationToken verificationToken = new VerificationToken();
		verificationToken.setToken(token);
		verificationToken.setUser(user);

		verificationTokenRepository.save(verificationToken);
		return token;
	}

	private void fetchUserAndEnable(VerificationToken verificationToken) {
		String username = verificationToken.getUser().getUsername();
		User user = userRepository.findByUsername(username).orElseThrow(() -> new SpringRedditException("User not found with name - " + username));
		user.setEnabled(true);
	}
}








