package com.moneymanager.api.category.dto;

import com.moneymanager.api.category.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank @Size(max = 50) String name,
        @NotNull CategoryType type,
        @Pattern(regexp = "#[0-9a-fA-F]{6}", message = "must be a hex color like #1a2b3c") String color) {
}
