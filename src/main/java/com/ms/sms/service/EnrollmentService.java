package com.ms.sms.service;

import com.ms.sms.entity.Course;
import com.ms.sms.entity.Enrollment;
import com.ms.sms.entity.Student;
import com.ms.sms.repository.CourseRepository;
import com.ms.sms.repository.EnrollmentRepository;
import com.ms.sms.repository.StudentRepository;
import com.ms.sms.util.GradeUtils;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(EnrollmentRepository er, StudentRepository sr,
                             CourseRepository cr) {
        this.enrollmentRepository = er;
        this.studentRepository = sr;
        this.courseRepository = cr;
    }

    @Transactional
    public Enrollment enroll(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new
                        ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new
                        ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        if (enrollmentRepository.findByStudentIdAndCourseId(studentId,
                courseId).isPresent())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student already enrolled");
        long enrolledCount = enrollmentRepository.countByCourseIdAndStatus(courseId,
                Enrollment.Status.ENROLLED);
        if (enrolledCount >= course.getCapacity())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Course capacity reached");

        for (Course prereq : course.getPrerequisites()) {
            boolean hasCompleted =
                    enrollmentRepository.findByStudentIdAndCourseId(studentId, prereq.getId())
                            .map(e -> e.getStatus() ==
                                    Enrollment.Status.COMPLETED).orElse(false);
            if (!hasCompleted)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Missing prerequisite: " + prereq.getCode());
        }
        Enrollment e = new Enrollment();
        e.setStudent(student);
        e.setCourse(course);
        e.setStatus(Enrollment.Status.ENROLLED);
        Enrollment saved = enrollmentRepository.save(e);
        return saved;
    }

    @Transactional
    public Enrollment recordGrade(Long studentId, Long courseId, String grade) {
        Enrollment enrollment =
                enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId)
                        .orElseThrow(() -> new
                                ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment not found"));
        if (enrollment.getStatus() == Enrollment.Status.COMPLETED)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course already completed; grade locked ");
        double points = GradeUtils.gradeToPoint(grade);
        enrollment.setGrade(grade);
        enrollment.setStatus(Enrollment.Status.COMPLETED);
        return enrollmentRepository.save(enrollment);
    }

    public double computeGPA(Long studentId) {
        List<Enrollment> list = enrollmentRepository.findByStudentId(studentId);
        if (list.isEmpty()) return 0.0;
        double total = 0;
        int count = 0;
        for (Enrollment e : list) {
            if (e.getGrade() == null) continue;
            total += GradeUtils.gradeToPoint(e.getGrade());
            count++;
        }
        return count == 0 ? 0.0 : (total / count);
    }
}
