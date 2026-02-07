package org.example.skillexchange.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.skillexchange.dto.swap.SwapRequestCreate;
import org.example.skillexchange.dto.swap.SwapRequestResponse;
import org.example.skillexchange.entity.User;
import org.example.skillexchange.enums.SwapRequestStatus;
import org.example.skillexchange.security.UserPrincipal;
import org.example.skillexchange.service.SwapRequestService;
import org.example.skillexchange.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/swaps")
@RequiredArgsConstructor
public class SwapRequestController {

    private final SwapRequestService swapRequestService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<SwapRequestResponse> create(@AuthenticationPrincipal UserPrincipal principal,
                                                      @Valid @RequestBody SwapRequestCreate request) {
        User user = userService.getById(principal.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(swapRequestService.create(user, request));
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<SwapRequestResponse> accept(@AuthenticationPrincipal UserPrincipal principal,
                                                      @PathVariable Long id) {
        User user = userService.getById(principal.getId());
        return ResponseEntity.ok(swapRequestService.accept(id, user));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<SwapRequestResponse> reject(@AuthenticationPrincipal UserPrincipal principal,
                                                      @PathVariable Long id) {
        User user = userService.getById(principal.getId());
        return ResponseEntity.ok(swapRequestService.reject(id, user));
    }

    @GetMapping
    public ResponseEntity<List<SwapRequestResponse>> list(@AuthenticationPrincipal UserPrincipal principal,
                                                          @RequestParam(value = "status", required = false) SwapRequestStatus status) {
        User user = userService.getById(principal.getId());
        return ResponseEntity.ok(swapRequestService.list(user, Optional.ofNullable(status)));
    }
}
