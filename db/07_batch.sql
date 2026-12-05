-- =========================================================
-- 07_batch.sql
-- 영업일(시스템 기준일), 배치 실행 이력
-- 실행 계정: LOAN (FREEPDB1)
-- =========================================================

-- ---------------------------------------------------------
-- 1. 영업일 (행 1개만 허용)
-- ---------------------------------------------------------
CREATE TABLE business_date (
                               date_id        NUMBER(1)      DEFAULT 1 NOT NULL,
                               business_date  DATE           NOT NULL,
                               updated_at     TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
                               updated_by     VARCHAR2(50)   DEFAULT 'SYSTEM' NOT NULL,
                               CONSTRAINT pk_business_date        PRIMARY KEY (date_id),
                               CONSTRAINT ck_business_date_single CHECK (date_id = 1)
);

COMMENT ON TABLE  business_date               IS '영업일(시스템 기준일) - 단일 행';
COMMENT ON COLUMN business_date.date_id       IS '고정값 1';
COMMENT ON COLUMN business_date.business_date IS '현재 영업일';
COMMENT ON COLUMN business_date.updated_at    IS '변경일시';
COMMENT ON COLUMN business_date.updated_by    IS '변경자';

-- 초기값: 오늘
INSERT INTO business_date (date_id, business_date) VALUES (1, TRUNC(SYSDATE));

-- ---------------------------------------------------------
-- 2. 배치 실행 이력
-- ---------------------------------------------------------
CREATE SEQUENCE seq_batch_job_history START WITH 1 INCREMENT BY 1;

CREATE TABLE batch_job_history (
                                   history_id       NUMBER(19)           NOT NULL,
                                   job_name         VARCHAR2(50)         NOT NULL,
                                   base_date        DATE                 NOT NULL,
                                   status           VARCHAR2(20)         NOT NULL,
                                   processed_count  NUMBER(10)           DEFAULT 0 NOT NULL,
                                   message          VARCHAR2(1000 CHAR),
                                   started_at       TIMESTAMP            DEFAULT SYSTIMESTAMP NOT NULL,
                                   ended_at         TIMESTAMP,
                                   executed_by      VARCHAR2(50)         NOT NULL,
                                   CONSTRAINT pk_batch_job_history     PRIMARY KEY (history_id),
                                   CONSTRAINT ck_batch_job_status      CHECK (status IN ('RUNNING', 'SUCCESS', 'FAILED'))
);

CREATE INDEX idx_batch_job_history_name ON batch_job_history (job_name, base_date);

COMMENT ON TABLE  batch_job_history                 IS '배치 실행 이력';
COMMENT ON COLUMN batch_job_history.history_id      IS '이력ID';
COMMENT ON COLUMN batch_job_history.job_name        IS '배치명';
COMMENT ON COLUMN batch_job_history.base_date       IS '기준일(영업일)';
COMMENT ON COLUMN batch_job_history.status          IS '상태(RUNNING/SUCCESS/FAILED)';
COMMENT ON COLUMN batch_job_history.processed_count IS '처리건수';
COMMENT ON COLUMN batch_job_history.message         IS '결과 메시지 또는 실패 사유';
COMMENT ON COLUMN batch_job_history.started_at      IS '시작일시';
COMMENT ON COLUMN batch_job_history.ended_at        IS '종료일시';
COMMENT ON COLUMN batch_job_history.executed_by     IS '실행자(SCHEDULER 또는 사용자ID)';