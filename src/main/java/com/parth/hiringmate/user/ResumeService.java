package com.parth.hiringmate.user;

import com.parth.hiringmate.user.dto.CreateResumeRequest;
import com.parth.hiringmate.user.dto.ResumeResponse;
import com.parth.hiringmate.user.dto.UpdateResumeRequest;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private static final int MAX_RESUMES_PER_USER = 3;

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;

    @Transactional
    public ResumeResponse createResume(String email, CreateResumeRequest request) {
        User user = findUserByEmail(email);

        long existingCount = resumeRepository.countByUserId(user.getId());
        if (existingCount >= MAX_RESUMES_PER_USER) {
            throw new IllegalStateException(
                    "Maximum of " + MAX_RESUMES_PER_USER + " resumes allowed per user"
            );
        }

        Instant now = Instant.now();

        Resume resume = Resume.builder()
                .user(user)
                .label(request.label().trim())
                .content(request.content().trim())
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Resume saved = resumeRepository.save(resume);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ResumeResponse> getMyResumes(String email) {
        User user = findUserByEmail(email);
        List<Resume> resumes = resumeRepository.findAllByUserIdOrderByCreatedAtDesc(user.getId());

        List<ResumeResponse> responses = new ArrayList<>();
        for (Resume resume : resumes) {
            responses.add(toResponse(resume));
        }
        return responses;
    }

    @Transactional
    public ResumeResponse updateResume(String email, Long resumeId, UpdateResumeRequest request) {
        User user = findUserByEmail(email);

        Resume resume = resumeRepository.findByIdAndUserId(resumeId, user.getId())
                .orElseThrow(() -> new NoSuchElementException("Resume not found with id: " + resumeId));

        boolean changed = false;

        if (request.label() != null) {
            resume.setLabel(request.label().trim());
            changed = true;
        }

        if (request.content() != null) {
            resume.setContent(request.content().trim());
            changed = true;
        }

        if (request.active() != null) {
            resume.setActive(request.active());
            changed = true;
        }

        if (changed) {
            resume.setUpdatedAt(Instant.now());
            resumeRepository.save(resume);
        }

        return toResponse(resume);
    }

    @Transactional
    public void deleteResume(String email, Long resumeId) {
        User user = findUserByEmail(email);

        Resume resume = resumeRepository.findByIdAndUserId(resumeId, user.getId())
                .orElseThrow(() -> new NoSuchElementException("Resume not found with id: " + resumeId));

        resumeRepository.delete(resume);
    }

    private User findUserByEmail(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + normalizedEmail));
    }

    private ResumeResponse toResponse(Resume resume) {
        return new ResumeResponse(
                resume.getId(),
                resume.getLabel(),
                resume.getContent(),
                resume.isActive(),
                resume.getCreatedAt(),
                resume.getUpdatedAt()
        );
    }
}