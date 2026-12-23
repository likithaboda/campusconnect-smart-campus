package com.campusconnect;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CampusRecordRepository extends JpaRepository<CampusRecord,Long> {
    List<CampusRecord> findByModuleOrderByCreatedAtDesc(String module);
    List<CampusRecord> findByModuleAndOwnerOrderByCreatedAtDesc(String module,String owner);
    long countByModule(String module);
}
