-- =========================================================
-- 10. 개인정보 접속기록
--   - 누가, 언제, 어디서, 누구의 정보를, 무슨 일로, 왜
--   - 고객 테이블과 FK 없음: 고객 정보가 파기돼도 기록은 보존
--   - 추가만 허용 (수정·삭제 금지는 18-4에서 트리거로 강제)
-- =========================================================

CREATE SEQUENCE seq_privacy_access_log START WITH 1 INCREMENT BY 1;

CREATE TABLE privacy_access_log (
                                    log_id        NUMBER(19)          NOT NULL,
                                    accessed_by   VARCHAR2(50)        NOT NULL,
                                    accessed_at   TIMESTAMP           DEFAULT SYSTIMESTAMP NOT NULL,
                                    client_ip     VARCHAR2(45),
                                    access_type   VARCHAR2(30)        NOT NULL,
                                    target_type   VARCHAR2(30)        NOT NULL,
                                    target_id     NUMBER(19)          NOT NULL,
                                    reason        VARCHAR2(200 CHAR)  NOT NULL,
                                    CONSTRAINT pk_privacy_access_log  PRIMARY KEY (log_id),
                                    CONSTRAINT ck_privacy_access_type CHECK (access_type IN ('UNMASK')),
                                    CONSTRAINT ck_privacy_target_type CHECK (target_type IN ('CUSTOMER'))
);

-- 특정 고객의 정보를 누가 봤나 / 특정 직원이 무엇을 봤나
CREATE INDEX idx_privacy_log_target   ON privacy_access_log (target_type, target_id, accessed_at);
CREATE INDEX idx_privacy_log_accessor ON privacy_access_log (accessed_by, accessed_at);

COMMENT ON TABLE  privacy_access_log             IS '개인정보 접속기록';
COMMENT ON COLUMN privacy_access_log.log_id      IS '기록ID';
COMMENT ON COLUMN privacy_access_log.accessed_by IS '처리자(로그인ID)';
COMMENT ON COLUMN privacy_access_log.accessed_at IS '접속일시';
COMMENT ON COLUMN privacy_access_log.client_ip   IS '접속지 IP';
COMMENT ON COLUMN privacy_access_log.access_type IS '수행업무(UNMASK 원문 조회)';
COMMENT ON COLUMN privacy_access_log.target_type IS '대상 구분(CUSTOMER)';
COMMENT ON COLUMN privacy_access_log.target_id   IS '대상ID(고객번호)';
COMMENT ON COLUMN privacy_access_log.reason      IS '조회 사유';