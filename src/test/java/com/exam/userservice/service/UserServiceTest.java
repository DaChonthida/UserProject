package com.exam.userservice.service;

import com.exam.userservice.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @InjectMocks
    private UserService userService;

    private User user1;

    @BeforeEach
    public void setUp() {
        user1 = User.builder().id(1L).name("Naruto").build();
        User user2 = User.builder().id(2L).name("Edward").build();
        userService.initialUsers(List.of(user1, user2));
    }

    @Test
    public void testGetAllUsers_ShouldReturnListOfUsers() {
        List<User> users = userService.getAllUsers();

        // Assertions
        assertThat(users).isNotNull();
        assertThat(users.size()).isEqualTo(2);
        assertThat(users.getFirst().getName()).isEqualTo("Naruto");
    }

    @Test
    public void testGetUserById_WhenUserExists_ShouldReturnUser() {
        User foundUser = userService.getUserById(1L);

        assertThat(foundUser).isNotNull();
        assertThat(foundUser.getName()).isEqualTo("Naruto");
    }

    @Test
    public void testGetUserById_WhenUserNotFound_ShouldThrowException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
            userService.getUserById(99L)
        );

        assertThat(exception.getMessage()).isEqualTo("User not found with id: 99");
    }

    @Test
    public void testCreateUser_WhenUserDoesNotExist_ShouldReturnSavedUser() {
        User newUser = new User();
        newUser.setId(3L);
        newUser.setName("Charlie");
        User createdUser = userService.createUser(newUser);

        assertThat(createdUser).isNotNull();
        assertThat(createdUser.getName()).isEqualTo("Charlie");
    }

    @Test
    public void testCreateUser_WhenUserAlreadyExists_ShouldThrowIllegalStateException() {
        User existingUser = user1;

        Exception exception = assertThrows(IllegalStateException.class, () ->
            userService.createUser(existingUser)
        );

        assertThat(exception.getMessage()).isEqualTo("User with ID 1 already existing.");
    }

    @Test
    public void testDeleteUser_WhenUserExists_ShouldDelete() {
        userService.deleteUser(1L);

        List<User> users = userService.getAllUsers();
        assertThat(users.size()).isEqualTo(1);
    }
}