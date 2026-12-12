package com.wajba.api.users.repository;

import com.wajba.api.users.model.Password;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PasswordRepository extends JpaRepository<Password, Long>
{
    @EntityGraph(attributePaths = {"user", "user.userType"})
    Optional<Password> findByUserEmail(String email);

    @EntityGraph(attributePaths = {"user", "user.userType"})
    Optional<Password> findByUserPhoneNumber(String phoneNumber);

    Optional<Password> findByUserId(Long userId);
}