package io.github.iooe9094.loan.customer.service;

import io.github.iooe9094.loan.common.dto.PageResponse;
import io.github.iooe9094.loan.common.exception.BusinessException;
import io.github.iooe9094.loan.common.exception.ErrorCode;
import io.github.iooe9094.loan.common.privacy.PiiCryptoService;
import io.github.iooe9094.loan.common.privacy.ResidentNumber;
import io.github.iooe9094.loan.common.security.CurrentUser;
import io.github.iooe9094.loan.customer.domain.Customer;
import io.github.iooe9094.loan.customer.dto.CustomerCreateRequest;
import io.github.iooe9094.loan.customer.dto.CustomerResponse;
import io.github.iooe9094.loan.customer.dto.CustomerSearchCondition;
import io.github.iooe9094.loan.customer.dto.CustomerUpdateRequest;
import io.github.iooe9094.loan.customer.exception.CustomerNotFoundException;
import io.github.iooe9094.loan.customer.mapper.CustomerMapper;
import io.github.iooe9094.loan.privacy.domain.PrivacyAccessType;
import io.github.iooe9094.loan.privacy.domain.PrivacyTargetType;
import io.github.iooe9094.loan.privacy.service.PrivacyAccessLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerMapper customerMapper;
    private final PiiCryptoService piiCryptoService;
    private final PrivacyAccessLogService privacyAccessLogService;

    // 고객 등록: 실명번호는 암호문·검색 해시·마스킹 값으로만 저장
    @Transactional
    public Long register(CustomerCreateRequest request) {
        ResidentNumber residentNumber = ResidentNumber.parse(request.getResidentNo());
        String residentNoHash = piiCryptoService.hash(residentNumber.digits());

        // 1차 방어: 중복 확인 (동시 요청은 DB 유니크 인덱스가 2차로 막음 → 409)
        if (customerMapper.countByResidentNoHash(residentNoHash) > 0) {
            throw new BusinessException(ErrorCode.DUPLICATE_RESIDENT_NO);
        }

        Customer customer = new Customer();
        customer.setCustomerName(request.getCustomerName());
        customer.setBirthDate(residentNumber.birthDate());   // 실명번호에서 추출 (단일 출처)
        customer.setPhone(request.getPhone().replace("-", ""));
        customer.setEmail(request.getEmail());
        customer.setResidentNoEnc(piiCryptoService.encrypt(residentNumber.digits()));
        customer.setResidentNoHash(residentNoHash);
        customer.setResidentNoMasked(residentNumber.masked());
        customer.setCreatedBy(CurrentUser.loginId());

        customerMapper.insertCustomer(customer);
        return customer.getCustomerId();
    }

    // 고객 단건 조회 (마스킹)
    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long customerId) {
        return CustomerResponse.masked(findCustomer(customerId));
    }

    /**
     * 개인정보 원문 조회.
     * 접속기록을 먼저 저장하고(같은 트랜잭션), 기록이 실패하면 원문도 내보내지 않는다.
     */
    @Transactional
    public CustomerResponse unmask(Long customerId, String reason, String clientIp) {
        Customer customer = findCustomer(customerId);   // 없는 고객이면 기록 없이 404

        privacyAccessLogService.record(
                PrivacyAccessType.UNMASK, PrivacyTargetType.CUSTOMER, customerId, reason, clientIp);

        String residentNo = null;
        if (customer.getResidentNoEnc() != null) {
            String digits = piiCryptoService.decrypt(customer.getResidentNoEnc());
            residentNo = digits.substring(0, 6) + "-" + digits.substring(6);
        }

        return CustomerResponse.unmasked(customer, residentNo);
    }

    // 실명번호로 고객 찾기 (마스킹)
    @Transactional(readOnly = true)
    public CustomerResponse findByResidentNo(String residentNo) {
        String residentNoHash = piiCryptoService.hash(ResidentNumber.parse(residentNo).digits());

        return customerMapper.selectCustomerByResidentNoHash(residentNoHash)
                .map(CustomerResponse::masked)
                .orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND,
                        "해당 실명번호로 등록된 고객이 없습니다."));
    }

    // 고객 목록 조회 (검색 + 페이징, 마스킹)
    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> getCustomers(CustomerSearchCondition condition) {
        if (condition.getPhone() != null) {
            condition.setPhone(condition.getPhone().replace("-", ""));
        }

        long totalCount = customerMapper.countCustomersByCondition(condition);
        List<CustomerResponse> content = customerMapper.selectCustomers(condition).stream()
                .map(CustomerResponse::masked)
                .toList();

        return PageResponse.of(content, condition.getPage(), condition.getSize(), totalCount);
    }

    // 전체 고객 수
    @Transactional(readOnly = true)
    public int count() {
        return customerMapper.countCustomers();
    }

    // ===== Step 9 추가 =====

    // 고객 정보 수정 (결과는 마스킹, 실명번호는 수정 대상 아님)
    @Transactional
    public CustomerResponse update(Long customerId, CustomerUpdateRequest request) {
        Customer customer = new Customer();
        customer.setCustomerId(customerId);
        customer.setCustomerName(request.getCustomerName());
        customer.setPhone(request.getPhone().replace("-", ""));
        customer.setEmail(request.getEmail());
        customer.setUpdatedBy(CurrentUser.loginId());

        int updated = customerMapper.updateCustomer(customer);
        if (updated == 0) {
            throw new CustomerNotFoundException(customerId);
        }

        return CustomerResponse.masked(findCustomer(customerId));
    }

    // 고객 해지 (논리 삭제)
    @Transactional
    public void close(Long customerId) {
        int updated = customerMapper.closeCustomer(customerId, CurrentUser.loginId());
        if (updated == 0) {
            throw new CustomerNotFoundException(customerId);
        }
    }

    // ===== 내부 공통 =====

    private Customer findCustomer(Long customerId) {
        return customerMapper.selectCustomerById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
    }
}