-- =========================================================
-- 08. 직원(로그인 사용자)
--   - 비밀번호는 BCrypt 해시만 저장 (원문 저장 금지)
--   - 관리자 계정은 서버 시작 시 환경 변수(ADMIN_PASSWORD)로 생성 → 이 파일에 계정 데이터 없음
-- =========================================================

CREATE SEQUENCE seq_staff START WITH 1 INCREMENT BY 1;

CREATE TABLE staff (
                       staff_id        NUMBER(19)          NOT NULL,
                       login_id        VARCHAR2(30)        NOT NULL,
                       password_hash   VARCHAR2(100)       NOT NULL,
                       staff_name      VARCHAR2(50 CHAR)   NOT NULL,
                       role            VARCHAR2(20)        DEFAULT 'ADMIN'  NOT NULL,
                       status          VARCHAR2(20)        DEFAULT 'ACTIVE' NOT NULL,
                       last_login_at   TIMESTAMP,
                       created_at      TIMESTAMP           DEFAULT SYSTIMESTAMP NOT NULL,
                       created_by      VARCHAR2(50)        DEFAULT 'SYSTEM'     NOT NULL,
                       updated_at      TIMESTAMP,
                       updated_by      VARCHAR2(50),
                       CONSTRAINT pk_staff          PRIMARY KEY (staff_id),
                       CONSTRAINT uk_staff_login_id UNIQUE (login_id),
                       CONSTRAINT ck_staff_role     CHECK (role IN ('ADMIN')),
                       CONSTRAINT ck_staff_status   CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

COMMENT ON TABLE  staff               IS '직원(로그인 사용자)';
COMMENT ON COLUMN staff.staff_id      IS '직원ID';
COMMENT ON COLUMN staff.login_id      IS '로그인ID';
COMMENT ON COLUMN staff.password_hash IS '비밀번호 해시(BCrypt)';
COMMENT ON COLUMN staff.staff_name    IS '직원명';
COMMENT ON COLUMN staff.role          IS '역할(ADMIN). 역할 분리 시 확장';
COMMENT ON COLUMN staff.status        IS '상태(ACTIVE 사용, INACTIVE 사용중지)';
COMMENT ON COLUMN staff.last_login_at IS '마지막 로그인 일시';