package com.skillsync.analyzer.controller;

import com.skillsync.analyzer.exception.InvalidFileTypeException;
import com.skillsync.analyzer.model.ResumeAnalysis;
import com.skillsync.analyzer.model.User;
import com.skillsync.analyzer.repository.ResumeAnalysisRepository;
import com.skillsync.analyzer.repository.UserRepository;
import com.skillsync.analyzer.service.AnalysisService;
import com.skillsync.analyzer.service.FileParsingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Controller
public class ResumeController {

    private final FileParsingService fileParsingService;
    private final AnalysisService analysisService;
    private final ResumeAnalysisRepository resumeAnalysisRepository;
    private final UserRepository userRepository;

    @Autowired
    public ResumeController(FileParsingService fileParsingService,
                            AnalysisService analysisService,
                            ResumeAnalysisRepository resumeAnalysisRepository,
                            UserRepository userRepository) {
        this.fileParsingService = fileParsingService;
        this.analysisService = analysisService;
        this.resumeAnalysisRepository = resumeAnalysisRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String rootRedirect() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String showDashboard(Principal principal, Model model) {
        if (principal != null) {
            String username = principal.getName();
            model.addAttribute("username", username);
            
            User user = userRepository.findByUsername(username).orElse(null);
            if (user != null) {
                List<ResumeAnalysis> history = resumeAnalysisRepository.findByUserOrderByAnalysisDateDesc(user);
                int totalScans = history.size();
                double avgScoreRaw = 0.0;
                String lastScanDate = "N/A";
                
                if (totalScans > 0) {
                    double sum = 0.0;
                    for (ResumeAnalysis ra : history) {
                        try {
                            String matchStr = ra.getMatchPercentage().replace("%", "");
                            sum += Double.parseDouble(matchStr);
                        } catch (Exception e) {}
                    }
                    avgScoreRaw = sum / totalScans;
                    LocalDateTime lastDate = history.get(0).getAnalysisDate();
                    if (lastDate != null) {
                        lastScanDate = lastDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
                    }
                }
                
                model.addAttribute("totalScans", totalScans);
                model.addAttribute("avgScore", String.format("%.1f%%", avgScoreRaw));
                model.addAttribute("lastScanDate", lastScanDate);
            }
        }
        return "dashboard";
    }

    @GetMapping("/history")
    public String showHistory(Principal principal, Model model) {
        if (principal != null) {
            User user = userRepository.findByUsername(principal.getName()).orElse(null);
            if (user != null) {
                List<ResumeAnalysis> history = resumeAnalysisRepository.findByUserOrderByAnalysisDateDesc(user);
                model.addAttribute("analyses", history);
            }
        }
        return "history";
    }

    @GetMapping("/upload")
    public String showUploadForm() {
        return "index";
    }

    @PostMapping("/analyze")
    public String analyzeResume(@RequestParam("file") MultipartFile file,
                                @RequestParam("jobDescription") String jobDescription,
                                @RequestParam(value = "candidateName", required = false, defaultValue = "N/A") String candidateName,
                                @RequestParam(value = "jobTitle", required = false, defaultValue = "N/A") String jobTitle,
                                Principal principal,
                                Model model,
                                org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

        System.out.println("DEBUG: File received: " + file.getOriginalFilename());
        try {
            String resumeText;
            try {
                resumeText = fileParsingService.extractText(file);
            } catch (InvalidFileTypeException e) {
                model.addAttribute("error", "Invalid file type. Please upload a PDF or Docx.");
                return "index";
            }

            if (resumeText == null || resumeText.startsWith("Error")) {
                model.addAttribute("error", resumeText);
                return "index";
            }

            double matchPercentageValue = analysisService.calculateMatch(resumeText, jobDescription);
            String matchPercentage = String.format("%.2f%%", matchPercentageValue);

            Map<String, List<String>> gapReport = analysisService.getSkillGapReport(resumeText, jobDescription);
            List<String> foundSkills = gapReport.get("Found Skills");
            List<String> missingSkills = gapReport.get("Missing Skills");
            
            List<String> recommendations = analysisService.generateCareerAdvice(missingSkills);
            String suggestedKeywords = String.join(", ", missingSkills);

            ResumeAnalysis analysis = new ResumeAnalysis();
            analysis.setCandidateName(candidateName);
            analysis.setJobTitle(jobTitle);
            analysis.setMatchPercentage(matchPercentage);
            analysis.setSuggestedKeywords(suggestedKeywords);
            analysis.setAnalysisDate(LocalDateTime.now());
            
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
                User user = userRepository.findByUsername(auth.getName()).orElse(null);
                if (user == null) {
                    throw new RuntimeException("Logged in user not found in the database.");
                }
                analysis.setUser(user);
                resumeAnalysisRepository.save(analysis);
            }

            model.addAttribute("matchPercentage", matchPercentage);
            model.addAttribute("matchPercentageValue", matchPercentageValue);
            model.addAttribute("foundSkills", foundSkills);
            model.addAttribute("missingSkills", missingSkills);
            model.addAttribute("recommendations", recommendations);
            model.addAttribute("candidateName", candidateName);
            model.addAttribute("jobTitle", jobTitle);

            return "results";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Analysis failed: " + e.getMessage());
            return "redirect:/dashboard";
        }
    }
}
