package io.github.iooe9094.loan.application.mapper;

import io.github.iooe9094.loan.application.domain.ApplicationStatus;
import io.github.iooe9094.loan.application.domain.LoanApplication;
import io.github.iooe9094.loan.application.dto.LoanApplicationSearchCondition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Mapper
public interface LoanApplicationMapper {

    int insertApplication(LoanApplication application);

    Optional<LoanApplication> selectApplicationById(Long applicationId);

    List<LoanApplication> selectApplications(LoanApplicationSearchCondition condition);

    long countApplications(LoanApplicationSearchCondition condition);

    int countInProgress(@Param("customerId") Long customerId,
                        @Param("productId") Long productId);

    // ===== Step 12 추가 =====

    // 상태 변경 (현재 상태가 expectedStatus일 때만 변경됨)
    int updateStatus(@Param("applicationId") Long applicationId,
                     @Param("expectedStatus") ApplicationStatus expectedStatus,
                     @Param("newStatus") ApplicationStatus newStatus,
                     @Param("approvedAmount") BigDecimal approvedAmount,
                     @Param("updatedBy") String updatedBy);
}