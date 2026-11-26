package com.exercise.userservice.dto;

public record UserDto(
        Integer id,
        String name,
        Long createdAt,
        Long updatedAt
) {
}