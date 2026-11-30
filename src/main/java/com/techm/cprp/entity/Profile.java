package com.techm.cprp.entity;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Profile {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

	private String firstName;
    private String lastName;
    private String phone;
    private String profileImageUrl;
    
    @Embedded
    private Address address;

    @OneToOne
	@JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
}
