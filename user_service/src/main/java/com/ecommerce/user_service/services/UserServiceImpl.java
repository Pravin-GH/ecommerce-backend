package com.ecommerce.user_service.services;

import com.ecommerce.user_service.configuration.ApplicationConfig;
import com.ecommerce.user_service.dtos.AddressDto;
import com.ecommerce.user_service.exceptions.*;
import com.ecommerce.user_service.mappers.AddressMapper;
import com.ecommerce.user_service.models.Role;
import com.ecommerce.user_service.models.SignUpRoles;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.models.UserSession;
import com.ecommerce.user_service.models.UserAddress;
import com.ecommerce.user_service.models.ref_model.City;
import com.ecommerce.user_service.models.ref_model.Country;
import com.ecommerce.user_service.models.ref_model.PinCode;
import com.ecommerce.user_service.models.ref_model.State;
import com.ecommerce.user_service.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Transactional
@Service
public class UserServiceImpl implements UserService {
    private final SecurityService securityService;
    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, RoleService roleService, SecurityService securityService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleService = roleService;
        this.securityService = securityService;
        this.passwordEncoder = passwordEncoder;
    }

    public User signUp(User user) throws UserAlreadyExistsException, InvalidUserDetailsException, InvalidRoleDetailsException {
        Role role = roleService.getRoleByRoleName(String.valueOf(SignUpRoles.CUSTOMER));
        user.setRoles(List.of(role));

        return createUser(user);
    }

    @Override
    public User createUser(User user) throws UserAlreadyExistsException, InvalidUserDetailsException, InvalidRoleDetailsException {

        validateCreateUser(user);

        Optional<User> userOptional = userRepository.findByEmail(user.getEmail());
        if(userOptional.isPresent()) throw new UserAlreadyExistsException("User with email " + user.getEmail() + " already exists.");

        // Encrypt password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        List<Role> finalRoles = getRoleDetails(user, ApplicationConfig.createRoleWithNewUser);
        user.setRoles(finalRoles);

//TODO: encoding/decoding of password to match
//        user.setPassword(securityService.encodePassword(user.getPassword()));

        user = userRepository.save(user);
        return user;
    }

    @Override
    public UserSession login(String email, String password) throws UserNotFoundException, InvalidCredentialsException {
        // Fetch user by email only
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials."));

        if(!user.getIsActive()) throw new UserNotFoundException("User with email " + email + " is not active.");

        // Compare raw password with stored hash
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException("Invalid credentials.");
        }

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
        if(user.getPhone() != null) existingUser.setPhone(user.getPhone());

        // Merge incoming address fields (PATCH semantics)
        mergeAddress(existingUser, user.getAddress());

        List<Role> finalRoles = getRoleDetails(user, ApplicationConfig.createRoleWithUpdateReplaceUser);
        existingUser.setRoles(finalRoles);

        return userRepository.save(existingUser);
    }

    @Override
    public User replaceUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        User existingUser = validateUpdateReplaceUserAndRoles(id, user);

        // Replace updatable fields
        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setPhone(user.getPhone());

        // Replace address (behaves like merge but covers full replacement safely)
        mergeAddress(existingUser, user.getAddress());

        List<Role> finalRoles = getRoleDetails(user, ApplicationConfig.createRoleWithUpdateReplaceUser);
        existingUser.setRoles(finalRoles);

        return userRepository.save(existingUser);
    }

    @Override
    public User deactivateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException {

        if(id == null || !id.equals(user.getId()))
            throw new InvalidUserDetailsException("User ID in request body does not match the ID in the URL.");

        Optional<User> userOptional = userRepository.findByIdAndEmail(user.getId(), user.getEmail());
        if(userOptional.isEmpty()) throw new UserNotFoundException("User with ID " + user.getId() + " not found.");

        userOptional.get().setIsActive(false);

        return userRepository.save(userOptional.get());
    }

    @Override
    public User reactivateUser(Long id, User user) throws UserNotFoundException, InvalidUserDetailsException {
        if(id == null || !id.equals(user.getId()))
            throw new InvalidUserDetailsException("User ID in request body does not match the ID in the URL.");

        Optional<User> userOptional = userRepository.findByIdAndEmail(user.getId(), user.getEmail());
        if(userOptional.isEmpty()) throw new UserNotFoundException("User with ID " + user.getId() + " not found.");

        userOptional.get().setIsActive(true);

        return userRepository.save(userOptional.get());
    }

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
        existingUser.setRoles(existingRoles);
        return userRepository.save(existingUser);
    }

    @Override
    public User updateRoles(Long id, User user) throws UserNotFoundException, InvalidRoleDetailsException, InvalidUserDetailsException {
//TODO: Only by admin - add check
        User existingUser = validateUpdateReplaceUserAndRoles(id, user);

        List<Role> finalRoles = getRoleDetails(user, ApplicationConfig.createRoleWithNewUser);

//TODO: remove existing assigned roles that are not sent in user?
//        List<Role> existingRoles = existingUser.getRoles();
//        existingRoles.removeIf(role -> !finalRoles.contains(role));

        existingUser.setRoles(finalRoles);
        return userRepository.save(existingUser);
    }

    @Override
    public User removeRoles(Long id, User user, List<Role> roles) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
