package com.wanted.module01restapi.response;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.CharSet;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/entity")
@Tag(name = "예매 도메인 API", description = "예매 관련 CRUD API 모음")       // swagger 볼 때 편함!!!!!
public class ResponseController {

    // DB 역할을 하는 필드
    // 아직 DB 가 없어도 API 는 먼저 만들 수 있다.
    private List<ReservationDTO> reservations;

    public ResponseController() {
        this.reservations = new ArrayList<>();
        // 샘플 데이터 : 20시 정각 티켓 오픈 — 앞줄 좌석은 몇 초 만에 팔렸다.
        reservations.add(new ReservationDTO(1, "A-1", "김다온", "1111", LocalDateTime.of(2026, 12, 14, 20, 0, 0)));
        reservations.add(new ReservationDTO(2, "A-2", "이도윤", "2222", LocalDateTime.of(2026, 12, 14, 20, 0, 0)));
        reservations.add(new ReservationDTO(3, "A-5", "박서연", "3333", LocalDateTime.of(2026, 12, 14, 20, 0, 1)));
        reservations.add(new ReservationDTO(4, "B-4", "최하준", "4444", LocalDateTime.of(2026, 12, 14, 20, 0, 3)));
    }

    /*   REST 설계 규칙 : URI 는 '무엇을(자원, 명사)', HTTP 메서드는 '어떻게(행위, 동사)'
     *   - /getReservation, /doReserve, /cancelReservation 처럼 URI 에 동사를 넣지 않는다.
     *   | 하고 싶은 일 | 메서드  | URI                        | 성공 시                 | 실패 시
     *   | 예매 목록     | GET    | /entity/reservations       | 200 OK                  |
     *   | 예매 상세     | GET    | /entity/reservations/{no}  | 200 OK                  | 404 Not Found
     *   | 예매하기      | POST   | /entity/reservations       | 201 Created + Location  | 409 Conflict (이미 팔린 좌석)
     *   | 좌석 변경     | PUT    | /entity/reservations/{no}  | 200 OK                  | 404 Not Found, 409 Conflict
     *   | 예매 취소     | DELETE | /entity/reservations/{no}  | 204 No Content          | 404 Not Found
     *  */

    /*
     * ResponseEntity 타입이란?
     * Spring에서 Http 응답을 보낼 때 보다 정밀하게
     * 응답을 제어하기 위해 사용되는 클래스이다.
     * 응답 헤더, 상태코드, 응답 바디를 커스텀할 수 있다.
     * */

