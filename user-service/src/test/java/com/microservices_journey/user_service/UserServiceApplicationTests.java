package com.microservices_journey.user_service;

import com.microservices_journey.user_service.entity.User;
import com.microservices_journey.user_service.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

@Slf4j
@SpringBootTest
class UserServiceApplicationTests {

    public static final int NUMBER_OF_USERS = 10;


    @Autowired
    private UserRepository userRepository;

    @Test
    void contextLoads() {
    }

    @Test
    void createUsers() {
        for (int i = 0; i < NUMBER_OF_USERS; i++) {
            User user = User.builder()
                    .name("User" + i)
                    .surname("Surname" + i)
                    .email("user" + i + "@test.com")
                    .address(i + "Example st")
                    .alerting(i % 2 == 0)
                    .energyAlertingThreshold(BigDecimal.valueOf(1000.0 + i))
                    .build();
            userRepository.save(user);
        }
        log.info("Users Repository populated successfully: {}", userRepository.findAll());
    }
}
