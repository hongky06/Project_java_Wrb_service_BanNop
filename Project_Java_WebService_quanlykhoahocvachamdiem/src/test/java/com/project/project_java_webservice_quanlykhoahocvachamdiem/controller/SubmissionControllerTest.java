package com.project.project_java_webservice_quanlykhoahocvachamdiem.controller;

import com.project.project_java_webservice_quanlykhoahocvachamdiem.entity.Submission;
import com.project.project_java_webservice_quanlykhoahocvachamdiem.service.SubmissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SubmissionControllerTest {

    @Mock
    private SubmissionService submissionService;

    @InjectMocks
    private SubmissionController submissionController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // UT-06: Kiểm tra API endpoint nộp bài trả về mã trạng thái HTTP 200 OK
    @Test
    void testSubmit_ControllerSuccess() {
        Submission sub = new Submission();
        when(submissionService.submitAssignment(any(Submission.class))).thenReturn(sub);

        ResponseEntity<Submission> response = submissionController.submit(sub);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
    }

    // UT-07: Kiểm tra API endpoint chấm điểm phản hồi đúng điểm số và HTTP 200 OK
    @Test
    void testGrade_ControllerSuccess() {
        Submission sub = new Submission();
        sub.setScore(10.0);
        when(submissionService.gradeSubmission(1L, 10.0, "Excellent")).thenReturn(sub);

        ResponseEntity<Submission> response = submissionController.grade(1L, 10.0, "Excellent");

        assertEquals(200, response.getStatusCode().value());
        assertEquals(10.0, response.getBody().getScore());
    }

    // UT-08: Đảm bảo Controller truyền đúng dữ liệu xuống tầng Service khi học viên nộp bài
    @Test
    void testSubmit_VerifyServiceCall() {
        Submission sub = new Submission();
        submissionController.submit(sub);

        verify(submissionService, times(1)).submitAssignment(sub);
    }

    // UT-09: Đảm bảo Controller truyền đúng tham số chấm điểm xuống tầng Service xử lý
    @Test
    void testGrade_VerifyServiceCall() {
        submissionController.grade(2L, 7.5, "Pass");

        verify(submissionService, times(1)).gradeSubmission(2L, 7.5, "Pass");
    }

    // UT-10: Kiểm tra phản hồi từ API Controller không được phép trống rỗng rác dữ liệu
    @Test
    void testController_NonNullResponse() {
        Submission sub = new Submission();
        when(submissionService.submitAssignment(any(Submission.class))).thenReturn(sub);

        assertNotNull(submissionController.submit(sub));
    }
}