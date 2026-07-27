package com.interviewprep.platform.config;

import com.interviewprep.platform.entity.Question;
import com.interviewprep.platform.entity.User;
import com.interviewprep.platform.repository.QuestionRepository;
import com.interviewprep.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds the database with a starter question bank and a default admin
 * account so the platform is immediately usable after startup.
 * <p>
 * Default admin login: admin@interviewprep.com / Admin@123
 * (Change this password immediately in any real deployment.)
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedAdminUser();
        seedQuestions();
    }

    private void seedAdminUser() {
        if (userRepository.existsByEmail("admin@interviewprep.com")) {
            return;
        }
        User admin = User.builder()
                .fullName("Platform Admin")
                .email("admin@interviewprep.com")
                .password(passwordEncoder.encode("Admin@123"))
                .role(User.Role.ADMIN)
                .build();
        userRepository.save(admin);
    }

    private void seedQuestions() {
        if (questionRepository.count() > 0) {
            return;
        }

        questionRepository.save(Question.builder()
                .topic("Java Core")
                .difficulty(Question.Difficulty.EASY)
                .text("What is the difference between == and .equals() in Java?")
                .idealAnswerNotes("== compares references for objects, primitive value comparison for primitives, "
                        + ".equals() compares logical/content equality, can be overridden, String pool, hashCode contract")
                .build());

        questionRepository.save(Question.builder()
                .topic("Java Core")
                .difficulty(Question.Difficulty.MEDIUM)
                .text("Explain how HashMap works internally in Java, including how collisions are handled.")
                .idealAnswerNotes("hashing, buckets, array of nodes, hashCode and equals, linked list, "
                        + "treeification after 8 elements, load factor, resizing, O(1) average complexity")
                .build());

        questionRepository.save(Question.builder()
                .topic("Java Core")
                .difficulty(Question.Difficulty.HARD)
                .text("Describe the Java memory model and how volatile and synchronized affect visibility and ordering.")
                .idealAnswerNotes("heap, stack, happens-before relationship, visibility, reordering, "
                        + "volatile guarantees visibility not atomicity, synchronized provides mutual exclusion and visibility, "
                        + "memory barriers")
                .build());

        questionRepository.save(Question.builder()
                .topic("Spring Boot")
                .difficulty(Question.Difficulty.EASY)
                .text("What is dependency injection and how does Spring implement it?")
                .idealAnswerNotes("inversion of control, constructor injection, field injection, setter injection, "
                        + "ApplicationContext, bean lifecycle, @Autowired, @Component")
                .build());

        questionRepository.save(Question.builder()
                .topic("Spring Boot")
                .difficulty(Question.Difficulty.MEDIUM)
                .text("How does Spring Security's filter chain work, and where would you add custom authentication logic?")
                .idealAnswerNotes("SecurityFilterChain, OncePerRequestFilter, UsernamePasswordAuthenticationFilter, "
                        + "SecurityContextHolder, AuthenticationManager, custom filter placement with addFilterBefore")
                .build());

        questionRepository.save(Question.builder()
                .topic("System Design")
                .difficulty(Question.Difficulty.MEDIUM)
                .text("How would you design a URL shortening service like bit.ly?")
                .idealAnswerNotes("hashing or base62 encoding, unique ID generation, database schema, caching layer, "
                        + "redirect with 301/302, scalability, read-heavy workload, rate limiting, analytics")
                .build());

        questionRepository.save(Question.builder()
                .topic("System Design")
                .difficulty(Question.Difficulty.HARD)
                .text("Design a scalable, low-latency notification system supporting push, email, and SMS.")
                .idealAnswerNotes("message queue, fan-out, retry with backoff, idempotency, rate limiting per provider, "
                        + "dead letter queue, delivery tracking, horizontal scaling, provider abstraction")
                .build());

        questionRepository.save(Question.builder()
                .topic("DSA")
                .difficulty(Question.Difficulty.EASY)
                .text("What is the time and space complexity of binary search, and what precondition must hold for it to work?")
                .idealAnswerNotes("O(log n) time, O(1) space iterative, array must be sorted, divide and conquer, "
                        + "mid pointer, comparison-based")
                .build());

        questionRepository.save(Question.builder()
                .topic("DSA")
                .difficulty(Question.Difficulty.MEDIUM)
                .text("Explain how you would detect a cycle in a linked list, and analyze the complexity of your approach.")
                .idealAnswerNotes("Floyd's cycle detection, slow and fast pointers, tortoise and hare, O(n) time, O(1) space, "
                        + "alternative hashset approach O(n) space")
                .build());

        questionRepository.save(Question.builder()
                .topic("Behavioral")
                .difficulty(Question.Difficulty.EASY)
                .text("Tell me about a time you disagreed with a teammate's technical decision. How did you handle it?")
                .idealAnswerNotes("STAR method, situation, task, action, result, respectful communication, "
                        + "data-driven argument, compromise, focus on outcome not conflict")
                .build());
    }
}
