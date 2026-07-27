package com.interviewprep.platform.controller;

import com.interviewprep.platform.dto.SessionDtos.*;
import com.interviewprep.platform.entity.InterviewSession;
import com.interviewprep.platform.security.UserPrincipal;
import com.interviewprep.platform.service.InterviewSessionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
@Tag(name = "Interview Sessions", description = "Start mock interviews, submit answers, get AI feedback")
public class InterviewSessionController {

    private final InterviewSessionService sessionService;

    @PostMapping
    public ResponseEntity<SessionResponse> startSession(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody StartSessionRequest request) {

        SessionResponse response = sessionService.startSession(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{sessionId}/answers")
    public ResponseEntity<AnswerFeedbackResponse> submitAnswer(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long sessionId,
            @Valid @RequestBody SubmitAnswerRequest request) {

        return ResponseEntity.ok(sessionService.submitAnswer(principal.getId(), sessionId, request));
    }

    @PostMapping("/{sessionId}/complete")
    public ResponseEntity<SessionResponse> completeSession(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long sessionId) {

        return ResponseEntity.ok(sessionService.completeSession(principal.getId(), sessionId));
    }

    @GetMapping
    public ResponseEntity<List<SessionSummaryResponse>> getMySessions(
            @AuthenticationPrincipal UserPrincipal principal) {

        List<InterviewSession> sessions = sessionService.getUserSessions(principal.getId());
        return ResponseEntity.ok(sessions.stream().map(SessionSummaryResponse::from).toList());
    }

    @GetMapping("/{sessionId}/answers")
    public ResponseEntity<List<AnswerFeedbackResponse>> getSessionAnswers(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long sessionId) {

        return ResponseEntity.ok(sessionService.getSessionAnswers(principal.getId(), sessionId));
    }
}
