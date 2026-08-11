package com.saketh.moviereservationsystem.dto;

import com.saketh.moviereservationsystem.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String email;
    private Role role;
}