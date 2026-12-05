package io.github.iooe9094.loan.privacy.controller;

import io.github.iooe9094.loan.privacy.dto.PrivacyAccessLogResponse;
import io.github.iooe9094.loan.privacy.service.PrivacyAccessLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 개인정보 접속기록 조회 (정기 점검용) */
@RestController
@RequestMapping("/api/privacy/access-logs")
@RequiredArgsConstructor
public class PrivacyAccessLogController {

    private final PrivacyAccessLogService privacyAccessLogService;

    /** 예: ?customerId=82 (이 고객의 정보를 누가 봤나), ?accessedBy=admin (이 직원이 무엇을 봤나) */
    @GetMapping
    public List<PrivacyAccessLogResponse> getLogs(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String accessedBy,
            @RequestParam(defaultValue = "50") int limit) {
        return privacyAccessLogService.getLogs(customerId, accessedBy, limit);
    }
}