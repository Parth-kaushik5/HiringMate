package com.parth.hiringmate.user;

import com.parth.hiringmate.common.exception.DuplicateResourceException;
import com.parth.hiringmate.user.dto.RegisterRequest;
import com.parth.hiringmate.user.dto.UpdateRequest;
import com.parth.hiringmate.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse registerUser(RegisterRequest request){
        String emails = request.email().trim().toLowerCase(); //no duplicate entry

        if (userRepository.existsByEmail(emails)) {
            throw new DuplicateResourceException("Email is already registered: " + emails);
        }

        Instant now = Instant.now();

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(emails)
                // TEMPORARY: replaced with BCrypt hashing when we add Spring Security
                .passwordHash(passwordEncoder.encode(request.password()))
                .phoneNumber(request.phoneNumber())
                .role(Role.USER)
                .createdAt(now)
                .updatedAt(now)
                .build();

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getPhoneNumber(),
                savedUser.getRole(),
                savedUser.getCreatedAt(),
                savedUser.getUpdatedAt()
        );
    }

    public UserResponse getUserByEmail(String email) {
        String normalizedEmail = email.trim().toLowerCase();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + normalizedEmail));

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    @Transactional
    public UserResponse updateProfile(String email, UpdateRequest request) {
        String normalizedEmail = email.trim().toLowerCase();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + normalizedEmail));

        boolean changed = false;

        if (request.fullName() != null) {
            user.setFullName(request.fullName().trim());
            changed = true;
        }

        if (request.phoneNumber() != null) {
            user.setPhoneNumber(request.phoneNumber().trim());
            changed = true;
        }

        if (changed) {
            user.setUpdatedAt(Instant.now());
            userRepository.save(user);
        }

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
    }



