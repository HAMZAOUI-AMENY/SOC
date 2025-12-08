package com.coworking.graphql.dto;

import com.coworking.graphql.model.TypeNotification;
import lombok.Data;

@Data
public class NotificationInput {
    private String titre;
    private String message;
    private TypeNotification type;
    private Long clientId;
}