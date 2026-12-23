package com.campusconnect;
import jakarta.persistence.*;
@Entity
@Table(name="event_signups",uniqueConstraints=@UniqueConstraint(columnNames={"eventId","username"}))
public class EventSignup {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false) public Long eventId;
    @Column(nullable=false,length=80) public String username;
    protected EventSignup() {}
    EventSignup(Long eventId,String username) {this.eventId=eventId;this.username=username;}
}
