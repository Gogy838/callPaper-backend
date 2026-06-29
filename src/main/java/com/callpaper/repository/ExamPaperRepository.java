package com.callpaper.repository;

import com.callpaper.model.ExamPaper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamPaperRepository extends JpaRepository<ExamPaper, Long> {

    List<ExamPaper> findBySubjectIgnoreCaseAndYearAndTerm(String subject, Integer year, Integer term);

    List<ExamPaper> findBySubjectIgnoreCaseAndYear(String subject, Integer year);

    List<ExamPaper> findBySubjectIgnoreCaseAndTerm(String subject, Integer term);

    List<ExamPaper> findByYearAndTerm(Integer year, Integer term);

    List<ExamPaper> findBySubjectIgnoreCase(String subject);

    List<ExamPaper> findByYear(Integer year);

    List<ExamPaper> findByTerm(Integer term);

    @Query("SELECT DISTINCT e.subject FROM ExamPaper e ORDER BY e.subject")
    List<String> findDistinctSubjects();

    @Query("SELECT DISTINCT e.year FROM ExamPaper e ORDER BY e.year DESC")
    List<Integer> findDistinctYears();

    @Query("SELECT DISTINCT e.grade FROM ExamPaper e ORDER BY e.grade")
    List<String> findDistinctGrades();
}
