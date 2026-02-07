package org.example.skillexchange.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.skillexchange.enums.SwapRequestStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "swap_requests")
public class SwapRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teach_skill_id", nullable = false)
    private UserSkill teachSkill;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "learn_skill_id", nullable = false)
    private UserSkill learnSkill;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SwapRequestStatus status = SwapRequestStatus.PENDING;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public SwapRequest(User requester, User receiver, UserSkill teachSkill, UserSkill learnSkill) {
        this.requester = requester;
        this.receiver = receiver;
        this.teachSkill = teachSkill;
        this.learnSkill = learnSkill;
        this.status = SwapRequestStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }
}
