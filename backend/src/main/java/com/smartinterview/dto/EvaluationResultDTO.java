package com.smartinterview.dto;

public class EvaluationResultDTO {
    private Double technicalScore;
    private Double communicationScore;
    private Double problemSolvingScore;
    private Double overallScore;
    private String detailedFeedback;
    private String strengths;
    private String weaknesses;
    private String improvementAreas;
    private Double confidenceScore;
    private String suggestedInterviewQuestions;

    // Getters and Setters
    public Double getTechnicalScore() { return technicalScore; }
    public void setTechnicalScore(Double technicalScore) { this.technicalScore = technicalScore; }
    public Double getCommunicationScore() { return communicationScore; }
    public void setCommunicationScore(Double communicationScore) { this.communicationScore = communicationScore; }
    public Double getProblemSolvingScore() { return problemSolvingScore; }
    public void setProblemSolvingScore(Double problemSolvingScore) { this.problemSolvingScore = problemSolvingScore; }
    public Double getOverallScore() { return overallScore; }
    public void setOverallScore(Double overallScore) { this.overallScore = overallScore; }
    public String getDetailedFeedback() { return detailedFeedback; }
    public void setDetailedFeedback(String detailedFeedback) { this.detailedFeedback = detailedFeedback; }
    public String getStrengths() { return strengths; }
    public void setStrengths(String strengths) { this.strengths = strengths; }
    public String getWeaknesses() { return weaknesses; }
    public void setWeaknesses(String weaknesses) { this.weaknesses = weaknesses; }
    public String getImprovementAreas() { return improvementAreas; }
    public void setImprovementAreas(String improvementAreas) { this.improvementAreas = improvementAreas; }
    public Double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(Double confidenceScore) { this.confidenceScore = confidenceScore; }
    public String getSuggestedInterviewQuestions() { return suggestedInterviewQuestions; }
    public void setSuggestedInterviewQuestions(String suggestedInterviewQuestions) { this.suggestedInterviewQuestions = suggestedInterviewQuestions; }
}
