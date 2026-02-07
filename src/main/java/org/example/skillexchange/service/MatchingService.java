package org.example.skillexchange.service;

import lombok.RequiredArgsConstructor;
import org.example.skillexchange.dto.match.MatchCandidate;
import org.example.skillexchange.dto.match.MatchResult;
import org.example.skillexchange.entity.User;
import org.example.skillexchange.entity.UserProfile;
import org.example.skillexchange.entity.UserSkill;
import org.example.skillexchange.enums.SkillDirection;
import org.example.skillexchange.repository.UserProfileRepository;
import org.example.skillexchange.repository.UserSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MatchingService {

    private final UserSkillRepository userSkillRepository;
    private final UserProfileRepository profileRepository;

    @Transactional(readOnly = true)
    public MatchResult findMatches(User user) {
        List<UserSkill> myTeachSkills = userSkillRepository.findByUserAndDirection(user, SkillDirection.TEACH);
        List<UserSkill> myLearnSkills = userSkillRepository.findByUserAndDirection(user, SkillDirection.LEARN);

        List<String> teachNames = normalizeNames(myTeachSkills);
        List<String> learnNames = normalizeNames(myLearnSkills);

        List<UserSkill> peopleWhoWantMyTeachSkills = teachNames.isEmpty()
                ? List.of()
                : userSkillRepository.findMatchingSkills(user.getId(), SkillDirection.LEARN, teachNames);
        List<UserSkill> peopleWhoCanTeachMyLearnSkills = learnNames.isEmpty()
                ? List.of()
                : userSkillRepository.findMatchingSkills(user.getId(), SkillDirection.TEACH, learnNames);

        Map<Long, UserProfile> profileByUser = profileRepository.findAll().stream()
                .collect(Collectors.toMap(profile -> profile.getUser().getId(), profile -> profile));

        List<MatchCandidate> wantMySkills = peopleWhoWantMyTeachSkills.stream()
                .map(skill -> toMatchCandidate(skill, profileByUser))
                .toList();

        List<MatchCandidate> canTeachMe = peopleWhoCanTeachMyLearnSkills.stream()
                .map(skill -> toMatchCandidate(skill, profileByUser))
                .toList();

        return MatchResult.builder()
                .peopleWhoWantMyTeachSkills(wantMySkills)
                .peopleWhoCanTeachMyLearnSkills(canTeachMe)
                .build();
    }

    private List<String> normalizeNames(List<UserSkill> skills) {
        return skills.stream()
                .map(skill -> skill.getName().toLowerCase(Locale.ROOT))
                .distinct()
                .toList();
    }

    private MatchCandidate toMatchCandidate(UserSkill skill, Map<Long, UserProfile> profileByUser) {
        UserProfile profile = Optional.ofNullable(profileByUser.get(skill.getUser().getId()))
                .orElse(null);
        return MatchCandidate.builder()
                .userId(skill.getUser().getId())
                .fullName(profile != null ? profile.getFullName() : null)
                .bio(profile != null ? profile.getBio() : null)
                .skillId(skill.getId())
                .skillName(skill.getName())
                .category(skill.getCategory())
                .direction(skill.getDirection())
                .proficiency(skill.getProficiency())
                .build();
    }
}
