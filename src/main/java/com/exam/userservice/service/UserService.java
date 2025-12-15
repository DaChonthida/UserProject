package com.exam.userservice.service;

import com.exam.userservice.entity.User;
import com.exam.userservice.entity.UserDetail;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserService {

    Map<Long,User> users = new HashMap<>();

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    public User getUserById(Long id) {
        checkExisting(id);
        return users.get(id);
    }

    public User createUser(User user) throws IllegalStateException {
        Long userId = user.getId();
        boolean isExisting = users.containsKey(userId);
        if(isExisting) {
            log.error("User with ID {} already existing.", userId);
            throw new IllegalStateException(String.format("User with ID %d already existing.", userId));
        }
        users.put(userId, user);
        return user;
    }

    public User updateUser(Long id, UserDetail user) {
        checkExisting(id);
        User updateRequest = new User();
        BeanUtils.copyProperties(user, updateRequest);
        updateRequest.setId(id);

        users.put(id, updateRequest);
        return users.get(id);
    }

    public void deleteUser(Long id) {
        checkExisting(id);
        users.remove(id);
    }

    public void initialUsers(List<User> startList) {
        if (users.isEmpty()) {
            users = startList.stream()
                    .collect(Collectors.toMap(User::getId, user -> user));
        }
    }


    private void checkExisting(long id)  {
        boolean isExisting = users.containsKey(id);
        if (!isExisting) {
            throw new IllegalArgumentException("User not found with id: " + id);
        }
    }

}