package org.example.skillexchange.repository;

import org.example.skillexchange.entity.User;
import org.example.skillexchange.entity.UserSkill;
import org.example.skillexchange.enums.SkillDirection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {
    List<UserSkill> findByUser(User user);
    List<UserSkill> findByUserAndDirection(User user, SkillDirection direction);

    @Query("SELECT s FROM UserSkill s WHERE s.user.id <> :userId AND s.direction = :direction AND lower(s.name) IN :skillNames")
    List<UserSkill> findMatchingSkills(@Param("userId") Long userId,
                                       @Param("direction") SkillDirection direction,
                                       @Param("skillNames") List<String> skillNames);

    Optional<UserSkill> findByIdAndUser(Long id, User user);
}
