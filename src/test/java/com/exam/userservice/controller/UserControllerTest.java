package com.exam.userservice.controller;

import com.exam.userservice.entity.Address;
import com.exam.userservice.entity.Geo;
import com.exam.userservice.entity.User;
import com.exam.userservice.entity.UserDetail;
import com.exam.userservice.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = createUser();
    }

    @Test
    public void testGetAllUsers_ShouldReturnListOfUsers() throws Exception {
        List<User> userList = Collections.singletonList(testUser);

        when(userService.getAllUsers()).thenReturn(userList);

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value(testUser.getName()));
    }

    @Test
    public void testGetUserById_ShouldReturnCorrectUser() throws Exception {
        when(userService.getUserById(1L)).thenReturn(testUser);

        mockMvc.perform(get("/users/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(testUser.getName()));
    }

    @Test
    public void testCreateUser_ShouldReturnStatusOk() throws Exception {
        when(userService.createUser(any(User.class))).thenReturn(testUser);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUser)))
                .andExpect(status().isCreated());
    }

    @Test
    public void tesCreateUser_ShouldThrowValidationException() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testDeleteUser_ShouldReturnStatusOk() throws Exception {
        doNothing().when(userService).deleteUser(anyLong());

        mockMvc.perform(delete("/users/{id}", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testDeleteUser_ShouldHandleNotFoundException() throws Exception {
        doThrow(new RuntimeException("User not found"))
                .when(userService).deleteUser(anyLong());

        mockMvc.perform(delete("/users/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testUpdateUser_ShouldReturnStatusOk() throws Exception {
        when(userService.updateUser(anyLong(), any(UserDetail.class))).thenReturn(testUser);

        mockMvc.perform(put("/users/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUser)))
                .andExpect(status().isOk());
    }

    private User createUser() {
        return User.builder()
                .id(1L)
                .name("Naruto")
                .username("9_Tail")
                .email("email@e.com")
                .address(new Address("street", "suite", "city", "1010", new Geo()))
                .build();
    }
}