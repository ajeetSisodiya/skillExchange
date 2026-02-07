package org.example.skillexchange.dto.skill;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.example.skillexchange.enums.ProficiencyLevel;
import org.example.skillexchange.enums.SkillDirection;

@Getter
@Setter
public class SkillRequest {
    @NotBlank
    private String name;
    private String category;
    @NotNull
    private ProficiencyLevel proficiency;
    @NotNull
    private SkillDirection direction;
}
