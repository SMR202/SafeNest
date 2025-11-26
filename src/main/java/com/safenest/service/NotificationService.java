package com.safenest.service;

import com.safenest.model.Alert;
import com.safenest.model.NotificationChannel; // Assumes this model exists or will be created
import com.safenest.model.enums.ChannelType;

import java.util.List;

public class NotificationService {

    /**
     * Sends notifications for a given alert through specified channels.
     */
    public void sendNotification(Alert alert, List<NotificationChannel> channels) {
        if (channels == null || channels.isEmpty()) return;

        for (NotificationChannel channel : channels) {
            if (!channel.isEnabled()) continue;

            String message = "ALERT: " + alert.getAlertType() + " at " + alert.getTimestamp();
            
            if (channel.getChannelType() == ChannelType.SMS) {
                sendSMS(channel.getRecipient(), message);
            } else if (channel.getChannelType() == ChannelType.EMAIL) {
                sendEmail(channel.getRecipient(), message);
            } else if (channel.getChannelType() == ChannelType.PUSH) {
                sendPush(channel.getRecipient(), message);
            }
        }
    }

    /**
     * Mocks sending an SMS.
     */
    public boolean sendSMS(String phoneNumber, String message) {
        System.out.println("SMS sent to " + phoneNumber + ": " + message);
        return true;
    }

    /**
     * Mocks sending an Email.
     */
    public boolean sendEmail(String email, String message) {
        System.out.println("Email sent to " + email + ": " + message);
        return true;
    }

    /**
     * Mocks sending a Push Notification.
     */
    public boolean sendPush(String token, String message) {
        System.out.println("Push notification sent: " + message);
        return true;
    }
}