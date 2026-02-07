package org.example.skillexchange.dto.profile;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileRequest {

    @Size(min = 2, max = 100)
    private String fullName;

    @Size(max = 500)
    private String bio;

    @Size(max = 120)
    private String location;
}
