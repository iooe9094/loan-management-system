package io.github.iooe9094.loan.account.mapper;

import io.github.iooe9094.loan.account.domain.LoanAccount;
import io.github.iooe9094.loan.account.dto.LoanAccountSearchCondition;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

@Mapper
public interface LoanAccountMapper {

    // 계좌 개설 (계좌번호는 SQL에서 생성)
    int insertAccount(LoanAccount account);

    // 계좌 단건 조회 (고객명·상품명 포함)
    Optional<LoanAccount> selectAccountById(Long accountId);

    // 계좌 목록 조회 (검색 + 페이징)
    List<LoanAccount> selectAccounts(LoanAccountSearchCondition condition);

    // 검색 조건별 건수
    long countAccounts(LoanAccountSearchCondition condition);
}