package com.example.service;

import com.example.ExceptionHandling.ResourceNotFoundException;
import com.example.entity.Admin;
import com.example.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;

@Service
public class AdminDetailsService implements UserDetailsService {
     @Autowired
     private AdminRepository adminRepository;
      @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
          Admin admin = adminRepository.findByUsername(username)
                  .orElseThrow(()-> new ResourceNotFoundException("Admin not found"));
          return new User(admin.getUsername(), admin.getPassword(), Collections.emptyList());

      }

}
