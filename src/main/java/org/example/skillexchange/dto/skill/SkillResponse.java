package org.example.skillexchange.dto.skill;

import lombok.Builder;
import lombok.Getter;
import org.example.skillexchange.enums.ProficiencyLevel;
import org.example.skillexchange.enums.SkillDirection;

@Getter
@Builder
public class SkillResponse {
    private Long id;
    private Long userId;
    private String name;
    private String category;
    private ProficiencyLevel proficiency;
    private SkillDirection direction;
}
