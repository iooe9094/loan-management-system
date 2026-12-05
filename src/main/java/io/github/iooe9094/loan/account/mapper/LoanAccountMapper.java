package io.github.iooe9094.loan.account.mapper;

import io.github.iooe9094.loan.account.domain.AccountStatus;
import io.github.iooe9094.loan.account.domain.LoanAccount;
import io.github.iooe9094.loan.account.dto.LoanAccountSearchCondition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Mapper
public interface LoanAccountMapper {

    int insertAccount(LoanAccount account);

    Optional<LoanAccount> selectAccountById(Long accountId);

    List<LoanAccount> selectAccounts(LoanAccountSearchCondition condition);

    long countAccounts(LoanAccountSearchCondition condition);

    // ===== Step 14 추가 =====

    // 계좌 조회 + 행 잠금 (최대 5초 대기)
    Optional<LoanAccount> selectAccountForUpdate(Long accountId);

    // 잔액·상태 변경
    int updateBalanceAndStatus(@Param("accountId") Long accountId,
                               @Param("outstandingBalance") BigDecimal outstandingBalance,
                               @Param("status") AccountStatus status,
                               @Param("updatedBy") String updatedBy);
}