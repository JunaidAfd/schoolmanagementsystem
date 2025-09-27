package com.ms.sms.controller;

import com.ms.sms.entity.Course;
import com.ms.sms.repository.CourseRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseRepository courseRepository;

    public CourseController(CourseRepository cr) {
        this.courseRepository = cr;
    }

    @GetMapping
    public Page<Course> list(Pageable pageable) {
        return courseRepository.findAll(pageable);
    }

    @PostMapping
    public ResponseEntity<Course> create(@Valid @RequestBody Course c) {
        if (c.getCode() != null && courseRepository.existsByCode(c.getCode()))
            return ResponseEntity.status(409).build();
        Course saved = courseRepository.save(c);
        return ResponseEntity.created(URI.create("/api/courses/" + saved.getId())).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> get(@PathVariable Long id) {
        return
                courseRepository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Course> update(@PathVariable Long id, @Valid
    @RequestBody Course c) {
        return courseRepository.findById(id).map(existing -> {
            existing.setTitle(c.getTitle());
            existing.setCapacity(c.getCapacity());
            courseRepository.save(existing);
            return ResponseEntity.ok(existing);
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!courseRepository.existsById(id)) return
                ResponseEntity.notFound().build();
        courseRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
