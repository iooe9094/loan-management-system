-- =========================================================
-- 05_loan_account.sql
-- 대출 실행: 대출 계좌, 상환 스케줄, 신청 상태 EXECUTED 추가
-- 실행 계정: LOAN (FREEPDB1)
-- 선행 조건: 04_loan_application_review.sql
-- =========================================================

-- ---------------------------------------------------------
-- 1. 신청 상태에 EXECUTED(실행완료) 추가
--    CHECK 제약은 수정할 수 없으므로 삭제 후 재생성
-- ---------------------------------------------------------
ALTER TABLE loan_application DROP CONSTRAINT ck_loan_application_status;
ALTER TABLE loan_application ADD CONSTRAINT ck_loan_application_status
    CHECK (status IN ('RECEIVED', 'REVIEWING', 'APPROVED', 'REJECTED', 'CANCELLED', 'EXECUTED'));

ALTER TABLE loan_application_history DROP CONSTRAINT ck_app_history_from_status;
ALTER TABLE loan_application_history ADD CONSTRAINT ck_app_history_from_status
    CHECK (from_status IS NULL OR
           from_status IN ('RECEIVED', 'REVIEWING', 'APPROVED', 'REJECTED', 'CANCELLED', 'EXECUTED'));

ALTER TABLE loan_application_history DROP CONSTRAINT ck_app_history_to_status;
ALTER TABLE loan_application_history ADD CONSTRAINT ck_app_history_to_status
    CHECK (to_status IN ('RECEIVED', 'REVIEWING', 'APPROVED', 'REJECTED', 'CANCELLED', 'EXECUTED'));

COMMENT ON COLUMN loan_application.status IS '신청상태(RECEIVED/REVIEWING/APPROVED/REJECTED/CANCELLED/EXECUTED)';

-- ---------------------------------------------------------
-- 2. 대출 계좌
-- ---------------------------------------------------------
CREATE SEQUENCE seq_loan_account START WITH 1 INCREMENT BY 1;

CREATE TABLE loan_account (
                              account_id           NUMBER(19)     NOT NULL,
                              account_no           VARCHAR2(20)   NOT NULL,
                              application_id       NUMBER(19)     NOT NULL,
                              customer_id          NUMBER(19)     NOT NULL,
                              product_id           NUMBER(19)     NOT NULL,
                              principal_amount     NUMBER(15)     NOT NULL,
                              outstanding_balance  NUMBER(15)     NOT NULL,
                              interest_rate        NUMBER(5,3)    NOT NULL,
                              repayment_method     VARCHAR2(20)   NOT NULL,
                              term_months          NUMBER(3)      NOT NULL,
                              execution_date       DATE           NOT NULL,
                              maturity_date        DATE           NOT NULL,
                              status               VARCHAR2(20)   DEFAULT 'ACTIVE' NOT NULL,
                              created_at           TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
                              created_by           VARCHAR2(50)   DEFAULT 'SYSTEM' NOT NULL,
                              updated_at           TIMESTAMP,
                              updated_by           VARCHAR2(50),
                              CONSTRAINT pk_loan_account              PRIMARY KEY (account_id),
                              CONSTRAINT uk_loan_account_no           UNIQUE (account_no),
                              CONSTRAINT uk_loan_account_application  UNIQUE (application_id),    -- 이중 실행 방지
                              CONSTRAINT fk_loan_account_application  FOREIGN KEY (application_id) REFERENCES loan_application (application_id),
                              CONSTRAINT fk_loan_account_customer     FOREIGN KEY (customer_id)    REFERENCES customer (customer_id),
                              CONSTRAINT fk_loan_account_product      FOREIGN KEY (product_id)     REFERENCES loan_product (product_id),
                              CONSTRAINT ck_loan_account_principal    CHECK (principal_amount > 0),
                              CONSTRAINT ck_loan_account_balance      CHECK (outstanding_balance >= 0 AND outstanding_balance <= principal_amount),
                              CONSTRAINT ck_loan_account_rate         CHECK (interest_rate > 0 AND interest_rate <= 20),
                              CONSTRAINT ck_loan_account_method       CHECK (repayment_method IN ('EQUAL_PAYMENT', 'EQUAL_PRINCIPAL', 'BULLET')),
                              CONSTRAINT ck_loan_account_term         CHECK (term_months > 0),
                              CONSTRAINT ck_loan_account_dates        CHECK (maturity_date > execution_date),
                              CONSTRAINT ck_loan_account_status       CHECK (status IN ('ACTIVE', 'OVERDUE', 'PAID_OFF'))
);

CREATE INDEX idx_loan_account_customer ON loan_account (customer_id);
CREATE INDEX idx_loan_account_product  ON loan_account (product_id);
CREATE INDEX idx_loan_account_status   ON loan_account (status);

