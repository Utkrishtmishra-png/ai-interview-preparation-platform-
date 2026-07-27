package com.interviewprep.platform.service;

import com.interviewprep.platform.entity.Question;

/**
 * Contract for evaluating a candidate's free-text interview answer.
 * <p>
 * Implementations can range from a simple heuristic (default, works offline,
 * no API key required) to a call against a real LLM provider such as the
 * Anthropic Claude API or OpenAI. Swap implementations via the
 * `app.ai.evaluator` property — see {@code application.yml}.
 */
public interface AnswerEvaluator {

    EvaluationResult evaluate(Question question, String answerText);
}
