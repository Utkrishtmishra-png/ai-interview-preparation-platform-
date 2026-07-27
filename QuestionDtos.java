package com.interviewprep.platform.dto;

import com.interviewprep.platform.entity.Question;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class QuestionDtos {

    public record QuestionRequest(
            @NotBlank String text,
            @NotBlank String topic,
            @NotNull Question.Difficulty difficulty,
            String idealAnswerNotes
    ) {}

    public record QuestionResponse(
            Long id,
            String text,
            String topic,
            Question.Difficulty difficulty
    ) {
        public static QuestionResponse from(Question q) {
            return new QuestionResponse(q.getId(), q.getText(), q.getTopic(), q.getDifficulty());
        }
    }
}
