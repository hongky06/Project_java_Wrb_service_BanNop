package com.project.project_java_webservice_quanlykhoahocvachamdiem.service;

import com.project.project_java_webservice_quanlykhoahocvachamdiem.entity.Course;
import com.project.project_java_webservice_quanlykhoahocvachamdiem.entity.Submission;
import com.project.project_java_webservice_quanlykhoahocvachamdiem.entity.User;
import com.project.project_java_webservice_quanlykhoahocvachamdiem.repository.SubmissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SubmissionServiceTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @InjectMocks
    private SubmissionService submissionService;

    @BeforeEach
    void setUp() {
        // Khởi tạo Mockito giả lập môi trường độc lập không cần database thật
        MockitoAnnotations.openMocks(this);
    }

    // UT-01: Kiểm tra nộp bài thành công với Link GitHub (FR-07)
    @Test
    void testSubmitAssignment_SuccessWithGithubUrl() {
        Submission submission = new Submission();
        submission.setGithubUrl("https://github.com/dohon/project-java");

        when(submissionRepository.save(any(Submission.class))).thenReturn(submission);

        Submission result = submissionService.submitAssignment(submission);

        assertNotNull(result);
        assertEquals("https://github.com/dohon/project-java", result.getGithubUrl());
        verify(submissionRepository, times(1)).save(submission);
    }

    // UT-02: Kiểm tra nộp bài thành công với File báo cáo (FR-07)
    @Test
    void testSubmitAssignment_SuccessWithReportUrl() {
        Submission submission = new Submission();
        submission.setReportUrl("https://storage.com/report.pdf");

        when(submissionRepository.save(any(Submission.class))).thenReturn(submission);

        Submission result = submissionService.submitAssignment(submission);

        assertNotNull(result);
        assertEquals("https://storage.com/report.pdf", result.getReportUrl());
    }

    // UT-03: Kiểm tra giảng viên chấm điểm & để lại feedback thành công (FR-08)
    @Test
    void testGradeSubmission_Success() {
        Submission mockSubmission = new Submission();
        mockSubmission.setId(1L);
        mockSubmission.setScore(0.0);

        when(submissionRepository.findById(1L)).thenReturn(Optional.of(mockSubmission));
        when(submissionRepository.save(any(Submission.class))).thenReturn(mockSubmission);

        Submission result = submissionService.gradeSubmission(1L, 9.5, "Cấu trúc tốt!");

        assertNotNull(result);
        assertEquals(9.5, result.getScore());
        assertEquals("Cấu trúc tốt!", result.getFeedback());
        verify(submissionRepository, times(1)).findById(1L);
    }

    // UT-04: Kiểm tra chấm điểm thất bại khi không tồn tại ID bài nộp (FR-08 boundary)
    @Test
    void testGradeSubmission_ThrowsExceptionWhenNotFound() {
        when(submissionRepository.findById(999L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            submissionService.gradeSubmission(999L, 8.0, "Good");
        });

        assertEquals("Không tìm thấy bài nộp", exception.getMessage());
        verify(submissionRepository, never()).save(any(Submission.class));
    }

    // UT-05: Kiểm tra ràng buộc dữ liệu chính xác giữa Học viên và Khóa học trên bài nộp
    @Test
    void testSubmissionBinding_StudentAndCourse() {
        User mockStudent = new User();
        mockStudent.setUsername("ky_hoc_vien");

        Course mockCourse = new Course();
        mockCourse.setId(10L);

        Submission submission = new Submission();
        submission.setStudent(mockStudent);
        submission.setCourse(mockCourse);

        when(submissionRepository.save(any(Submission.class))).thenReturn(submission);

        Submission result = submissionService.submitAssignment(submission);

        assertNotNull(result.getStudent());
        assertNotNull(result.getCourse());
        assertEquals("ky_hoc_vien", result.getStudent().getUsername());
        assertEquals(10L, result.getCourse().getId());
    }
}