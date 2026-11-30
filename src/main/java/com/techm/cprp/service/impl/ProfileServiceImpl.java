package com.techm.cprp.service.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.techm.cprp.entity.Address;
import com.techm.cprp.entity.Profile;
import com.techm.cprp.entity.User;
import com.techm.cprp.repository.ProfileRepository;
import com.techm.cprp.repository.UserRepository;
import com.techm.cprp.service.ProfileService;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final File profileImageDir; // folder where images will be stored

    // baseDir is from application.properties (default "uploads")
    public ProfileServiceImpl(ProfileRepository profileRepository,
                              UserRepository userRepository,
                              @Value("${app.upload.base-dir:uploads}") String uploadBaseDir) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;

        File baseDir = Paths.get(uploadBaseDir).toAbsolutePath().normalize().toFile();

        this.profileImageDir = new File(baseDir, "profile-images");

        if (!this.profileImageDir.exists()) {
            boolean ok = this.profileImageDir.mkdirs();
            if (!ok && !this.profileImageDir.exists()) {
                throw new RuntimeException("Could not create upload directory: " + this.profileImageDir.getAbsolutePath());
            }
        }

        System.out.println("Profile images will be saved in: " + this.profileImageDir.getAbsolutePath());
    }

    @Override
    public Optional<Profile> findByUserId(Long userId) {
        return profileRepository.findByUserId(userId);
    }

    @Override
    public Profile saveProfile(Long userId, Profile formProfile, MultipartFile imageFile) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Profile profile = profileRepository.findByUserId(userId).orElse(new Profile());
        profile.setUser(user);

        // copy simple fields
        profile.setFirstName(formProfile.getFirstName());
        profile.setLastName(formProfile.getLastName());
        profile.setPhone(formProfile.getPhone());

        // address handling
        Address inAddr = formProfile.getAddress();
        if (inAddr != null) {
            Address addr = profile.getAddress() != null ? profile.getAddress() : new Address();
            addr.setStreetAddress(inAddr.getStreetAddress());
            addr.setAreaName(inAddr.getAreaName());
            addr.setCity(inAddr.getCity());
            addr.setState(inAddr.getState());
            addr.setPincode(inAddr.getPincode());
            profile.setAddress(addr);
        }

        if (imageFile != null && !imageFile.isEmpty()) {
            String original = Paths.get(imageFile.getOriginalFilename() == null ? "file" : imageFile.getOriginalFilename())
                                   .getFileName().toString();

            String ext = "";
            int dot = original.lastIndexOf('.');
            if (dot >= 0) ext = original.substring(dot);
            String base = (dot >= 0) ? original.substring(0, dot) : original;
            base = base.replaceAll("[^a-zA-Z0-9_-]", "_");

            String filename = "profile-" + userId + "-" + System.currentTimeMillis() + ext;
            File dest = new File(profileImageDir, filename);

            imageFile.transferTo(dest);

            profile.setProfileImageUrl("/uploads/profile-images/" + filename);

            System.out.println("Saved profile image at: " + dest.getAbsolutePath());
        }
        return profileRepository.save(profile);
    }
}