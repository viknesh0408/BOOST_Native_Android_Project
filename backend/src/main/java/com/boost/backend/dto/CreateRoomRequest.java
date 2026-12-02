package com.boost.backend.dto;

import java.util.List;

public class CreateRoomRequest {
    private String displayName;
    private List<String> customActors;
    private String clientId;

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public List<String> getCustomActors() { return customActors; }
    public void setCustomActors(List<String> customActors) { this.customActors = customActors; }
    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
}
