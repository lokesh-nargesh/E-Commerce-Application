package com.generalstore.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationDTO {
    private Long id;
    private String message;
    private Boolean readStatus;
    private String type;
    private LocalDateTime createdDate;
}
