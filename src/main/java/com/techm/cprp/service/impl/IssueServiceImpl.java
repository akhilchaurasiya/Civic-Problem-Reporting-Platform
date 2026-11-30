package com.techm.cprp.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.techm.cprp.entity.Issue;
import com.techm.cprp.entity.IssueCategory;
import com.techm.cprp.entity.IssueStatus;
import com.techm.cprp.entity.IssueStatusHistory;
import com.techm.cprp.entity.User;
import com.techm.cprp.repository.IssueRepository;
import com.techm.cprp.repository.IssueStatusHistoryRepository;
import com.techm.cprp.repository.UserRepository;
import com.techm.cprp.service.IssueService;

@Service
@Transactional
public class IssueServiceImpl implements IssueService {

    private final IssueRepository issueRepository;
    private final UserRepository userRepository;
    private final IssueStatusHistoryRepository issueStatusHistoryRepository;
    private final Path uploadBasePath;
    private final Path issuesDir;

    public IssueServiceImpl(IssueRepository issueRepository,
                            UserRepository userRepository,IssueStatusHistoryRepository issueStatusHistoryRepository,
                            @Value("${app.upload.base-dir:uploads}") String uploadBaseDir) {
        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
        this.issueStatusHistoryRepository = issueStatusHistoryRepository;
        this.uploadBasePath = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
        this.issuesDir = this.uploadBasePath.resolve("issues");
        try {
            Files.createDirectories(this.issuesDir);
        } catch (IOException e) {
            throw new RuntimeException("Unable to create upload directories", e);
        }
    }

    @Override
    public Issue createIssue(Issue issue, MultipartFile mediaFile) throws IOException {
        if (issue.getReportedAt() == null) issue.setReportedAt(LocalDateTime.now());
        if (issue.getStatus() == null) issue.setStatus(IssueStatus.REPORTED);

        if (mediaFile != null && !mediaFile.isEmpty()) {
            String original = mediaFile.getOriginalFilename() == null ? "file" : mediaFile.getOriginalFilename();
            String ext = "";
            int dot = original.lastIndexOf('.');
            if (dot >= 0) ext = original.substring(dot).replaceAll("[^A-Za-z0-9.]", "");
            String filename = "issue-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0,8) + ext;
            Path target = issuesDir.resolve(filename).normalize();
            Files.createDirectories(target.getParent());
            mediaFile.transferTo(target.toFile());
            issue.setImageUrl("/uploads/issues/" + filename);
        }

        return issueRepository.save(issue);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Issue> findByReporterId(Long userId) {
        return issueRepository.findByReportedById(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Issue> findByForwardedTo(IssueCategory category) {
        if (category == null) return List.of();
        return issueRepository.findByForwardedTo(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Issue> findByAssignedToId(Long userId) {
        return issueRepository.findByAssignedToId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Issue> findById(Long id) {
        return issueRepository.findById(id);
    }

    @Override
    public Issue assignIssueToStaff(Long issueId, Long staffUserId) throws Exception {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new IllegalArgumentException("Issue not found: " + issueId));

        User staff = userRepository.findById(staffUserId)
                .orElseThrow(() -> new IllegalArgumentException("Staff not found: " + staffUserId));

        // Basic validation - staff must exist; controller should ensure department matching
        issue.setAssignedTo(staff);
        issue.setAssignedAt(LocalDateTime.now());
        issue.setStatus(IssueStatus.ASSIGNED);
        return issueRepository.save(issue);
    }

    @Override
    public Issue markResolvedByStaff(Long issueId, Long staffUserId) throws Exception {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new IllegalArgumentException("Issue not found: " + issueId));

        if (issue.getAssignedTo() == null || issue.getAssignedTo().getId() != staffUserId) {
            throw new IllegalArgumentException("Issue is not assigned to this staff");
        }

        issue.setStatus(IssueStatus.RESOLVED_BY_STAFF);
        issue.setResolvedAt(LocalDateTime.now());
        return issueRepository.save(issue);
    }

    @Override
    public Issue updateStatus(Long issueId, IssueStatus status) throws Exception {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new IllegalArgumentException("Issue not found: " + issueId));

        issue.setStatus(status);
        if (status == IssueStatus.RESOLVED) {
            issue.setResolvedAt(LocalDateTime.now());
        }
        return issueRepository.save(issue);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Issue> findAllIssues() {
        return issueRepository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Issue> findByLocation(String city) {
        if (city == null || city.trim().isEmpty()) {
            return findAllIssues();
        }
        return issueRepository.findByAddressCityContainingIgnoreCase(city.trim());
    }
    
    @Override
    public Issue save(Issue issue) {
        return issueRepository.save(issue);
    }

    @Override
    public void saveStatusHistory(IssueStatusHistory history) {
        issueStatusHistoryRepository.save(history);
    }

    @Override
    public void markInProgress(Long issueId, Long staffId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        // guard: only assigned staff may mark
        if (issue.getAssignedTo() == null || issue.getAssignedTo().getId() != staffId) {
            throw new RuntimeException("Not authorized");
        }


        issue.setStatus(IssueStatus.IN_PROGRESS);
        issueRepository.save(issue);

        IssueStatusHistory h = new IssueStatusHistory();
        h.setIssue(issue);
        h.setChangedAt(LocalDateTime.now());
        h.setChangedBy(userRepository.findById(staffId).orElse(null));
        h.setStatus(IssueStatus.IN_PROGRESS);
        issueStatusHistoryRepository.save(h);
    }

}
