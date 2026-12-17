package com.moneymanager.api.user.dto;

import com.moneymanager.api.user.UserEntity;

public record UserDTO(Long id, String name, String email, String currency) {
    public static UserDTO from(UserEntity user) {
        return new UserDTO(user.getId(), user.getName(), user.getEmail(), user.getCurrency());
    }
}
