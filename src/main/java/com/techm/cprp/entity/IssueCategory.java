package com.techm.cprp.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "issue_categories")
public class IssueCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; 
    private String description;

    // One category has one head (who is also a User)
    @OneToOne
    @JoinColumn(name = "head_id")
    private User departmentHead;

//    // Staff members working under this category
//    @OneToMany(mappedBy = "issueCategory", cascade = CascadeType.ALL)
//    private List<Staff> staffMembers = new ArrayList<>();

    // Issues reported in this category
    @OneToMany(mappedBy = "forwardedTo", cascade = CascadeType.ALL)
    private List<Issue> issues = new ArrayList<>();
}
