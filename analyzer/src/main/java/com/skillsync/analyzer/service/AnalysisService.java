package com.skillsync.analyzer.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalysisService {

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "the", "a", "an", "is", "at", "which", "on", "in", 
            "and", "or", "to", "for", "with", "of", "as", "by", 
            "that", "this", "it", "be", "are", "was", "were", "from",
            "we", "you", "they", "our", "your", "their", "will", "can", "must", "have", "has", "had"
    ));

    private static final Set<String> HARD_SKILLS = new HashSet<>(Arrays.asList(
            "java", "spring", "mysql", "docker", "aws", "python", "react", "javascript", "sql", 
            "linux", "git", "kubernetes", "angular", "node", "css", "html", "c++", "c#", "azure", 
            "gcp", "mongodb", "postgresql", "redis", "kafka", "rest", "api", "microservices"
    ));

    public double calculateMatch(String resumeText, String jobDescription) {
        if (jobDescription == null || jobDescription.trim().isEmpty()) {
            return 0.0;
        }

        Set<String> jdKeywords = extractKeywords(jobDescription);
        if (jdKeywords.isEmpty()) {
            return 0.0;
        }

        Set<String> resumeKeywords = extractKeywords(resumeText);

        double totalWeight = 0.0;
        double foundWeight = 0.0;

        for (String kw : jdKeywords) {
            double weight = HARD_SKILLS.contains(kw) ? 2.0 : 1.0;
            totalWeight += weight;
            if (resumeKeywords.contains(kw)) {
                foundWeight += weight;
            }
        }

        return (foundWeight / totalWeight) * 100.0;
    }

    public Map<String, List<String>> getSkillGapReport(String resumeText, String jobDescription) {
        Set<String> jdKeywords = extractKeywords(jobDescription);
        Set<String> resumeKeywords = extractKeywords(resumeText);

        List<String> foundSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();

        for (String kw : jdKeywords) {
            if (resumeKeywords.contains(kw)) {
                foundSkills.add(kw);
            } else {
                missingSkills.add(kw);
            }
        }

        Map<String, List<String>> report = new HashMap<>();
        report.put("Found Skills", foundSkills);
        report.put("Missing Skills", missingSkills);
        return report;
    }

    public List<String> identifyMissingKeywords(String resumeText, String jobDescription) {
        return getSkillGapReport(resumeText, jobDescription).get("Missing Skills");
    }

    public List<String> generateCareerAdvice(List<String> missingSkills) {
        List<String> advice = new ArrayList<>();
        if (missingSkills.isEmpty()) {
            advice.add("Your profile matches the job description perfectly! Keep up the good work.");
            return advice;
        }

        List<String> missingHardSkills = missingSkills.stream()
                .filter(HARD_SKILLS::contains)
                .collect(Collectors.toList());
        
        List<String> selectedForAdvice = missingHardSkills.isEmpty() ? missingSkills : missingHardSkills;

        if (selectedForAdvice.size() > 0) {
            advice.add("Learn '" + capitalize(selectedForAdvice.get(0)) + "' to increase your match for this role.");
        }
        if (selectedForAdvice.size() > 1) {
            advice.add("Build a personal project using '" + capitalize(selectedForAdvice.get(1)) + "' to demonstrate hands-on experience.");
        }
        if (selectedForAdvice.size() > 2) {
            advice.add("Add '" + capitalize(selectedForAdvice.get(2)) + "' to your resume if you have some basic familiarity.");
        }

        while (advice.size() < 3) {
            if (advice.size() == 0) advice.add("Review the job description carefully and align your terminology.");
            else if (advice.size() == 1) advice.add("Highlight any transferable skills that might compensate for the missing requirements.");
            else advice.add("Network with professionals in this role to gain insights and recommendations.");
        }

        return advice;
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }

    private Set<String> extractKeywords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new HashSet<>();
        }
        String[] words = text.toLowerCase().split("\\W+");
        return Arrays.stream(words)
                .filter(word -> word.length() > 1)
                .filter(word -> !STOP_WORDS.contains(word))
                .collect(Collectors.toSet());
    }
}