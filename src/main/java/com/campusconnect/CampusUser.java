package com.campusconnect;
import jakarta.persistence.*;
@Entity
@Table(name="campus_users")
public class CampusUser {
    @Id public String username;
    @Column(nullable=false) public String passwordHash;
    @Column(nullable=false) public String role;
    protected CampusUser() {}
    CampusUser(String username,String passwordHash,String role) {
        this.username=username; this.passwordHash=passwordHash; this.role=role;
    }
}
