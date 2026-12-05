-- =========================================================
-- 02_loan_product.sql
-- 대출 상품 테이블 및 시퀀스
-- 실행 계정: LOAN (FREEPDB1)
-- =========================================================

CREATE SEQUENCE seq_loan_product START WITH 1 INCREMENT BY 1;

CREATE TABLE loan_product (
                              product_id        NUMBER(19)          NOT NULL,
                              product_code      VARCHAR2(20)        NOT NULL,
                              product_name      VARCHAR2(100 CHAR)  NOT NULL,
                              interest_rate     NUMBER(5,3)         NOT NULL,
                              min_amount        NUMBER(15)          NOT NULL,
                              max_amount        NUMBER(15)          NOT NULL,
                              min_term_months   NUMBER(3)           NOT NULL,
                              max_term_months   NUMBER(3)           NOT NULL,
                              repayment_method  VARCHAR2(20)        NOT NULL,
                              status            VARCHAR2(10)        DEFAULT 'ACTIVE' NOT NULL,
                              created_at        TIMESTAMP           DEFAULT SYSTIMESTAMP NOT NULL,
                              created_by        VARCHAR2(50)        DEFAULT 'SYSTEM' NOT NULL,
                              updated_at        TIMESTAMP,
                              updated_by        VARCHAR2(50),
                              CONSTRAINT pk_loan_product          PRIMARY KEY (product_id),
                              CONSTRAINT uk_loan_product_code     UNIQUE (product_code),
                              CONSTRAINT ck_loan_product_rate     CHECK (interest_rate > 0 AND interest_rate <= 20),
                              CONSTRAINT ck_loan_product_amount   CHECK (min_amount > 0 AND min_amount <= max_amount),
                              CONSTRAINT ck_loan_product_term     CHECK (min_term_months > 0 AND min_term_months <= max_term_months),
                              CONSTRAINT ck_loan_product_method   CHECK (repayment_method IN ('EQUAL_PAYMENT', 'EQUAL_PRINCIPAL', 'BULLET')),
                              CONSTRAINT ck_loan_product_status   CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

COMMENT ON TABLE  loan_product                  IS '대출상품';
COMMENT ON COLUMN loan_product.product_id       IS '상품ID';
COMMENT ON COLUMN loan_product.product_code     IS '상품코드';
COMMENT ON COLUMN loan_product.product_name     IS '상품명';
COMMENT ON COLUMN loan_product.interest_rate    IS '연금리(%)';
COMMENT ON COLUMN loan_product.min_amount       IS '최소대출금액(원)';
COMMENT ON COLUMN loan_product.max_amount       IS '최대대출금액(원)';
COMMENT ON COLUMN loan_product.min_term_months  IS '최소대출기간(개월)';
COMMENT ON COLUMN loan_product.max_term_months  IS '최대대출기간(개월)';
COMMENT ON COLUMN loan_product.repayment_method IS '상환방식(EQUAL_PAYMENT/EQUAL_PRINCIPAL/BULLET)';
COMMENT ON COLUMN loan_product.status           IS '판매상태(ACTIVE/INACTIVE)';
COMMENT ON COLUMN loan_product.created_at       IS '등록일시';
COMMENT ON COLUMN loan_product.created_by       IS '등록자';
COMMENT ON COLUMN loan_product.updated_at       IS '수정일시';
COMMENT ON COLUMN loan_product.updated_by       IS '수정자';

-- 샘플 상품
INSERT INTO loan_product (product_id, product_code, product_name, interest_rate,
                          min_amount, max_amount, min_term_months, max_term_months, repayment_method)
VALUES (seq_loan_product.NEXTVAL, 'CREDIT-001', '직장인 신용대출', 5.500,
        1000000, 50000000, 12, 60, 'EQUAL_PAYMENT');

INSERT INTO loan_product (product_id, product_code, product_name, interest_rate,
                          min_amount, max_amount, min_term_months, max_term_months, repayment_method)
VALUES (seq_loan_product.NEXTVAL, 'CREDIT-002', '중금리 신용대출', 12.900,
        1000000, 20000000, 6, 36, 'EQUAL_PRINCIPAL');

INSERT INTO loan_product (product_id, product_code, product_name, interest_rate,
                          min_amount, max_amount, min_term_months, max_term_months, repayment_method)
VALUES (seq_loan_product.NEXTVAL, 'CREDIT-003', '단기 운영자금대출', 8.000,
        5000000, 100000000, 3, 12, 'BULLET');