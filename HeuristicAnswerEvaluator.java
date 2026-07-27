package com.interviewprep.platform.service.impl;

import com.interviewprep.platform.entity.Question;
import com.interviewprep.platform.service.AnswerEvaluator;
import com.interviewprep.platform.service.EvaluationResult;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Default answer evaluator. Runs entirely locally with no external API key,
 * so the platform is fully functional out of the box.
 * <p>
 * It scores an answer using a transparent rubric:
 * - length / completeness of the response
 * - keyword overlap with the question's "idealAnswerNotes" rubric (if provided)
 * - basic structure signals (mentions of examples, reasoning words, etc.)
 * <p>
 * This is intentionally simple and explainable. For higher-quality, genuinely
 * "AI" semantic evaluation, enable {@link LlmAnswerEvaluator} by setting
 * app.ai.evaluator=llm and supplying an API key.
 */
@Service
@Primary
public class HeuristicAnswerEvaluator implements AnswerEvaluator {

    private static final Set<String> REASONING_SIGNALS = Set.of(
            "because", "therefore", "for example", "e.g", "such as",
            "first", "second", "finally", "in conclusion", "trade-off", "tradeoff"
    );

    @Override
    public EvaluationResult evaluate(Question question, String answerText) {
        if (answerText == null || answerText.isBlank()) {
            return new EvaluationResult(0.0, "No answer was provided. Try to address the question directly, "
                    + "even a partial attempt scores better than a blank response.");
        }

        String normalizedAnswer = answerText.toLowerCase(Locale.ROOT);
        int wordCount = answerText.trim().split("\\s+").length;

        // 1. Completeness score (0-4) based on length, capped
        double completenessScore = Math.min(4.0, wordCount / 15.0);

        // 2. Keyword overlap score (0-4) against ideal answer notes/rubric
        double keywordScore = 0.0;
        if (question.getIdealAnswerNotes() != null && !question.getIdealAnswerNotes().isBlank()) {
            Set<String> rubricKeywords = Arrays.stream(question.getIdealAnswerNotes()
                            .toLowerCase(Locale.ROOT)
                            .split("[,;.\\n]"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());

            long matched = rubricKeywords.stream()
                    .filter(kw -> containsPhrase(normalizedAnswer, kw))
                    .count();

            if (!rubricKeywords.isEmpty()) {
                keywordScore = 4.0 * ((double) matched / rubricKeywords.size());
            }
        } else {
            // No rubric available — give partial credit based on completeness alone
            keywordScore = Math.min(2.0, completenessScore / 2.0);
        }

        // 3. Structure/reasoning score (0-2)
        long reasoningHits = REASONING_SIGNALS.stream()
                .filter(normalizedAnswer::contains)
                .count();
        double structureScore = Math.min(2.0, reasoningHits * 0.7);

        double totalScore = round(completenessScore + keywordScore + structureScore);
        totalScore = Math.min(10.0, totalScore);

        String feedback = buildFeedback(wordCount, keywordScore, structureScore, question);

        return new EvaluationResult(totalScore, feedback);
    }

    private boolean containsPhrase(String haystack, String phrase) {
        return !phrase.isBlank() && haystack.contains(phrase);
    }

    private String buildFeedback(int wordCount, double keywordScore, double structureScore, Question question) {
        StringBuilder sb = new StringBuilder();

        if (wordCount < 15) {
            sb.append("Your answer is quite short — try to elaborate further with more detail and depth. ");
        } else if (wordCount > 250) {
            sb.append("Good depth, but try to be more concise and focus on the key points. ");
        } else {
            sb.append("Good length and detail in your response. ");
        }

        if (keywordScore < 2.0) {
            sb.append("Consider addressing the core concepts more directly relevant to '")
                    .append(question.getTopic())
                    .append("'. ");
        } else {
            sb.append("You covered several of the key concepts expected for this question. ");
        }

        if (structureScore < 1.0) {
            sb.append("Try structuring your answer with clear reasoning (e.g. 'because...', a concrete example, "
                    + "or step-by-step points) to make it easier to follow.");
        } else {
            sb.append("Nice use of structured reasoning and/or examples in your explanation.");
        }

        return sb.toString();
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
