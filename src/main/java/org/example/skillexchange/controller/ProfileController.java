package org.example.skillexchange.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.skillexchange.dto.profile.ProfileRequest;
import org.example.skillexchange.dto.profile.ProfileResponse;
import org.example.skillexchange.entity.User;
import org.example.skillexchange.security.UserPrincipal;
import org.example.skillexchange.service.ProfileService;
import org.example.skillexchange.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMyProfile(@AuthenticationPrincipal UserPrincipal principal) {
        User user = userService.getById(principal.getId());
        return ResponseEntity.ok(profileService.getProfile(user));
    }

    @PutMapping("/me")
    public ResponseEntity<ProfileResponse> updateProfile(@AuthenticationPrincipal UserPrincipal principal,
                                                         @Valid @RequestBody ProfileRequest request) {
        User user = userService.getById(principal.getId());
        return ResponseEntity.ok(profileService.updateProfile(user, request));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ProfileResponse> getProfile(@PathVariable Long userId) {
        User user = userService.getById(userId);
        return ResponseEntity.ok(profileService.getProfile(user));
    }
}
