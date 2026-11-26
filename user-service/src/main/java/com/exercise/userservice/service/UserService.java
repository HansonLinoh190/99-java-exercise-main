package com.exercise.userservice.service;

import com.exercise.userservice.dto.UserDto;
import com.exercise.userservice.entity.User;
import com.exercise.userservice.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class UserService {
    private final UserRepository repo;

    public UserService(UserRepository repo){
        this.repo = repo;
    }

    public UserDto createUser(String name){
        long timestamp = ChronoUnit.MICROS.between(Instant.EPOCH, Instant.now());

        User user = new User();
        user.setName(name.trim());
        user.setCreatedAt(timestamp);
        user.setUpdatedAt(timestamp);

        return toDto(repo.save(user));
    }

    public UserDto getUser(int id){
        return repo.findById(id).map(this::toDto).orElseThrow(()->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")
                );
    }

    public List<UserDto> getUsers(int pageNum, int pageSize){
        PageRequest page = PageRequest.of(
                pageNum -1,
                pageSize,
                Sort.by("createdAt","id").descending()
        );
        return repo.findAll(page).stream().map(this::toDto).toList();
    }

    private UserDto toDto(User user){
        return new UserDto(
                user.getId(),
                user.getName(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}