package com.defecttracker.defect_tracking_system.repository;

import com.defecttracker.defect_tracking_system.model.Defect;
import com.defecttracker.defect_tracking_system.model.Priority;
import com.defecttracker.defect_tracking_system.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DefectRepository extends JpaRepository<Defect, Long> {
    List<Defect> findByReportedById(Long userId);
    List<Defect> findByAssignedToId(Long userId);
    List<Defect> findByStatus(Status status);
    List<Defect> findByPriority(Priority priority);
    List<Defect> findByProject(String project);
    long countByStatus(Status status);

    @Query("SELECT d.status, COUNT(d) FROM Defect d GROUP BY d.status")
    List<Object[]> countByStatus();

    @Query("SELECT d.priority, COUNT(d) FROM Defect d GROUP BY d.priority")
    List<Object[]> countByPriority();
}