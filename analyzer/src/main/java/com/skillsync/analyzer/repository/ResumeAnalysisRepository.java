package com.skillsync.analyzer.repository;

import com.skillsync.analyzer.model.ResumeAnalysis;
import com.skillsync.analyzer.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysis, Long> {
    List<ResumeAnalysis> findTop3ByOrderByAnalysisDateDesc();
    List<ResumeAnalysis> findByUserOrderByAnalysisDateDesc(User user);
}