    // 예매 목록
    @Operation(summary = "예매 목록 전체 조회", description = "모든 예매 내역을 조회한다. 좌석 배치도 페이지에 활용된다.")
    // 해당 API 를 호출했을 때 응답할 수 있는 케이스를 작성해둔다.
    // --> 전체조회 성공(200) / 서버 내부 오류(500 원인 불명)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "예매 내역 조회 성공", content = @Content(schema = @Schema(implementation = ResponseMessage.class))),
            @ApiResponse(responseCode = "500", description = "서버 내부 오류", content = @Content(schema = @Schema(hidden = true)))
    })
    @GetMapping("/reservations")
    public ResponseEntity<ResponseMessage> findAll() {

        // 응답 헤더 설정
        HttpHeaders headers = new HttpHeaders();
        // 응답 시 데이터의 타입 명시(html / json / media 등등)
        // header : 헤더의 역할은 해당 API의 메타정보를 작성하는 곳이다.
        // 아래 한 줄의 의미는 json으로 응답할 것이며, UTF-8 방식으로 인코딩 하겠다.
        headers.setContentType(new MediaType("application", "json", Charset.forName("UTF-8")));

        // 응답 바디 설정
        // front에 전달할 핵심 데이터
        Map<String, Object> response = new HashMap<>();
        // 예매 전체 정보
        response.put("reservations", reservations);

        // 공통 응답 템플릿으로 응답 준비
        ResponseMessage responseMessage =
                new ResponseMessage(200, "예매 조회 성공!", response);

        // 3가지 인자
        // 1. 응답 바디
        // 2. 헤더
        // 3. 상태코드
        return new ResponseEntity<>(responseMessage, headers, HttpStatus.OK);
    }

    // 예매 번호로 예매 1건 조회하기
    @Operation(summary = "예매 상세 조회", description = "예매 번호로 예매 한 건을 조회합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "예매 조회 성공", content = @Content(schema = @Schema(implementation = ResponseMessage.class))),
            @ApiResponse(responseCode = "404", description = "해당 예매를 찾을 수 없음", content = @Content(schema = @Schema(implementation = ResponseMessage.class)))
    })
    @GetMapping("/reservations/{reservationNo}")
    public ResponseEntity<ResponseMessage> findReservationByNo(@Parameter(description = "조회할 예매 번호", example = "1") @PathVariable int reservationNo) {

        // 응답 헤더 직접 설정
        // 헤더를 직접 조정하는 경우는 별로 없다.
        // 다만, JSON 타입이 아닌 데이터를 응답할 때는 직접 조정할 필요가 있기 때문에
        // 현재는 직접 명시하고 있다. ex) 이미지 응답, JSON 외 다른 데이터 응답
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("application", "json", Charset.forName("UTF-8")));

        /* comment.
         *   [웹 개발자의 버그 제보] "없는 예매 번호(999)로 조회했더니 500 이 와요. 서버가 고장 난 건가요?"
         *   - 예전 코드처럼 .toList().get(0) 으로 꺼내면, 찾는 예매가 없을 때 IndexOutOfBoundsException 이 터진다.
         *   - 예외가 터지면 Spring 은 500 Internal Server Error 를 보낸다.
         *   - 프론트는 500 을 받으면 "서버 점검 중입니다. 잠시 후 다시 시도해 주세요" 를 띄운다.
         *   - 하지만 진짜 상황은 "그런 예매 내역은 없어요" 이다. → 404 Not Found 를 보내야 한다.
         *   - 상태 코드는 프론트가 '어떤 화면을 보여줄지' 결정하는 신호다.
         *  */
        Optional<ReservationDTO> foundReservation = findReservation(reservationNo);

        if (foundReservation.isEmpty()) {
            // 방법 3. status() 로 상태 코드를 직접 지정 : 실패도 '약속한 모양(ResponseMessage)'으로 보낸다.
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ResponseMessage(404, reservationNo + "번 예매 내역은 존재하지 않습니다.", null));
        }


        // 응답 바디 설정(담을 값)
        Map<String , Object> responseMap = new HashMap<>();
        responseMap.put("reservation", foundReservation.get());

        // 방법 2. 메서드 체이닝 방식으로 응답(가장 많이 쓰이는 방법)
        return ResponseEntity
                .ok()
                .headers(headers)
                .body(new ResponseMessage(200, "조회 성공~~", responseMap));
    }

    // 예매하기
    @Operation(summary = "예매 등록", description = "좌석을 예매합니다. 성공 시 Location 헤더에 새 예매의 URI를 반환합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "예매 생성 성공"),
            @ApiResponse(responseCode = "409", description = "이미 예매된 좌석", content = @Content(schema = @Schema(implementation = ResponseMessage.class)))
    })
    @PostMapping("/reservations")
    // @RequestBody 는 JSON 타입의 데이터를 요청 받을 때 사용한다.
    // 또한 Jackson 라이브러리가 기본적으로 동작하기 때문에
    // 넘어오는 데이터의 key 와 담을 DTO 의 변수명을 맞춰주는 것이 중요하다.
    // (key 가 다르면 에러 없이 null 로 들어온다. → 프론트와 'key 이름'을 약속해야 하는 이유)
    public ResponseEntity<?> reserve(@io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "등록할 예매 정보", required = true,
            content = @Content(schema = @Schema(implementation = ReservationDTO.class)))
            @RequestBody ReservationDTO newReservation) {

        // JSON 타입으로 요청을 받는다.
        System.out.println("newReservation = " + newReservation);

        /* comment.
         *   20시 정각, A-1 좌석을 수만 명이 동시에 누른다. 성공하는 사람은 단 한 명이다.
         *   나머지 사람에게는 어떤 상태 코드를 보내야 할까?
         *   - 500 Internal Server Error → 프론트 : "서버 점검 중입니다"     (서버는 멀쩡하다. 거짓말이다)
         *   - 404 Not Found            → 프론트 : "없는 좌석입니다"        (좌석은 분명히 있다)
         *   - 409 Conflict             → 프론트 : "이미 선택된 좌석입니다" + 좌석 배치도 새로고침
         *   409 Conflict 는 "요청 자체는 올바르지만, 지금 서버의 상태와 충돌해서 처리할 수 없다" 는 뜻이다.
         *   같은 '실패'라도 이유마다 상태 코드가 달라야, 프론트가 사용자에게 맞는 안내를 띄울 수 있다.
         *
         *   참고) 진짜 티켓팅 서비스는 '동시에' 들어온 요청 중 한 명만 성공시키기 위해 DB 잠금(Lock) 등을 쓴다.
         *        이 부분은 DB 를 배운 뒤의 이야기이고, 지금은 '실패를 어떤 상태 코드로 알릴지' 에 집중한다.
         *  */
        if (isSeatTaken(newReservation.getSeat(), 0)) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(new ResponseMessage(409, newReservation.getSeat() + " 좌석은 이미 예매되었습니다.", null));
        }

        // 현재 reservations 에서 마지막 예매의 no 값 + 1 (예매가 하나도 없으면 1번)
        int newReservationNo = reservations.isEmpty() ? 1 : reservations.get(reservations.size() - 1).getNo() + 1;

        newReservation.setNo(newReservationNo);
        newReservation.setReservedAt(LocalDateTime.now().withNano(0));

        reservations.add(newReservation);

        /* comment.
         *   POST , PUT , DELETE 의 경우는 응답 Body 에 값을 넣을 수도,
         *   안 넣을 수도 있다.
         *   이럴 때는 ResponseEntity<?> 와일드 카드를 정의해서 유연하게
         *   대응하는 것이 좋다.
         *   1. 리소스를 반환하는 경우
         *   2. 리소스를 반환하지 않는 경우
         *   201 Created 는 "새로 만들었다" 는 뜻이며,
         *   Location 헤더에 "새로 만든 자원의 주소" 를 담아 보낸다.
         *   프론트는 이 주소로 바로 예매 내역을 조회하거나, '예매 완료' 화면으로 이동할 수 있다.
         *  */

        // 1번
