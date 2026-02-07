package org.example.skillexchange.dto.swap;

import lombok.Builder;
import lombok.Getter;
import org.example.skillexchange.enums.SwapRequestStatus;

import java.time.LocalDateTime;

@Getter
@Builder
public class SwapRequestResponse {
    private Long id;
    private Long requesterId;
    private Long receiverId;
    private Long teachSkillId;
    private Long learnSkillId;
    private String teachSkillName;
    private String learnSkillName;
    private SwapRequestStatus status;
    private LocalDateTime createdAt;
}
