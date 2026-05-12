package com.smartinterview.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartinterview.dto.EvaluationResultDTO;
import org.springframework.web.client.HttpStatusCodeException;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent?key=";

    public String testConnection() {
        if (apiKey == null || apiKey.isBlank()) return "API Key is missing in application.properties";
        try {
            Map<String, Object> requestBody = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", "Say 'Ready'"))))
            );
            ResponseEntity<Map> response = restTemplate.postForEntity(GEMINI_API_URL + apiKey, requestBody, Map.class);
            return "SUCCESS: " + response.getBody();
        } catch (HttpStatusCodeException e) {
            log.error("Gemini Debug Error [{}]: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return "FAILED [" + e.getStatusCode() + "]: " + e.getResponseBodyAsString();
        } catch (Exception e) {
            return "FAILED: " + e.getMessage();
        }
    }

    public EvaluationResultDTO evaluateCandidate(
            String candidateSkills,
            String candidateResumeSummary,
            Double techScore,
            Double commScore,
            Double psScore,
            String interviewerComments) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("Gemini API Key is missing. Returning fallback AI evaluation.");
            return createFallbackEvaluation();
        }

        try {
            String prompt = String.format("""
                    You are an expert AI Technical Recruiter.
                    Analyze this candidate based on their performance and background.
                    
                    Candidate Skills: %s
                    Resume Summary: %s
                    Interviewer Scores: Tech=%.1f/10, Comm=%.1f/10, PS=%.1f/10
                    Interviewer Comments: "%s"
                    
                    Provide a comprehensive, unbiased evaluation.
                    """, candidateSkills != null ? candidateSkills : "N/A",
                    candidateResumeSummary != null ? candidateResumeSummary : "N/A",
                    techScore != null ? techScore : 0.0,
                    commScore != null ? commScore : 0.0,
                    psScore != null ? psScore : 0.0,
                    interviewerComments != null ? interviewerComments : "None");

            // Build request with JSON schema output format
            Map<String, Object> requestBody = Map.of(
                "contents", List.of(Map.of(
                    "parts", List.of(Map.of("text", prompt))
                )),
                "generationConfig", Map.of(
                    "response_mime_type", "application/json",
                    "response_schema", Map.of(
                        "type", "OBJECT",
                        "properties", Map.of(
                            "technicalScore", Map.of("type", "NUMBER"),
                            "communicationScore", Map.of("type", "NUMBER"),
                            "problemSolvingScore", Map.of("type", "NUMBER"),
                            "overallScore", Map.of("type", "NUMBER"),
                            "detailedFeedback", Map.of("type", "STRING"),
                            "strengths", Map.of("type", "STRING"),
                            "weaknesses", Map.of("type", "STRING"),
                            "improvementAreas", Map.of("type", "STRING"),
                            "confidenceScore", Map.of("type", "NUMBER"),
                            "suggestedInterviewQuestions", Map.of("type", "STRING")
                        ),
                        "required", List.of("technicalScore", "communicationScore", "problemSolvingScore", "overallScore", "detailedFeedback", "strengths", "weaknesses", "improvementAreas", "confidenceScore", "suggestedInterviewQuestions")
                    )
                ),
                "safetySettings", List.of(
                    Map.of("category", "HARM_CATEGORY_HARASSMENT", "threshold", "BLOCK_NONE"),
                    Map.of("category", "HARM_CATEGORY_HATE_SPEECH", "threshold", "BLOCK_NONE"),
                    Map.of("category", "HARM_CATEGORY_SEXUALLY_EXPLICIT", "threshold", "BLOCK_NONE"),
                    Map.of("category", "HARM_CATEGORY_DANGEROUS_CONTENT", "threshold", "BLOCK_NONE")
                )
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            @SuppressWarnings("rawtypes")
            ResponseEntity<Map> response = null;
            int retries = 3;
            while (retries > 0) {
                try {
                    response = restTemplate.postForEntity(GEMINI_API_URL + apiKey, entity, Map.class);
                    break;
                } catch (HttpStatusCodeException e) {
                    if (e.getStatusCode().value() == 503 && retries > 1) {
                        retries--;
                        log.warn("Gemini 503 Error. Retrying... ({} attempts left)", retries);
                        try { Thread.sleep(1000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                    } else {
                        throw e;
                    }
                }
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> body = response.getBody();
            log.info("Gemini Raw Response: {}", body);

            if (body != null && body.containsKey("candidates")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> candidates = (List<Map<String, Object>>) body.get("candidates");
                if (!candidates.isEmpty()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> firstCandidate = candidates.get(0);
                    
                    // Check if response was blocked by filters
                    if ("SAFETY".equals(firstCandidate.get("finishReason"))) {
                      log.error("AI response blocked by safety filters.");
                      return createErrorEvaluation("AI blocked by safety filters.");
                    }

                    @SuppressWarnings("unchecked")
                    Map<String, Object> content = (Map<String, Object>) firstCandidate.get("content");
                    if (content != null && content.containsKey("parts")) {
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                        if (!parts.isEmpty()) {
                            String text = (String) parts.get(0).get("text");
                            return parseGeminiResponse(text.trim());
                        }
                    }
                }
            }

        } catch (HttpStatusCodeException e) {
            String errorBody = e.getResponseBodyAsString();
            log.error("Gemini API Error [{}]: {}", e.getStatusCode(), errorBody);
            return createErrorEvaluation("AI Error [" + e.getStatusCode() + "]: " + 
                (errorBody.length() > 50 ? errorBody.substring(0, 50) + "..." : errorBody));
        } catch (Exception e) {
            log.error("Failed to generate AI evaluation: {}", e.getMessage());
            return createErrorEvaluation("AI Error: " + e.getMessage());
        }

        return createErrorEvaluation("AI Evaluation failed to generate.");
    }

    private EvaluationResultDTO parseGeminiResponse(String responseText) {
        try {
            return objectMapper.readValue(responseText, EvaluationResultDTO.class);
        } catch (Exception e) {
            log.error("Failed to parse JSON response from Gemini: {}", e.getMessage());
            return createErrorEvaluation("Failed to parse structured AI response.");
        }
    }
    
    private EvaluationResultDTO createFallbackEvaluation() {
        EvaluationResultDTO dto = new EvaluationResultDTO();
        dto.setOverallScore(7.5);
        dto.setDetailedFeedback("Good candidate overall based on skills.");
        return dto;
    }
    
    private EvaluationResultDTO createErrorEvaluation(String errorMessage) {
        EvaluationResultDTO dto = new EvaluationResultDTO();
        dto.setOverallScore(0.0);
        dto.setDetailedFeedback(errorMessage);
        return dto;
    }

    public ResumeData extractResumeData(String resumeText) {
        if (apiKey == null || apiKey.isBlank()) {
            return new ResumeData("AI Key missing.", "N/A", "N/A");
        }

        try {
            String prompt = String.format("""
                    You are an expert AI Technical Recruiter.
                    Extract the following from this resume text:
                    1. A professional 2-3 sentence summary.
                    2. A comma-separated list of technical skills.
                    3. Total years of experience (e.g. "5 years").
                    
                    Resume Text:
                    %s
                    
                    Return EXACTLY three lines:
                    Line 1: Summary
                    Line 2: Skills
                    Line 3: Experience
                    """, resumeText);

            Map<String, Object> requestBody = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            @SuppressWarnings("rawtypes")
            ResponseEntity<Map> response = null;
            int retries = 3;
            while (retries > 0) {
                try {
                    response = restTemplate.postForEntity(GEMINI_API_URL + apiKey, entity, Map.class);
                    break;
                } catch (HttpStatusCodeException e) {
                    if (e.getStatusCode().value() == 503 && retries > 1) {
                        retries--;
                        try { Thread.sleep(1000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                    } else {
                        throw e;
                    }
                }
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> body = response.getBody();

            if (body != null && body.containsKey("candidates")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> candidates = (List<Map<String, Object>>) body.get("candidates");
                if (!candidates.isEmpty()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                    if (content != null && content.containsKey("parts")) {
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                        if (!parts.isEmpty()) {
                            String text = (String) parts.get(0).get("text");
                            String[] lines = text.trim().split("\n");
                            String summary = lines.length > 0 ? lines[0].trim().replaceAll("\\*", "") : "N/A";
                            String skills = lines.length > 1 ? lines[1].trim().replaceAll("\\*", "") : "N/A";
                            String experience = lines.length > 2 ? lines[2].trim().replaceAll("\\*", "") : "N/A";
                            return new ResumeData(summary, skills, experience);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to extract resume data: {}", e.getMessage());
        }
        return new ResumeData("Failed to generate summary.", "N/A", "N/A");
    }

    public record GeminiEvaluationResult(Double score, String feedback) {
    }

    public record ResumeData(String summary, String skills, String experience) {
    }
}
