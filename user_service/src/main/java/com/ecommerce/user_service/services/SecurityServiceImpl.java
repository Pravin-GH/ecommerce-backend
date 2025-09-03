package com.ecommerce.user_service.services;

import com.ecommerce.user_service.configuration.ApplicationConfig;
import com.ecommerce.user_service.exceptions.InvalidCredentialsException;
import com.ecommerce.user_service.exceptions.UserNotFoundException;
import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.models.UserSession;
import com.ecommerce.user_service.repositories.SecurityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.stream.Collectors;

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
        Optional<UserSession> userSessionOptional =
                securityRepository.findByUserIdAndIsActiveIsTrue(user.getId()); //findByEmailAndIsActiveIsTrue(user.getEmail
        // ());

        if(userSessionOptional.isEmpty()) {
            userSession = new UserSession();
            userSession.setToken("TOKEN - " + user.getEmail() + " - " + System.currentTimeMillis());
            userSession.setIsActive(true);
            userSession.setUserId(user.getId());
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
