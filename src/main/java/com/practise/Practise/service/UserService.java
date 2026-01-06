package com.practise.Practise.service;
import com.practise.Practise.models.Role;
import com.practise.Practise.repository.UserRepo ;
import com.practise.Practise.models.User ;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static org.springframework.util.ClassUtils.isPresent;

@Service
public class UserService {

    private final UserRepo UserRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepo UserRepo,
                       PasswordEncoder passwordEncoder) {
        this.UserRepo = UserRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(String email, String rawPassword , String role) {
        if (UserRepo.findByEmail(email).isPresent()) {
            throw new RuntimeException("User already exists");
        }
        String encodedPassword = passwordEncoder.encode(rawPassword);
        Role rol ;
        try {
                rol = Role.valueOf(role.toUpperCase());
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
        User user = new User(email, encodedPassword, rol );
        return UserRepo.save(user);
    }

   public  User forgotPassword(String email , String newPassword) {
       User result = null;
       Optional<User> user = UserRepo.findByEmail(email) ;
        if(user.isPresent()) {
            String newPswd = passwordEncoder.encode(newPassword) ;
            User user1 = user.get();
            user1.setPassword(newPswd);
            result = UserRepo.save(user1);
        }

       return result;
   }

}
