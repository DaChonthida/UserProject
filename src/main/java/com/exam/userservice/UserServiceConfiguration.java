package com.exam.userservice;

import com.exam.userservice.entity.User;
import com.exam.userservice.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.List;


@Configuration()
public class UserServiceConfiguration {

    private static final Logger log = LoggerFactory.getLogger(UserServiceConfiguration.class);

    @Bean
    CommandLineRunner initDatabase(UserService userService) {
        return args -> {
            try {
                ClassPathResource resource = new ClassPathResource("/data/user.json");
                InputStream inputStream = resource.getInputStream();

                List<User> users = new ObjectMapper().readValue(
                        inputStream,
                        new TypeReference<>() {
                        }
                );

                userService.initialUsers(users);
                UserServiceConfiguration.log.info("Loaded {} users from users.json", users.size());
            } catch (Exception e) {
                UserServiceConfiguration.log.error("Error loading users from JSON file: {}", e.getMessage());
            }
        };
    }
}