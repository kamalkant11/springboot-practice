package com.example.demo.service;

import org.springframework.stereotype.Service;

@Service
public class UserService {
    public UserService() {
        System.out.println("UserService Bean Created");
    }

    public String getUser() {
        return "User is Kamal Kant";
    }
}
