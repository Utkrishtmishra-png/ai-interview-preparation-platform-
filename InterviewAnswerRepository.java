package com.interviewprep.platform.repository;

import com.interviewprep.platform.entity.InterviewAnswer;
import com.interviewprep.platform.entity.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewAnswerRepository extends JpaRepository<InterviewAnswer, Long> {
    List<InterviewAnswer> findBySession(InterviewSession session);
}
