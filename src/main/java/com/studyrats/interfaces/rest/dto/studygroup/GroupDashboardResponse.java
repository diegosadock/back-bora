package com.studyrats.interfaces.rest.dto.studygroup;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class GroupDashboardResponse {
    private UUID groupPublicId;
    private String groupName;
    private Integer myTotalMinutesThisWeek;
    private Integer groupTotalMinutesThisWeek;
    private Integer myStreak;
    private Integer myRankingPosition;
    private Integer activeMembersToday;
    private String mostStudiedSubject;
    private List<GroupActivityResponse> recentActivities;
    private List<GroupRankingItemResponse> rankingPreview;
}
