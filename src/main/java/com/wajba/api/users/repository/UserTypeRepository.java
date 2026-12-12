package com.wajba.api.users.repository;

import com.wajba.api.users.enums.UserRole;
import com.wajba.api.users.model.UserType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserTypeRepository extends JpaRepository<UserType,Long>
{
    public Optional<UserType> findByTypeName(UserRole userRole);
}