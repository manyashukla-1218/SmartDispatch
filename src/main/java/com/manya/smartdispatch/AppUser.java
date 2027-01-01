package com.manya.smartdispatch;

import jakarta.persistence.*;

@Entity
@Table(name = "app_users")
public class AppUser {
    public enum Role { ADMIN, DISPATCHER }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String username;
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    private Role role;

    protected AppUser() {}

    public AppUser(String username, String passwordHash, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
}
