package com.skillsync.analyzer.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resume_analysis")
public class ResumeAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String candidateName;
    private String jobTitle;
    private String matchPercentage;

    @Column(columnDefinition="TEXT")
    private String suggestedKeywords;

    private LocalDateTime analysisDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    public ResumeAnalysis() {
    }

    public ResumeAnalysis(Long id, String candidateName, String jobTitle, String matchPercentage, String suggestedKeywords, LocalDateTime analysisDate, User user) {
        this.id = id;
        this.candidateName = candidateName;
        this.jobTitle = jobTitle;
        this.matchPercentage = matchPercentage;
        this.suggestedKeywords = suggestedKeywords;
        this.analysisDate = analysisDate;
        this.user = user;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getMatchPercentage() { return matchPercentage; }
    public void setMatchPercentage(String matchPercentage) { this.matchPercentage = matchPercentage; }

    public String getSuggestedKeywords() { return suggestedKeywords; }
    public void setSuggestedKeywords(String suggestedKeywords) { this.suggestedKeywords = suggestedKeywords; }

    public LocalDateTime getAnalysisDate() { return analysisDate; }
    public void setAnalysisDate(LocalDateTime analysisDate) { this.analysisDate = analysisDate; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
