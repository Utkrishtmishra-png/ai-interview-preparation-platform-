package com.interviewprep.platform.service;

import com.interviewprep.platform.dto.QuestionDtos.QuestionRequest;
import com.interviewprep.platform.entity.Question;
import com.interviewprep.platform.exception.ApiExceptions.ResourceNotFoundException;
import com.interviewprep.platform.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;

    public List<Question> findAll() {
        return questionRepository.findAll();
    }

    public Question findById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with id: " + id));
    }

    public List<Question> findByTopic(String topic) {
        return questionRepository.findByTopicIgnoreCase(topic);
    }

    public List<Question> findByTopicAndDifficulty(String topic, Question.Difficulty difficulty) {
        return questionRepository.findByTopicIgnoreCaseAndDifficulty(topic, difficulty);
    }

    @Transactional
    public Question create(QuestionRequest request) {
        Question question = Question.builder()
                .text(request.text())
                .topic(request.topic())
                .difficulty(request.difficulty())
                .idealAnswerNotes(request.idealAnswerNotes())
                .build();
        return questionRepository.save(question);
    }

    @Transactional
    public Question update(Long id, QuestionRequest request) {
        Question question = findById(id);
        question.setText(request.text());
        question.setTopic(request.topic());
        question.setDifficulty(request.difficulty());
        question.setIdealAnswerNotes(request.idealAnswerNotes());
        return questionRepository.save(question);
    }

    @Transactional
    public void delete(Long id) {
        Question question = findById(id);
        questionRepository.delete(question);
    }
}
