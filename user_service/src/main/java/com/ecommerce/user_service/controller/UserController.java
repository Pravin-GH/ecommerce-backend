package com.ecommerce.user_service.controller;

import com.ecommerce.user_service.dtos.*;
import com.ecommerce.user_service.exceptions.*;
import com.ecommerce.user_service.mappers.UserMapper;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.models.UserSession;
import com.ecommerce.user_service.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Transactional
    @PostMapping({"/signup/", "/signup"})
    public ResponseEntity<UserResDto> signUp(@RequestBody @Valid SignUpUserDto signUpUserDto) throws UserNotFoundException,
            InvalidUserDetailsException, UserAlreadyExistsException, InvalidRoleDetailsException {
        // Build user + linked address using mapper
        User user = SignUpUserDto.toEntity(signUpUserDto);
        // Persist (cascade from user -> address will insert into user_addresses)
        User savedUser = userService.signUp(user);
        return ResponseEntity.ok(savedUser.toDto());
    }

    @PostMapping({"/create/", "/create"})
    public ResponseEntity<UserResDto> createUser(@RequestBody UserReqDto userReqDto) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException, UserAlreadyExistsException {
        User user = User.fromDto(userReqDto);
        User savedUser = userService.createUser(user);
        return ResponseEntity.ok(savedUser.toDto());
    }

    @PostMapping({"/login/", "/login"})
    public ResponseEntity<SessionDto> login(@RequestBody SignInReqDto signInReqDto) throws UserNotFoundException, InvalidCredentialsException {
        UserSession userSession = userService.login(signInReqDto.getEmail(), signInReqDto.getPassword());

        return ResponseEntity.ok(userSession.toLoginResDto());
    }

    @PostMapping({"/logout/", "/logout"})
    public ResponseEntity<String> logout(@RequestBody SessionDto sessionDto) throws InvalidCredentialsException {
        userService.logout(sessionDto.getAccessToken());

        return ResponseEntity.ok("Successfully Logged out!");
    }

    @PatchMapping ("/{id}")
    public ResponseEntity<UserResDto> updateUser(@PathVariable Long id, @RequestBody UserReqDto userReqDto) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        System.out.println("Updating user with ID: " + userReqDto.toString());
//        User user = userService.updateUser(id, User.fromDto(userReqDto));
        User user = userService.updateUser(id, UserMapper.toEntity(userReqDto));
        return ResponseEntity.accepted().body(user.toDto());
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResDto> replaceUser(@PathVariable Long id, @RequestBody UserReqDto userReqDto) throws UserNotFoundException, InvalidUserDetailsException, InvalidRoleDetailsException {
        System.out.println("Received PUT request to replace user with ID: " + userReqDto.toString());
        User user = userService.replaceUser(id, UserMapper.toEntity(userReqDto));

        return ResponseEntity.accepted().body(user.toDto());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<UserResDto> deactivateUser(@PathVariable Long id, @RequestBody UserReqDto userReqDto) throws UserNotFoundException, InvalidUserDetailsException {
        User user = userService.deactivateUser(id, User.fromDto(userReqDto));

        return ResponseEntity.accepted().body(user.toDto());
    }

    @PostMapping({"/activate/{id}", "/activate/{id}/"})
    public ResponseEntity<UserResDto> reactivateUser(@PathVariable Long id, @RequestBody UserReqDto userReqDto) throws UserNotFoundException, InvalidUserDetailsException {
        User user = userService.reactivateUser(id, User.fromDto(userReqDto));

        return ResponseEntity.accepted().body(user.toDto());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResDto> getUserById(@PathVariable Long id) throws UserNotFoundException {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(UserResDto.fromEntity(user));
    }

    // Best practice: use a path segment for unique lookups; allow dots in email
    @GetMapping("/by-email/{email:.+}")
    public ResponseEntity<UserResDto> getUserByEmail(@PathVariable("email") String email) throws UserNotFoundException {
        User user = userService.getUserByEmail(email);
        return ResponseEntity.ok(UserResDto.fromEntity(user));
    }
}
