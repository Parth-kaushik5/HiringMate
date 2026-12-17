package com.parth.hiringmate.user;

import com.parth.hiringmate.common.exception.DuplicateResourceException;
import com.parth.hiringmate.user.dto.RegisterRequest;
import com.parth.hiringmate.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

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
                .passwordHash(request.password())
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
    }



