-- =========================================================
-- 06_repayment_transaction.sql
-- 상환 거래 내역 (추가 전용)
-- 실행 계정: LOAN (FREEPDB1)
-- 선행 조건: 05_loan_account.sql
-- =========================================================

CREATE SEQUENCE seq_repayment_transaction START WITH 1 INCREMENT BY 1;

CREATE TABLE repayment_transaction (
                                       transaction_id           NUMBER(19)     NOT NULL,
                                       account_id               NUMBER(19)     NOT NULL,
                                       schedule_id              NUMBER(19)     NOT NULL,
                                       transaction_type         VARCHAR2(20)   DEFAULT 'REPAYMENT' NOT NULL,
                                       amount                   NUMBER(15)     NOT NULL,
                                       principal_amount         NUMBER(15)     NOT NULL,
                                       interest_amount          NUMBER(15)     NOT NULL,
                                       overdue_interest_amount  NUMBER(15)     DEFAULT 0 NOT NULL,
                                       balance_after            NUMBER(15)     NOT NULL,
                                       transaction_date         DATE           NOT NULL,
                                       created_at               TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
                                       created_by               VARCHAR2(50)   NOT NULL,
                                       CONSTRAINT pk_repayment_transaction        PRIMARY KEY (transaction_id),
                                       CONSTRAINT fk_repay_tx_account             FOREIGN KEY (account_id)  REFERENCES loan_account (account_id),
                                       CONSTRAINT fk_repay_tx_schedule            FOREIGN KEY (schedule_id) REFERENCES repayment_schedule (schedule_id),
                                       CONSTRAINT ck_repay_tx_type                CHECK (transaction_type IN ('REPAYMENT')),
                                       CONSTRAINT ck_repay_tx_amounts             CHECK (principal_amount >= 0 AND interest_amount >= 0
                                           AND overdue_interest_amount >= 0
                                           AND amount = principal_amount + interest_amount + overdue_interest_amount),
                                       CONSTRAINT ck_repay_tx_balance             CHECK (balance_after >= 0)
);

-- 계좌별 거래 내역 조회용 (account_id로 시작 → FK 인덱스 역할도 함)
CREATE INDEX idx_repay_tx_account_date ON repayment_transaction (account_id, transaction_date);
-- 회차 FK 인덱스
CREATE INDEX idx_repay_tx_schedule     ON repayment_transaction (schedule_id);

COMMENT ON TABLE  repayment_transaction                         IS '상환거래내역 (추가 전용)';
COMMENT ON COLUMN repayment_transaction.transaction_id          IS '거래ID';
COMMENT ON COLUMN repayment_transaction.account_id              IS '계좌ID';
COMMENT ON COLUMN repayment_transaction.schedule_id             IS '납입회차 스케줄ID';
COMMENT ON COLUMN repayment_transaction.transaction_type        IS '거래유형(REPAYMENT)';
COMMENT ON COLUMN repayment_transaction.amount                  IS '거래금액(원) = 원금 + 이자 + 연체이자';
COMMENT ON COLUMN repayment_transaction.principal_amount        IS '원금(원)';
COMMENT ON COLUMN repayment_transaction.interest_amount         IS '이자(원)';
COMMENT ON COLUMN repayment_transaction.overdue_interest_amount IS '연체이자(원)';
COMMENT ON COLUMN repayment_transaction.balance_after           IS '거래후 대출잔액(원)';
COMMENT ON COLUMN repayment_transaction.transaction_date        IS '거래일';
COMMENT ON COLUMN repayment_transaction.created_at              IS '처리일시';
COMMENT ON COLUMN repayment_transaction.created_by              IS '처리자';