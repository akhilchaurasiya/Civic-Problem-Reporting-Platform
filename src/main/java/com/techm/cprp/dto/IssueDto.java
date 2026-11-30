package com.techm.cprp.dto;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class IssueDto {

	private Long id;
    private String title;
    private String description;
    private String status;
    private String reportedBy;
    private String assignedTo;
    private String forwardedTo;
    private LocalDateTime reportedAt;
    private LocalDateTime assignedAt;
    private LocalDateTime resolvedAt;
    private String resolutionDetails;
    private String imageUrl;
    private String resolvedImageUrl;
    
    
    
	
}
