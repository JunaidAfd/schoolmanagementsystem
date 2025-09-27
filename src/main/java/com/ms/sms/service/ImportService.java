package com.ms.sms.service;

import com.ms.sms.entity.Course;
import com.ms.sms.entity.Enrollment;
import com.ms.sms.entity.ImportJob;
import com.ms.sms.entity.Student;
import com.ms.sms.repository.CourseRepository;
import com.ms.sms.repository.EnrollmentRepository;
import com.ms.sms.repository.ImportJobRepository;
import com.ms.sms.repository.StudentRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ImportService {
    private final ImportJobRepository importJobRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public ImportService(ImportJobRepository ijr, StudentRepository sr,
                         CourseRepository cr, EnrollmentRepository er) {
        this.importJobRepository = ijr;
        this.studentRepository = sr;
        this.courseRepository = cr;
        this.enrollmentRepository = er;
    }

    public ImportJob createJob(String filename) {
        ImportJob job = new ImportJob();
        job.setFilename(filename);
        job.setStatus("PENDING");
        job.setProgress(0);
        return importJobRepository.save(job);
    }

    @Async
    public void processCsv(Long jobId, MultipartFile file) {
        ImportJob job = importJobRepository.findById(jobId).orElseThrow();
        job.setStatus("RUNNING");
        importJobRepository.save(job);
        try (BufferedReader br = new BufferedReader(new
                InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            AtomicInteger row = new AtomicInteger();
// Expect CSV: studentEmail,firstName,lastName,courseCode,grade
            int total = 0; // we don't know total lines; update progress heuristically
            while ((line = br.readLine()) != null) {
                int r = row.incrementAndGet();
                String[] cols = line.split(",");
                if (cols.length < 4) continue;
                String email = cols[0].trim();
                String first = cols[1].trim();
                String last = cols[2].trim();
                String courseCode = cols[3].trim();
                String grade = cols.length >= 5 ? cols[4].trim() : null;
                Student student = studentRepository.findAll().stream()
                        .filter(s ->
                                email.equalsIgnoreCase(s.getEmail())).findFirst().orElse(null);
                if (student == null) {
                    student = new Student();
                    student.setEmail(email);
                    student.setFirstName(first);
                    student.setLastName(last);
                    student = studentRepository.save(student);
                }
                Course course = courseRepository.findAll().stream()
                        .filter(c ->
                                c.getCode().equalsIgnoreCase(courseCode)).findFirst().orElse(null);
                if (course == null) {
                    course = new Course();
                    course.setCode(courseCode);
                    course.setTitle(courseCode + " title");
                    course = courseRepository.save(course);
                }

                Enrollment enrollment =
                        enrollmentRepository.findByStudentIdAndCourseId(student.getId(),
                                course.getId()).orElse(null);
                if (enrollment == null) {
                    enrollment = new Enrollment();
                    enrollment.setStudent(student);
                    enrollment.setCourse(course);
                    enrollment.setStatus(Enrollment.Status.ENROLLED);
                }
                if (grade != null && !grade.isEmpty()) {
                    enrollment.setGrade(grade);
                    enrollment.setStatus(Enrollment.Status.COMPLETED);
                }
                enrollmentRepository.save(enrollment);
                if (r % 10 == 0) {
                    job.setProgress(Math.min(99, r % 100));
                    importJobRepository.save(job);
                }
            }
            job.setProgress(100);
            job.setStatus("COMPLETED");
            importJobRepository.save(job);
        } catch (Exception ex) {
            job.setStatus("FAILED");
            job.setMessage(ex.getMessage());
            importJobRepository.save(job);
        }
    }
}
