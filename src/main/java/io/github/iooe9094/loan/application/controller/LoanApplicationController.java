package io.github.iooe9094.loan.application.controller;

import io.github.iooe9094.loan.application.dto.LoanApplicationCreateRequest;
import io.github.iooe9094.loan.application.dto.LoanApplicationResponse;
import io.github.iooe9094.loan.application.dto.LoanApplicationSearchCondition;
import io.github.iooe9094.loan.application.service.LoanApplicationService;
import io.github.iooe9094.loan.common.dto.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class LoanApplicationController {

    private final LoanApplicationService loanApplicationService;

    // 대출 신청 접수
    @PostMapping
    public ResponseEntity<Long> apply(@Valid @RequestBody LoanApplicationCreateRequest request) {
        Long applicationId = loanApplicationService.apply(request);
        return ResponseEntity
                .created(URI.create("/api/applications/" + applicationId))
                .body(applicationId);
    }

    // 신청 목록 조회 (고객별·상태별 검색 + 페이징)
    @GetMapping
    public PageResponse<LoanApplicationResponse> getApplications(
            @Valid @ModelAttribute LoanApplicationSearchCondition condition) {
        return loanApplicationService.getApplications(condition);
    }

    // 신청 단건 조회
    @GetMapping("/{applicationId}")
    public LoanApplicationResponse getApplication(@PathVariable Long applicationId) {
        return loanApplicationService.getApplication(applicationId);
    }
}