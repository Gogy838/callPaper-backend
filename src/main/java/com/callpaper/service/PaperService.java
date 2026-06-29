package com.callpaper.service;

import com.callpaper.dto.ExamPaperDTO;
import com.callpaper.model.ExamPaper;
import com.callpaper.repository.ExamPaperRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaperService {

    private final ExamPaperRepository repository;
    private final Path fileStorageLocation;

    @Autowired
    public PaperService(ExamPaperRepository repository, @Value("${file.upload-dir:uploads}") String uploadDir) {
        this.repository = repository;
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    public List<ExamPaperDTO> searchPapers(String subject, Integer year, Integer term) {
        List<ExamPaper> papers;

        if (subject != null && year != null && term != null) {
            papers = repository.findBySubjectIgnoreCaseAndYearAndTerm(subject, year, term);
        } else if (subject != null && year != null) {
            papers = repository.findBySubjectIgnoreCaseAndYear(subject, year);
        } else if (subject != null && term != null) {
            papers = repository.findBySubjectIgnoreCaseAndTerm(subject, term);
        } else if (year != null && term != null) {
            papers = repository.findByYearAndTerm(year, term);
        } else if (subject != null) {
            papers = repository.findBySubjectIgnoreCase(subject);
        } else if (year != null) {
            papers = repository.findByYear(year);
        } else if (term != null) {
            papers = repository.findByTerm(term);
        } else {
            papers = repository.findAll();
        }

        return papers.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public ExamPaperDTO uploadPaper(String subject, Integer year, Integer term, String grade, String title, String description, MultipartFile file) {
        String fileName = StringUtils.cleanPath(file.getOriginalFilename());

        try {
            if (fileName.contains("..")) {
                throw new RuntimeException("Sorry! Filename contains invalid path sequence " + fileName);
            }

            // Copy file to the target location (Replacing existing file with the same name)
            Path targetLocation = this.fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            ExamPaper paper = new ExamPaper();
            paper.setSubject(subject);
            paper.setYear(year);
            paper.setTerm(term);
            paper.setGrade(grade);
            paper.setTitle(title);
            paper.setDescription(description);
            paper.setFileName(fileName);
            paper.setFilePath(targetLocation.toString());

            ExamPaper savedPaper = repository.save(paper);
            return convertToDTO(savedPaper);

        } catch (IOException ex) {
            throw new RuntimeException("Could not store file " + fileName + ". Please try again!", ex);
        }
    }

    public ExamPaperDTO updatePaperMetadata(Long id, ExamPaperDTO updateData) {
        ExamPaper paper = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paper not found with id " + id));
        
        if (updateData.getSubject() != null) paper.setSubject(updateData.getSubject());
        if (updateData.getYear() != null) paper.setYear(updateData.getYear());
        if (updateData.getTerm() != null) paper.setTerm(updateData.getTerm());
        if (updateData.getGrade() != null) paper.setGrade(updateData.getGrade());
        if (updateData.getTitle() != null) paper.setTitle(updateData.getTitle());
        if (updateData.getDescription() != null) paper.setDescription(updateData.getDescription());
        
        ExamPaper updatedPaper = repository.save(paper);
        return convertToDTO(updatedPaper);
    }

    public Path getFilePath(Long id) {
        ExamPaper paper = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paper not found with id " + id));
        return this.fileStorageLocation.resolve(paper.getFileName()).normalize();
    }
    
    public void deletePaper(Long id) {
        ExamPaper paper = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paper not found with id " + id));
                
        try {
            Path filePath = this.fileStorageLocation.resolve(paper.getFileName()).normalize();
            Files.deleteIfExists(filePath);
            repository.delete(paper);
        } catch (IOException ex) {
            throw new RuntimeException("Could not delete file for paper " + id, ex);
        }
    }

    public List<String> getSubjects() {
        return repository.findDistinctSubjects();
    }

    public List<Integer> getYears() {
        return repository.findDistinctYears();
    }
    
    public List<String> getGrades() {
        return repository.findDistinctGrades();
    }

    private ExamPaperDTO convertToDTO(ExamPaper paper) {
        String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/papers/")
                .path(paper.getId().toString())
                .path("/download")
                .toUriString();

        ExamPaperDTO dto = new ExamPaperDTO();
        dto.setId(paper.getId());
        dto.setSubject(paper.getSubject());
        dto.setYear(paper.getYear());
        dto.setTerm(paper.getTerm());
        dto.setGrade(paper.getGrade());
        dto.setTitle(paper.getTitle());
        dto.setDescription(paper.getDescription());
        dto.setFileName(paper.getFileName());
        dto.setUploadedAt(paper.getUploadedAt().toString());
        dto.setDownloadUrl(fileDownloadUri);
        return dto;
    }
}
