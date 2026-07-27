package com.interviewprep.platform.service;

/**
 * Result of evaluating a candidate's answer.
 *
 * @param score    numeric score from 0.0 to 10.0
 * @param feedback human-readable feedback explaining the score and how to improve
 */
public record EvaluationResult(double score, String feedback) {
}
