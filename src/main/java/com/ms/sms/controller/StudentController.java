package com.ms.sms.controller;

import com.ms.sms.entity.Student;
import com.ms.sms.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/students")
@Validated
public class StudentController {
    private final StudentRepository studentRepository;

    public StudentController(StudentRepository sr) {
        this.studentRepository =
                sr;
    }

    @GetMapping
    public Page<Student> list(Pageable pageable) {
        return
                studentRepository.findAll(pageable);
    }

    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody Student s) {
        Student saved = studentRepository.save(s);
        return ResponseEntity.created(URI.create("/api/students/" +
                saved.getId())).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> get(@PathVariable Long id) {
        return studentRepository.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> update(@PathVariable Long id, @Valid
    @RequestBody Student s) {
        return studentRepository.findById(id).map(existing -> {
            existing.setFirstName(s.getFirstName());
            existing.setLastName(s.getLastName());
            existing.setEmail(s.getEmail());
            studentRepository.save(existing);
            return
                    ResponseEntity.ok(existing);
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!studentRepository.existsById(id)) return
                ResponseEntity.notFound().build();
        studentRepository.deleteById(id);
        return
                ResponseEntity.noContent().build();
    }
}
