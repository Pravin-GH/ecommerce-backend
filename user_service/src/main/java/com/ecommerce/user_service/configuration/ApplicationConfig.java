package com.ecommerce.user_service.configuration;

import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {
    public static boolean createRoleWithNewUser = false;
    public static boolean createRoleWithUpdateReplaceUser = false;
    public static Long tokenValidityInDays = 7L;

}
