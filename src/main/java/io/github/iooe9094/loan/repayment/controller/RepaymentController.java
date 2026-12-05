package io.github.iooe9094.loan.repayment.controller;

import io.github.iooe9094.loan.repayment.dto.RepaymentRequest;
import io.github.iooe9094.loan.repayment.dto.RepaymentResultResponse;
import io.github.iooe9094.loan.repayment.dto.RepaymentTransactionResponse;
import io.github.iooe9094.loan.repayment.service.RepaymentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.github.iooe9094.loan.repayment.dto.RepaymentDueResponse;

import java.util.List;

@Tag(name = "05. 상환", description = "회차 상환(연체이자 포함), 납입 예정액, 거래 내역")
@RestController
@RequestMapping("/api/accounts/{accountId}/repayments")
@RequiredArgsConstructor
public class RepaymentController {

    private final RepaymentService repaymentService;

    // 상환: 다음 미납 회차 납입
    @PostMapping
    public ResponseEntity<RepaymentResultResponse> repay(@PathVariable Long accountId,
                                                         @Valid @RequestBody RepaymentRequest request) {
        RepaymentResultResponse result = repaymentService.repay(accountId, request.amount());
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    // 계좌별 상환 거래 내역
    @GetMapping
    public List<RepaymentTransactionResponse> getTransactions(@PathVariable Long accountId) {
        return repaymentService.getTransactions(accountId);
    }

    @GetMapping("/due")
    public RepaymentDueResponse getDue(@PathVariable Long accountId) {
        return repaymentService.getDue(accountId);
    }
}