package com.expensetracker.controller;

import com.expensetracker.dto.ProfileDtos;
import com.expensetracker.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<ProfileDtos.ProfileResponse> getProfile() {
        return ResponseEntity.ok(profileService.getProfile());
    }

    @PutMapping
    public ResponseEntity<ProfileDtos.ProfileResponse> updateProfile(
            @Valid @RequestBody ProfileDtos.ProfileUpdateRequest request
    ) {
        return ResponseEntity.ok(profileService.updateProfile(request));
    }
}
