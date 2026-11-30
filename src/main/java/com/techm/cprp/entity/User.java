package com.techm.cprp.entity;

import java.time.LocalDateTime;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	private String username;
	
	@Column(unique = true)
	private String email;
	
	private String password;
	
	@Enumerated(EnumType.STRING)
	private Role role = Role.CITIZEN;
	
	private boolean enabled = true;
	private boolean approved = true;
	
	@Column(unique = true, length = 64)
	private String resetToken;

	private LocalDateTime resetTokenExpiry;
	
	@ManyToOne
    @JoinColumn(name = "department_id")
    private IssueCategory department;
	
	@OneToOne(mappedBy = "user",cascade = CascadeType.ALL)
	private Profile profile;
}
