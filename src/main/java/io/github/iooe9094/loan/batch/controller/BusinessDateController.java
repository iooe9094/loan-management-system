package io.github.iooe9094.loan.batch.controller;

import io.github.iooe9094.loan.batch.dto.BusinessDateChangeRequest;
import io.github.iooe9094.loan.batch.dto.BusinessDateResponse;
import io.github.iooe9094.loan.batch.service.BusinessDateService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 영업일 관리 (Step 17에서 관리자 권한으로 제한 예정) */
@Tag(name = "06. 영업일", description = "영업일 조회·변경(앞으로만)")
@RestController
@RequestMapping("/api/business-date")
@RequiredArgsConstructor
public class BusinessDateController {

    private final BusinessDateService businessDateService;

    @GetMapping
    public BusinessDateResponse getBusinessDate() {
        return businessDateService.getBusinessDate();
    }

    @PutMapping
    public BusinessDateResponse changeBusinessDate(@Valid @RequestBody BusinessDateChangeRequest request) {
        return businessDateService.changeBusinessDate(request.businessDate());
    }
}