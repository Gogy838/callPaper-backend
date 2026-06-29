package com.callpaper.controller;

import com.callpaper.dto.ExamPaperDTO;
import com.callpaper.service.PaperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/papers")
public class PaperController {

    private final PaperService paperService;

    @Autowired
    public PaperController(PaperService paperService) {
        this.paperService = paperService;
    }

    @GetMapping
    public ResponseEntity<List<ExamPaperDTO>> searchPapers(
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer term) {
        
        List<ExamPaperDTO> papers = paperService.searchPapers(subject, year, term);
        return ResponseEntity.ok(papers);
    }

    @PostMapping("/upload")
    public ResponseEntity<ExamPaperDTO> uploadPaper(
            @RequestParam("subject") String subject,
            @RequestParam("year") Integer year,
            @RequestParam("term") Integer term,
            @RequestParam("grade") String grade,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("file") MultipartFile file) {

        ExamPaperDTO paper = paperService.uploadPaper(subject, year, term, grade, title, description, file);
        return ResponseEntity.ok(paper);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadPaper(@PathVariable Long id) {
        try {
            Path filePath = paperService.getFilePath(id);
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() || resource.isReadable()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException ex) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaper(@PathVariable Long id) {
        paperService.deletePaper(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExamPaperDTO> updatePaper(@PathVariable Long id, @RequestBody ExamPaperDTO updateData) {
        ExamPaperDTO updatedPaper = paperService.updatePaperMetadata(id, updateData);
        return ResponseEntity.ok(updatedPaper);
    }

    @GetMapping("/subjects")
    public ResponseEntity<List<String>> getSubjects() {
        return ResponseEntity.ok(paperService.getSubjects());
    }

    @GetMapping("/years")
    public ResponseEntity<List<Integer>> getYears() {
        return ResponseEntity.ok(paperService.getYears());
    }
    
    @GetMapping("/grades")
    public ResponseEntity<List<String>> getGrades() {
        return ResponseEntity.ok(paperService.getGrades());
    }
}
