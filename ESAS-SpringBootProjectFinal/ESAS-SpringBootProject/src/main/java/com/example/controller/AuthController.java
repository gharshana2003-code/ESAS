package com.example.controller;

import com.example.DTOs.LoginRequest;
import com.example.DTOs.LoginResponse;
import com.example.Jwt_Util.JwtUtil;
import com.example.entity.Admin;
import com.example.repository.AdminRepository;
import com.example.service.AdminDetailsService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
   private final AuthenticationManager authenticationManager;
   private final JwtUtil jwtUtil;
   @Autowired
   private AdminDetailsService adminDetailsService;
   @Autowired
   private AdminRepository adminRepository;

   public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil){
       this.authenticationManager = authenticationManager;
       this.jwtUtil = jwtUtil;
   }

    @Autowired
   private PasswordEncoder passwordEncoder;
   @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request){
      try{
          authenticationManager.authenticate(
                  new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
          );
          UserDetails userDetails = adminDetailsService.loadUserByUsername(request.getUsername());
          String token = jwtUtil.generateToken(userDetails.getUsername());
          return ResponseEntity.ok(new LoginResponse(token));
      }catch (BadCredentialsException e){
          return ResponseEntity.status(401).body(new LoginResponse("Invalid credentials"));
      }
   }

//   @PostConstruct
//    public void generatePassword(){
//       String rawPassword = "admin123";
//       String encoded = passwordEncoder.encode(rawPassword);
//       System.out.println("BCrypt for admin123 = "+encoded);
//   }

    @PostMapping("/register")
    public ResponseEntity<?> registerAdmin(@RequestBody LoginRequest request){
       if(adminRepository.findByUsername(request.getUsername()).isPresent()){
           return ResponseEntity.badRequest().body("Admin already exists");
       }
        Admin newAdmin = new Admin();
       newAdmin.setUsername(request.getUsername());
       newAdmin.setPassword(passwordEncoder.encode(request.getPassword()));
       adminRepository.save(newAdmin);
       return ResponseEntity.ok("Admin registered successfully");
    }
    /*
        admin1 : admin123
        admin@new : new@admin
    * */


}
