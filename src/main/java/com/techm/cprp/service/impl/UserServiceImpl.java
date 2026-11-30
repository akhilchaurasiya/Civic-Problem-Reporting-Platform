	package com.techm.cprp.service.impl;
	
	
	import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.stereotype.Service;
	
	import com.techm.cprp.entity.User;
	import com.techm.cprp.repository.UserRepository;
	import com.techm.cprp.service.UserService;
	
	@Service
	public class UserServiceImpl implements UserService {
	
		@Autowired
	    private UserRepository userRepository;
		
		
	
		 @Override
		    public void registerUser(User user) {
		        userRepository.save(user);
		    }
		 
		 @Override
		 public boolean emailExists(String email) {
		        return userRepository.existsByEmail(email);
		    }
	
		 @Override
		    public User authenticate(String email, String password) {
		        return userRepository.findByEmailAndPassword(email, password).orElse(null);
		    }
		 
		 @Override
		 public User findById(Long id) {
		     return userRepository.findById(id).orElse(null);
		 }

		 @Override
		 public User findByResetToken(String resetToken) {

		     return userRepository.findByResetToken(resetToken)
		                          .orElse(null);
		 }

		 @Override
		 public User save(User user) {

		     return userRepository.save(user);
		 }

		 @Override
		 public User findByEmail(String email) {

		     return userRepository.findByEmail(email)
		                          .orElse(null);
		 }
		 
	}
