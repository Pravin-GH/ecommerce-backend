package com.ecommerce.user_service.services;

import com.ecommerce.user_service.configuration.ApplicationConfig;
import com.ecommerce.user_service.exceptions.InvalidCredentialsException;
import com.ecommerce.user_service.exceptions.UserNotFoundException;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.models.UserSession;
import com.ecommerce.user_service.repositories.SecurityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Transactional
@Service
public class SecurityServiceImpl implements SecurityService {

    SecurityRepository securityRepository;

    public SecurityServiceImpl(SecurityRepository securityRepository) {
        this.securityRepository = securityRepository;
    }

    @Override
    public UserSession login(User user) throws UserNotFoundException, InvalidCredentialsException {

        UserSession userSession = null;
        Optional<UserSession> userSessionOptional = securityRepository.findByEmailAndIsActiveIsTrue(user.getEmail());

        if(userSessionOptional.isEmpty()) {
            userSession = new UserSession();
            userSession.setToken("TOKEN - " + user.getEmail() + " - " + System.currentTimeMillis());
            userSession.setIsActive(true);
            userSession.setUserId(user.getId());
            userSession.setEmail(user.getEmail());
            userSession.setValidBy(System.currentTimeMillis() + 1000 * 60 * 60 * 24 * ApplicationConfig.tokenValidityInDays);

            userSession = securityRepository.save(userSession);
        } else {
            userSession = userSessionOptional.get();
        }

        return userSession;
    }

    @Override
    public void logout(String token) throws InvalidCredentialsException {


    }

    @Override
    public boolean validateToken(String token) throws InvalidCredentialsException {
        return false;
    }

    @Override
    public UserSession getUserSessionByToken(String token) throws InvalidCredentialsException {
        return null;
    }

    @Override
    public UserSession getUserSessionByEmail(String email) throws UserNotFoundException {
        return null;
    }
}
