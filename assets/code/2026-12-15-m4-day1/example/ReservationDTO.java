// [예시 코드] 수업 코드가 아니라 오늘 확인용으로 바꿔 본 DTO다. no를 int에서 Integer로 한 줄만 바꾸면 POST·PUT이 400 없이 동작한다.
// ResponseController는 그대로 두었다. (Integer == int 비교는 자동 언박싱이라 그대로 컴파일된다)
package com.wanted.module01restapi.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

// 예약 관련 데이터를 담는 DTO 클래스
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@Schema(description = "예매 정보를 표현하는 객체")
public class ReservationDTO {

    @Schema(description = "예매 번호", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer no;
    @Schema(description = "좌석 번호", example = "A-1", requiredMode = Schema.RequiredMode.REQUIRED)
    private String seat;
    @Schema(description = "예매자 이름", example = "김서연", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    @Schema(description = "비회원 예매 확인용 비밀번호", example = "1111", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String pwd;                 // 비회원 에매 확인용 PWD
    @Schema(description = "예매 시각", example = "2026-12-14T20:00:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime reservedAt;   // 예매 시각

}
