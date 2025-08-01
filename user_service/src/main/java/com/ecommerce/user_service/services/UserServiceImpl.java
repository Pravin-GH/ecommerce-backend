package com.ecommerce.user_service.services;

import com.ecommerce.user_service.configuration.ApplicationConfig;
import com.ecommerce.user_service.exceptions.*;
import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.SignUpRoles;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.models.UserSession;
import com.ecommerce.user_service.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Transactional
@Service
public class UserServiceImpl implements UserService {
    private final SecurityService securityService;
    UserRepository userRepository;
    RoleService roleService;
    SecurityService securityRepository;

    public UserServiceImpl(UserRepository userRepository, RoleService roleService, SecurityService securityService) {
        this.userRepository = userRepository;
        this.roleService = roleService;
        this.securityService = securityService;
    }

    public User signUp(User user) throws UserAlreadyExistsException, InvalidUserDetailsException, InvalidRoleDetailsException {
//        user.getRoles().forEach(role -> roleService.createRole(role))
        Role role = roleService.getRoleByRoleName(String.valueOf(SignUpRoles.CUSTOMER));
        user.setRoles(List.of(role));

//        validateCreateUser(user);
//        List<Role> finalRoles = getRoleDetails(user, ApplicationConfig.createRoleWithNewUser);
//        user.setRoles(finalRoles);

        return createUser(user);
    }


    @Override
    public User createUser(User user) throws UserAlreadyExistsException, InvalidUserDetailsException, InvalidRoleDetailsException {

        validateCreateUser(user);

        Optional<User> userOptional = userRepository.findByEmail(user.getEmail());
        if(userOptional.isPresent()) throw new UserAlreadyExistsException("User with email " + user.getEmail() + " already exists.");

        List<Role> finalRoles = getRoleDetails(user, ApplicationConfig.createRoleWithNewUser);
        user.setRoles(finalRoles);

//TODO: encoding/decoding of password to match
//        user.setPassword(securityService.encodePassword(user.getPassword()));

        user = userRepository.save(user);
        return user;
    }

    @Override
    public UserSession login(String email, String password) throws UserNotFoundException, InvalidCredentialsException {

//TODO: encoding/decoding of password to match
//        password = securityService.encodePassword(password);

        User user = userRepository.findByEmailAndPassword(email, password).orElseThrow(() -> new InvalidCredentialsException("Invalid credentials."));
        if(!user.getIsActive()) throw new UserNotFoundException("User with email " + email + " is not active.");

        return securityService.login(user);
    }

    @Override
    public void logout(String token) throws InvalidCredentialsException {
        securityService.logout(token);
    }

    @Override
    public User updateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        User existingUser = validateUpdateReplaceUserAndRoles(id, user);

        if(user.getFirstName() != null) existingUser.setFirstName(user.getFirstName());
        if(user.getLastName() != null) existingUser.setLastName(user.getLastName());
        if(user.getAddress() != null) existingUser.setAddress(user.getAddress());
        if(user.getCity() != null) existingUser.setCity(user.getCity());
        if(user.getState() != null) existingUser.setState(user.getState());
        if(user.getPhone() != null) existingUser.setPhone(user.getPhone());
        if(user.getZipCode() != null) existingUser.setZipCode(user.getZipCode());

// Email act as unique username - for future design if allowed to change to another unique email (considering
// history and activities are mapped to id & not lost with change of email)
//        if(user.getEmail() != null) existingUser.setEmail(user.getEmail());

//TODO: Only to be updated by admin
        List<Role> finalRoles = getRoleDetails(user, ApplicationConfig.createRoleWithUpdateReplaceUser);
        existingUser.setRoles(user.getRoles());


        return userRepository.save(existingUser);
//        return userRepository.save(validateUpdateReplaceUserAndRoles(id, user));
    }


//TODO: Only by admin?
    @Override
    public User replaceUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        User existingUser = validateUpdateReplaceUserAndRoles(id, user);

        List<Role> finalRoles = getRoleDetails(user, ApplicationConfig.createRoleWithUpdateReplaceUser);
        user.setRoles(user.getRoles());

        user = userRepository.save(user);

        return user;
    }

//Only by admin
    @Override
    public User deactivateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException {

        if(id == null || !id.equals(user.getId()))
            throw new InvalidUserDetailsException("User ID in request body does not match the ID in the URL.");

        Optional<User> userOptional = userRepository.findByIdAndEmail(user.getId(), user.getEmail());
        if(userOptional.isEmpty()) throw new UserNotFoundException("User with ID " + user.getId() + " not found.");

        userOptional.get().setIsActive(false);

        return userRepository.save(userOptional.get());
    }

//Only by admin
    @Override
    public User reactivateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException {
        if(id == null || !id.equals(user.getId()))
            throw new InvalidUserDetailsException("User ID in request body does not match the ID in the URL.");

        Optional<User> userOptional = userRepository.findByIdAndEmail(user.getId(), user.getEmail());
        if(userOptional.isEmpty()) throw new UserNotFoundException("User with ID " + user.getId() + " not found.");

        userOptional.get().setIsActive(true);

        return userRepository.save(userOptional.get());
    }

