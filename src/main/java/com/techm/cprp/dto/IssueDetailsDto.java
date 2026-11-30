package com.techm.cprp.dto;

import com.techm.cprp.entity.Issue;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class IssueDetailsDto {
    private Long id;
    private String title;
    private String description;
    private String imageUrl;
    private String status;
    private String reportedAt;
    private String assignedAt;
    private String resolvedAt;
    private String resolvedImageUrl;
    private String resolutionDetails;
    
    // Address details
    private String streetAddress;
    private String areaName;
    private String city;
    private String state;
    private String pincode;
    
    // User details
    private String reporterUsername;
    private String assignedToUsername;
    private String categoryName;
    private String headUsername;

    public IssueDetailsDto(Issue issue) {
        this.id = issue.getId();
        this.title = issue.getTitle();
        this.description = issue.getDescription();
        this.imageUrl = issue.getImageUrl();
        this.status = issue.getStatus() != null ? issue.getStatus().toString() : null;
        this.reportedAt = issue.getReportedAt() != null ? issue.getReportedAt().toString() : null;
        this.assignedAt = issue.getAssignedAt() != null ? issue.getAssignedAt().toString() : null;
        this.resolvedAt = issue.getResolvedAt() != null ? issue.getResolvedAt().toString() : null;
        this.resolvedImageUrl = issue.getResolvedImageUrl();
        this.resolutionDetails = issue.getResolutionDetails();
        
        // Address details
        if (issue.getAddress() != null) {
            this.streetAddress = issue.getAddress().getStreetAddress();
            this.areaName = issue.getAddress().getAreaName();
            this.city = issue.getAddress().getCity();
            this.state = issue.getAddress().getState();
            this.pincode = issue.getAddress().getPincode();
        }
        
        // User details
        this.reporterUsername = issue.getReportedBy() != null ? issue.getReportedBy().getUsername() : null;
        this.assignedToUsername = issue.getAssignedTo() != null ? issue.getAssignedTo().getUsername() : null;
        this.categoryName = issue.getForwardedTo() != null ? issue.getForwardedTo().getName() : null;
        this.headUsername = issue.getForwardedTo() != null && issue.getForwardedTo().getDepartmentHead() != null 
            ? issue.getForwardedTo().getDepartmentHead().getUsername() : null;
    }
}
