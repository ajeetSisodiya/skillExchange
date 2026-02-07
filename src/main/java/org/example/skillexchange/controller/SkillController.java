package org.example.skillexchange.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.skillexchange.dto.skill.SkillRequest;
import org.example.skillexchange.dto.skill.SkillResponse;
import org.example.skillexchange.entity.User;
import org.example.skillexchange.enums.SkillDirection;
import org.example.skillexchange.security.UserPrincipal;
import org.example.skillexchange.service.SkillService;
import org.example.skillexchange.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/skills")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<SkillResponse>> listSkills(@AuthenticationPrincipal UserPrincipal principal,
                                                          @RequestParam(value = "direction", required = false) SkillDirection direction) {
        User user = userService.getById(principal.getId());
        return ResponseEntity.ok(skillService.listSkills(user, Optional.ofNullable(direction)));
    }

    @PostMapping
    public ResponseEntity<SkillResponse> addSkill(@AuthenticationPrincipal UserPrincipal principal,
                                                  @Valid @RequestBody SkillRequest request) {
        User user = userService.getById(principal.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(skillService.addSkill(user, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SkillResponse> updateSkill(@AuthenticationPrincipal UserPrincipal principal,
                                                     @PathVariable Long id,
                                                     @Valid @RequestBody SkillRequest request) {
        User user = userService.getById(principal.getId());
        return ResponseEntity.ok(skillService.updateSkill(id, user, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSkill(@AuthenticationPrincipal UserPrincipal principal,
                                            @PathVariable Long id) {
        User user = userService.getById(principal.getId());
        skillService.deleteSkill(id, user);
        return ResponseEntity.noContent().build();
    }
}
