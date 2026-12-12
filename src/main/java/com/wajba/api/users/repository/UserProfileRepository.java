package com.wajba.api.users.repository;

import com.wajba.api.users.model.UserProfile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long>
{
    @Query("select count(p) > 0 from UserProfile p where lower(p.username) = lower(:username)")
    boolean existsByUsername(@Param("username") String username);

    @EntityGraph(attributePaths = {"user", "address"})
    Optional<UserProfile> findByUserId(Long userId);
}