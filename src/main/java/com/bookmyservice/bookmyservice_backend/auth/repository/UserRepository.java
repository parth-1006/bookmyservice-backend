package com.bookmyservice.bookmyservice_backend.auth.repository;

import com.bookmyservice.bookmyservice_backend.auth.entity.Role;
import com.bookmyservice.bookmyservice_backend.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRoleAndCityAndServiceType(
            Role role,
            String city,
            String serviceType
    );
}
