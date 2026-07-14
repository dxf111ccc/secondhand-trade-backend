package com.example.trade.service;

import com.example.trade.entity.User;

public interface UserService {

    String login(String username, String password);

    void register(String username, String password, String role);

    User getUserById(Long userId);
}
