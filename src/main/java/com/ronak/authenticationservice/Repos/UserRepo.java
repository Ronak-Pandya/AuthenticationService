package com.ronak.authenticationservice.Repos;

import com.ronak.authenticationservice.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepo extends JpaRepository<User, Long> {
    User save(User user);
    Optional<User> findByEmail(String email);
//    Optional<User> findByPassword(String password);
    // UserRepo.java;

    Optional<Object> findByPhonenumber(String phonenumber);
}
