package com.moneymanager.api.util;

import org.springframework.security.core.context.SecurityContextHolder;

/** The signed-in user's id, set by JwtAuthenticationFilter. */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static Long id() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
