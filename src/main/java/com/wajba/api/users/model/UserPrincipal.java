package com.wajba.api.users.model;

import com.wajba.api.users.enums.UserRole;
import lombok.Data;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Data
public class UserPrincipal implements UserDetails
{

    private final String password, email;
    private final Long id;
    private final UserRole userRole;
    private final Boolean enabled;

    public UserPrincipal(String password, String email, Long id, UserRole userRole, Boolean enabled)
    {
        this.password = password;
        this.email = email;
        this.id = id;
        this.userRole = userRole;
        this.enabled = enabled;
    }

    //This method is used to check the login of the user.
    public static UserPrincipal from(Password password, UserRole userRole)
    {
        User user = password.getUser();
        return new UserPrincipal(password.getPasswordHash(), user.getEmail(), user.getId(), userRole, user.getIsVerified());
    }

    //This method is used to validate the jwt of the user.
    public static UserPrincipal from(User user, UserRole userRole)
    {
        return new UserPrincipal(null, user.getEmail(), user.getId(), userRole, user.getIsVerified());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities()
    {
        return List.of(new SimpleGrantedAuthority("ROLE_" + userRole.name()));
    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

}
