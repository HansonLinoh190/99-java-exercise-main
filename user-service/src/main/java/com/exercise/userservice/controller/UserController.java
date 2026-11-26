package com.exercise.userservice.controller;

import com.exercise.userservice.service.UserService;
import jakarta.validation.constraints.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Validated
@RestController
@RequestMapping("/users")

public class UserController {
    private final UserService userServ;

    public UserController(UserService userServ){
        this.userServ = userServ;
    }

    @GetMapping
    public Map<String, Object> getUsers(
            @RequestParam(defaultValue = "1")
            @Min(1) int pageNum,

            @RequestParam(defaultValue = "10")
            @Min(1) int pageSize
    ){
        return Map.of("result", true, "users", userServ.getUsers(pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Map<String, Object> getUser(
            @PathVariable @Min(1) Integer id
    ){
        return Map.of("result", true, "users", userServ.getUser(id));
    }

    @PostMapping(consumes = "application/x-www-form-urlencoded")
    public Map<String, Object> createUser(
            @RequestParam @NotBlank @Size(max = 255) String name
    ){
        return Map.of("result", true, "user", userServ.createUser(name));
    }
}