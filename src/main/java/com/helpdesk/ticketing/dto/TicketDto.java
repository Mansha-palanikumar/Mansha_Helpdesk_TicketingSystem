package com.helpdesk.ticketing.dto;

import com.helpdesk.ticketing.entity.enums.Category;
import com.helpdesk.ticketing.entity.enums.Priority;
import com.helpdesk.ticketing.entity.enums.Status;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TicketDto {
    private Long id;
    private String title;
    private String description;
    private Priority priority;
    private Category category;
    private Status status;
    private String userName; // Creator's username
    private String agentName; // Assigned agent's username (can be null)
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private List<CommentDto> comments;
}
