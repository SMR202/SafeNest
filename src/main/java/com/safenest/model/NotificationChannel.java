package com.safenest.model;

import com.safenest.model.enums.ChannelType;

public class NotificationChannel {
    private int channelId;
    private int userId;
    private ChannelType channelType;
    private String recipient; // Email address, Phone number, or Push Token
    private boolean isEnabled;

    public NotificationChannel() {}

    public NotificationChannel(int userId, ChannelType channelType, String recipient, boolean isEnabled) {
        this.userId = userId;
        this.channelType = channelType;
        this.recipient = recipient;
        this.isEnabled = isEnabled;
    }

    // Getters and Setters
    public int getChannelId() { return channelId; }
    public void setChannelId(int channelId) { this.channelId = channelId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public ChannelType getChannelType() { return channelType; }
    public void setChannelType(ChannelType channelType) { this.channelType = channelType; }

    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }

    public boolean isEnabled() { return isEnabled; }
    public void setEnabled(boolean enabled) { isEnabled = enabled; }
}