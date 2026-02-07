package org.example.skillexchange.service;

import lombok.RequiredArgsConstructor;
import org.example.skillexchange.dto.skill.SkillRequest;
import org.example.skillexchange.dto.skill.SkillResponse;
import org.example.skillexchange.entity.User;
import org.example.skillexchange.entity.UserSkill;
import org.example.skillexchange.enums.SkillDirection;
import org.example.skillexchange.exception.BadRequestException;
import org.example.skillexchange.exception.NotFoundException;
import org.example.skillexchange.repository.UserSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final UserSkillRepository userSkillRepository;

    @Transactional
    public SkillResponse addSkill(User user, SkillRequest request) {
        UserSkill skill = new UserSkill(
                user,
                request.getName(),
                request.getCategory(),
                request.getProficiency(),
                request.getDirection());
        return map(userSkillRepository.save(skill));
    }

    @Transactional
    public SkillResponse updateSkill(Long skillId, User user, SkillRequest request) {
        UserSkill skill = userSkillRepository.findByIdAndUser(skillId, user)
                .orElseThrow(() -> new NotFoundException("Skill not found"));

        skill.setName(request.getName());
        skill.setCategory(request.getCategory());
        skill.setProficiency(request.getProficiency());
        skill.setDirection(request.getDirection());
        return map(userSkillRepository.save(skill));
    }

    @Transactional
    public void deleteSkill(Long skillId, User user) {
        UserSkill skill = userSkillRepository.findByIdAndUser(skillId, user)
                .orElseThrow(() -> new NotFoundException("Skill not found"));
        userSkillRepository.delete(skill);
    }

    @Transactional(readOnly = true)
    public List<SkillResponse> listSkills(User user, Optional<SkillDirection> direction) {
        List<UserSkill> skills = direction
                .map(dir -> userSkillRepository.findByUserAndDirection(user, dir))
                .orElseGet(() -> userSkillRepository.findByUser(user));
        return skills.stream().map(this::map).toList();
    }

    @Transactional(readOnly = true)
    public UserSkill getOwnedSkill(User user, Long skillId, SkillDirection requiredDirection) {
        UserSkill skill = userSkillRepository.findByIdAndUser(skillId, user)
                .orElseThrow(() -> new NotFoundException("Skill not found for user"));
        if (skill.getDirection() != requiredDirection) {
            throw new BadRequestException("Skill direction mismatch");
        }
        return skill;
    }

    private SkillResponse map(UserSkill skill) {
        return SkillResponse.builder()
                .id(skill.getId())
                .userId(skill.getUser().getId())
                .name(skill.getName())
                .category(skill.getCategory())
                .direction(skill.getDirection())
                .proficiency(skill.getProficiency())
                .build();
    }
}
