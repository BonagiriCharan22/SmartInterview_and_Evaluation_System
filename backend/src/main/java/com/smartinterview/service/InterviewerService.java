package com.smartinterview.service;

import com.smartinterview.dto.SubmitEvaluationRequest;
import com.smartinterview.entity.*;
import com.smartinterview.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InterviewerService {

    private static final Logger log = LoggerFactory.getLogger(InterviewerService.class);
    private final InterviewRepository interviewRepository;
    private final EvaluationRepository evaluationRepository;
    private final UserRepository userRepository;
    private final CandidateRepository candidateRepository;
    private final GeminiService geminiService;

    public InterviewerService(InterviewRepository interviewRepository, EvaluationRepository evaluationRepository,
                              UserRepository userRepository, CandidateRepository candidateRepository,
                              GeminiService geminiService) {
        this.interviewRepository = interviewRepository;
        this.evaluationRepository = evaluationRepository;
        this.userRepository = userRepository;
        this.candidateRepository = candidateRepository;
        this.geminiService = geminiService;
    }

    public List<Interview> getMyInterviews(String username) {
        return interviewRepository.findByInterviewer_Username(username);
    }

    public Interview startInterview(Long interviewId, String username) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Interview not found"));
        
        if (!interview.getInterviewer().getUsername().equals(username)) {
            throw new RuntimeException("Unauthorized: This interview is not assigned to you.");
        }

        interview.setStatus(Interview.Status.IN_PROGRESS);
        return interviewRepository.save(interview);
    }

    public Evaluation submitEvaluation(SubmitEvaluationRequest req, String username) {
        User evaluator = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Interview interview = interviewRepository.findById(req.getInterviewId())
                .orElseThrow(() -> new RuntimeException("Interview not found"));

        if (!interview.getInterviewer().getUsername().equals(username)) {
            throw new RuntimeException("Unauthorized: You are not the assigned interviewer for this session.");
        }

        double tech = req.getTechnicalScore() != null ? req.getTechnicalScore() : 0.0;
        double comm = req.getCommunicationScore() != null ? req.getCommunicationScore() : 0.0;
        double ps = req.getProblemSolvingScore() != null ? req.getProblemSolvingScore() : 0.0;
        double interviewerFinalScore = (tech + comm + ps) / 3.0;

        com.smartinterview.dto.EvaluationResultDTO aiResult = geminiService.evaluateCandidate(
                interview.getCandidate().getSkills(),
                interview.getCandidate().getResumeSummary(),
                tech,
                comm,
                ps,
                req.getComments()
        );
        
        log.info("AI evaluation for interview {}: score={}, feedback={}", 
            req.getInterviewId(), aiResult.getOverallScore(), aiResult.getDetailedFeedback());

        double computedFinalScore = (interviewerFinalScore + aiResult.getOverallScore()) / 2.0;

        Evaluation evaluation = Evaluation.builder()
                .interview(interview)
                .evaluator(evaluator)
                .technicalScore(req.getTechnicalScore())
                .communicationScore(req.getCommunicationScore())
                .problemSolvingScore(req.getProblemSolvingScore())
                .finalScore(Math.round(computedFinalScore * 10.0) / 10.0)
                .aiScore(aiResult.getOverallScore())
                .aiFeedback(aiResult.getDetailedFeedback() == null || aiResult.getDetailedFeedback().isEmpty() ? "No specific feedback generated." : aiResult.getDetailedFeedback())
                .comments(req.getComments())
                .build();

        interview.setStatus(Interview.Status.COMPLETED);
        interviewRepository.save(interview);

        interview.getCandidate().setStatus(Candidate.Status.INTERVIEWED);
        candidateRepository.save(interview.getCandidate());

        return evaluationRepository.save(evaluation);
    }
}
