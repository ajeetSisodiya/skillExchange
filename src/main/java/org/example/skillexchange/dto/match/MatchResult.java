package org.example.skillexchange.dto.match;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class MatchResult {
    private List<MatchCandidate> peopleWhoWantMyTeachSkills;
    private List<MatchCandidate> peopleWhoCanTeachMyLearnSkills;
}
