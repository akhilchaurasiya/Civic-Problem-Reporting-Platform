package com.techm.cprp.service;

import java.util.List;

import com.techm.cprp.entity.Issue;
import com.techm.cprp.entity.User;

public interface HeadService {
    List<Issue> getDepartmentIssues(User head);
    List<User> getDepartmentStaff(User head);
    void requestStaff(User head, String username, String email, String password);
    void deleteStaff(User head, Long staffId);
}

