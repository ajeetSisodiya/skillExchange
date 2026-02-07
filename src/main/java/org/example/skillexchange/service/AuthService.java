package org.example.skillexchange.service;

import lombok.RequiredArgsConstructor;
import org.example.skillexchange.dto.auth.AuthResponse;
import org.example.skillexchange.dto.auth.LoginRequest;
import org.example.skillexchange.dto.auth.RegisterRequest;
import org.example.skillexchange.entity.User;
import org.example.skillexchange.entity.UserProfile;
import org.example.skillexchange.exception.BadRequestException;
import org.example.skillexchange.repository.UserProfileRepository;
import org.example.skillexchange.repository.UserRepository;
import org.example.skillexchange.security.JwtTokenService;
import org.example.skillexchange.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        User user = new User(request.getEmail(), passwordEncoder.encode(request.getPassword()));
        UserProfile profile = new UserProfile(user, request.getFullName());
        user.setProfile(profile);

        userRepository.save(user);
        profileRepository.save(profile);

        String token = jwtTokenService.generateToken(new UserPrincipal(user), user.getId());
        return new AuthResponse(user.getId(), user.getEmail(), token);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtTokenService.generateToken(principal, principal.getId());
        return new AuthResponse(principal.getId(), principal.getEmail(), token);
    }
}
