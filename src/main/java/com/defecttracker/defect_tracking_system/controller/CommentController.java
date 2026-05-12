package com.defecttracker.defect_tracking_system.controller;

import com.defecttracker.defect_tracking_system.model.Comment;
import com.defecttracker.defect_tracking_system.model.Defect;
import com.defecttracker.defect_tracking_system.model.User;
import com.defecttracker.defect_tracking_system.repository.CommentRepository;
import com.defecttracker.defect_tracking_system.repository.DefectRepository;
import com.defecttracker.defect_tracking_system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "*")
public class CommentController {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private DefectRepository defectRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/defect/{defectId}")
    public ResponseEntity<List<Comment>> getComments(@PathVariable Long defectId) {
        return ResponseEntity.ok(commentRepository.findByDefectIdOrderByCreatedAtAsc(defectId));
    }

    @PostMapping("/defect/{defectId}")
    public ResponseEntity<?> addComment(@PathVariable Long defectId,
                                        @RequestBody Map<String, String> request) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();

            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User nahi mila"));

            Defect defect = defectRepository.findById(defectId)
                    .orElseThrow(() -> new RuntimeException("Defect nahi mila"));

            Comment comment = new Comment();
            comment.setContent(request.get("content"));
            comment.setDefect(defect);
            comment.setAuthor(user);

            return ResponseEntity.ok(commentRepository.save(comment));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id) {
        try {
            commentRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Comment delete ho gaya"));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}