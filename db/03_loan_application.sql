-- =========================================================
-- 03_loan_application.sql
-- 대출 신청 테이블 및 시퀀스
-- 실행 계정: LOAN (FREEPDB1)
-- 선행 조건: 01_customer.sql, 02_loan_product.sql
-- =========================================================

CREATE SEQUENCE seq_loan_application START WITH 1 INCREMENT BY 1;

CREATE TABLE loan_application (
                                  application_id    NUMBER(19)          NOT NULL,
                                  customer_id       NUMBER(19)          NOT NULL,
                                  product_id        NUMBER(19)          NOT NULL,
                                  requested_amount  NUMBER(15)          NOT NULL,
                                  term_months       NUMBER(3)           NOT NULL,
                                  applied_rate      NUMBER(5,3)         NOT NULL,
                                  repayment_method  VARCHAR2(20)        NOT NULL,
                                  annual_income     NUMBER(15)          NOT NULL,
                                  loan_purpose      VARCHAR2(200 CHAR)  NOT NULL,
                                  status            VARCHAR2(20)        DEFAULT 'RECEIVED' NOT NULL,
                                  created_at        TIMESTAMP           DEFAULT SYSTIMESTAMP NOT NULL,
                                  created_by        VARCHAR2(50)        DEFAULT 'SYSTEM' NOT NULL,
                                  updated_at        TIMESTAMP,
                                  updated_by        VARCHAR2(50),
                                  CONSTRAINT pk_loan_application          PRIMARY KEY (application_id),
                                  CONSTRAINT fk_loan_application_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
                                  CONSTRAINT fk_loan_application_product  FOREIGN KEY (product_id)  REFERENCES loan_product (product_id),
                                  CONSTRAINT ck_loan_application_amount   CHECK (requested_amount > 0),
                                  CONSTRAINT ck_loan_application_term     CHECK (term_months > 0),
                                  CONSTRAINT ck_loan_application_rate     CHECK (applied_rate > 0 AND applied_rate <= 20),
                                  CONSTRAINT ck_loan_application_income   CHECK (annual_income >= 0),
                                  CONSTRAINT ck_loan_application_method   CHECK (repayment_method IN ('EQUAL_PAYMENT', 'EQUAL_PRINCIPAL', 'BULLET')),
                                  CONSTRAINT ck_loan_application_status   CHECK (status IN ('RECEIVED', 'REVIEWING', 'APPROVED', 'REJECTED', 'CANCELLED'))
);

-- FK 컬럼 인덱스 (Oracle은 FK 인덱스를 자동 생성하지 않음)
CREATE INDEX idx_loan_application_customer ON loan_application (customer_id);
CREATE INDEX idx_loan_application_product  ON loan_application (product_id);
-- 상태별 조회용 (심사 대기 목록 등)
CREATE INDEX idx_loan_application_status   ON loan_application (status);

COMMENT ON TABLE  loan_application                  IS '대출신청';
COMMENT ON COLUMN loan_application.application_id   IS '신청ID';
COMMENT ON COLUMN loan_application.customer_id      IS '고객번호';
COMMENT ON COLUMN loan_application.product_id       IS '상품ID';
COMMENT ON COLUMN loan_application.requested_amount IS '신청금액(원)';
COMMENT ON COLUMN loan_application.term_months      IS '대출기간(개월)';
COMMENT ON COLUMN loan_application.applied_rate     IS '적용금리(%) - 신청시점 상품금리';
COMMENT ON COLUMN loan_application.repayment_method IS '상환방식 - 신청시점 상품 상환방식';
COMMENT ON COLUMN loan_application.annual_income    IS '연소득(원)';
COMMENT ON COLUMN loan_application.loan_purpose     IS '자금용도';
COMMENT ON COLUMN loan_application.status           IS '신청상태(RECEIVED/REVIEWING/APPROVED/REJECTED/CANCELLED)';
COMMENT ON COLUMN loan_application.created_at       IS '접수일시';
COMMENT ON COLUMN loan_application.created_by       IS '접수자';
COMMENT ON COLUMN loan_application.updated_at       IS '수정일시';
COMMENT ON COLUMN loan_application.updated_by       IS '수정자';