-- =========================================================
-- 04_loan_application_review.sql
-- 심사 기능: 승인금액 컬럼 추가, 심사 이력 테이블, 기존 데이터 이력 보정
-- 실행 계정: LOAN (FREEPDB1)
-- 선행 조건: 03_loan_application.sql
-- =========================================================

-- ---------------------------------------------------------
-- 1. 신청 테이블에 승인금액 컬럼 추가
-- ---------------------------------------------------------
ALTER TABLE loan_application ADD (approved_amount NUMBER(15));

ALTER TABLE loan_application ADD CONSTRAINT ck_loan_application_approved
    CHECK (approved_amount IS NULL OR (approved_amount > 0 AND approved_amount <= requested_amount));

COMMENT ON COLUMN loan_application.approved_amount IS '승인금액(원) - 심사 승인 시 확정, 신청금액 이하';

-- ---------------------------------------------------------
-- 2. 심사 이력 테이블
-- ---------------------------------------------------------
CREATE SEQUENCE seq_loan_application_history START WITH 1 INCREMENT BY 1;

CREATE TABLE loan_application_history (
                                          history_id      NUMBER(19)          NOT NULL,
                                          application_id  NUMBER(19)          NOT NULL,
                                          from_status     VARCHAR2(20),
                                          to_status       VARCHAR2(20)        NOT NULL,
                                          reason          VARCHAR2(500 CHAR),
                                          changed_at      TIMESTAMP           DEFAULT SYSTIMESTAMP NOT NULL,
                                          changed_by      VARCHAR2(50)        NOT NULL,
                                          CONSTRAINT pk_loan_application_history PRIMARY KEY (history_id),
                                          CONSTRAINT fk_app_history_application  FOREIGN KEY (application_id)
                                              REFERENCES loan_application (application_id),
                                          CONSTRAINT ck_app_history_from_status  CHECK (from_status IS NULL OR
                                                                                        from_status IN ('RECEIVED', 'REVIEWING', 'APPROVED', 'REJECTED', 'CANCELLED')),
                                          CONSTRAINT ck_app_history_to_status    CHECK (
                                              to_status IN ('RECEIVED', 'REVIEWING', 'APPROVED', 'REJECTED', 'CANCELLED'))
);

CREATE INDEX idx_app_history_application ON loan_application_history (application_id);

COMMENT ON TABLE  loan_application_history                IS '대출신청 상태변경 이력 (추가 전용)';
COMMENT ON COLUMN loan_application_history.history_id     IS '이력ID';
COMMENT ON COLUMN loan_application_history.application_id IS '신청ID';
COMMENT ON COLUMN loan_application_history.from_status    IS '변경전상태 (최초 접수는 NULL)';
COMMENT ON COLUMN loan_application_history.to_status      IS '변경후상태';
COMMENT ON COLUMN loan_application_history.reason         IS '사유/심사의견';
COMMENT ON COLUMN loan_application_history.changed_at     IS '변경일시';
COMMENT ON COLUMN loan_application_history.changed_by     IS '변경자';

-- ---------------------------------------------------------
-- 3. 기존 신청 건 접수 이력 보정
-- ---------------------------------------------------------
INSERT INTO loan_application_history (
    history_id, application_id, from_status, to_status, reason, changed_at, changed_by
)
SELECT seq_loan_application_history.NEXTVAL, application_id, NULL, 'RECEIVED',
       '최초 접수 (이력 테이블 도입 전 데이터 보정)', created_at, created_by
FROM loan_application;