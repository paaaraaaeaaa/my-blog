package com.wanted.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/* comment.
 *   보드의 Read Model "수강 가능 강좌 목록" : 수강생이 신청할 강좌를 고를 때 보는 정보 -> 자주 읽고, 가끔 바뀐다.
 *   [DB 조회] 로그와 SQL 로그가 찍히면 캐시 미스(DB 조회), 찍히지 않으면 캐시 적중이다.
 *   조회 메서드는 slowQuery() 로 1초씩 기다린다. 컨트롤러의 [응답 시간] 로그로 캐시 적용 전과 후의 시간을 비교한다.
 *  */
@Slf4j
@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;

    /* comment.
     *   @Cacheable("캐시 이름")
     *   - 캐시에 값이 있으면 메서드를 실행하지 않고 캐시의 값을 돌려준다.
     *   - 없으면 메서드를 실행하고 결과를 캐시에 저장한다.
     *   - 파라미터가 없으면 키는 SimpleKey.EMPTY 하나뿐이다.
     *  ------------------------------------------------- (이 밑의 주석 내용은 중요함. 이 괄호 안의 주석만 코드에서 제외하고 블로그로만 강조 내용으로 추가 바람.)
     *  캐시는 무작위로 적용하는 것이 아닌, 시스템 요구사항에 맞추어 캐시 적용 대상 후보를 선정하는 것이 중요하다.
     *  LMS 도메인 프로젝트라면, client 는 강의를 수강하기 위해 course 조회를 많이 할 것이다.
     *  */
    // TODO 2. 결과를 "availableCourses" 캐시에 저장한다.
    @Transactional(readOnly = true)
    // availableCourses : 캐시 저장소의 key
    // 해당 메서드의 실행 결과 데이터 : 캐시 저장소의 value
    @Cacheable("availableCourses")
    public List<CourseDTO> findAvailableCourses() {
        log.info("[DB 조회] 수강 가능 강좌 목록");
        slowQuery();    // 의도적인 네트워크 지연 (왜? 했는지 블로그에 작성하기, 실제 블로그에는 코드에 괄호 포함ㄴㄴ)
        return courseRepository.findAvailableCourses().stream().map(CourseDTO::from).toList();
    }

    /* key : 파라미터로 캐시 키를 정한다. 강좌마다 따로 저장된다. ("course" 캐시의 1, 2, 3 ...) */
    /* comment.
    *   해당 API 는 공간적 지역성을 고려한 캐시 설계를 진행.
    *   사용자는 요청 흐름을 예측.
    *   ex) 인기 게시글 top 10 -> 인기 게시글 상세 조회
    *   단순 인기 게시글만 캐싱해두는 것이 아닌, 인기 게시글 상세도 캐싱을 적용 시켜둔다.
    * */
    // TODO 3. 결과를 "course" 캐시에 courseId 를 키로 저장한다.
    @Transactional(readOnly = true)
    @Cacheable(value = "course", key = "#courseId") // #? Spring 의 단축 표헌법으로, 블로그에 기술 시 더 내용 찾아서 기술 바람. 이 주석은 코드에서 제외.
    public CourseDTO findCourse(Long courseId) {
        log.info("[DB 조회] 강좌 - courseId={}", courseId);
        slowQuery();
        return CourseDTO.from(courseRepository.findById(courseId).orElseThrow());
    }

    /* comment.
     *   강좌 수정하기 -> 강좌 수정됨 : 캐시에 남은 옛날 값을 처리해야 한다.
     *   - @CachePut   : 메서드를 항상 실행하고, 그 결과로 캐시를 덮어쓴다. (이 강좌의 상세 캐시를 새 값으로)
     *   - @CacheEvict : 캐시를 지운다. allEntries = true 면 그 캐시의 모든 키를 지운다. (목록 캐시는 다음 조회 때 다시 채운다.)
     *   - @Caching    : 여러 캐시 어노테이션을 한 메서드에 함께 붙일 때 사용한다.
     *  -----------
     *  위 2개의 API 는 조회 시점의 캐싱 관련 된 API 이다.
     *  캐시는 적요앟는 것도 중요하지만, 가장 신경써야 하는 부분은 어느 시점에 캐시를 갱신 / 파기 할 것인지가 가장 중요한 부분이다.
     *  해당 프로젝트에서는 course 작성자가 course 관련 데이터를 수정(PATCH, PUT) 할 때 캐시를 갱신 / 파기 할 것이다.
     *  */
    @Transactional
    // TODO 4. "course" 캐시의 이 강좌는 새 값으로 덮어쓰고, "availableCourses" 캐시는 모두 지운다.
    @Caching(
            // 해당 메서드가 실행되면 courseId 를 바탕으로 캐시를 PUT(갱신)
            put = @CachePut(value = "course", key = "#courseId"),
            // 해당 메서드가 실행되면 availableCourses 관련 캐시 저장소의 값들을 전체 삭제
            evict = @CacheEvict(value = "availableCourses", allEntries = true)
    )
    public CourseDTO changePrice(Long courseId, int price) {
        Course course = courseRepository.findById(courseId).orElseThrow();
        course.changePrice(price);
        log.info("[강좌] 강좌 수정됨 - courseId={}, price={}", courseId, price);
        return CourseDTO.from(course);
    }

    /* /courses/compare 에서 캐시 미스부터 측정하려고 목록 캐시를 비운다. */
    @CacheEvict(value = "availableCourses", allEntries = true)
    public void clearAvailableCourses() {
    }

    /* comment.
     *   실습 DB 는 데이터가 몇 건 없어서 몇 ms 만에 조회가 끝난다.
     *   실무의 무거운 쿼리(여러 테이블 조인, 집계, 외부 API 호출)를 흉내 내려고 1초 기다린다.
     *  */
    private void slowQuery() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
