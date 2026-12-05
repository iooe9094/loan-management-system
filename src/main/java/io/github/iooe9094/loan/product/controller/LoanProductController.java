package io.github.iooe9094.loan.product.controller;

import io.github.iooe9094.loan.product.domain.ProductStatus;
import io.github.iooe9094.loan.product.dto.LoanProductCreateRequest;
import io.github.iooe9094.loan.product.dto.LoanProductResponse;
import io.github.iooe9094.loan.product.dto.ProductStatusChangeRequest;
import io.github.iooe9094.loan.product.service.LoanProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "02. 대출 상품", description = "상품 등록·조회·판매 상태 변경")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class LoanProductController {

    private final LoanProductService loanProductService;

    // 상품 등록
    @PostMapping
    public ResponseEntity<Long> register(@Valid @RequestBody LoanProductCreateRequest request) {
        Long productId = loanProductService.register(request);
        return ResponseEntity
                .created(URI.create("/api/products/" + productId))
                .body(productId);
    }

    // 상품 목록 조회 (status 미지정 시 전체)
    @GetMapping
    public List<LoanProductResponse> getProducts(@RequestParam(required = false) ProductStatus status) {
        return loanProductService.getProducts(status);
    }

    // 상품 단건 조회
    @GetMapping("/{productId}")
    public LoanProductResponse getProduct(@PathVariable Long productId) {
        return loanProductService.getProduct(productId);
    }

    // 판매 상태 변경
    @PatchMapping("/{productId}/status")
    public LoanProductResponse changeStatus(@PathVariable Long productId,
                                            @Valid @RequestBody ProductStatusChangeRequest request) {
        return loanProductService.changeStatus(productId, request.status());
    }
}