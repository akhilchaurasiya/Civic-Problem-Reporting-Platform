package com.techm.cprp.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.techm.cprp.entity.Issue;
import com.techm.cprp.entity.IssueStatus;
import com.techm.cprp.entity.IssueStatusHistory;
import com.techm.cprp.entity.Role;
import com.techm.cprp.entity.User;
import com.techm.cprp.repository.IssueRepository;
import com.techm.cprp.repository.IssueStatusHistoryRepository;
import com.techm.cprp.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class IssueServiceImplTest {

    @Mock
    private IssueRepository issueRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private IssueStatusHistoryRepository historyRepository;

    @TempDir
    Path tempDir;

    private IssueServiceImpl issueService;

    private Issue issue;
    private User staff;

    @BeforeEach
    void setUp() {

        issueService = new IssueServiceImpl(
                issueRepository,
                userRepository,
                historyRepository,
                tempDir.toString()
        );

        issue = new Issue();
        issue.setTitle("Damaged Road");
        issue.setDescription("Road requires repair");
        issue.setStatus(IssueStatus.REPORTED);

        staff = new User();
        staff.setId(10L);
        staff.setUsername("Test Staff");
        staff.setRole(Role.STAFF);
    }

    @Test
    void createIssue_ShouldSetDefaultStatusAndReportedDate()
            throws Exception {

        issue.setStatus(null);
        issue.setReportedAt(null);

        when(issueRepository.save(issue)).thenReturn(issue);

        Issue result = issueService.createIssue(issue, null);

        assertNotNull(result);
        assertEquals(IssueStatus.REPORTED, result.getStatus());
        assertNotNull(result.getReportedAt());

        verify(issueRepository).save(issue);
    }

    @Test
    void createIssue_ShouldSaveUploadedImage()
            throws Exception {

        MockMultipartFile image = new MockMultipartFile(
                "mediaFile",
                "road.jpg",
                "image/jpeg",
                new byte[]{1, 2, 3, 4}
        );

        when(issueRepository.save(issue)).thenReturn(issue);

        Issue result = issueService.createIssue(issue, image);

        assertNotNull(result.getImageUrl());

        assertTrue(result.getImageUrl()
                .startsWith("/uploads/issues/"));

        String filename = result.getImageUrl()
                .substring("/uploads/issues/".length());

        Path savedFile = tempDir.resolve("issues").resolve(filename);

        assertTrue(java.nio.file.Files.exists(savedFile));

        assertArrayEquals(
                image.getBytes(),
                java.nio.file.Files.readAllBytes(savedFile)
        );
    }

    @Test
    void assignIssueToStaff_ShouldAssignSuccessfully()
            throws Exception {

        when(issueRepository.findById(1L))
                .thenReturn(Optional.of(issue));

        when(userRepository.findById(10L))
                .thenReturn(Optional.of(staff));

        when(issueRepository.save(issue)).thenReturn(issue);

        Issue result = issueService.assignIssueToStaff(1L, 10L);

        assertEquals(staff, result.getAssignedTo());
        assertEquals(IssueStatus.ASSIGNED, result.getStatus());
        assertNotNull(result.getAssignedAt());

        verify(issueRepository).save(issue);
    }

    @Test
    void assignIssueToStaff_ShouldThrowException_WhenIssueNotFound() {

        when(issueRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> issueService.assignIssueToStaff(99L, 10L)
        );

        verify(issueRepository, never()).save(any(Issue.class));
    }

    @Test
    void assignIssueToStaff_ShouldThrowException_WhenStaffNotFound() {

        when(issueRepository.findById(1L))
                .thenReturn(Optional.of(issue));

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> issueService.assignIssueToStaff(1L, 99L)
        );

        verify(issueRepository, never()).save(any(Issue.class));
    }

    @Test
    void markResolvedByStaff_ShouldResolveAssignedIssue()
            throws Exception {

        issue.setAssignedTo(staff);

        when(issueRepository.findById(1L))
                .thenReturn(Optional.of(issue));

        when(issueRepository.save(issue)).thenReturn(issue);

        Issue result = issueService.markResolvedByStaff(1L, 10L);

        assertEquals(
                IssueStatus.RESOLVED_BY_STAFF,
                result.getStatus()
        );

        assertNotNull(result.getResolvedAt());

        verify(issueRepository).save(issue);
    }

    @Test
    void markResolvedByStaff_ShouldRejectUnauthorizedStaff() {

        issue.setAssignedTo(staff);

        when(issueRepository.findById(1L))
                .thenReturn(Optional.of(issue));

        assertThrows(
                IllegalArgumentException.class,
                () -> issueService.markResolvedByStaff(1L, 20L)
        );

        verify(issueRepository, never()).save(any(Issue.class));
    }

    @Test
    void markInProgress_ShouldUpdateStatusAndSaveHistory() {

        issue.setAssignedTo(staff);

        when(issueRepository.findById(1L))
                .thenReturn(Optional.of(issue));

        when(userRepository.findById(10L))
                .thenReturn(Optional.of(staff));

        issueService.markInProgress(1L, 10L);

        assertEquals(IssueStatus.IN_PROGRESS, issue.getStatus());

        verify(issueRepository).save(issue);

        ArgumentCaptor<IssueStatusHistory> captor =
                ArgumentCaptor.forClass(IssueStatusHistory.class);

        verify(historyRepository).save(captor.capture());

        IssueStatusHistory history = captor.getValue();

        assertEquals(IssueStatus.IN_PROGRESS, history.getStatus());
        assertEquals(issue, history.getIssue());
        assertEquals(staff, history.getChangedBy());
        assertNotNull(history.getChangedAt());
    }

    @Test
    void markInProgress_ShouldRejectUnauthorizedStaff() {

        issue.setAssignedTo(staff);

        when(issueRepository.findById(1L))
                .thenReturn(Optional.of(issue));

        assertThrows(
                RuntimeException.class,
                () -> issueService.markInProgress(1L, 20L)
        );

        verify(issueRepository, never()).save(any(Issue.class));

        verify(historyRepository, never())
                .save(any(IssueStatusHistory.class));
    }

    @Test
    void updateStatus_ShouldSetResolvedDate()
            throws Exception {

        when(issueRepository.findById(1L))
                .thenReturn(Optional.of(issue));

        when(issueRepository.save(issue)).thenReturn(issue);

        Issue result =
                issueService.updateStatus(1L, IssueStatus.RESOLVED);

        assertEquals(IssueStatus.RESOLVED, result.getStatus());
        assertNotNull(result.getResolvedAt());
    }

    @Test
    void findByLocation_ShouldReturnMatchingIssues() {

        when(issueRepository
                .findByAddressCityContainingIgnoreCase("Pune"))
                .thenReturn(List.of(issue));

        List<Issue> result = issueService.findByLocation(" Pune ");

        assertEquals(1, result.size());
        assertEquals("Damaged Road", result.get(0).getTitle());
    }

    @Test
    void findByLocation_ShouldReturnAllIssues_WhenLocationIsEmpty() {

        when(issueRepository.findAll())
                .thenReturn(List.of(issue));

        List<Issue> result = issueService.findByLocation(" ");

        assertEquals(1, result.size());

        verify(issueRepository).findAll();
    }
}
