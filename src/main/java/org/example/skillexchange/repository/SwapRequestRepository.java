package org.example.skillexchange.repository;

import org.example.skillexchange.entity.SwapRequest;
import org.example.skillexchange.entity.User;
import org.example.skillexchange.enums.SwapRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SwapRequestRepository extends JpaRepository<SwapRequest, Long> {
    List<SwapRequest> findByRequesterOrReceiver(User requester, User receiver);
    Optional<SwapRequest> findByIdAndReceiver(Long id, User receiver);
}
