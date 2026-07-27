package com.interviewprep.platform.dto;

import com.interviewprep.platform.entity.Question;
import com.interviewprep.platform.entity.InterviewSession;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public class SessionDtos {

    public record StartSessionRequest(
            @NotBlank String topic,
            @NotNull Question.Difficulty difficulty,
            Integer questionCount // optional, defaults to 5
    ) {}

    public record SessionResponse(
            Long sessionId,
            String topic,
            Question.Difficulty difficulty,
            String status,
            LocalDateTime startedAt,
            LocalDateTime completedAt,
            Double averageScore,
            List<QuestionDtos.QuestionResponse> questions
    ) {}

    public record SubmitAnswerRequest(
            @NotNull Long questionId,
            @NotBlank String answerText
    ) {}

    public record AnswerFeedbackResponse(
            Long answerId,
            Long questionId,
            Double score,
            String feedback
    ) {}

    public record SessionSummaryResponse(
            Long sessionId,
            String topic,
            Question.Difficulty difficulty,
            String status,
            Double averageScore,
            int questionsAnswered
    ) {
        public static SessionSummaryResponse from(InterviewSession s) {
            return new SessionSummaryResponse(
                    s.getId(), s.getTopic(), s.getDifficulty(), s.getStatus().name(),
                    s.getAverageScore(), s.getAnswers().size()
            );
        }
    }
}
