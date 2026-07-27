package com.interviewprep.platform.repository;

import com.interviewprep.platform.entity.InterviewSession;
import com.interviewprep.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {
    List<InterviewSession> findByUserOrderByStartedAtDesc(User user);
}
