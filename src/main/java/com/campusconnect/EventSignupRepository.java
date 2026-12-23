package com.campusconnect;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface EventSignupRepository extends JpaRepository<EventSignup,Long> {
    boolean existsByEventIdAndUsername(Long eventId,String username);
    List<EventSignup> findByUsername(String username);
}
