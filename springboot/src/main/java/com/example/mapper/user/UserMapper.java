package com.example.mapper.user;
import com.example.entity.user.User;

import java.util.List;

public interface UserMapper {

    List<User> selectAll(String name);

    void deleteById(Integer id);

    void insert(User user);

    User selectByUsername(String username);

    void updateById(User user);

    User selectById(Integer id);

    List<User> selectAll(User user);
}
