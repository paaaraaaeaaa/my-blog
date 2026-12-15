package com.wanted.module01restapi.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.Map;

// 해당 클래스는 공통 응답 템플릿이다.
// 여러 명의 개발자가 API 를 개발할 때 하나의 표준 응답 클래스를 통해서 응답할 수 있게 한다.
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@Schema(description = "API 공통 응답 형식")
public class ResponseMessage {

    @Schema(description = "HTTP 상태 코드", example = "200")
    private int httpStatus;
    @Schema(description = "처리 결과 메시지", example = "예매 조회 성공")
    private String message;
    @Schema(description = "응답 데이터. API에 따라 reservations 또는 reservation 키를 포함합니다.")
    private Map<String, Object> data;
}
