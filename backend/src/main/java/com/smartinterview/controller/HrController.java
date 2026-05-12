package com.smartinterview.controller;

import com.smartinterview.dto.*;
import com.smartinterview.entity.*;
import com.smartinterview.repository.UserRepository;
import com.smartinterview.service.HrService;
import com.smartinterview.service.GeminiService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/hr")
public class HrController {

    private final HrService hrService;
    private final UserRepository userRepository;
    private final GeminiService geminiService;

    public HrController(HrService hrService, UserRepository userRepository, GeminiService geminiService) {
        this.hrService = hrService;
        this.userRepository = userRepository;
        this.geminiService = geminiService;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Current user not found"));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(hrService.getDashboard(getCurrentUser(userDetails)));
    }

    @GetMapping("/debug-ai")
    public ResponseEntity<String> debugAi() {
        return ResponseEntity.ok(geminiService.testConnection());
    }

    @GetMapping("/candidates")
    public ResponseEntity<List<Candidate>> getCandidates(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(hrService.getCandidates(getCurrentUser(userDetails)));
    }

    @PostMapping(value = "/candidates", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Candidate> createCandidate(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestPart("request") CreateCandidateRequest request,
            @RequestPart(value = "resume", required = false) org.springframework.web.multipart.MultipartFile resume) {
        return ResponseEntity.ok(hrService.createCandidate(request, resume, getCurrentUser(userDetails)));
    }

    @GetMapping("/interviews")
    public ResponseEntity<List<Interview>> getInterviews(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(hrService.getInterviews(getCurrentUser(userDetails)));
    }

    @PostMapping("/interviews")
    public ResponseEntity<Interview> scheduleInterview(@AuthenticationPrincipal UserDetails userDetails, @RequestBody ScheduleInterviewRequest request) {
        return ResponseEntity.ok(hrService.scheduleInterview(request, getCurrentUser(userDetails)));
    }

    @PatchMapping("/interviews/{id}/cancel")
    public ResponseEntity<Interview> cancelInterview(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id) {
        return ResponseEntity.ok(hrService.cancelInterview(id, getCurrentUser(userDetails)));
    }

    @PutMapping("/interviews/{id}/reschedule")
    public ResponseEntity<Interview> rescheduleInterview(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id, @RequestBody RescheduleInterviewRequest request) {
        return ResponseEntity.ok(hrService.rescheduleInterview(id, request, getCurrentUser(userDetails)));
    }

    @GetMapping("/evaluations")
    public ResponseEntity<List<Evaluation>> getEvaluations(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(hrService.getEvaluations(getCurrentUser(userDetails)));
    }

    @PatchMapping("/evaluations/{id}/decision")
    public ResponseEntity<Evaluation> makeDecision(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id, @RequestBody HrDecisionRequest request) {
        return ResponseEntity.ok(hrService.makeDecision(id, request, getCurrentUser(userDetails)));
    }

    @GetMapping("/interviewers")
    public ResponseEntity<List<User>> getInterviewers() {
        return ResponseEntity.ok(hrService.getInterviewers());
    }
}
