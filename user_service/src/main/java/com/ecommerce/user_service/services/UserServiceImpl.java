package com.ecommerce.user_service.services;

import com.ecommerce.user_service.exceptions.InvalidCredentialsException;
import com.ecommerce.user_service.exceptions.InvalidUserDetailsException;
import com.ecommerce.user_service.exceptions.UserAlreadyExistsException;
import com.ecommerce.user_service.exceptions.UserNotFoundException;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.models.UserSession;
import com.ecommerce.user_service.repositories.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    UserRepository userRepository;
    RoleService roleService;

    public UserServiceImpl(UserRepository userRepository, RoleService roleService) {
        this.userRepository = userRepository;
        this.roleService = roleService;
    }

    @Override
    public User addUser(User user) throws UserAlreadyExistsException, UserNotFoundException, InvalidUserDetailsException {
        return null;
    }

    @Override
    public UserSession login(String email, String password) throws UserNotFoundException, InvalidCredentialsException {
        return null;
    }

    @Override
    public void logout(String token) throws InvalidCredentialsException {

    }

    @Override
    public User updateUser(User user) throws UserNotFoundException, InvalidUserDetailsException {
        return null;
    }

    @Override
    public User replaceUser(User user) throws UserNotFoundException, InvalidUserDetailsException {
        return null;
    }

    @Override
    public User deactivateUser(User user) throws UserNotFoundException {
        return null;
    }

    @Override
    public User reactivateUser(User user) throws UserNotFoundException {
        return null;
    }
}
