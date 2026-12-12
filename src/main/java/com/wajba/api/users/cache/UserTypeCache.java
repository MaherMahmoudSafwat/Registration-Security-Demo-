package com.wajba.api.users.cache;

import com.wajba.api.users.enums.UserRole;
import com.wajba.api.users.model.UserType;
import com.wajba.api.users.repository.UserTypeRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

/**
 * Holds the two fixed roles (CUSTOMER, ADMIN) in memory. They are read once at startup from the
 * {@code user_type} table, which Liquibase seeds, so registration needs no extra query. If a role is
 * missing, the application refuses to start rather than fail later at the first registration.
 */
@Component
public class UserTypeCache
{
    private final UserTypeRepository userTypeRepository;
    private UserType customerType;
    private UserType adminType;

    public UserTypeCache(UserTypeRepository userTypeRepository)
    {
        this.userTypeRepository = userTypeRepository;
    }

    @PostConstruct
    public void loadValues()
    {
        customerType = userTypeRepository.findByTypeName(UserRole.CUSTOMER)
                .orElseThrow(() -> new IllegalStateException("Customer user type is not seeded in user_type table."));

        adminType = userTypeRepository.findByTypeName(UserRole.ADMIN)
                .orElseThrow(() -> new IllegalStateException("Admin user type is not seeded in user_type table."));
    }

    public UserType getCustomerType()
    {
        return customerType;
    }

    public UserType getAdminType()
    {
        return adminType;
    }
}
