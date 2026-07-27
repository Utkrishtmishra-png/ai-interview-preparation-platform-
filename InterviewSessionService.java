package com.interviewprep.platform.service;

import com.interviewprep.platform.dto.QuestionDtos.QuestionResponse;
import com.interviewprep.platform.dto.SessionDtos.AnswerFeedbackResponse;
import com.interviewprep.platform.dto.SessionDtos.SessionResponse;
import com.interviewprep.platform.dto.SessionDtos.StartSessionRequest;
import com.interviewprep.platform.dto.SessionDtos.SubmitAnswerRequest;
import com.interviewprep.platform.entity.InterviewAnswer;
import com.interviewprep.platform.entity.InterviewSession;
import com.interviewprep.platform.entity.Question;
import com.interviewprep.platform.entity.User;
import com.interviewprep.platform.exception.ApiExceptions.BadRequestException;
import com.interviewprep.platform.exception.ApiExceptions.ResourceNotFoundException;
import com.interviewprep.platform.repository.InterviewAnswerRepository;
import com.interviewprep.platform.repository.InterviewSessionRepository;
import com.interviewprep.platform.repository.QuestionRepository;
import com.interviewprep.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InterviewSessionService {

    private static final int DEFAULT_QUESTION_COUNT = 5;

    private final InterviewSessionRepository sessionRepository;
    private final InterviewAnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final AnswerEvaluator answerEvaluator;

    @Transactional
    public SessionResponse startSession(Long userId, StartSessionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Question> candidateQuestions = questionRepository
                .findByTopicIgnoreCaseAndDifficulty(request.topic(), request.difficulty());

        if (candidateQuestions.isEmpty()) {
            throw new BadRequestException("No questions available for topic '" + request.topic()
                    + "' and difficulty '" + request.difficulty() + "'");
        }

        int count = request.questionCount() == null ? DEFAULT_QUESTION_COUNT : request.questionCount();
        Collections.shuffle(candidateQuestions);
        List<Question> selected = candidateQuestions.stream()
                .limit(Math.max(1, count))
                .toList();

        InterviewSession session = InterviewSession.builder()
                .user(user)
                .topic(request.topic())
                .difficulty(request.difficulty())
                .status(InterviewSession.Status.IN_PROGRESS)
                .build();

        session = sessionRepository.save(session);

        List<QuestionResponse> questionResponses = selected.stream()
                .map(QuestionResponse::from)
                .toList();

        return new SessionResponse(
                session.getId(), session.getTopic(), session.getDifficulty(),
                session.getStatus().name(), session.getStartedAt(), session.getCompletedAt(),
                session.getAverageScore(), questionResponses
        );
    }

    @Transactional
    public AnswerFeedbackResponse submitAnswer(Long userId, Long sessionId, SubmitAnswerRequest request) {
        InterviewSession session = getOwnedSession(userId, sessionId);

        if (session.getStatus() == InterviewSession.Status.COMPLETED) {
            throw new BadRequestException("This interview session has already been completed");
        }

        Question question = questionRepository.findById(request.questionId())
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + request.questionId()));

        EvaluationResult evaluation = answerEvaluator.evaluate(question, request.answerText());

        InterviewAnswer answer = InterviewAnswer.builder()
                .session(session)
                .question(question)
                .answerText(request.answerText())
                .score(evaluation.score())
                .feedback(evaluation.feedback())
                .build();

        answer = answerRepository.save(answer);

        return new AnswerFeedbackResponse(answer.getId(), question.getId(), answer.getScore(), answer.getFeedback());
    }

    @Transactional
    public SessionResponse completeSession(Long userId, Long sessionId) {
        InterviewSession session = getOwnedSession(userId, sessionId);

        List<InterviewAnswer> answers = answerRepository.findBySession(session);
        double average = answers.stream()
                .mapToDouble(InterviewAnswer::getScore)
                .average()
                .orElse(0.0);

        session.setStatus(InterviewSession.Status.COMPLETED);
        session.setCompletedAt(java.time.LocalDateTime.now());
        session.setAverageScore(Math.round(average * 10.0) / 10.0);

        session = sessionRepository.save(session);

        return new SessionResponse(
                session.getId(), session.getTopic(), session.getDifficulty(),
                session.getStatus().name(), session.getStartedAt(), session.getCompletedAt(),
                session.getAverageScore(), List.of()
        );
    }

    public List<InterviewSession> getUserSessions(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return sessionRepository.findByUserOrderByStartedAtDesc(user);
    }

    public List<AnswerFeedbackResponse> getSessionAnswers(Long userId, Long sessionId) {
        InterviewSession session = getOwnedSession(userId, sessionId);
        return answerRepository.findBySession(session).stream()
                .map(a -> new AnswerFeedbackResponse(a.getId(), a.getQuestion().getId(), a.getScore(), a.getFeedback()))
                .collect(Collectors.toList());
    }

    private InterviewSession getOwnedSession(Long userId, Long sessionId) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));

        if (!session.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Session not found: " + sessionId);
        }
        return session;
    }
}
