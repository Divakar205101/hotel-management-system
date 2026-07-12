package com.divakarhotels.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.divakarhotels.domain.User;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CustomUserDetails implements UserDetails {

    private static final long serialVersionUID = 1L;

    private final User user;

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {

            return List.of(
                    new SimpleGrantedAuthority(
                            SecurityConstants.ROLE_PREFIX
                                    + user.getRole().getRoleName().name()
                    )
            );
        }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    /**
     * Login username.
     * We are using email as username.
     */
    @Override
    public String getUsername() {
        return user.getEmail();
    }

    /**
     * Account expiry.
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Account lock status.
     */
    @Override
    public boolean isAccountNonLocked() {
        return !Boolean.TRUE.equals(user.getAccountLocked());
    }

    /**
     * Credential expiry.
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * User enabled.
     */
    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(user.getEnabled());
    }

    /**
     * Convenience methods.
     */

    public Long getUserId() {
        return user.getUserId();
    }

    public String getFirstName() {
        return user.getFirstName();
    }

    public String getLastName() {
        return user.getLastName();
    }

    public String getRoleName() {
        return user.getRole().getRoleName().name();
    }

}