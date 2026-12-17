package com.moneymanager.api.user;

import com.moneymanager.api.category.CategoryService;
import com.moneymanager.api.exception.ApiException;
import com.moneymanager.api.user.dto.AuthResponseDTO;
import com.moneymanager.api.user.dto.LoginRequest;
import com.moneymanager.api.user.dto.SignupRequest;
import com.moneymanager.api.user.dto.UserDTO;
import com.moneymanager.api.util.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CategoryService categoryService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserService(UserRepository userRepository, CategoryService categoryService,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.categoryService = categoryService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponseDTO signup(SignupRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        UserEntity user = new UserEntity();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        if (request.currency() != null) {
            user.setCurrency(request.currency());
        }
        user = userRepository.save(user);
        categoryService.createDefaults(user.getId());
        return authResponse(user);
    }

    public AuthResponseDTO login(LoginRequest request) {
        UserEntity user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return authResponse(user);
    }

    public UserDTO getUser(Long userId) {
        return userRepository.findById(userId).map(UserDTO::from).orElseThrow(() -> ApiException.notFound("User"));
    }

    private AuthResponseDTO authResponse(UserEntity user) {
        return new AuthResponseDTO(jwtUtil.generateToken(user.getId(), user.getEmail()), UserDTO.from(user));
    }
}
