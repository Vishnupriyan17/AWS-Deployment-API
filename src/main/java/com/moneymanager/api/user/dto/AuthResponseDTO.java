package com.moneymanager.api.user.dto;

public record AuthResponseDTO(String jwt, UserDTO user) {
}
