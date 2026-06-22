package com.generalstore.controller;

import com.generalstore.dto.JwtResponse;
import com.generalstore.dto.LoginRequest;
import com.generalstore.dto.MessageResponse;
import com.generalstore.dto.RegisterRequest;
import com.generalstore.entity.Cart;
import com.generalstore.entity.Enums;
import com.generalstore.entity.User;
import com.generalstore.repository.CartRepository;
import com.generalstore.repository.UserRepository;
import com.generalstore.security.JwtUtils;
import com.generalstore.security.UserDetailsImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String role = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_CUSTOMER")
                .replace("ROLE_", "");

        return ResponseEntity.ok(new JwtResponse(
                jwt,
                userDetails.getId(),
                userDetails.getName(),
                userDetails.getUsername(),
                role
        ));
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest signUpRequest) {
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Email is already in use!"));
        }

        // Create new user's account
        User user = new User();
        user.setName(signUpRequest.getName());
        user.setEmail(signUpRequest.getEmail());
        user.setMobileNumber(signUpRequest.getMobileNumber());
        user.setPassword(encoder.encode(signUpRequest.getPassword()));

        // Assign Role
        Enums.UserRole role = Enums.UserRole.CUSTOMER;
        if (signUpRequest.getRole() != null) {
            try {
                role = Enums.UserRole.valueOf(signUpRequest.getRole().toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity
                        .badRequest()
                        .body(new MessageResponse("Error: Invalid role specified."));
            }
        }
        user.setRole(role);
        user.setStatus(Enums.UserStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        // Auto-initialize an empty Cart for Customer roles
        if (role == Enums.UserRole.CUSTOMER) {
            Cart cart = new Cart();
            cart.setUser(savedUser);
            cartRepository.save(cart);
        }

        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }
}
