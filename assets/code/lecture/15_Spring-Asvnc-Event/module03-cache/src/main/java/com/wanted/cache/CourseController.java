package com.wanted.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/* comment.
 *   응답 시간은 컨트롤러에서 잰다.
 *   - 캐시 적중이면 프록시가 서비스 메서드를 실행하지 않고 바로 값을 돌려준다.
 *     서비스 메서드 안에서 시간을 재면 캐시 적중일 때는 아무것도 찍히지 않는다.
 *   - 그래서 프록시 바깥(컨트롤러)에서 "서비스 호출 전체"의 시간을 잰다.
 *  */
@Slf4j
@RestController
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    // 수강 가능한 코스 전체 조회 API
    @GetMapping
    public List<CourseDTO> availableCourses() {
        return measure("수강 가능 강좌 목록", courseService::findAvailableCourses);
    }

    // 코스 상세 조회 API
    @GetMapping("/{courseId}")
    public CourseDTO course(@PathVariable Long courseId) {
        return measure("강좌 " + courseId, () -> courseService.findCourse(courseId));
    }

    @PatchMapping("/{courseId}/price")
    public CourseDTO changePrice(@PathVariable Long courseId, @RequestParam int price) {
        return courseService.changePrice(courseId, price);
    }

    /* comment.
     *   캐시 미스와 캐시 적중의 시간 비교 : 목록 캐시를 비우고 같은 조회를 두 번 실행한다.
     *   StopWatch : 스프링이 제공하는 시간 측정 도구. 작업(task)마다 걸린 시간과 비율을 표로 보여준다.
     *  */
    @GetMapping("/compare")
    public String compare() {
        courseService.clearAvailableCourses();

        StopWatch stopWatch = new StopWatch("수강 가능 강좌 목록");
        stopWatch.start("1회차 - 캐시 미스 (DB 조회)");
        courseService.findAvailableCourses();
        stopWatch.stop();
        stopWatch.start("2회차 - 캐시 적중");
        courseService.findAvailableCourses();
        stopWatch.stop();

        double miss = stopWatch.getTaskInfo()[0].getTime(TimeUnit.MILLISECONDS);
        double hit = stopWatch.getTaskInfo()[1].getTime(TimeUnit.MILLISECONDS);
        String result = String.format("캐시 미스 %.3f ms -> 캐시 적중 %.3f ms : %.2f%% 감소 (%.0f배 빠름)",
                miss, hit, (miss - hit) / miss * 100, miss / hit);

        log.info("\n{}", stopWatch.prettyPrint(TimeUnit.MILLISECONDS));
        log.info("[비교] {}", result);
        return result;
    }

    private <T> T measure(String name, Supplier<T> call) {
        long start = System.nanoTime();
        T result = call.get();
        log.info("[응답 시간] {} : {} ms", name, String.format("%.3f", (System.nanoTime() - start) / 1_000_000.0));
        return result;
    }
}
