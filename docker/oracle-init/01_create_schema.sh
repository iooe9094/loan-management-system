#!/bin/bash
# =========================================================
# 여신관리시스템 DB 초기화
#   Free 이미지는 startup 스크립트로 실행됨 → 컨테이너가 시작될 때마다 호출
#   0) loan 계정이 이미 있으면 건너뜀 (멱등)
#   1) FREEPDB1에 loan 계정 생성 + 필요한 권한만 부여
#   2) /opt/oracle/scripts/app-db/*.sql 을 loan 계정으로 파일 이름 순서대로 실행
#
# 주의: Oracle 이미지는 이 파일을 source(.)로 실행하므로 exit 대신 return을 사용
# 비밀번호는 명령 인자가 아니라 here-document(<<EOF)로 전달 → 프로세스 목록(ps)에 노출되지 않음
# 중간에 실패하면 계정만 남을 수 있음 → docker compose down -v 후 다시 실행
# =========================================================

export NLS_LANG=AMERICAN_AMERICA.AL32UTF8      # 한글 주석·메시지 깨짐 방지
SQLPLUS="${ORACLE_HOME}/bin/sqlplus"
APP_DB_DIR=/opt/oracle/scripts/app-db

if [ -z "${LOAN_DB_PASSWORD}" ]; then
    echo "[loan-init] LOAN_DB_PASSWORD가 없어 초기화를 건너뜁니다."
    return 1
fi

# 0) 이미 초기화됐는지 확인
LOAN_USER_COUNT=$("${SQLPLUS}" -s / as sysdba <<EOF
SET HEADING OFF FEEDBACK OFF PAGESIZE 0
ALTER SESSION SET CONTAINER = FREEPDB1;
SELECT COUNT(*) FROM dba_users WHERE username = 'LOAN';
EXIT
EOF
)
LOAN_USER_COUNT=$(echo "${LOAN_USER_COUNT}" | tr -d '[:space:]')

if [ "${LOAN_USER_COUNT}" = "1" ]; then
    echo "[loan-init] loan 계정이 이미 있어 초기화를 건너뜁니다."
    return 0
fi

echo "[loan-init] 1/2 loan 계정 생성"
"${SQLPLUS}" -s / as sysdba <<EOF
WHENEVER SQLERROR EXIT FAILURE
ALTER SESSION SET CONTAINER = FREEPDB1;
CREATE USER loan IDENTIFIED BY "${LOAN_DB_PASSWORD}"
    DEFAULT TABLESPACE users
    QUOTA UNLIMITED ON users;
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE, CREATE TRIGGER TO loan;
EXIT
EOF
if [ $? -ne 0 ]; then
    echo "[loan-init] 계정 생성 실패"
    return 1
fi

echo "[loan-init] 2/2 스키마 스크립트 실행"
for f in "${APP_DB_DIR}"/*.sql; do
    echo "[loan-init]   실행: $(basename "${f}")"
    "${SQLPLUS}" -s /nolog <<EOF
WHENEVER SQLERROR EXIT FAILURE
CONNECT loan/"${LOAN_DB_PASSWORD}"@//localhost:1521/FREEPDB1
@${f}
EXIT
EOF
    if [ $? -ne 0 ]; then
        echo "[loan-init] 실패: $(basename "${f}")"
        return 1
    fi
done

echo "[loan-init] 완료"