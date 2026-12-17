package com.example.demo.controller;

import com.example.demo.dto.UserResponse;
import com.example.demo.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers().stream().map(
                user -> new UserResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail()
                )
        ).toList();
    }
    
    @GetMapping("/profile")
    public String getProfile() {
        return "This is the protected route";
    }
}
