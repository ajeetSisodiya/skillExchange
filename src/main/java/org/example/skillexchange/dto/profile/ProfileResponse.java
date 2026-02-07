package org.example.skillexchange.dto.profile;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProfileResponse {
    private Long userId;
    private String email;
    private String fullName;
    private String bio;
    private String location;
}
