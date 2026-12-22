package com.wanted.lms.enrollment;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public Enrollment apply(@RequestParam Long courseId, @RequestParam String studentName) {
        return enrollmentService.apply(courseId, studentName);
    }
}
