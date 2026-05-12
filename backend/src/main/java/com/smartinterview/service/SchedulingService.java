package com.smartinterview.service;

import com.smartinterview.entity.AvailabilitySlot;
import com.smartinterview.entity.Candidate;
import com.smartinterview.repository.CandidateRepository;
import com.smartinterview.repository.InterviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SchedulingService {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private InterviewRepository interviewRepository;

    /**
     * Get available slots for a candidate.
     * If fresher (isFlexible = true), returns standard office hours for the next 7 days.
     * If experienced (isFlexible = false), returns only slots explicitly provided.
     */
    @Transactional(readOnly = true)
    public List<AvailabilitySlot> getAvailableSlots(Long candidateId) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new IllegalArgumentException("Candidate not found"));

        if (Boolean.TRUE.equals(candidate.getIsFlexible())) {
            return generateStandardOfficeHours(candidate);
        } else {
            return candidate.getAvailabilitySlots();
        }
    }

    /**
     * Save specific availability slots submitted by an experienced candidate.
     */
    @Transactional
    public void saveAvailabilitySlots(Long candidateId, List<AvailabilitySlot> newSlots) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new IllegalArgumentException("Candidate not found"));
        
        // Clear old slots and add new ones to handle the orphan removal lifecycle safely
        candidate.getAvailabilitySlots().clear();
        for (AvailabilitySlot slot : newSlots) {
            slot.setCandidate(candidate);
            candidate.getAvailabilitySlots().add(slot);
        }
        candidateRepository.save(candidate);
    }

    /**
     * Checks if the interviewer is already booked during the requested time.
     * @return true if there is a conflict, false otherwise.
     */
    @Transactional(readOnly = true)
    public boolean checkInterviewerConflict(Long interviewerId, LocalDateTime startTime, LocalDateTime endTime) {
        return interviewRepository.existsByInterviewer_IdAndScheduledAtBetween(
                interviewerId, startTime.minusMinutes(1), endTime.plusMinutes(1)
        );
    }

    /**
     * Generate standard Mon-Fri 9 AM - 6 PM slots for flexible candidates.
     */
    private List<AvailabilitySlot> generateStandardOfficeHours(Candidate candidate) {
        List<AvailabilitySlot> slots = new ArrayList<>();
        LocalDateTime current = LocalDateTime.now().plusDays(1).with(LocalTime.of(9, 0));

        // Generate slots for the next 7 working days
        int daysAdded = 0;
        while (daysAdded < 7) {
            if (current.getDayOfWeek() != DayOfWeek.SATURDAY && current.getDayOfWeek() != DayOfWeek.SUNDAY) {
                // Add two broad slots for the day: Morning (9-1) and Afternoon (2-6)
                slots.add(new AvailabilitySlot(candidate, current, current.with(LocalTime.of(13, 0))));
                slots.add(new AvailabilitySlot(candidate, current.with(LocalTime.of(14, 0)), current.with(LocalTime.of(18, 0))));
                daysAdded++;
            }
            current = current.plusDays(1);
        }
        return slots;
    }
}
