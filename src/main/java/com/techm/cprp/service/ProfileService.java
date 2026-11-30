package com.techm.cprp.service;

import java.io.IOException;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import com.techm.cprp.entity.Profile;

public interface ProfileService {
	
	Optional<Profile> findByUserId(Long userId);
    Profile saveProfile(Long userId, Profile formProfile, MultipartFile imageFile) throws IOException;
}