//TODO: Only by admin - add check
        User existingUser = validateUpdateReplaceUserAndRoles(id, user);

        List<Role> existingRoles = existingUser.getRoles();
        existingRoles.removeIf(roles::contains);

        existingUser.setRoles(existingRoles);

        return userRepository.save(existingUser);
    }

    @Override
    public User getUserById(Long id) throws UserNotFoundException {
        if (id == null) throw new UserNotFoundException("User id cannot be null.");
        // Fetch user with roles to avoid LazyInitializationException in controller/DTO conversion
        return userRepository.findByIdFetchRoles(id)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found."));
    }

    @Override
    public User getUserByEmail(String email) throws UserNotFoundException {
        if (email == null || email.isBlank()) throw new UserNotFoundException("Email cannot be empty.");
        // Fetch user with roles to avoid LazyInitializationException in controller/DTO conversion
        return userRepository.findByEmailFetchRoles(email)
                .orElseThrow(() -> new UserNotFoundException("User with email " + email + " not found."));
    }

    private void validateCreateUser(User user) throws InvalidUserDetailsException, InvalidRoleDetailsException {
        String errorMessage = user.validateCreateUser();

        if(errorMessage != null && !errorMessage.isEmpty()) {
            throw new InvalidUserDetailsException(errorMessage);
        }
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            throw new InvalidRoleDetailsException("Roles cannot be empty.");
        }
        errorMessage = user.getRoles().stream()
                .map(Role::validateUpdateReplaceRole)
                .reduce((a, b) -> a + "<br>" + b)
                .orElse(null);
        if(errorMessage != null && !errorMessage.isEmpty()) throw new InvalidRoleDetailsException(errorMessage);
    }

    private User validateUpdateReplaceUserAndRoles(Long id, User user) throws InvalidUserDetailsException, InvalidRoleDetailsException, UserNotFoundException {
        validateUpdateReplaceUser(id, user);

        Optional<User> userOptional = userRepository.findByIdAndEmailAndIsActiveIsTrue(id, user.getEmail());
        if(userOptional.isEmpty()) throw new UserNotFoundException("User with ID " + id + " and email " + user.getEmail() + " is not found.");

        return userOptional.get();
    }

    private void validateUpdateReplaceUser(Long id,User user) throws InvalidUserDetailsException, InvalidRoleDetailsException {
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

    // Merge/replace helper: copies non-null fields from incoming into existing user's managed address.
    private void mergeAddress(User existingUser, UserAddress incoming) {
        if (incoming == null) return; // nothing to do

        UserAddress target = existingUser.getAddress();
        if (target == null) {
            // Create new address and link both sides
            target = new UserAddress();
            target.setUser(existingUser);
            existingUser.setAddress(target);
        }

        // Simple fields
        if (incoming.getName() != null)     target.setName(incoming.getName());
        if (incoming.getPhone() != null)    target.setPhone(incoming.getPhone());
        if (incoming.getLine1() != null)    target.setLine1(incoming.getLine1());
        if (incoming.getLine2() != null)    target.setLine2(incoming.getLine2());
        if (incoming.getLandmark() != null) target.setLandmark(incoming.getLandmark());
        if (incoming.getAddressType() != null) target.setAddressType(incoming.getAddressType());

        // Relations: set by id if provided
        if (incoming.getCountry() != null && incoming.getCountry().getId() != null) {
            Country c = new Country(); c.setId(incoming.getCountry().getId());
            target.setCountry(c);
        }
        if (incoming.getState() != null && incoming.getState().getId() != null) {
            State s = new State(); s.setId(incoming.getState().getId());
            target.setState(s);
        }
        if (incoming.getCity() != null && incoming.getCity().getId() != null) {
            City city = new City(); city.setId(incoming.getCity().getId());
            target.setCity(city);
        }
        if (incoming.getPinCode() != null && incoming.getPinCode().getId() != null) {
            PinCode p = new PinCode(); p.setId(incoming.getPinCode().getId());
            target.setPinCode(p);
        }
    }

}
