package com.globb.backend.service;

import java.math.BigDecimal;

import com.globb.backend.dto.request.LoginRequest;
import com.globb.backend.dto.request.RegisterRequest;
import com.globb.backend.dto.request.SocialLoginRequest;
import com.globb.backend.dto.response.AuthTokenResponse;
import com.globb.backend.dto.response.RegisterResponse;
import com.globb.backend.entity.User;
import com.globb.backend.exception.EmailAlreadyExistsException;
import com.globb.backend.exception.InvalidCredentialsException;
import com.globb.backend.exception.MissingGoogleEmailException;
import com.globb.backend.repository.UserRepository;
import com.globb.backend.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final Auth0Service auth0Service;
    private final BigDecimal startingBalance;

    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtTokenProvider jwtTokenProvider,
        Auth0Service auth0Service,
        @Value("${trading.starting-balance:100000.00}") BigDecimal startingBalance
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.auth0Service = auth0Service;
        this.startingBalance = startingBalance;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException();
        }

        User user = User.builder()
            .username(request.getUsername())
            .email(request.getEmail())
            .phone(request.getPhone())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .authProvider("local")
            .balance(startingBalance)
            .build();

        User saved = userRepository.save(user);

        return new RegisterResponse("Account created successfully.", saved.getId());
    }

    public AuthTokenResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(InvalidCredentialsException::new);

        if (user.getPasswordHash() == null
            || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return new AuthTokenResponse(jwtTokenProvider.generateToken(user));
    }

    @Transactional
    public AuthTokenResponse socialLogin(SocialLoginRequest request) {
        Auth0Service.Auth0Profile profile = auth0Service.fetchUserInfo(request.getAccessToken());

        if (!StringUtils.hasText(profile.email())) {
            throw new MissingGoogleEmailException();
        }

        User user = userRepository.findByAuth0SubOrEmail(profile.sub(), profile.email())
            .orElse(null);

        if (user == null) {
            String username = deriveUsername(profile);
            user = User.builder()
                .username(username)
                .email(profile.email())
                .passwordHash(null)
                .authProvider("google")
                .auth0Sub(profile.sub())
                .balance(startingBalance)
                .build();
            user = userRepository.save(user);
        } else if (user.getAuth0Sub() == null) {
            // An email/password account signing in with Google for the first time — link it.
            user.setAuth0Sub(profile.sub());
            user = userRepository.save(user);
        }

        return new AuthTokenResponse(jwtTokenProvider.generateToken(user));
    }

    private String deriveUsername(Auth0Service.Auth0Profile profile) {
        String base = StringUtils.hasText(profile.name())
            ? profile.name()
            : profile.email().split("@")[0];
        return base.length() > 50 ? base.substring(0, 50) : base;
    }
}
