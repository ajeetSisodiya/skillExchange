package org.example.skillexchange.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.skillexchange.enums.ProficiencyLevel;
import org.example.skillexchange.enums.SkillDirection;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "user_skills")
public class UserSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String name;

    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProficiencyLevel proficiency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SkillDirection direction;

    public UserSkill(User user, String name, String category, ProficiencyLevel proficiency, SkillDirection direction) {
        this.user = user;
        this.name = name;
        this.category = category;
        this.proficiency = proficiency;
        this.direction = direction;
    }
}
