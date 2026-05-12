package com.defecttracker.defect_tracking_system.service;

import com.defecttracker.defect_tracking_system.model.Status;
import com.defecttracker.defect_tracking_system.repository.DefectRepository;
import com.defecttracker.defect_tracking_system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private DefectRepository defectRepository;

    @Autowired
    private UserRepository userRepository;

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalDefects", defectRepository.count());
        stats.put("totalUsers", userRepository.count());
        stats.put("openDefects", defectRepository.countByStatus(Status.OPEN));
        stats.put("inProgressDefects", defectRepository.countByStatus(Status.IN_PROGRESS));
        stats.put("resolvedDefects", defectRepository.countByStatus(Status.RESOLVED));
        stats.put("closedDefects", defectRepository.countByStatus(Status.CLOSED));

        Map<String, Long> priorityCount = new HashMap<>();
        List<Object[]> priorityData = defectRepository.countByPriority();
        for (Object[] row : priorityData) {
            priorityCount.put(row[0].toString(), (Long) row[1]);
        }
        stats.put("defectsByPriority", priorityCount);

        return stats;
    }
}