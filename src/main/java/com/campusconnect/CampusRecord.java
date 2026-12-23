package com.campusconnect;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name="campus_records")
public class CampusRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false,length=20) public String module;
    @Column(nullable=false,length=120) public String title;
    @Column(nullable=false,length=120) public String location;
    @Column(nullable=false,length=1000) public String description;
    @Column(nullable=false,length=40) public String status;
    @Column(nullable=false,length=80) public String owner;
    @Column(length=80) public String claimedBy;
    @Column(nullable=false) public LocalDateTime createdAt;
    protected CampusRecord() {}
    CampusRecord(String module,String title,String location,String description,String status,String owner) {
        this.module=module;this.title=title;this.location=location;this.description=description;
        this.status=status;this.owner=owner;this.createdAt=LocalDateTime.now();
    }
}
