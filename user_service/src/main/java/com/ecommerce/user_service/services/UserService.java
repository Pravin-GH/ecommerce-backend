package com.ecommerce.user_service.services;

import com.ecommerce.user_service.dtos.UserReqDto;
import com.ecommerce.user_service.models.User;

public interface UserService {
     User signUp(User user);
     User login(String email, String password);
     User logout(String token);
     User updateUser(User user);
     User replaceUser(User user);
//     User softDeleteUser(User user);
}
