package org.example.skillexchange.controller;

import lombok.RequiredArgsConstructor;
import org.example.skillexchange.dto.match.MatchResult;
import org.example.skillexchange.entity.User;
import org.example.skillexchange.security.UserPrincipal;
import org.example.skillexchange.service.MatchingService;
import org.example.skillexchange.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchingController {

    private final MatchingService matchingService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<MatchResult> getMatches(@AuthenticationPrincipal UserPrincipal principal) {
        User user = userService.getById(principal.getId());
        return ResponseEntity.ok(matchingService.findMatches(user));
    }
}
