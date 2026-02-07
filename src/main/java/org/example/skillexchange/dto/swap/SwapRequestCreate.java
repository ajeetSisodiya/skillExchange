package org.example.skillexchange.dto.swap;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SwapRequestCreate {

    @NotNull
    private Long receiverUserId;

    @NotNull
    private Long teachSkillId;

    @NotNull
    private Long learnSkillId;
}
