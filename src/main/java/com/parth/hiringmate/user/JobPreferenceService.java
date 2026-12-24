package com.parth.hiringmate.user;

import com.parth.hiringmate.user.dto.JobPreferenceRequest;
import com.parth.hiringmate.user.dto.JobPreferenceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class JobPreferenceService {

    private final JobPreferenceRepository jobPreferenceRepository;
    private final UserRepository userRepository;

    @Transactional
    public JobPreferenceResponse saveOrUpdatePreferences(String email, JobPreferenceRequest request) {
        User user = findUserByEmail(email);
        Instant now = Instant.now();

        Optional<JobPreference> existing = jobPreferenceRepository.findByUserId(user.getId());
        JobPreference preference;

        if (existing.isPresent()) {
            preference = existing.get();
        } else {
            preference = JobPreference.builder()
                    .user(user)
                    .createdAt(now)
                    .build();
        }

        // Full replace on PUT: every editable field is overwritten with the incoming state
        preference.setTargetRoles(trimToNull(request.targetRoles()));
        preference.setPreferredLocations(trimToNull(request.preferredLocations()));
        preference.setSkills(trimToNull(request.skills()));
        preference.setYearsOfExperience(request.yearsOfExperience());
        preference.setOpenToRemote(request.openToRemote());
        preference.setJobTimings(request.jobTimings());
        preference.setUpdatedAt(now);

        JobPreference saved = jobPreferenceRepository.save(preference);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public JobPreferenceResponse getMyPreferences(String email) {
        User user = findUserByEmail(email);

        JobPreference preference = jobPreferenceRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NoSuchElementException("Job preferences not set yet"));

        return toResponse(preference);
    }

    private User findUserByEmail(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + normalizedEmail));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private JobPreferenceResponse toResponse(JobPreference preference) {
        return new JobPreferenceResponse(
                preference.getId(),
                preference.getTargetRoles(),
                preference.getPreferredLocations(),
                preference.getSkills(),
                preference.getYearsOfExperience(),
                preference.isOpenToRemote(),
                preference.getJobTimings(),
                preference.getCreatedAt(),
                preference.getUpdatedAt()
        );
    }
}