//        return ResponseEntity
//                .created(URI.create("/entity/reservations/" + newReservationNo))
//                .body(newReservation);

        // 2번
        return ResponseEntity
                .created(URI.create("/entity/reservations/" + newReservationNo))
                .build();
    }

    // 좌석 변경
    @Operation(summary = "예매 정보 수정", description = "예매 번호에 해당하는 예매의 좌석과 예매자 정보를 수정합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "예매 수정 성공", content = @Content(schema = @Schema(implementation = ResponseMessage.class))),
            @ApiResponse(responseCode = "404", description = "해당 예매를 찾을 수 없음", content = @Content(schema = @Schema(implementation = ResponseMessage.class))),
            @ApiResponse(responseCode = "409", description = "변경하려는 좌석이 이미 예매됨", content = @Content(schema = @Schema(implementation = ResponseMessage.class)))
    })
    @PutMapping("/reservations/{reservationNo}")
    public ResponseEntity<?> modifyReservation(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "수정할 예매 정보", required = true,
                    content = @Content(schema = @Schema(implementation = ReservationDTO.class)))
            @RequestBody ReservationDTO modifyData,
            @Parameter(description = "수정할 예매 번호", example = "1") @PathVariable int reservationNo) {

        // 수정 할 예매 1건을 reservationNo 로 찾아오기
        Optional<ReservationDTO> foundReservation = findReservation(reservationNo);

        if (foundReservation.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ResponseMessage(404, reservationNo + "번 예매 내역은 존재하지 않습니다.", null));
        }

        // 바꾸려는 좌석을 '다른 예매'가 이미 가지고 있다면 409
        if (isSeatTaken(modifyData.getSeat(), reservationNo)) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(new ResponseMessage(409, modifyData.getSeat() + " 좌석은 이미 예매되었습니다.", null));
        }

        // PUT 은 자원 '전체'를 보낸 값으로 바꾼다. (일부 필드만 바꿀 때는 PATCH 를 쓴다)
        ReservationDTO reservation = foundReservation.get();
        reservation.setSeat(modifyData.getSeat());
        reservation.setName(modifyData.getName());
        reservation.setPwd(modifyData.getPwd());

        /* comment.
         *   수정 성공은 200 OK (또는 바디가 없다면 204 No Content)
         *   - 201 Created 는 "새로운 자원이 생겼다" 는 뜻이므로 수정에는 쓰지 않는다.
         *   - 수정된 결과를 바디에 담아 주면, 프론트는 다시 조회하지 않고도 화면을 갱신할 수 있다.
         *  */
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("reservation", reservation);

        return ResponseEntity
                .ok()
                .body(new ResponseMessage(200, "좌석 변경 성공!", responseMap));
    }

    // 예매 취소(삭제)
    @Operation(summary = "예매 취소", description = "예매 번호에 해당하는 예매를 취소합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "예매 취소 성공"),
            @ApiResponse(responseCode = "404", description = "해당 예매를 찾을 수 없음", content = @Content(schema = @Schema(implementation = ResponseMessage.class)))
    })
    @DeleteMapping("/reservations/{reservationNo}")
    public ResponseEntity<?> removeReservation(@Parameter(description = "취소할 예매 번호", example = "1") @PathVariable int reservationNo) {

        boolean removed = reservations.removeIf(reservation -> reservation.getNo() == reservationNo);

        if (!removed) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ResponseMessage(404, reservationNo + "번 예매 내역은 존재하지 않습니다.", null));
        }

        // 204 No Content : "성공했고, 더 돌려줄 내용은 없다"
        // 취소된 좌석은 다시 '빈 좌석'이 된다. (취소표 줍기가 가능해지는 순간)
        return ResponseEntity
                .noContent()
                .build();
    }

    // 예매 번호로 1건 찾기 (없으면 빈 Optional)
    private Optional<ReservationDTO> findReservation(int reservationNo) {
        return reservations.stream()
                .filter(reservation -> reservation.getNo() == reservationNo)
                .findFirst();
    }

    // 그 좌석을 '다른 예매'가 이미 가지고 있는지 확인한다. (exceptNo : 좌석 변경 시 자기 자신은 제외)
    private boolean isSeatTaken(String seat, int exceptNo) {
        return seat != null && reservations.stream()
                .anyMatch(reservation -> reservation.getNo() != exceptNo && seat.equals(reservation.getSeat()));
    }
}
