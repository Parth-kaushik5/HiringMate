package com.parth.hiringmate.user;

import com.parth.hiringmate.user.dto.JobPreferenceRequest;
import com.parth.hiringmate.user.dto.JobPreferenceResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/preferences")
@RequiredArgsConstructor
public class JobPreferenceController {

    private final JobPreferenceService jobPreferenceService;

    @PutMapping
    public ResponseEntity<JobPreferenceResponse> saveOrUpdatePreferences(
            Authentication authentication,
            @Valid @RequestBody JobPreferenceRequest request
    ) {
        JobPreferenceResponse response = jobPreferenceService.saveOrUpdatePreferences(
                authentication.getName(),
                request
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<JobPreferenceResponse> getMyPreferences(Authentication authentication) {
        JobPreferenceResponse response = jobPreferenceService.getMyPreferences(authentication.getName());
        return ResponseEntity.ok(response);
    }
}