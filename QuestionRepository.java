package com.interviewprep.platform.repository;

import com.interviewprep.platform.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByTopicIgnoreCase(String topic);

    List<Question> findByTopicIgnoreCaseAndDifficulty(String topic, Question.Difficulty difficulty);

    List<Question> findByDifficulty(Question.Difficulty difficulty);
}
