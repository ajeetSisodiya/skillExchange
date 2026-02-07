package org.example.skillexchange.service;

import lombok.RequiredArgsConstructor;
import org.example.skillexchange.dto.profile.ProfileRequest;
import org.example.skillexchange.dto.profile.ProfileResponse;
import org.example.skillexchange.entity.User;
import org.example.skillexchange.entity.UserProfile;
import org.example.skillexchange.exception.NotFoundException;
import org.example.skillexchange.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserProfileRepository profileRepository;

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(User user) {
        UserProfile profile = profileRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Profile not found"));
        return mapProfile(profile);
    }

    @Transactional
    public ProfileResponse updateProfile(User user, ProfileRequest request) {
        UserProfile profile = profileRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        if (request.getFullName() != null) {
            profile.setFullName(request.getFullName());
        }
        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }
        if (request.getLocation() != null) {
            profile.setLocation(request.getLocation());
        }
        profileRepository.save(profile);
        return mapProfile(profile);
    }

    private ProfileResponse mapProfile(UserProfile profile) {
        return ProfileResponse.builder()
                .userId(profile.getUser().getId())
                .email(profile.getUser().getEmail())
                .fullName(profile.getFullName())
                .bio(profile.getBio())
                .location(profile.getLocation())
                .build();
    }
}
