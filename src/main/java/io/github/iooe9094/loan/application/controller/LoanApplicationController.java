package io.github.iooe9094.loan.application.controller;

import io.github.iooe9094.loan.application.dto.*;
import io.github.iooe9094.loan.application.service.LoanApplicationService;
import io.github.iooe9094.loan.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "03. 대출 신청·심사", description = "접수 → 심사 → 승인·거절·취소, 상태 이력")
@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class LoanApplicationController {

    private final LoanApplicationService loanApplicationService;

    // =========================================================
    // 접수 · 조회
    // =========================================================

    // 대출 신청 접수
    @PostMapping
    public ResponseEntity<Long> apply(@Valid @RequestBody LoanApplicationCreateRequest request) {
        Long applicationId = loanApplicationService.apply(request);
        return ResponseEntity
                .created(URI.create("/api/applications/" + applicationId))
                .body(applicationId);
    }

    // 신청 목록 조회 (고객별·상태별 검색 + 페이징)
    // @ParameterObject: 검색 조건 객체를 Swagger 문서에 필드별 쿼리 매개변수로 표시
    @GetMapping
    public PageResponse<LoanApplicationResponse> getApplications(
            @Valid @ParameterObject @ModelAttribute LoanApplicationSearchCondition condition) {
        return loanApplicationService.getApplications(condition);
    }

    // 신청 단건 조회
    @GetMapping("/{applicationId}")
    public LoanApplicationResponse getApplication(@PathVariable Long applicationId) {
        return loanApplicationService.getApplication(applicationId);
    }

    // 상태 변경 이력 조회
    @GetMapping("/{applicationId}/histories")
    public List<LoanApplicationHistoryResponse> getHistories(@PathVariable Long applicationId) {
        return loanApplicationService.getHistories(applicationId);
    }

    // =========================================================
    // 심사 (Step 12)
    // =========================================================

    // 심사 시작: 접수 → 심사중 (의견은 선택이라 본문 없이 호출해도 됨)
    @PostMapping("/{applicationId}/review")
    public LoanApplicationResponse startReview(@PathVariable Long applicationId,
                                               @Valid @RequestBody(required = false) ReviewStartRequest request) {
        String comment = (request == null) ? null : request.comment();
        return loanApplicationService.startReview(applicationId, comment);
    }

    // 승인: 심사중 → 승인
    @PostMapping("/{applicationId}/approve")
    public LoanApplicationResponse approve(@PathVariable Long applicationId,
                                           @Valid @RequestBody ApproveRequest request) {
        return loanApplicationService.approve(applicationId, request.approvedAmount(), request.comment());
    }

    // 거절: 심사중 → 거절
    @PostMapping("/{applicationId}/reject")
    public LoanApplicationResponse reject(@PathVariable Long applicationId,
                                          @Valid @RequestBody ReasonRequest request) {
        return loanApplicationService.reject(applicationId, request.reason());
    }

    // 취소: 접수·심사중 → 취소
    @PostMapping("/{applicationId}/cancel")
    public LoanApplicationResponse cancel(@PathVariable Long applicationId,
                                          @Valid @RequestBody ReasonRequest request) {
        return loanApplicationService.cancel(applicationId, request.reason());
    }
}