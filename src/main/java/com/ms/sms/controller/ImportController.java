package com.ms.sms.controller;

import com.ms.sms.entity.ImportJob;
import com.ms.sms.repository.ImportJobRepository;
import com.ms.sms.service.ImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/imports")
public class ImportController {
    private final ImportService importService;
    private final ImportJobRepository importJobRepository;

    public ImportController(ImportService is, ImportJobRepository ijr) {
        this.importService = is;
        this.importJobRepository = ijr;
    }

    @PostMapping("/csv")
    public ResponseEntity<ImportJob> upload(@RequestParam MultipartFile file) {
        ImportJob job = importService.createJob(file.getOriginalFilename());
        importService.processCsv(job.getId(), file);
        return ResponseEntity.accepted().body(job);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ImportJob> status(@PathVariable Long id) {
        return
                importJobRepository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
