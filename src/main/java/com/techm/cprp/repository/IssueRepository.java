package com.techm.cprp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.techm.cprp.entity.Issue;
import com.techm.cprp.entity.IssueCategory;
import com.techm.cprp.entity.IssueStatus;

import jakarta.transaction.Transactional;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {
    List<Issue> findByReportedById(Long userId);
    long countByReportedById(Long userId);
    long countByStatus(IssueStatus status);
    long countByReportedByIdAndStatus(Long userId, IssueStatus status);
    
 // New: find issues forwarded to a specific category
    List<Issue> findByForwardedTo(IssueCategory category);

    // convenience overload: by forwardedTo id
    List<Issue> findByForwardedToId(Long categoryId);

    // find issues assigned to a user (useful later)
    List<Issue> findByAssignedToId(Long userId);
    
 // find issues by city (for search functionality)
    List<Issue> findByAddressCityContainingIgnoreCase(String city);
    
    // Migration method to update FORWARDED status to ASSIGNED
//    @Modifying
//    @Transactional
//    @Query("UPDATE Issue i SET i.status = 'ASSIGNED' WHERE i.status = 'FORWARDED'")
//    int updateStatusFromForwardedToAssigned();

}