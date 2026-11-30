package com.techm.cprp.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import com.techm.cprp.entity.Issue;
import com.techm.cprp.entity.IssueCategory;
import com.techm.cprp.entity.IssueStatus;
import com.techm.cprp.entity.IssueStatusHistory;


public interface IssueService {

	Issue createIssue(Issue issue, MultipartFile mediaFile) throws IOException;
	List<Issue> findByReporterId(Long userId);
	
	List<Issue> findByForwardedTo(IssueCategory category);
	
	List<Issue> findByAssignedToId(Long userId);
	List<Issue> findAllIssues();
	List<Issue> findByLocation(String city);

    Optional<Issue> findById(Long id);

    Issue assignIssueToStaff(Long issueId, Long staffUserId) throws Exception;

    Issue markResolvedByStaff(Long issueId, Long staffUserId) throws Exception;

    Issue updateStatus(Long issueId, IssueStatus status) throws Exception;
    
    Issue save(Issue issue);
    void saveStatusHistory(IssueStatusHistory history);
    void markInProgress(Long issueId, Long staffId);
}
