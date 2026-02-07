package org.example.skillexchange.dto.match;

import lombok.Builder;
import lombok.Getter;
import org.example.skillexchange.enums.ProficiencyLevel;
import org.example.skillexchange.enums.SkillDirection;

@Getter
@Builder
public class MatchCandidate {
    private Long userId;
    private String fullName;
    private String bio;
    private Long skillId;
    private String skillName;
    private String category;
    private SkillDirection direction;
    private ProficiencyLevel proficiency;
}
