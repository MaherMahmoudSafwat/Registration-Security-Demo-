package com.wajba.api.users.repository;

import com.wajba.api.users.model.User;
import io.lettuce.core.dynamic.annotation.Param;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>
{
    boolean existsByEmail(String email);

    @EntityGraph(attributePaths = "userType")
    Optional<User> findByEmail(String email);

    @EntityGraph(attributePaths = "userType")
    Optional<User> findWithUserTypeById(Long id);

//    @Modifying @Transactional
//    @Query("update User u set u.isVerified = true where u.email = :email")
//    int markEmailVerified(@Param("email") String email);
//
//    @Modifying @Transactional
//    @Query("update User u set u.isVerified = true where u.phoneNumber = :phone")
//    int markPhoneVerified(@Param("phone") String phone);

    boolean existsByPhoneNumber(String phoneNumber);

    @EntityGraph(attributePaths = "userType")
    Optional<User> findByPhoneNumber(String phoneNumber);
}
