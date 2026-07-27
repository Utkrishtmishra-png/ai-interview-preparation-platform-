package com.interviewprep.platform.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewprep.platform.entity.Question;
import com.interviewprep.platform.service.AnswerEvaluator;
import com.interviewprep.platform.service.EvaluationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Real AI-backed evaluator that calls the Anthropic Claude API to grade an
 * interview answer semantically instead of via keyword heuristics.
 * <p>
 * Enabled only when app.ai.evaluator=llm and app.ai.api-key is set, e.g.:
 * <pre>
 *   app:
 *     ai:
 *       evaluator: llm
 *       api-key: ${ANTHROPIC_API_KEY}
 * </pre>
 * Falls back gracefully with a clear error message in the feedback field if
 * the API call fails, rather than throwing and breaking the session.
 */
@Service
@ConditionalOnProperty(prefix = "app.ai", name = "evaluator", havingValue = "llm")
public class LlmAnswerEvaluator implements AnswerEvaluator {

    private static final Logger log = LoggerFactory.getLogger(LlmAnswerEvaluator.class);
    private static final Pattern SCORE_PATTERN = Pattern.compile("SCORE:\\s*([0-9]+(?:\\.[0-9]+)?)");
    private static final Pattern FEEDBACK_PATTERN = Pattern.compile("FEEDBACK:\\s*(.+)", Pattern.DOTALL);

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.ai.api-key:}")
    private String apiKey;

    @Value("${app.ai.model:claude-sonnet-4-5}")
    private String model;

    public LlmAnswerEvaluator() {
        this.webClient = WebClient.builder()
                .baseUrl("https://api.anthropic.com/v1")
                .build();
    }

    @Override
    public EvaluationResult evaluate(Question question, String answerText) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("app.ai.evaluator=llm but no app.ai.api-key configured; returning fallback result.");
            return new EvaluationResult(0.0,
                    "AI evaluation is not configured (missing API key). Set app.ai.api-key to enable LLM scoring.");
        }

        String prompt = buildPrompt(question, answerText);

        try {
            String responseBody = webClient.post()
                    .uri("/messages")
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .header("content-type", "application/json")
                    .bodyValue(Map.of(
                            "model", model,
                            "max_tokens", 500,
                            "messages", new Object[]{
                                    Map.of("role", "user", "content", prompt)
                            }
                    ))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return parseResponse(responseBody);

        } catch (Exception ex) {
            log.error("LLM evaluation call failed", ex);
            return new EvaluationResult(0.0,
                    "AI evaluation temporarily unavailable (" + ex.getClass().getSimpleName()
                            + "). Please try again shortly.");
        }
    }

    private String buildPrompt(Question question, String answerText) {
        return """
                You are an expert technical interviewer grading a candidate's answer.

                Question (topic: %s, difficulty: %s):
                %s

                Rubric / key points to look for:
                %s

                Candidate's answer:
                %s

                Grade the answer on a scale of 0 to 10 based on correctness, completeness, and clarity.
                Respond in EXACTLY this format, with no other text:
                SCORE: <number between 0 and 10>
                FEEDBACK: <2-4 sentences of specific, constructive feedback>
                """.formatted(
                question.getTopic(),
                question.getDifficulty(),
                question.getText(),
                question.getIdealAnswerNotes() == null ? "None provided" : question.getIdealAnswerNotes(),
                answerText
        );
    }

    private EvaluationResult parseResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode contentArray = root.path("content");
        String text = contentArray.isArray() && contentArray.size() > 0
                ? contentArray.get(0).path("text").asText("")
                : "";

        Matcher scoreMatcher = SCORE_PATTERN.matcher(text);
        Matcher feedbackMatcher = FEEDBACK_PATTERN.matcher(text);

        double score = scoreMatcher.find() ? Double.parseDouble(scoreMatcher.group(1)) : 0.0;
        String feedback = feedbackMatcher.find()
                ? feedbackMatcher.group(1).trim()
                : "Could not parse detailed feedback from AI response.";

        score = Math.max(0.0, Math.min(10.0, score));

        return new EvaluationResult(score, feedback);
    }
}
