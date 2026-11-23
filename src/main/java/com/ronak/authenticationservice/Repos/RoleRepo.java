package com.ronak.authenticationservice.Repos;

import com.ronak.authenticationservice.Model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepo extends JpaRepository<Role, Long> {


    Optional<Role> findByRoleName(String nonAdminUser);
}
