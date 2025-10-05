package com.ecommerce.user_service.security;

import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.DependsOn;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
//@DependsOn("flyway")
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserRepository userRepository = applicationContext.getBean(UserRepository.class);
        Optional<User> user = userRepository.findByEmail(username); // using email for authentication
        if (user == null) {
            throw new UsernameNotFoundException("User not found with email: " + username);
        }
        return user.get();
    }
}
