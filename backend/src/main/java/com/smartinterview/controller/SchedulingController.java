package com.smartinterview.controller;

import com.smartinterview.entity.AvailabilitySlot;
import com.smartinterview.service.SchedulingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scheduling")
@CrossOrigin(origins = "*", maxAge = 3600)
public class SchedulingController {

    @Autowired
    private SchedulingService schedulingService;

    @GetMapping("/candidate/{candidateId}/slots")
    public ResponseEntity<List<AvailabilitySlot>> getAvailableSlots(@PathVariable Long candidateId) {
        return ResponseEntity.ok(schedulingService.getAvailableSlots(candidateId));
    }

    // Endpoint for experienced candidates to submit their availability
    @PostMapping("/candidate/{candidateId}/slots")
    public ResponseEntity<String> submitAvailability(@PathVariable Long candidateId, @RequestBody List<AvailabilitySlot> slots) {
        schedulingService.saveAvailabilitySlots(candidateId, slots);
        return ResponseEntity.ok("Availability slots updated successfully.");
    }
}
