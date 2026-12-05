package io.github.iooe9094.loan.application.mapper;

import io.github.iooe9094.loan.application.domain.LoanApplication;
import io.github.iooe9094.loan.application.dto.LoanApplicationSearchCondition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface LoanApplicationMapper {

    // 신청 등록
    int insertApplication(LoanApplication application);

    // 신청 단건 조회 (고객명·상품명 포함)
    Optional<LoanApplication> selectApplicationById(Long applicationId);

    // 신청 목록 조회 (검색 + 페이징)
    List<LoanApplication> selectApplications(LoanApplicationSearchCondition condition);

    // 검색 조건별 건수
    long countApplications(LoanApplicationSearchCondition condition);

    // 같은 고객·같은 상품으로 진행 중인 신청 건수 (중복 신청 방지)
    int countInProgress(@Param("customerId") Long customerId,
                        @Param("productId") Long productId);
}