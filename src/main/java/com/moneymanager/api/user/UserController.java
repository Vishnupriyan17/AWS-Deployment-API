package com.moneymanager.api.user;

import com.moneymanager.api.user.dto.AuthResponseDTO;
import com.moneymanager.api.user.dto.LoginRequest;
import com.moneymanager.api.user.dto.SignupRequest;
import com.moneymanager.api.user.dto.UserDTO;
import com.moneymanager.api.util.CurrentUser;
import com.moneymanager.api.util.Response;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/signup")
    public ResponseEntity<Response<AuthResponseDTO>> signup(@Valid @RequestBody SignupRequest request) {
        return Response.ok("Account created successfully", userService.signup(request));
    }

    @PostMapping("/login")
    public ResponseEntity<Response<AuthResponseDTO>> login(@Valid @RequestBody LoginRequest request) {
        return Response.ok("Logged in successfully", userService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<Response<UserDTO>> me() {
        return Response.ok("Fetched user successfully", userService.getUser(CurrentUser.id()));
    }
}
