package com.callpaper.config;

import com.callpaper.model.ExamPaper;
import com.callpaper.repository.ExamPaperRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner loadData(ExamPaperRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                System.out.println("Seeding demo papers...");

                // Ensure uploads directory exists and create dummy pdfs
                Path uploadPath = Paths.get("uploads");
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                createDummyFile("uploads/math_2023_term1.pdf", "Dummy Math Paper");
                createDummyFile("uploads/science_2023_term1.pdf", "Dummy Science Paper");
                createDummyFile("uploads/history_2022_term2.pdf", "Dummy History Paper");
                createDummyFile("uploads/math_2022_term3.pdf", "Dummy Math Paper");

                List<ExamPaper> papers = Arrays.asList(
                        createExamPaper("Mathematics", 2023, 1, "Grade 10", "Algebra and Geometry Mid-Term", "Covers chapters 1 to 5", "math_2023_term1.pdf", "uploads/math_2023_term1.pdf"),
                        createExamPaper("Science", 2023, 1, "Grade 10", "Physics Basics", "Kinematics and Forces", "science_2023_term1.pdf", "uploads/science_2023_term1.pdf"),
                        createExamPaper("History", 2022, 2, "Grade 11", "World War II", "European Theatre", "history_2022_term2.pdf", "uploads/history_2022_term2.pdf"),
                        createExamPaper("Mathematics", 2022, 3, "Grade 12", "Calculus Final", "Derivatives and Integrals", "math_2022_term3.pdf", "uploads/math_2022_term3.pdf")
                );

                repository.saveAll(papers);
                System.out.println("Demo papers seeded successfully.");
            }
        };
    }

    private void createDummyFile(String path, String content) {
        try {
            File file = new File(path);
            if (!file.exists()) {
                try (FileWriter writer = new FileWriter(file)) {
                    writer.write(content);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private ExamPaper createExamPaper(String subject, Integer year, Integer term, String grade, String title, String description, String fileName, String filePath) {
        ExamPaper paper = new ExamPaper();
        paper.setSubject(subject);
        paper.setYear(year);
        paper.setTerm(term);
        paper.setGrade(grade);
        paper.setTitle(title);
        paper.setDescription(description);
        paper.setFileName(fileName);
        paper.setFilePath(filePath);
        return paper;
    }
}
