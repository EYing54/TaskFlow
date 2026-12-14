package com.taskflow.backend.service;

import java.nio.charset.StandardCharsets;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.taskflow.backend.entity.User;
import com.taskflow.backend.mapper.UserMapper;

@Service
public class UserService {

    private final UserMapper userMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 根据用户名查询用户
     */
    public User findByUsername(String username) {

        LambdaQueryWrapper<User> query = new LambdaQueryWrapper<>();

        query.eq(User::getUsername, username);

        return userMapper.selectOne(query);
    }

    /**
     * 根据用户ID查询用户
     */
    public User findById(Long userId) {

        return userMapper.selectById(userId);
    }

    /**
     * 用户注册
     */
    public boolean register(
            String username,
            String password,
            String nickname) {

        if (findByUsername(username) != null) {
            return false;
        }

        User user = new User();

        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);

        try {

            int affectedRows = userMapper.insert(user);

            if (affectedRows != 1) {
                throw new IllegalStateException(
                        "用户注册失败");
            }

            return true;

        } catch (DuplicateKeyException exception) {

            return false;
        }
    }

    /**
     * 用户身份验证
     */
    public User authenticate(
            String username,
            String password) {

        if (password == null
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            return null;
        }

        User user = findByUsername(username);

        if (user == null) {
            return null;
        }

        if (!passwordEncoder.matches(
                password,
                user.getPassword())) {

            return null;
        }

        return user;
    }
}