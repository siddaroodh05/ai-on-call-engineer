package com.siddu.agent.auth.service;

import com.siddu.agent.auth.api.dto.Login;
import com.siddu.agent.auth.api.dto.Register;
import com.siddu.agent.auth.api.dto.AuthResponse;
import com.siddu.agent.auth.api.dto.DeveloperResponse;
import com.siddu.agent.auth.api.dto.Response;
import com.siddu.agent.auth.api.dto.TokenResponse;
import com.siddu.agent.auth.persistence.entity.Developer;
import com.siddu.agent.auth.persistence.entity.Session;
import com.siddu.agent.common.exception.EmailExistException;
import com.siddu.agent.common.exception.EmailNotFoundException;
import com.siddu.agent.common.exception.InvalidCredentialsException;
import com.siddu.agent.common.exception.InvalidTokenException;
import com.siddu.agent.auth.persistence.repository.DeveloperRepository;
import com.siddu.agent.auth.persistence.repository.SessionRepository;
import com.siddu.agent.auth.security.JwtService;
import com.siddu.agent.auth.security.TokenHashService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private final DeveloperRepository developerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SessionRepository sessionRepository;
    private final TokenHashService tokenHashService;
    @Autowired
    public AuthService(DeveloperRepository developerRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, SessionRepository sessionRepository, TokenHashService tokenHashService) {
        this.developerRepository = developerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.sessionRepository = sessionRepository;
        this.tokenHashService = tokenHashService;
    }

    public Response Registeruser(Register register) {

        if(developerRepository.existsByEmail(register.email())){
            throw new EmailExistException("Email already exist");
        }

        Developer developer = Developer
                .builder()
                .name(register.name())
                .email(register.email())
                .password(passwordEncoder.encode(register.password()))
                .build();
        developerRepository.save(developer);

        return new Response("registered successfully,please login using email and password");

    }

    @Transactional
    public AuthResponse Loginuser(Login login) {

      Developer developer=developerRepository.findByEmail(login.email()).orElseThrow(
              ()-> new EmailNotFoundException("Email not found,please check your email")
      );

      if(!passwordEncoder.matches(login.password(),developer.getPassword())){
          throw  new InvalidCredentialsException("Invalid email or password");
      }

      String AccessToken=jwtService.generateAccessToken(developer.getId());
      String RefreshToken=jwtService.generateRefreshToken(developer.getId());

      Session session=Session.builder()
              .developer(developer)
              .refreshTokenHash(tokenHashService.hashToken(RefreshToken))
              .expiresAt(LocalDateTime.now().plusDays(7))
              .tokenFamilyId(UUID.randomUUID())
              .build();
      sessionRepository.save(session);

      return new AuthResponse(new DeveloperResponse(developer.getName(),
              developer.getEmail())
              ,AccessToken,RefreshToken);

    }

    @Transactional
    public TokenResponse rotateRefreshToken(String refreshToken) {

        // 1. Validate refresh JWT signature and expiration
        if (!jwtService.isRefreshTokenValid(refreshToken)) {
            throw new InvalidTokenException("Invalid or expired refresh token");
        }

        // 2. Hash the received refresh token
        String hashedToken = tokenHashService.hashToken(refreshToken);

        // 3. Find the corresponding session
        Session session = sessionRepository
                .findByRefreshTokenHashForUpdate(hashedToken)
                .orElseThrow(() ->
                        new InvalidTokenException("Invalid refresh token"));

        // 4. Check whether session is revoked
        if (session.isRevoked()) {
            throw new InvalidTokenException("Refresh token revoked");
        }

        // 5. Check database session expiration
        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException("Refresh session expired");
        }

        // 6. Extract developer ID from refresh JWT
        UUID developerId =
                jwtService.extractDeveloperIdFromRefreshToken(refreshToken);

        // 7. Verify token belongs to the session owner
        if (!session.getDeveloper().getId().equals(developerId)) {
            throw new InvalidTokenException("Invalid refresh token");
        }

        // 8. Generate new tokens
        String newAccessToken =
                jwtService.generateAccessToken(developerId);

        String newRefreshToken =
                jwtService.generateRefreshToken(developerId);

        // 9. Replace stored refresh token hash
        session.setRefreshTokenHash(
                tokenHashService.hashToken(newRefreshToken)
        );

        // 10. Extend session expiration (sliding 7-day expiry)
        session.setExpiresAt(LocalDateTime.now().plusDays(7));

        // 11. Update last used timestamp
        session.setLastUsedAt(LocalDateTime.now());

        return new TokenResponse(newAccessToken, newRefreshToken);
    }
}
