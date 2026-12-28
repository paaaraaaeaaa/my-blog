package com.wanted.lms.enrollment.presentation;

import com.wanted.lms.enrollment.application.usecase.EnrollmentCommandUseCase;
import com.wanted.lms.enrollment.application.usecase.EnrollmentQueryUseCase;
import com.wanted.lms.enrollment.application.usecase.EnrollmentView;
import com.wanted.lms.enrollment.presentation.request.ApplyEnrollmentRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/* comment.
 *   [Adapter (들어오는 쪽)] HTTP 의 말(Request, 상태 코드)을 UseCase 의 말(Command)로 바꾼다.
 *   Controller 가 아는 것 : UseCase 인터페이스, Request / Command / View. (서비스 구현, 도메인, JPA 는 모른다.)
 *  */
@RestController
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentCommandUseCase enrollmentCommandUseCase;
    private final EnrollmentQueryUseCase enrollmentQueryUseCase;

    /* [CUD 1] 수강 신청하기 -> 201 Created { enrollmentId } */
    @PostMapping("/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplyEnrollmentResponse apply(@Valid @RequestBody ApplyEnrollmentRequest request) {
        Long enrollmentId = enrollmentCommandUseCase.apply(request.toCommand());
        return new ApplyEnrollmentResponse(enrollmentId);
    }

    /* [조회 2] 내 수강 목록 */
    @GetMapping("/enrollments")
    public List<EnrollmentView> enrollments(@RequestParam Long studentId) {
        return enrollmentQueryUseCase.findEnrollmentsByStudent(studentId);
    }

    public record ApplyEnrollmentResponse(Long enrollmentId) {
    }
}
