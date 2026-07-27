package com.interviewprep.platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    @Column(nullable = false)
    private String text;

    @Column(nullable = false, length = 60)
    private String topic; // e.g. "Java Core", "System Design", "DSA", "Behavioral"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Difficulty difficulty;

    @Lob
    private String idealAnswerNotes; // key points/rubric used to assist AI evaluation

    public enum Difficulty {
        EASY, MEDIUM, HARD
    }
}
