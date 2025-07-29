package com.ecommerce.user_service.controller;

import com.ecommerce.user_service.dtos.*;
import com.ecommerce.user_service.exceptions.InvalidCredentialsException;
import com.ecommerce.user_service.exceptions.InvalidUserDetailsException;
import com.ecommerce.user_service.exceptions.UserAlreadyExistsException;
import com.ecommerce.user_service.exceptions.UserNotFoundException;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.models.UserSession;
import com.ecommerce.user_service.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping({"/signup/", "/signup"})
    public ResponseEntity<UserResDto> signUp(@RequestBody UserReqDto userReqDto) throws UserNotFoundException, InvalidUserDetailsException, UserAlreadyExistsException {
        User user = User.fromDto(userReqDto);
        User savedUser = userService.addUser(user);

        return ResponseEntity.ok(savedUser.toDto());
    }

    @PostMapping({"/login/", "/login"})
    public ResponseEntity<SessionDto> login(@RequestBody LoginReqDto loginReqDto) throws UserNotFoundException, InvalidCredentialsException {
        UserSession userSession = userService.login(loginReqDto.getEmail(), loginReqDto.getPassword());

        return ResponseEntity.ok(userSession.toLoginResDto());
    }

    @PostMapping({"/logout/", "/logout"})
    public ResponseEntity<String> logout(@RequestBody SessionDto sessionDto) throws InvalidCredentialsException {
        userService.logout(sessionDto.getAccessToken());

        return ResponseEntity.ok("Successfully Logged out!");

    }

    @PatchMapping //({"/user/", "/user"})
    public ResponseEntity<UserResDto> updateUser(@RequestBody UserReqDto userReqDto) throws UserNotFoundException, InvalidUserDetailsException {
        User user = userService.updateUser(User.fromDto(userReqDto));
        return ResponseEntity.accepted().body(user.toDto());
    }

    @PutMapping//({"/user/", "/user"})
    public ResponseEntity<UserResDto> replaceUser(@RequestBody UserReqDto userReqDto) throws UserNotFoundException, InvalidUserDetailsException {
        User user = userService.replaceUser(User.fromDto(userReqDto));

        return ResponseEntity.accepted().body(user.toDto());
    }

    @DeleteMapping//({"/user/", "/user"})
    public ResponseEntity<UserResDto> deactivateUser(@RequestBody UserReqDto userReqDto) throws UserNotFoundException {
        User user = userService.deactivateUser(User.fromDto(userReqDto));

        return ResponseEntity.accepted().body(user.toDto());
    }

    @PostMapping
    public ResponseEntity<UserResDto> reactivateUser(@RequestBody UserReqDto userReqDto) throws UserNotFoundException {
        User user = userService.reactivateUser(User.fromDto(userReqDto));

        return ResponseEntity.accepted().body(user.toDto());
    }
}
