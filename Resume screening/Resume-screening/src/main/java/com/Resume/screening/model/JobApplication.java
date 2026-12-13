package com.Resume.screening.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "job_applications",
uniqueConstraints = @UniqueConstraint(columnNames = {"job_id", "content_hash"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id")
    private JobPosting job;

    @Column(nullable = false)
    private String candidateName;

    @Column(nullable = false)
    private String candidateEmail;

    private String resumeFileName;
    // SHA-256 of the uploaded file, used to reject the same file uploaded twice for one job
    @Column(name = "content_hash", nullable = false, length = 64)
    private String contentHash;

    // Resume text with contact details and personal-detail lines removed. This is the only
    // version of the resume text that is stored or sent to the AI.
    @Column(name = "redacted_text", nullable = false, columnDefinition = "TEXT")
    private String redactedText;

    // Copied from the latest screening so lists can be sorted by score
    private Integer latestScore;

    @Enumerated(EnumType.STRING)
    private Recommendation latestRecommendation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ReviewDecision reviewDecision = ReviewDecision.PENDING;

    @Column(length = 500)
    private String reviewNote;

    private String reviewedBy;

    private LocalDateTime reviewedAt;

    private String createdBy;

    private LocalDateTime createdAt;
}
