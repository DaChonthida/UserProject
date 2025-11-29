package com.exam.userservice.service;

import com.exam.userservice.entity.User;
import com.exam.userservice.entity.UserDetail;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Slf4j
@Service
public class UserService {

    List<User> users = new ArrayList<>();

    public List<User> getAllUsers() {
        return users;
    }

    public User getUserById(Long id) {
        int index = findUserIndex(id);
        return users.get(index);
    }

    public User createUser(User user) throws IllegalStateException {
        Long userId = user.getId();
        boolean isExisting = users.stream().anyMatch(item -> item.getId().equals(userId));
        if(isExisting) {
            log.error("User with ID {} already existing.", userId);
            throw new IllegalStateException(String.format("User with ID %d already existing.", userId));
        }
        users.add(user);
        return user;
    }

    public User updateUser(Long id, UserDetail user) {
        int index = findUserIndex(id);
        User updateRequest = new User();
        BeanUtils.copyProperties(user, updateRequest);
        updateRequest.setId(id);

        users.set(index, updateRequest);
        return users.get(index);
    }

    public void deleteUser(Long id) {
        int index = findUserIndex(id);
        users.remove(index);
    }

    public void initialUsers(List<User> startList) {
        users.addAll(startList);
    }

    private int findUserIndex(long id)  {
        return IntStream.range(0, users.size())
                .filter(i -> {
                    User currentProduct = users.get(i);
                    return currentProduct.getId().equals(id);
                })
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
    }

}