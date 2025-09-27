package com.ms.sms.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;


@Getter
@Setter
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"student_id","course_id"}))
public class Enrollment {
    public enum Status {ENROLLED, COMPLETED, DROPPED}

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Student student;

    @ManyToOne(optional = false)
    private Course course;

    @Enumerated(EnumType.STRING)
    private Status status = Status.ENROLLED;

    private String grade;

    private LocalDate enrolledAt = LocalDate.now();
}
