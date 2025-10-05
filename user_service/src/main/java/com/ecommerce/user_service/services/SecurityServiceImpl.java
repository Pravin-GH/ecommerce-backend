package com.ecommerce.user_service.services;

import com.ecommerce.user_service.configuration.ApplicationConfig;
import com.ecommerce.user_service.exceptions.InvalidCredentialsException;
import com.ecommerce.user_service.exceptions.UserNotFoundException;
import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.models.UserSession;
import com.ecommerce.user_service.repositories.SecurityRepository;
import com.ecommerce.user_service.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.stream.Collectors;

@Transactional
@Service
public class SecurityServiceImpl implements SecurityService {
    SecurityRepository securityRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public SecurityServiceImpl(SecurityRepository securityRepository, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.securityRepository = securityRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserSession login(User user) throws UserNotFoundException, InvalidCredentialsException {

        UserSession userSession = null;
        Optional<UserSession> userSessionOptional =
                securityRepository.findByUserIdAndIsActiveIsTrue(user.getId()); //findByEmailAndIsActiveIsTrue(user.getEmail
        // ());

        if(userSessionOptional.isEmpty()) {
            userSession = new UserSession();
            // Generate JWT token
            String jwtToken = jwtUtil.generateToken(user.getEmail(), user.getRoles() != null && !user.getRoles().isEmpty() ? user.getRoles().get(0).getRoleName() : "USER");
            userSession.setToken(jwtToken);
            userSession.setIsActive(true);
            userSession.setUserId(user.getId());
            System.out.println("User Email: " + user.getEmail());
            userSession.setEmail(user.getEmail());
            userSession.setValidBy(System.currentTimeMillis() + 1000 * 60 * 60 * 24 * ApplicationConfig.tokenValidityInDays);
            userSession = securityRepository.save(userSession);
        } else {
            userSession = userSessionOptional.get();
        }

        // Populate transient (response-only) fields from the authenticated User
        userSession.setFirstName(user.getFirstName());
        userSession.setLastName(user.getLastName());
        userSession.setEmail(user.getEmail());
        userSession.setPhone(user.getPhone());
//ToDo: send only the current context role - e.g. login as customer or admin send accordingly
        String rolesCsv = (user.getRoles() == null ? "" :
                user.getRoles().stream()
                    .map(Role::getRoleName)
                    .filter(r -> r != null && !r.isBlank())
                    .collect(Collectors.joining(",")));
        userSession.setRolesCsv(rolesCsv.isBlank() ? null : rolesCsv);

        return userSession;
    }

    @Override
    public void logout(String token) throws InvalidCredentialsException {
        Optional<UserSession> sessionOpt = securityRepository.findByTokenAndIsActiveIsTrue(token);
        if (sessionOpt.isPresent()) {
            UserSession session = sessionOpt.get();
            session.setIsActive(false);
            securityRepository.save(session);
        } else {
            throw new InvalidCredentialsException("Session not found or already logged out.");
        }
    }

    @Override
    public boolean validateToken(String token) throws InvalidCredentialsException {
        try {
            String email = jwtUtil.extractUsername(token);
            Optional<UserSession> sessionOpt = securityRepository.findByTokenAndIsActiveIsTrue(token);
            return sessionOpt.isPresent() && jwtUtil.validateToken(token, email);
        } catch (Exception e) {
            throw new InvalidCredentialsException("Invalid token.");
        }
    }

    @Override
    public UserSession getUserSessionByToken(String token) throws InvalidCredentialsException {
        Optional<UserSession> sessionOpt = securityRepository.findByTokenAndIsActiveIsTrue(token);
        if (sessionOpt.isPresent() && validateToken(token)) {
            return sessionOpt.get();
        } else {
            throw new InvalidCredentialsException("Session not found or token invalid.");
        }
    }

    @Override
    public UserSession getUserSessionByEmail(String email) throws UserNotFoundException {
        Optional<UserSession> sessionOpt = securityRepository.findByEmailAndIsActiveIsTrue(email);
        if (sessionOpt.isPresent()) {
            return sessionOpt.get();
        } else {
            throw new UserNotFoundException("Session not found for email: " + email);
        }
    }
}
