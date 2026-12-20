package com.expensetracker.service;

import com.expensetracker.dto.ProfileDtos;
import com.expensetracker.entity.Profile;
import com.expensetracker.repository.ProfileRepository;
import com.expensetracker.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final AuthenticatedUser authenticatedUser;

    public ProfileService(ProfileRepository profileRepository, AuthenticatedUser authenticatedUser) {
        this.profileRepository = profileRepository;
        this.authenticatedUser = authenticatedUser;
    }

    public ProfileDtos.ProfileResponse getProfile() {
        UUID userId = authenticatedUser.getUserId();
        String email = authenticatedUser.getEmail();

        Profile profile = profileRepository.findById(userId)
                .orElseGet(() -> profileRepository.save(new Profile(
                        userId,
                        email != null ? email : "",
                        email != null ? email.split("@")[0] : "User",
                        "INR"
                )));

        return new ProfileDtos.ProfileResponse(
                profile.getId(),
                email,
                profile.getFullName(),
                profile.getCurrency()
        );
    }

    public ProfileDtos.ProfileResponse updateProfile(ProfileDtos.ProfileUpdateRequest request) {
        UUID userId = authenticatedUser.getUserId();
        String email = authenticatedUser.getEmail();

        Profile profile = profileRepository.findById(userId)
                .orElseGet(() -> new Profile(userId, email != null ? email : "", request.fullName().trim(), request.currency()));

        profile.setFullName(request.fullName().trim());
        profile.setCurrency(request.currency().toUpperCase());
        Profile saved = profileRepository.save(profile);

        return new ProfileDtos.ProfileResponse(
                saved.getId(),
                email,
                saved.getFullName(),
                saved.getCurrency()
        );
    }
}