COMMENT ON TABLE  loan_account                     IS '대출계좌';
COMMENT ON COLUMN loan_account.account_id          IS '계좌ID';
COMMENT ON COLUMN loan_account.account_no          IS '대출계좌번호';
COMMENT ON COLUMN loan_account.application_id      IS '신청ID (1신청 1계좌)';
COMMENT ON COLUMN loan_account.customer_id         IS '고객번호';
COMMENT ON COLUMN loan_account.product_id          IS '상품ID';
COMMENT ON COLUMN loan_account.principal_amount    IS '대출원금(원) - 승인금액';
COMMENT ON COLUMN loan_account.outstanding_balance IS '대출잔액(원)';
COMMENT ON COLUMN loan_account.interest_rate       IS '적용금리(%)';
COMMENT ON COLUMN loan_account.repayment_method    IS '상환방식';
COMMENT ON COLUMN loan_account.term_months         IS '대출기간(개월)';
COMMENT ON COLUMN loan_account.execution_date      IS '실행일';
COMMENT ON COLUMN loan_account.maturity_date       IS '만기일';
COMMENT ON COLUMN loan_account.status              IS '계좌상태(ACTIVE/OVERDUE/PAID_OFF)';
COMMENT ON COLUMN loan_account.created_at          IS '등록일시';
COMMENT ON COLUMN loan_account.created_by          IS '등록자';
COMMENT ON COLUMN loan_account.updated_at          IS '수정일시';
COMMENT ON COLUMN loan_account.updated_by          IS '수정자';

-- ---------------------------------------------------------
-- 3. 상환 스케줄
-- ---------------------------------------------------------
CREATE SEQUENCE seq_repayment_schedule START WITH 1 INCREMENT BY 1;

CREATE TABLE repayment_schedule (
                                    schedule_id        NUMBER(19)     NOT NULL,
                                    account_id         NUMBER(19)     NOT NULL,
                                    installment_no     NUMBER(4)      NOT NULL,
                                    due_date           DATE           NOT NULL,
                                    principal_amount   NUMBER(15)     NOT NULL,
                                    interest_amount    NUMBER(15)     NOT NULL,
                                    total_amount       NUMBER(15)     NOT NULL,
                                    remaining_balance  NUMBER(15)     NOT NULL,
                                    paid_amount        NUMBER(15)     DEFAULT 0 NOT NULL,
                                    paid_date          DATE,
                                    status             VARCHAR2(20)   DEFAULT 'SCHEDULED' NOT NULL,
                                    created_at         TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
                                    created_by         VARCHAR2(50)   DEFAULT 'SYSTEM' NOT NULL,
                                    updated_at         TIMESTAMP,
                                    updated_by         VARCHAR2(50),
                                    CONSTRAINT pk_repayment_schedule          PRIMARY KEY (schedule_id),
                                    CONSTRAINT uk_repayment_schedule_no       UNIQUE (account_id, installment_no),
                                    CONSTRAINT fk_repayment_schedule_account  FOREIGN KEY (account_id) REFERENCES loan_account (account_id),
                                    CONSTRAINT ck_repayment_schedule_amounts  CHECK (principal_amount >= 0 AND interest_amount >= 0
                                        AND total_amount = principal_amount + interest_amount),
                                    CONSTRAINT ck_repayment_schedule_paid     CHECK (paid_amount >= 0 AND paid_amount <= total_amount),
                                    CONSTRAINT ck_repayment_schedule_status   CHECK (status IN ('SCHEDULED', 'PAID', 'OVERDUE'))
);

-- 연체 판정 배치(Step 15)용: "상환일이 지났는데 아직 예정 상태인 회차" 조회
CREATE INDEX idx_repayment_schedule_due ON repayment_schedule (due_date, status);

COMMENT ON TABLE  repayment_schedule                   IS '상환스케줄';
COMMENT ON COLUMN repayment_schedule.schedule_id       IS '스케줄ID';
COMMENT ON COLUMN repayment_schedule.account_id        IS '계좌ID';
COMMENT ON COLUMN repayment_schedule.installment_no    IS '회차';
COMMENT ON COLUMN repayment_schedule.due_date          IS '상환예정일';
COMMENT ON COLUMN repayment_schedule.principal_amount  IS '상환원금(원)';
COMMENT ON COLUMN repayment_schedule.interest_amount   IS '이자(원)';
COMMENT ON COLUMN repayment_schedule.total_amount      IS '납입합계(원) = 원금 + 이자';
COMMENT ON COLUMN repayment_schedule.remaining_balance IS '상환후잔액(원) - 예정';
COMMENT ON COLUMN repayment_schedule.paid_amount       IS '실제납입액(원)';
COMMENT ON COLUMN repayment_schedule.paid_date         IS '실제납입일';
COMMENT ON COLUMN repayment_schedule.status            IS '회차상태(SCHEDULED/PAID/OVERDUE)';
COMMENT ON COLUMN repayment_schedule.created_at        IS '등록일시';
COMMENT ON COLUMN repayment_schedule.created_by        IS '등록자';
COMMENT ON COLUMN repayment_schedule.updated_at        IS '수정일시';
COMMENT ON COLUMN repayment_schedule.updated_by        IS '수정자';