//Add roles ON TOP of existing roles
    @Override
    public User assignRoles(Long id, User user, List<Role> roles) throws UserNotFoundException, InvalidRoleDetailsException, InvalidUserDetailsException {

//TODO: Only by admin - add check
        User existingUser = validateUpdateReplaceUserAndRoles(id, user);
        List<Role> existingRoles = existingUser.getRoles();

//TODO: to remove with design if allowed to have new roles in user itself, instead of separate roles list
        user.setRoles(roles);
        List<Role> finalRoles = getRoleDetails(user, ApplicationConfig.createRoleWithNewUser);
        for(Role role : finalRoles) {
            if(!existingRoles.contains(role)) existingRoles.add(role);
        }

        return userRepository.save(user);
    }

//Updates with roles shared in user
    @Override
    public User updateRoles(Long id, User user) throws UserNotFoundException, InvalidRoleDetailsException, InvalidUserDetailsException {
//TODO: Only by admin - add check
        User existingUser = validateUpdateReplaceUserAndRoles(id, user);

        List<Role> finalRoles = getRoleDetails(user, ApplicationConfig.createRoleWithNewUser);

//TODO: remove existing assigned roles that are not sent in user?
//        List<Role> existingRoles = existingUser.getRoles();
//        existingRoles.removeIf(role -> !finalRoles.contains(role));

        existingUser.setRoles(finalRoles);
        return userRepository.save(user);
    }

//Only by admin - removed explicitly specified roles, as add/update role can be used to add new and remove existing
    @Override
    public User removeRoles(Long id, User user, List<Role> roles) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
//TODO: Only by admin - add check
        User existingUser = validateUpdateReplaceUserAndRoles(id, user);

        List<Role> existingRoles = existingUser.getRoles();
        existingRoles.removeIf(roles::contains);

        existingUser.setRoles(existingRoles);

        return userRepository.save(existingUser);
    }

    private void validateCreateUser(User user) throws InvalidUserDetailsException, InvalidRoleDetailsException {
        String errorMessage = user.validateCreateUser();

        if(errorMessage != null && !errorMessage.isEmpty()) {
            throw new InvalidUserDetailsException(errorMessage);
        }
        errorMessage = user.getRoles().stream().map(Role::validateUpdateReplaceRole).reduce((a, b) -> a + "<br>" + b).orElse(null);

        if(errorMessage != null && !errorMessage.isEmpty()) throw new InvalidRoleDetailsException(errorMessage);
    }

    private User validateUpdateReplaceUserAndRoles(Long id, User user) throws InvalidUserDetailsException, InvalidRoleDetailsException, UserNotFoundException {
        validateUpdateReplaceUser(id, user);

        Optional<User> userOptional = userRepository.findByIdAndEmailAndIsActiveIsTrue(id, user.getEmail());
        if(userOptional.isEmpty()) throw new UserNotFoundException("User with ID " + id + " and email " + user.getEmail() + " is not found.");

        return userOptional.get();
    }

    private void validateUpdateReplaceUser(Long id,User user) throws InvalidUserDetailsException,
            InvalidRoleDetailsException {
        String errorMessage = user.validateUpdateReplaceUser();
        if(errorMessage != null && !errorMessage.isEmpty()) throw new InvalidUserDetailsException(errorMessage);

        if(id == null || !id.equals(user.getId())) throw new InvalidUserDetailsException("User ID in request body does not match the ID in the URL.");

        if(user.getRoles() == null || user.getRoles().isEmpty()) throw new InvalidRoleDetailsException("Roles cannot be empty.");

        errorMessage = user.getRoles().stream().map(Role::validateUpdateReplaceRole).reduce((a, b) -> a + "<br>" + b).orElse(null);

        if(errorMessage != null && !errorMessage.isEmpty()) throw new InvalidRoleDetailsException(errorMessage);
    }

    private List<Role> getRoleDetails(User user, boolean createRoleWithNewUser) throws InvalidRoleDetailsException {
        List<Role> requestedRoles = user.getRoles();

        List<Role> finalRoles = new ArrayList<>();

        Role existingRole = null;
        for(Role role : requestedRoles) {
            if(role.isIdPresent() && role.isNamePresent()) {
                existingRole = roleService.getRoleByIdAndRoleName(role.getId(), role.getRoleName());
                if(existingRole == null) throw new InvalidRoleDetailsException("Role with id " + role.getId() + " and role name " + role.getRoleName() + " does not exist.");
            } else if(role.isIdPresent()) {
                existingRole = roleService.getRoleById(role.getId());
                if(existingRole == null) throw new InvalidRoleDetailsException("Role with id " + role.getId() + " does not exist.");
            } else if(role.isNamePresent()) {
                existingRole = roleService.getRoleByRoleName(role.getRoleName());
//                if(existingRole == null) throw new InvalidRoleDetailsException("Role with name " + role.getRoleName() + " does not exist.");
            }

            if(existingRole == null && !createRoleWithNewUser)
                throw new InvalidRoleDetailsException("New Role (" + role.getId() + ", " + role.getRoleName() + ") can't be created along with New User. Create new And/Or Use the existing role details.");
            else if(existingRole == null)
                existingRole = roleService.createRole(role);

            finalRoles.add(existingRole);
        }

        return finalRoles;
    }

}
