package com.defecttracker.defect_tracking_system.controller;

import com.defecttracker.defect_tracking_system.model.Defect;
import com.defecttracker.defect_tracking_system.model.Notification;
import com.defecttracker.defect_tracking_system.model.Priority;
import com.defecttracker.defect_tracking_system.model.Status;
import com.defecttracker.defect_tracking_system.repository.NotificationRepository;
import com.defecttracker.defect_tracking_system.repository.UserRepository;
import com.defecttracker.defect_tracking_system.service.DefectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/defects")
@CrossOrigin(origins = "*")
public class DefectController {

    @Autowired
    private DefectService defectService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<Defect>> getAllDefects() {
        return ResponseEntity.ok(defectService.getAllDefects());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDefectById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(defectService.getDefectById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('TESTER')")
    public ResponseEntity<?> createDefect(@RequestBody Map<String, Object> request) {
        try {
            String title = (String) request.get("title");
            String description = (String) request.get("description");
            Priority priority = Priority.valueOf(((String) request.get("priority")).toUpperCase());
            String project = (String) request.get("project");
            Long assignedToId = request.get("assignedToId") != null ?
                    Long.valueOf(request.get("assignedToId").toString()) : null;

            Defect defect = defectService.createDefect(title, description, priority, project, assignedToId);

            // Notification bhejo agar assignedTo hai
            if (defect.getAssignedTo() != null) {
                Notification notification = new Notification();
                notification.setMessage("Defect #" + defect.getId() + " aapko assign hua: " + defect.getTitle());
                notification.setUser(defect.getAssignedTo());
                notificationRepository.save(notification);
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(defect);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDefect(@PathVariable Long id,
                                          @RequestBody Map<String, Object> request) {
        try {
            String title = (String) request.get("title");
            String description = (String) request.get("description");
            Priority priority = Priority.valueOf(((String) request.get("priority")).toUpperCase());
            Status status = request.get("status") != null ?
                    Status.valueOf(((String) request.get("status")).toUpperCase()) : Status.OPEN;
            String project = (String) request.get("project");
            Long assignedToId = request.get("assignedToId") != null ?
                    Long.valueOf(request.get("assignedToId").toString()) : null;

            Defect updatedDefect = defectService.updateDefect(id, title, description, priority, status, project, assignedToId);

            // Notification bhejo agar assignedTo hai
            if (updatedDefect.getAssignedTo() != null) {
                Notification notification = new Notification();
                notification.setMessage("Defect #" + id + " update hua aur aapko assign hai: " + updatedDefect.getTitle());
                notification.setUser(updatedDefect.getAssignedTo());
                notificationRepository.save(notification);
            }

            return ResponseEntity.ok(updatedDefect);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                          @RequestBody Map<String, String> request) {
        try {
            Status status = Status.valueOf(request.get("status").toUpperCase());
            return ResponseEntity.ok(defectService.updateStatus(id, status));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Status galat hai. OPEN/IN_PROGRESS/RESOLVED/CLOSED likho"));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteDefect(@PathVariable Long id) {
        try {
            defectService.deleteDefect(id);
            return ResponseEntity.ok(Map.of("message", "Defect delete ho gaya"));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/filter/status")
    public ResponseEntity<List<Defect>> filterByStatus(@RequestParam String status) {
        return ResponseEntity.ok(defectService.getByStatus(Status.valueOf(status.toUpperCase())));
    }

    @GetMapping("/filter/priority")
    public ResponseEntity<List<Defect>> filterByPriority(@RequestParam String priority) {
        return ResponseEntity.ok(defectService.getByPriority(Priority.valueOf(priority.toUpperCase())));
    }
}