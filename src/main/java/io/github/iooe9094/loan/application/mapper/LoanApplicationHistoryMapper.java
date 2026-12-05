package io.github.iooe9094.loan.application.mapper;

import io.github.iooe9094.loan.application.domain.LoanApplicationHistory;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface LoanApplicationHistoryMapper {

    // 이력 추가 (이력은 추가만 하고 수정·삭제하지 않는다)
    int insertHistory(LoanApplicationHistory history);

    // 신청별 이력 조회 (오래된 순)
    List<LoanApplicationHistory> selectHistoriesByApplicationId(Long applicationId);
}