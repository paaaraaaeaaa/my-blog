package com.wanted.lms;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/* comment.
 *   "의존은 안쪽으로만", "다른 컨텍스트는 공개한 문으로만" 을 테스트가 지킨다. DB 와 Spring 없이 돈다.
 *   일부러 깨 보기
 *     계층     : Course 에 @Entity 를 붙인다.
 *     컨텍스트 : EnrollmentCommandService 에서 강좌의 CourseRepository 를 주입받는다.
 *  */
@AnalyzeClasses(packages = "com.wanted.lms", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule 도메인은_바깥_계층을_모른다 = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("..application..", "..infrastructure..", "..presentation..");

    @ArchTest
    static final ArchRule 도메인은_Spring_과_JPA_를_모른다 = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("org.springframework..", "jakarta.persistence..");

    @ArchTest
    static final ArchRule 애플리케이션은_어댑터와_JPA_를_모른다 = noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..", "..presentation..", "jakarta.persistence..");

    @ArchTest
    static final ArchRule 컨트롤러는_도메인_모델과_저장소를_모른다 = noClasses()
            .that().resideInAPackage("..presentation..")
            .should().dependOnClassesThat().resideInAnyPackage("..domain.model..", "..domain.repository..", "..infrastructure..");

    // ===== 컨텍스트 사이 =====

    @ArchTest
    static final ArchRule 강좌는_다른_컨텍스트를_모른다 = noClasses()
            .that().resideInAPackage("..course..")
            .should().dependOnClassesThat().resideInAnyPackage("..enrollment..", "..payment..");

    @ArchTest
    static final ArchRule 수강의_안쪽은_다른_컨텍스트를_모른다 = noClasses()
            .that().resideInAnyPackage("..enrollment.domain..", "..enrollment.application..")
            .should().dependOnClassesThat().resideInAnyPackage("..course..", "..payment..");

    @ArchTest
    static final ArchRule 결제의_안쪽은_다른_컨텍스트를_모른다 = noClasses()
            .that().resideInAnyPackage("..payment.domain..", "..payment.application..")
            .should().dependOnClassesThat().resideInAnyPackage("..course..", "..enrollment..");

    @ArchTest
    static final ArchRule 수강은_강좌의_공개_UseCase_만_안다 = noClasses()
            .that().resideInAPackage("..enrollment..")
            .should().dependOnClassesThat(resideInAPackage("..course..").and(not(resideInAPackage("..course.application.usecase.."))));

    @ArchTest
    static final ArchRule 수강은_결제의_이벤트만_안다 = noClasses()
            .that().resideInAPackage("..enrollment..")
            .should().dependOnClassesThat(resideInAPackage("..payment..").and(not(resideInAPackage("..payment.domain.event.."))));

    @ArchTest
    static final ArchRule 결제는_수강의_공개_UseCase_만_안다 = noClasses()
            .that().resideInAPackage("..payment..")
            .should().dependOnClassesThat(resideInAnyPackage("..course..", "..enrollment..").and(not(resideInAPackage("..enrollment.application.usecase.."))));
}
