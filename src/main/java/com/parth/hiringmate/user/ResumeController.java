package com.parth.hiringmate.user;

import com.parth.hiringmate.user.dto.CreateResumeRequest;
import com.parth.hiringmate.user.dto.ResumeResponse;
import com.parth.hiringmate.user.dto.UpdateResumeRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping
    public ResponseEntity<ResumeResponse> createResume(
            Authentication authentication,
            @Valid @RequestBody CreateResumeRequest request
    ) {
        ResumeResponse response = resumeService.createResume(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ResumeResponse>> getMyResumes(Authentication authentication) {
        List<ResumeResponse> responses = resumeService.getMyResumes(authentication.getName());
        return ResponseEntity.ok(responses);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ResumeResponse> updateResume(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdateResumeRequest request
    ) {
        ResumeResponse response = resumeService.updateResume(authentication.getName(), id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResume(
            Authentication authentication,
            @PathVariable Long id
    ) {
        resumeService.deleteResume(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}