package com.microservices_journey.user_service.service;

import com.microservices_journey.user_service.dto.CreateUserDto;
import com.microservices_journey.user_service.dto.UserDto;
import com.microservices_journey.user_service.entity.User;
import com.microservices_journey.user_service.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserDto createUser(CreateUserDto userDto) {

        final User createdUser = User.builder()
                .name(userDto.getName())
                .surname(userDto.getSurname())
                .email(userDto.getEmail())
                .address(userDto.getAddress())
                .alerting(userDto.isAlerting())
                .energyAlertingThreshold(userDto.getEnergyAlertingThreshold())
                .build();

        this.userRepository.save(createdUser);

        return this.asDto(createdUser);
    }

    private UserDto asDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .surname(user.getSurname())
                .email(user.getEmail())
                .address(user.getAddress())
                .alerting(user.isAlerting())
                .energyAlertingThreshold(user.getEnergyAlertingThreshold())
                .build();
    }

    public UserDto getUserById(long id) {

        userRepository.findById(id);
        return userRepository.findById(id).map(this::asDto).orElse(null);
    }

    public void updateUser(UserDto userDtoReq) {

        Long id = userDtoReq.getId();
        User currentUser = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));

        currentUser.setName(userDtoReq.getName());
        currentUser.setSurname(userDtoReq.getSurname());
        currentUser.setEmail(userDtoReq.getEmail());
        currentUser.setAddress(userDtoReq.getAddress());
        currentUser.setAlerting(userDtoReq.isAlerting());
        currentUser.setEnergyAlertingThreshold(userDtoReq.getEnergyAlertingThreshold());

        userRepository.save(currentUser);

        this.asDto(currentUser);
    }

    public void deleteUser(long id) {

        userRepository.deleteById(id);
    }
}
