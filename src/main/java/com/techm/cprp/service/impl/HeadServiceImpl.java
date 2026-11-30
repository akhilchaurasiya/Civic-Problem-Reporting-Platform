//package com.techm.cprp.service.impl;
//
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
//
//import java.util.List;
//
//import org.springframework.stereotype.Service;
//
//import com.techm.cprp.entity.Issue;
//import com.techm.cprp.entity.Role;
//import com.techm.cprp.entity.User;
//import com.techm.cprp.repository.IssueRepository;
//import com.techm.cprp.repository.UserRepository;
//import com.techm.cprp.service.HeadService;
//
//@Service
//public class HeadServiceImpl implements HeadService {
//
//    private final IssueRepository issueRepository;
//    private final UserRepository userRepository;
//
//    public HeadServiceImpl(IssueRepository issueRepository, UserRepository userRepository) {
//        this.issueRepository = issueRepository;
//        this.userRepository = userRepository;
//    }
//
//    @Override
//    public List<Issue> getDepartmentIssues(User head) {
//        return head.getDepartment() != null ?
//                issueRepository.findByForwardedTo(head.getDepartment()) : List.of();
//    }
//
//    @Override
//    public List<User> getDepartmentStaff(User head) {
//        return head.getDepartment() != null ?
//                userRepository.findByDepartmentAndRole(head.getDepartment(), Role.STAFF) : List.of();
//    }
//
//    @Override
//    public void requestStaff(User head, String username, String email, String password) {
//        User staff = new User();
//        staff.setUsername(username);
//        staff.setEmail(email);
//        staff.setPassword(password);
//        staff.setRole(Role.STAFF);
//        staff.setEnabled(true);
//        staff.setApproved(false);
//        staff.setDepartment(head.getDepartment());
//        staff.setRequestedBy(head);
//        userRepository.save(staff);
//    }
//
//    @Override
//    public void deleteStaff(User head, Long staffId) {
//        userRepository.findById(staffId).ifPresent(staff -> {
//            if (staff.getDepartment() == head.getDepartment()) {
//                userRepository.delete(staff);
//            }
//        });
//    }
//}
