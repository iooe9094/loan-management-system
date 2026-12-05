-- =========================================================
-- 11. 이력 테이블 수정·삭제 금지 (추가 전용)
--   - 기록의 무결성: 애플리케이션 코드가 아니라 DB가 강제
--   - 오류 번호 -20001 ~ -20004 (사용자 정의 오류 범위: -20000 ~ -20999)
-- =========================================================

-- 1. 개인정보 접속기록: 전면 금지
CREATE OR REPLACE TRIGGER trg_privacy_access_log_guard
BEFORE UPDATE OR DELETE ON privacy_access_log
BEGIN
    RAISE_APPLICATION_ERROR(-20001, '개인정보 접속기록은 수정하거나 삭제할 수 없습니다.');
END;
/

-- 2. 심사 이력: 전면 금지
CREATE OR REPLACE TRIGGER trg_application_history_guard
BEFORE UPDATE OR DELETE ON loan_application_history
BEGIN
    RAISE_APPLICATION_ERROR(-20002, '심사 이력은 수정하거나 삭제할 수 없습니다.');
END;
/

-- 3. 상환 거래: 전면 금지 (정정은 취소 거래를 새로 추가)
CREATE OR REPLACE TRIGGER trg_repayment_tx_guard
BEFORE UPDATE OR DELETE ON repayment_transaction
BEGIN
    RAISE_APPLICATION_ERROR(-20003, '상환 거래는 수정하거나 삭제할 수 없습니다. 정정은 취소 거래로 처리하세요.');
END;
/

-- 4. 배치 이력: 삭제 금지, 실행 중(RUNNING)인 행의 종료 처리만 허용
CREATE OR REPLACE TRIGGER trg_batch_job_history_guard
BEFORE UPDATE OR DELETE ON batch_job_history
    FOR EACH ROW
BEGIN
    IF DELETING THEN
        RAISE_APPLICATION_ERROR(-20004, '배치 이력은 삭제할 수 없습니다.');
END IF;

    IF :OLD.status != 'RUNNING' THEN
        RAISE_APPLICATION_ERROR(-20004, '종료된 배치 이력은 수정할 수 없습니다.');
END IF;
END;
/