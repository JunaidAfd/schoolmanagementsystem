package com.ms.sms.controller;

import com.ms.sms.entity.Enrollment;
import com.ms.sms.service.EnrollmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService es) {
        this.enrollmentService= es;
    }

    @PostMapping("/enroll")
    public ResponseEntity<Enrollment> enroll(@RequestParam Long studentId,
                                             @RequestParam Long courseId) {
        Enrollment e = enrollmentService.enroll(studentId, courseId);
        return ResponseEntity.ok(e);
    }

    @PostMapping("/grade")
    public ResponseEntity<Enrollment> grade(@RequestParam Long studentId,
                                            @RequestParam Long courseId, @RequestParam String grade) {
        Enrollment e = enrollmentService.recordGrade(studentId, courseId, grade);
        return ResponseEntity.ok(e);
    }

    @GetMapping("/student/{studentId}/gpa")
    public ResponseEntity<Double> gpa(@PathVariable Long studentId) {
        double gpa = enrollmentService.computeGPA(studentId);
        return ResponseEntity.ok(gpa);
    }
}
