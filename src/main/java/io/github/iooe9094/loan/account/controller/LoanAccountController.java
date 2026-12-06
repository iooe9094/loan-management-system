package io.github.iooe9094.loan.account.controller;

import io.github.iooe9094.loan.account.dto.ExecuteRequest;
import io.github.iooe9094.loan.account.dto.LoanAccountDetailResponse;
import io.github.iooe9094.loan.account.dto.LoanAccountResponse;
import io.github.iooe9094.loan.account.dto.LoanAccountSearchCondition;
import io.github.iooe9094.loan.account.service.LoanAccountService;
import io.github.iooe9094.loan.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Tag(name = "04. 대출 실행·계좌", description = "승인 건 실행(계좌 개설·상환 스케줄 생성), 계좌 조회")
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class LoanAccountController {

    private final LoanAccountService loanAccountService;

    // 대출 실행: 승인된 신청서로 계좌 개설 + 상환 스케줄 생성
    @PostMapping
    public ResponseEntity<LoanAccountDetailResponse> execute(@Valid @RequestBody ExecuteRequest request) {
        LoanAccountDetailResponse detail = loanAccountService.execute(request.applicationId());
        return ResponseEntity
                .created(URI.create("/api/accounts/" + detail.account().accountId()))
                .body(detail);
    }

    // 계좌 목록 조회 (고객별·상태별 + 페이징)
    // @ParameterObject: 검색 조건 객체를 Swagger 문서에 필드별 쿼리 매개변수로 표시
    @GetMapping
    public PageResponse<LoanAccountResponse> getAccounts(
            @Valid @ParameterObject @ModelAttribute LoanAccountSearchCondition condition) {
        return loanAccountService.getAccounts(condition);
    }

    // 계좌 상세 조회 (상환 스케줄표 + 합계 포함)
    @GetMapping("/{accountId}")
    public LoanAccountDetailResponse getAccount(@PathVariable Long accountId) {
        return loanAccountService.getAccount(accountId);
    }
}