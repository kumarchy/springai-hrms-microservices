package com.Resume.screening.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "job_postings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobPosting {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String title;

    private String department;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "job_required_skills",
    joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "skills", nullable = false)
    @Builder.Default
    private Set<String> requiredSkills = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "job_nice_to_have_skills",
    joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "skill", nullable = false)
    @Builder.Default
    private Set<String> niceToHaveSkills = new LinkedHashSet<>();

    @Column(nullable = false)
    private int minYearsExperience;

    private String educationRequirement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private JobStatus status = JobStatus.OPEN;

    private String createdBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
