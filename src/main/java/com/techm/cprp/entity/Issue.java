package com.techm.cprp.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "issues")
public class Issue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 1000)
    private String description;

    @Embedded
    private Address address; // Structured location data

    private String imageUrl; // Image uploaded by citizen

    @Enumerated(EnumType.STRING)
    private IssueStatus status;

    @ManyToOne
    @JoinColumn(name = "reported_by")
    private User reportedBy;

    @ManyToOne
    @JoinColumn(name = "forwarded_to")
    private IssueCategory forwardedTo; // Set by Admin

    @ManyToOne
    @JoinColumn(name = "assigned_to")
    private User assignedTo; // Set by Department Head

    private LocalDateTime reportedAt;
    private LocalDateTime assignedAt;
    private LocalDateTime resolvedAt;

    private String resolvedImageUrl; // Image after resolution
    private String resolutionDetails; // Description of how it was resolved

    @OneToMany(mappedBy = "issue", cascade = CascadeType.ALL)
    private List<Notification> notifications;

    @OneToOne(mappedBy = "issue", cascade = CascadeType.ALL)
    private Payment payment;
}
