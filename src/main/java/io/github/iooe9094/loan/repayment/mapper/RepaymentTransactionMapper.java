package io.github.iooe9094.loan.repayment.mapper;

import io.github.iooe9094.loan.repayment.domain.RepaymentTransaction;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface RepaymentTransactionMapper {

    // 거래 기록 (추가만, 수정·삭제 없음)
    int insertTransaction(RepaymentTransaction transaction);

    // 계좌별 거래 내역 (최신순)
    List<RepaymentTransaction> selectTransactionsByAccountId(Long accountId);
}