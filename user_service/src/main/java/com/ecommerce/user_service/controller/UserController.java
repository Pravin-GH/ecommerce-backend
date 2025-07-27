package com.ecommerce.user_service.controller;

import com.ecommerce.user_service.dtos.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    public UserController() {

    }

    @PostMapping({"/signup/", "/signup"})
    public ResponseEntity<UserResDto> signUp(@RequestBody UserReqDto userReqDto) {

    }

    @PostMapping({"/login/", "/login"})
    public ResponseEntity<LoginResDto> login(@RequestBody LoginResDto loginResDto) {

    }

    @PostMapping({"/logout/", "/logout"})
    public ResponseEntity<String> logout(@RequestBody LoginReqDto loginReqDto) {

    }

    @PatchMapping //({"/user/", "/user"})
    public ResponseEntity<UserResDto> updateUser(@RequestBody UserReqDto userReqDto) {

    }

    @PutMapping//({"/user/", "/user"})
    public ResponseEntity<UserResDto> replaceUser(@RequestBody UserReqDto userReqDto) {

    }

    @DeleteMapping//({"/user/", "/user"})
    public ResponseEntity<UserResDto> softDeleteUser(@RequestBody UserReqDto userReqDto) {

    }




}
