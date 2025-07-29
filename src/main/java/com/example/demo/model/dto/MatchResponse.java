package com.example.demo.model.dto;

import java.time.LocalDateTime;

public class MatchResponse {
    
    private Long matchId;
    private UserResponse matchedUser;
    private LocalDateTime matchedAt;
    private Boolean isActive;
    
    public MatchResponse() {}
    
    public MatchResponse(Long matchId, UserResponse matchedUser, LocalDateTime matchedAt, Boolean isActive) {
        this.matchId = matchId;
        this.matchedUser = matchedUser;
        this.matchedAt = matchedAt;
        this.isActive = isActive;
    }
    
    public Long getMatchId() { return matchId; }
    public void setMatchId(Long matchId) { this.matchId = matchId; }
    
    public UserResponse getMatchedUser() { return matchedUser; }
    public void setMatchedUser(UserResponse matchedUser) { this.matchedUser = matchedUser; }
    
    public LocalDateTime getMatchedAt() { return matchedAt; }
    public void setMatchedAt(LocalDateTime matchedAt) { this.matchedAt = matchedAt; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}