package com.defecttracker.defect_tracking_system.service;

import com.defecttracker.defect_tracking_system.model.*;
import com.defecttracker.defect_tracking_system.repository.DefectRepository;
import com.defecttracker.defect_tracking_system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DefectService {

    @Autowired
    private DefectRepository defectRepository;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User nahi mila"));
    }

    public Defect createDefect(String title, String description,
                               Priority priority, String project, Long assignedToId) {
        User currentUser = getCurrentUser();

        Defect defect = new Defect();
        defect.setTitle(title);
        defect.setDescription(description);
        defect.setPriority(priority);
        defect.setStatus(Status.OPEN);
        defect.setProject(project);
        defect.setReportedBy(currentUser);

        if (assignedToId != null) {
            User developer = userRepository.findById(assignedToId)
                    .orElseThrow(() -> new RuntimeException("Developer nahi mila"));
            defect.setAssignedTo(developer);
        }

        return defectRepository.save(defect);
    }

    public List<Defect> getAllDefects() {
        User currentUser = getCurrentUser();

        if (currentUser.getRole() == Role.ADMIN) {
            return defectRepository.findAll();
        } else if (currentUser.getRole() == Role.TESTER) {
            return defectRepository.findByReportedById(currentUser.getId());
        } else {
            return defectRepository.findByAssignedToId(currentUser.getId());
        }
    }

    public Defect getDefectById(Long id) {
        return defectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Defect nahi mila: " + id));
    }

    public Defect updateDefect(Long id, String title, String description,
                               Priority priority, Status status, String project, Long assignedToId) {
        Defect defect = getDefectById(id);
        User currentUser = getCurrentUser();

        if (currentUser.getRole() == Role.DEVELOPER) {
            if (defect.getAssignedTo() == null ||
                    !defect.getAssignedTo().getId().equals(currentUser.getId())) {
                throw new RuntimeException("Aap is defect ko update nahi kar sakte!");
            }
        }

        defect.setTitle(title);
        defect.setDescription(description);
        defect.setPriority(priority);
        defect.setStatus(status);
        defect.setProject(project);

        if (assignedToId != null) {
            User developer = userRepository.findById(assignedToId)
                    .orElseThrow(() -> new RuntimeException("Developer nahi mila"));
            defect.setAssignedTo(developer);
        }

        return defectRepository.save(defect);
    }

    public Defect updateStatus(Long id, Status newStatus) {
        Defect defect = getDefectById(id);
        defect.setStatus(newStatus);
        if (newStatus == Status.RESOLVED || newStatus == Status.CLOSED) {
            defect.setResolvedAt(LocalDateTime.now());
        }
        return defectRepository.save(defect);
    }

    public void deleteDefect(Long id) {
        defectRepository.delete(getDefectById(id));
    }

    public List<Defect> getByStatus(Status status) {
        return defectRepository.findByStatus(status);
    }

    public List<Defect> getByPriority(Priority priority) {
        return defectRepository.findByPriority(priority);
    }
}