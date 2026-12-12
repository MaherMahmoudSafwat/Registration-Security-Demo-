package com.wajba.api.google.repository;

import com.wajba.api.google.model.GoogleUsers;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GoogleRepository extends JpaRepository<GoogleUsers, Long>
{
    boolean existsByGoogleSubject(String googleSubject);

    @EntityGraph(attributePaths = {"user", "user.userType"})
    Optional<GoogleUsers> findByGoogleSubject(String googleSubject);
    Boolean existsByUserId(Long userId);
}