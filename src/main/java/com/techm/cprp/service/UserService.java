package com.techm.cprp.service;

import com.techm.cprp.entity.User;

public interface UserService {
    void registerUser(User user);
    boolean emailExists(String email);
    User authenticate(String email, String password);
    User findById(Long id);
    
    User findByResetToken(String resetToken);

    User save(User user);
    
    User findByEmail(String email);
}


