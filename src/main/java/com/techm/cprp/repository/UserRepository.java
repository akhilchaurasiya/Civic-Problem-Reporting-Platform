	package com.techm.cprp.repository;
	
	import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.techm.cprp.entity.IssueCategory;
import com.techm.cprp.entity.Role;
import com.techm.cprp.entity.User;
	
	@Repository
	public interface UserRepository extends JpaRepository<User, Long> {
	    boolean existsByEmail(String email);
	    Optional<User> findByEmail(String email);
	    Optional<User> findByEmailAndPassword(String email, String password);
	    List<User> findByRole(Role role);
	    List<User> findByRoleAndApproved(Role role, boolean approved);

	    List<User> findByDepartmentAndRole(IssueCategory department, Role role);
	    
	    Optional<User> findByResetToken(String resetToken);
	}
	
	
