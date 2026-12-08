package com.iiitb.academicerp.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class AppUserPrincipal implements UserDetails {

    private final String email;
    private final String name;
    private final String picture;
    private final String role;
    private final String department;
    private final String title;
    private final Collection<? extends GrantedAuthority> authorities;

    public AppUserPrincipal(String email, String name, String picture,
                            String role, String department, String title) {
        this.email = email;
        this.name = name;
        this.picture = picture;
        this.role = role;
        this.department = department;
        this.title = title;
        this.authorities = List.of(new SimpleGrantedAuthority(role));
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public String getPicture() {
        return picture;
    }

    public String getRole() {
        return role;
    }

    public String getDepartment() {
        return department;
    }

    public String getTitle() {
        return title;
    }

    public boolean isAdmin() {
        return "ROLE_ADMIN".equals(role);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return email;
    }
}
