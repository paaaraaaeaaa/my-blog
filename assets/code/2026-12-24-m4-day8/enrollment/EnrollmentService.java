package com.wanted.lms.enrollment;

import com.wanted.lms.course.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/* comment.
*   @Slf4j : log 기능을 사용하기 위한 라이브러리 어노테이션
*           해당 어노테이션이 없으면 log 사용 시 컴파일 에러가 발생한다.
* */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;

    /* 수강 신청하기 -> [정원 확인] -> 수강 신청됨 */
    @Transactional
    public Enrollment apply(Long courseId, String studentName) {
        courseRepository.findForUpdateByCourseId(courseId).orElseThrow().reserveSeat();  // 강좌 행을 잠그고 정원을 확인한다. (동시 신청)
        Enrollment enrollment = enrollmentRepository.save(new Enrollment(courseId, studentName));
        // [로그 설계 ② key] 값은 문장이 아니라 필드(key)로 남긴다.
        //   문장 : "수강 신청됨 - enrollmentId=12"  -> 숫자를 꺼내려면 정규식이 필요하고, 문장을 고치면 쿼리가 깨진다.
        //   필드 : {"event":"수강 신청됨","enrollmentId":12,"courseId":7} -> | json | event="수강 신청됨" 으로 바로 거르고 센다.
        //   key 이름은 모든 로그에서 같게 쓴다. (courseId 는 강좌 조회됨 · 결제에서도 courseId) 그래야 쿼리 하나로 조회 -> 신청 -> 결제를 잇는다.
        // TODO 4. 값을 로그 JSON 의 필드로 붙인다. (log.atInfo().addKeyValue : event = "수강 신청됨", enrollmentId, courseId)
//        log.info("[수강] 수강 신청됨 - enrollmentId={}", enrollment.getEnrollmentId());
        log.atInfo().addKeyValue("event", "수강 신청 됨")
                .addKeyValue("enrollmentId", enrollment.getEnrollmentId())
                .addKeyValue("courseId", enrollment.getCourseId())
                .log("[수강] 수강 신청됨 - enrollmentId={}", enrollment.getEnrollmentId());
        return enrollment;
    }
}
