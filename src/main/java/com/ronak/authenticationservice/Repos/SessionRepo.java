package com.ronak.authenticationservice.Repos;

import com.ronak.authenticationservice.Model.Session;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SessionRepo extends JpaRepository<Session, Long> {
    Optional<Session> findByToken(String token);

}
