-- =========================================================
-- 09. 고객 실명번호 (주민등록번호) 암호화 저장
--   - 원문은 저장하지 않음
--   - enc   : AES-256-GCM 암호문 (복호화 가능, 키 필요)
--   - hash  : HMAC-SHA256 검색 해시 (중복 확인·정확 일치 검색)
--   - masked: 화면 표시용 (900515-1******)
-- =========================================================

ALTER TABLE customer ADD (
    resident_no_enc     VARCHAR2(200),
    resident_no_hash    VARCHAR2(64),
    resident_no_masked  VARCHAR2(14)
);

-- 세 컬럼은 모두 비어 있거나 모두 채워져 있어야 함 (일부만 저장되는 사고 방지)
ALTER TABLE customer ADD CONSTRAINT ck_customer_resident_no CHECK (
    (resident_no_enc IS NULL AND resident_no_hash IS NULL AND resident_no_masked IS NULL)
        OR
    (resident_no_enc IS NOT NULL AND resident_no_hash IS NOT NULL AND resident_no_masked IS NOT NULL)
    );

-- 같은 실명번호 중복 등록 방지 (NULL은 여러 건 허용됨 → 기존 고객 영향 없음)
CREATE UNIQUE INDEX uk_customer_resident_no_hash ON customer (resident_no_hash);

COMMENT ON COLUMN customer.resident_no_enc    IS '실명번호 암호문(AES-256-GCM)';
COMMENT ON COLUMN customer.resident_no_hash   IS '실명번호 검색 해시(HMAC-SHA256)';
COMMENT ON COLUMN customer.resident_no_masked IS '실명번호 마스킹(화면 표시용)';