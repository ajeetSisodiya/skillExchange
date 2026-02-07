package org.example.skillexchange.service;

import lombok.RequiredArgsConstructor;
import org.example.skillexchange.dto.swap.SwapRequestCreate;
import org.example.skillexchange.dto.swap.SwapRequestResponse;
import org.example.skillexchange.entity.SwapRequest;
import org.example.skillexchange.entity.User;
import org.example.skillexchange.entity.UserSkill;
import org.example.skillexchange.enums.SkillDirection;
import org.example.skillexchange.enums.SwapRequestStatus;
import org.example.skillexchange.exception.BadRequestException;
import org.example.skillexchange.exception.NotFoundException;
import org.example.skillexchange.exception.UnauthorizedException;
import org.example.skillexchange.repository.SwapRequestRepository;
import org.example.skillexchange.repository.UserRepository;
import org.example.skillexchange.repository.UserSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SwapRequestService {

    private final SwapRequestRepository swapRequestRepository;
    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;

    @Transactional
    public SwapRequestResponse create(User requester, SwapRequestCreate request) {
        if (requester.getId().equals(request.getReceiverUserId())) {
            throw new BadRequestException("Cannot send a swap request to yourself");
        }
        User receiver = userRepository.findById(request.getReceiverUserId())
                .orElseThrow(() -> new NotFoundException("Receiver not found"));

        UserSkill teachSkill = userSkillRepository.findById(request.getTeachSkillId())
                .orElseThrow(() -> new NotFoundException("Teach skill not found"));
        if (!teachSkill.getUser().getId().equals(requester.getId()) || teachSkill.getDirection() != SkillDirection.TEACH) {
            throw new BadRequestException("Teach skill must be one of your TEACH skills");
        }

        UserSkill learnSkill = userSkillRepository.findById(request.getLearnSkillId())
                .orElseThrow(() -> new NotFoundException("Learn skill not found"));
        if (!learnSkill.getUser().getId().equals(receiver.getId()) || learnSkill.getDirection() != SkillDirection.TEACH) {
            throw new BadRequestException("Learn skill must be a TEACH skill from the receiver");
        }

        SwapRequest swapRequest = new SwapRequest(requester, receiver, teachSkill, learnSkill);
        SwapRequest saved = swapRequestRepository.save(swapRequest);
        return map(saved);
    }

    @Transactional
    public SwapRequestResponse accept(Long id, User receiver) {
        SwapRequest swapRequest = swapRequestRepository.findByIdAndReceiver(id, receiver)
                .orElseThrow(() -> new NotFoundException("Swap request not found"));
        ensurePending(swapRequest);
        swapRequest.setStatus(SwapRequestStatus.ACCEPTED);
        return map(swapRequestRepository.save(swapRequest));
    }

    @Transactional
    public SwapRequestResponse reject(Long id, User receiver) {
        SwapRequest swapRequest = swapRequestRepository.findByIdAndReceiver(id, receiver)
                .orElseThrow(() -> new NotFoundException("Swap request not found"));
        ensurePending(swapRequest);
        swapRequest.setStatus(SwapRequestStatus.REJECTED);
        return map(swapRequestRepository.save(swapRequest));
    }

    @Transactional(readOnly = true)
    public List<SwapRequestResponse> list(User user, Optional<SwapRequestStatus> status) {
        List<SwapRequest> requests = swapRequestRepository.findByRequesterOrReceiver(user, user);
        return requests.stream()
                .filter(req -> status.map(s -> req.getStatus() == s).orElse(true))
                .map(this::map)
                .toList();
    }

    private void ensurePending(SwapRequest swapRequest) {
        if (swapRequest.getStatus() != SwapRequestStatus.PENDING) {
            throw new UnauthorizedException("Request already processed");
        }
    }

    private SwapRequestResponse map(SwapRequest request) {
        return SwapRequestResponse.builder()
                .id(request.getId())
                .requesterId(request.getRequester().getId())
                .receiverId(request.getReceiver().getId())
                .teachSkillId(request.getTeachSkill().getId())
                .learnSkillId(request.getLearnSkill().getId())
                .teachSkillName(request.getTeachSkill().getName())
                .learnSkillName(request.getLearnSkill().getName())
                .status(request.getStatus())
                .createdAt(request.getCreatedAt())
                .build();
    }
}
