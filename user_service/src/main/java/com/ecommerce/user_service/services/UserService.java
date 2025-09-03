package com.ecommerce.user_service.services;

import com.ecommerce.user_service.exceptions.*;
import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.models.UserSession;

import java.util.List;

public interface UserService {
     User signUp(User user) throws UserAlreadyExistsException, InvalidUserDetailsException, InvalidRoleDetailsException;
     UserSession login(String email, String password) throws UserNotFoundException, InvalidCredentialsException;
     void logout(String token) throws InvalidCredentialsException;

     User createUser(User user) throws UserAlreadyExistsException, InvalidUserDetailsException, InvalidRoleDetailsException;
     User updateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException;
     User replaceUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException;

     User deactivateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException;
     User reactivateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException;

     User assignRoles(Long id, User user, List<Role> roles) throws UserNotFoundException, InvalidRoleDetailsException, InvalidUserDetailsException;
     User updateRoles(Long id, User user) throws UserNotFoundException, InvalidRoleDetailsException, InvalidUserDetailsException;

     //     User replaceRoles(User user, List<Role> roles) throws UserNotFoundException;
     User removeRoles(Long id, User user, List<Role> roles) throws UserNotFoundException, InvalidUserDetailsException,
             InvalidRoleDetailsException;

//     User softDeleteUser(User user) throws UserNotFoundException;

        User getUserById(Long id) throws UserNotFoundException;
        User getUserByEmail(String email) throws UserNotFoundException;
}
