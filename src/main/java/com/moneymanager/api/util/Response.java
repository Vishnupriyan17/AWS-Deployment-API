package com.moneymanager.api.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.ResponseEntity;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Response<T> {

    private String message;
    private T data;
    private boolean success;

    public static <T> ResponseEntity<Response<T>> ok(String message, T data) {
        return ResponseEntity.ok(new Response<>(message, data, true));
    }
}
