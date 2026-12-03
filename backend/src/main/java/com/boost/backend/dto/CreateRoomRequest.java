package com.boost.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class CreateRoomRequest {
    private String displayName;
    private List<String> customActors;
    private String clientId;
    private boolean isPublic;
    private String roomName;
    private int totalMatches = 5;

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public List<String> getCustomActors() { return customActors; }
    public void setCustomActors(List<String> customActors) { this.customActors = customActors; }
    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    @JsonProperty("isPublic")
    public boolean isPublic() { return isPublic; }
    @JsonProperty("isPublic")
    public void setPublic(boolean isPublic) { this.isPublic = isPublic; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public int getTotalMatches() { return totalMatches; }
    public void setTotalMatches(int totalMatches) { this.totalMatches = totalMatches; }
}
