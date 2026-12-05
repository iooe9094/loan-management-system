-- =========================================================
-- 01_customer.sql
-- 고객 테이블 및 시퀀스
-- 실행 계정: LOAN (FREEPDB1)
-- =========================================================

-- 고객번호 시퀀스
CREATE SEQUENCE seq_customer START WITH 1 INCREMENT BY 1;

-- 고객 테이블
CREATE TABLE customer (
                          customer_id    NUMBER(19)         NOT NULL,
                          customer_name  VARCHAR2(50 CHAR)  NOT NULL,
                          birth_date     DATE               NOT NULL,
                          phone          VARCHAR2(20)       NOT NULL,
                          email          VARCHAR2(100),
                          status         VARCHAR2(10)       DEFAULT 'ACTIVE' NOT NULL,
                          created_at     TIMESTAMP          DEFAULT SYSTIMESTAMP NOT NULL,
                          created_by     VARCHAR2(50)       DEFAULT 'SYSTEM' NOT NULL,
                          updated_at     TIMESTAMP,
                          updated_by     VARCHAR2(50),
                          CONSTRAINT pk_customer        PRIMARY KEY (customer_id),
                          CONSTRAINT ck_customer_status CHECK (status IN ('ACTIVE', 'CLOSED'))
);

-- 코멘트
COMMENT ON TABLE  customer               IS '고객';
COMMENT ON COLUMN customer.customer_id   IS '고객번호';
COMMENT ON COLUMN customer.customer_name IS '고객명';
COMMENT ON COLUMN customer.birth_date    IS '생년월일';
COMMENT ON COLUMN customer.phone         IS '휴대폰번호';
COMMENT ON COLUMN customer.email         IS '이메일';
COMMENT ON COLUMN customer.status        IS '상태(ACTIVE/CLOSED)';
COMMENT ON COLUMN customer.created_at    IS '등록일시';
COMMENT ON COLUMN customer.created_by    IS '등록자';
COMMENT ON COLUMN customer.updated_at    IS '수정일시';
COMMENT ON COLUMN customer.updated_by    IS '수정자';