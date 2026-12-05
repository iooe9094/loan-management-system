package io.github.iooe9094.loan.batch.service;

import io.github.iooe9094.loan.batch.domain.BusinessDate;
import io.github.iooe9094.loan.batch.dto.BusinessDateResponse;
import io.github.iooe9094.loan.batch.mapper.BusinessDateMapper;
import io.github.iooe9094.loan.common.exception.BusinessException;
import io.github.iooe9094.loan.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import io.github.iooe9094.loan.common.security.CurrentUser;

@Slf4j
@Service
@RequiredArgsConstructor
public class BusinessDateService {  // Step 17에서 로그인 사용자로 교체

    private final BusinessDateMapper businessDateMapper;

    /** 현재 영업일. 거래일이 필요한 곳은 LocalDate.now() 대신 이걸 사용 */
    @Transactional(readOnly = true)
    public LocalDate today() {
        return findBusinessDate().getBusinessDate();
    }

    @Transactional(readOnly = true)
    public BusinessDateResponse getBusinessDate() {
        return BusinessDateResponse.from(findBusinessDate());
    }

    @Transactional
    public BusinessDateResponse changeBusinessDate(LocalDate newDate) {
        LocalDate current = findBusinessDate().getBusinessDate();

        if (!newDate.isAfter(current)) {
            throw new BusinessException(ErrorCode.INVALID_BUSINESS_DATE,
                    String.format("영업일은 현재 영업일(%s) 이후 날짜로만 변경할 수 있습니다. (요청: %s)",
                            current, newDate));
        }

        int updated = businessDateMapper.updateBusinessDate(current, newDate, CurrentUser.loginId());
        if (updated == 0) {
            throw new BusinessException(ErrorCode.BUSINESS_DATE_CHANGED);
        }

        log.info("영업일 변경: {} → {}", current, newDate);
        return BusinessDateResponse.from(findBusinessDate());
    }

    private BusinessDate findBusinessDate() {
        BusinessDate businessDate = businessDateMapper.selectBusinessDate();
        if (businessDate == null) {
            throw new IllegalStateException("영업일 데이터가 없습니다. db/07_batch.sql을 확인하세요.");
        }
        return businessDate;
    }
}