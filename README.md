# 여신관리시스템 (loan-management-system)

은행 여신 업무 **접수 → 심사 → 실행 → 상환 → 연체 관리 → 현황 통계**를 처리하는 **내부 직원용 백엔드 API**입니다.
화면은 별도 저장소 **[loan-management-frontend](https://github.com/iooe9094/loan-management-frontend)**(은행 단말형 React 화면)에 있고,
Docker Compose로 **DB · 백엔드 · 화면(nginx)**을 한 번에 실행할 수 있습니다.

![여신 현황 화면](https://github.com/iooe9094/loan-management-frontend/raw/HEAD/docs/screenshots/06-dashboard.png)

| 구분 | 기술 |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1, Spring Security 7 |
| Data Access | MyBatis (XML Mapper) |
| Database | Oracle AI Database 26ai Free (Docker) |
| API 문서 | springdoc-openapi (Swagger UI) |
| Test | JUnit 5, AssertJ |
| Frontend | React 19 + TypeScript + Ant Design → [loan-management-frontend](https://github.com/iooe9094/loan-management-frontend) |
| 배포 | Docker Compose (Oracle · Spring Boot · nginx) |

## 만든 이유

C#/.NET 기반 ERP를 개발해 온 경험을 바탕으로, 금융권에서 널리 쓰는 **Java · Spring · Oracle** 환경에서
실제 여신 업무 규칙(금리 스냅샷, 영업일, 연체이자, 개인정보 보호)을 구현해 보기 위해 만들었습니다.
여신 실무 경험에서 익힌 업무 흐름과 내부통제 관점을 코드로 옮기는 데 중점을 두었습니다.

## 구성

```mermaid
flowchart LR
    B[브라우저] -->|":8088"| W["web (nginx)<br/>화면 파일 · 보안 헤더"]
    W -->|"/api/ 요청 전달"| A["app (Spring Boot)<br/>외부 포트 없음"]
    A --> D[("oracle<br/>Oracle 26ai Free")]
```

- 외부에 열린 포트는 **nginx 하나**뿐이고, 백엔드와 DB는 Docker 내부 네트워크에서만 접근합니다.
- 화면과 API가 **같은 주소(same-origin)**에서 제공되므로 CORS 설정이 필요 없고, 세션 쿠키를 `SameSite=Strict`로 둘 수 있습니다.

## 업무 흐름

### 대출 신청 상태

```mermaid
stateDiagram-v2
    [*] --> RECEIVED : 접수
    RECEIVED --> REVIEWING : 심사 시작
    RECEIVED --> CANCELLED : 취소
    REVIEWING --> APPROVED : 승인 (승인금액 ≤ 신청금액)
    REVIEWING --> REJECTED : 거절 (사유 필수)
    REVIEWING --> CANCELLED : 취소
    APPROVED --> EXECUTED : 대출 실행
    REJECTED --> [*]
    CANCELLED --> [*]
    EXECUTED --> [*]
```

### 대출 계좌 상태

```mermaid
stateDiagram-v2
    [*] --> ACTIVE : 실행 (상환 스케줄 생성)
    ACTIVE --> OVERDUE : 상환예정일 경과 (연체 판정 배치)
    OVERDUE --> ACTIVE : 연체 회차 모두 상환 (연체이자 포함)
    ACTIVE --> PAID_OFF : 마지막 회차 상환
    PAID_OFF --> [*]
```

## 주요 기능

| 영역 | 기능 |
|---|---|
| 고객 | 등록(실명번호 암호화), 조회(마스킹), 원문 조회(사유·접속기록), 실명번호 검색 |
| 대출 상품 | 금리·한도·기간·상환방식 관리, 판매 상태 변경 |
| 신청·심사 | 접수 시 금리 스냅샷, 상태 전이 검증, 모든 상태 변경 이력 |
| 실행·계좌 | 원리금균등·원금균등·만기일시 상환 스케줄 생성, 끝전 처리 |
| 상환 | 회차 상환, 연체이자(약정금리 + 3%p, 최고 20%, 일할) 포함, 납입 예정액 조회 |
| 영업일·배치 | 영업일 관리, 연체 판정 배치(매일 00:30 + 수동 실행), 실행 이력 |
| 통계 | 대시보드(연체율), 상품별(ROLLUP), 고객별(잔액 순위), 월별 추이, 연체 구간별 |
| 인증·감사 | 세션 로그인, CSRF 토큰, 모든 변경에 처리자 기록, 개인정보 접속기록 |

## 핵심 설계 포인트

### 1. 금액 계산의 정확성
- 모든 금액은 `BigDecimal`, 회차 이자는 원 미만 절사, **마지막 회차에서 끝전 정리**
- 상환 스케줄 계산기와 연체이자 계산기는 **DB 없이 단위 테스트**로 검증
- 접수 시점의 상품 금리를 신청 건에 **스냅샷**으로 저장 → 이후 상품 금리가 바뀌어도 약정 금리 유지
- 금액·이자·통계는 **모두 서버에서 계산**하고, 화면은 받은 값을 표시만 합니다(화면과 원장의 불일치 방지).

### 2. 상태 전이와 동시성
- 상태 전이 규칙을 `enum`의 `switch` 식으로 표현 → 새 상태를 추가하면 **처리하지 않은 분기가 컴파일 오류**로 드러남
- 상태 변경은 `UPDATE ... WHERE status = 기대상태`로 **낙관적 락** (동시 승인·취소 충돌 시 409)
- 상환은 `SELECT ... FOR UPDATE WAIT 5`로 계좌를 **비관적 락** (같은 계좌 동시 상환 방지, 대기 초과 시 409)
- 중복 실행 방지: 서비스 검증 + 상태 조건 UPDATE + `application_id` 유니크 제약 **3중 방어**

### 3. 영업일과 시스템 일시의 분리
- 거래일·실행일·납입일은 **영업일**, `created_at`·`updated_at`은 **실제 시각**(감사용)
- 연체 여부·연체이자는 배치 상태값이 아니라 **`상환예정일 < 영업일`**로 판단 → 배치 실행 전에도 정확
- 영업일은 앞으로만 바꿀 수 있고, 변경 중 다른 직원이 먼저 바꾸면 충돌(409)로 알려 줍니다.

> **화면 캡처의 날짜가 실제 날짜보다 앞서 있는 이유**
> 연체 시나리오를 보여 주기 위해 데모 DB의 영업일을 **2027-06-15**로 앞당겼습니다.
> 그래서 캡처에서는 활성 계좌가 모두 연체 상태이고, 연체율이 100%로 보입니다.

### 4. 배치
- 연체 판정은 **대량 UPDATE 한 문장**으로 처리, 여러 번 실행해도 결과가 같음(멱등)
- 실행 이력은 `REQUIRES_NEW`로 **본 작업과 분리 커밋** → 본 작업이 롤백돼도 실패 기록은 남음
- 트랜잭션 처리 클래스를 분리해 **self-invocation으로 `@Transactional`이 무시되는 문제** 방지

### 5. 통계 SQL
- `WITH`(CTE), 조건부 집계, `GROUP BY ROLLUP`(합계 행), `RANK`·`RATIO_TO_REPORT`(분석 함수), `CONNECT BY`(빈 달 채우기)
- 연체 정의를 **공통 SQL 조각 하나**로 관리해 모든 화면의 연체율이 일치
- 월별 누적 순증감(실행액 − 상환 원금) = 현재 총 대출잔액 → **거래 기록과 계좌 잔액 대사**

### 6. 인증·보안
- 세션 로그인, BCrypt 해시, 관리자 계정은 환경 변수로 최초 생성(저장소에 비밀번호 없음)
- 아이디·비밀번호 오류를 **같은 메시지**로(계정 열거 방지), 로그인 시 **세션 재발급**(세션 고정 방지)
- 쿠키 `HttpOnly` + `SameSite=Strict`, 직전 로그인 일시 안내, 요청 객체 `toString()`에서 비밀번호 가림
- **CSRF 토큰**: 쿠키 `XSRF-TOKEN`의 값을 헤더 `X-XSRF-TOKEN`으로 보내야 상태 변경 요청이 처리됩니다.
  로그인 직후 토큰을 **새로 발급**하고, 토큰 오류는 일반 권한 오류(`ACCESS_DENIED`)와 구분해 `CSRF_TOKEN_INVALID`로 응답합니다.

### 7. 개인정보 보호
| 위협 | 대응 |
|---|---|
| 화면 노출 | 이름·연락처·이메일·실명번호 **마스킹** (형식을 모르면 전부 가림) |
| DB·백업 유출 | 실명번호 **AES-256-GCM 암호화**, 원문 미저장, 마스터 키에서 용도별 키 파생 |
| 해시 사전 공격 | 중복 확인·검색은 평문 SHA-256 대신 **HMAC-SHA256** |
| URL·접근 로그 노출 | 실명번호 검색은 **POST 본문**으로 |
| 내부자 무단 열람 | 원문 조회는 **사유 필수 + 접속기록 선저장**, 기록 실패 시 원문 미제공 |
| 기록 조작 | 이력 테이블 **수정·삭제를 DB 트리거로 금지** |
| 접속 IP 위조 | **신뢰하는 프록시가 붙인** `X-Forwarded-For`만 사용 (아래 8번) |
| 로그 유출 | 기본 로그 수준 `info`(SQL 파라미터 미출력), 개발 환경만 `debug` |

### 8. 접속기록의 실제 IP
프록시(nginx) 뒤에서는 `getRemoteAddr()`가 nginx의 IP가 됩니다. 그렇다고 `X-Forwarded-For`를 그대로 믿으면 **사용자가 헤더를 꾸며 다른 IP로 기록**할 수 있습니다.
- `server.forward-headers-strategy: native` + `server.tomcat.remoteip.internal-proxies`로 **지정한 프록시에서 온 요청만** 헤더를 반영합니다.
- 로컬 실행: `127.0.0.1`·`::1`만 신뢰 (Vite 개발 서버의 프록시)
- Docker 실행: nginx 컨테이너의 **고정 IP(`172.28.0.10`) 하나만** 신뢰
- nginx와 Vite 프록시는 사용자가 보낸 `X-Forwarded-For`를 **덧붙이지 않고 실제 접속 IP로 덮어씁니다.**

### 9. 운영 기본값은 안전한 쪽으로
설정을 빠뜨렸을 때 **덜 위험한 쪽**이 기본값입니다.
- SQL 상세 로그, Swagger 문서: 기본 **꺼짐**, `dev` 프로필에서만 켜짐 (Docker 실행은 기본 프로필)
- 암호화 키·DB 비밀번호가 없으면 **서버 시작 실패**, Docker Compose도 필수 값이 없으면 **실행 거부**
- 컨테이너는 **root가 아닌 사용자**로 실행, 빌드 도구가 빠진 **실행 전용 이미지**(multi-stage build)

## 실행 방법

### A. 전체 실행 (Docker Compose) — 화면까지 한 번에

**사전 준비:** Docker Desktop

두 저장소를 **같은 폴더 안에 나란히** 받습니다. (Compose가 `../loan-management-frontend`에서 화면을 빌드합니다.)

```bash
git clone https://github.com/iooe9094/loan-management-system.git
git clone https://github.com/iooe9094/loan-management-frontend.git
cd loan-management-system
cp .env.example .env
```

`.env`를 열어 값을 채웁니다. (`.gitignore`로 제외되는 파일입니다.)

| 항목 | 내용 |
|---|---|
| `ORACLE_PWD` | DB 관리자(SYS) 비밀번호 |
| `DB_PASSWORD` | 애플리케이션 DB 계정(`loan`) 비밀번호 |
| `ADMIN_PASSWORD` | 화면 관리자(`admin`) 최초 비밀번호, 8자 이상 |
| `PII_MASTER_KEY` | 실명번호 암호화 키, `openssl rand -base64 32`로 생성 |
| `DB_PORT` (선택) | DB 포트를 PC에서 접속할 번호, 기본 1521 (이미 쓰고 있으면 변경) |
| `WEB_PORT` (선택) | 화면 포트, 기본 8088 |

```bash
docker compose --profile full up -d --build
docker compose logs -f oracle     # "[loan-init] 완료" 확인 후 Ctrl+C
```

브라우저에서 `http://localhost:8088` → `admin` / `ADMIN_PASSWORD`로 로그인합니다.

- 최초 실행 시 DB 초기화에 몇 분 걸립니다. 그동안 `app`은 DB 연결 실패로 재시작을 반복하다가, DB가 준비되면 정상 실행됩니다.
- 중지: `docker compose --profile full down` (DB 데이터는 볼륨에 남습니다)
- ⚠️ `down -v`는 **DB 볼륨까지 삭제**하므로 데이터를 지우려는 경우에만 사용하세요.

### B. 개발 실행 (로컬)

**사전 준비:** Docker Desktop, JDK 21

**1. DB 실행**

```bash
cp .env.example .env          # ORACLE_PWD, DB_PASSWORD 값 입력
docker compose up -d          # --profile full 없이 실행하면 DB만 뜹니다
docker compose logs -f        # "[loan-init] 완료" 확인 후 Ctrl+C
```

최초 실행 시 `loan` 계정과 `db/*.sql` 스키마(테이블·트리거·샘플 상품)가 자동으로 만들어집니다.

**2. 애플리케이션 설정**

프로젝트 최상위에 `config/application.yml`을 만듭니다. (`.gitignore`로 제외)

```yaml
DB_PASSWORD: '.env의 DB_PASSWORD와 같은 값'
ADMIN_PASSWORD: '관리자(admin) 최초 비밀번호, 8자 이상'
PII_MASTER_KEY: 'openssl rand -base64 32 로 생성한 값'
spring.profiles.active: dev
```

> 비밀 값은 이 파일 한 곳에만 둡니다. OS·IDE 실행 구성의 **환경 변수가 이 파일보다 우선**하므로,
> 같은 이름의 환경 변수가 있으면 이 파일의 값이 무시됩니다.

**3. 실행**

```bash
./mvnw spring-boot:run
```

**4. 화면 실행** — [loan-management-frontend](https://github.com/iooe9094/loan-management-frontend)의 실행 방법을 따릅니다.
(`npm run dev` → `http://localhost:5173`, `/api` 요청은 개발 서버가 `localhost:8080`으로 전달)

**5. API 문서** (`dev` 프로필)

`http://localhost:8080/swagger-ui/index.html`
→ `00. 인증` → `POST /api/auth/login`으로 로그인하면 이후 요청은 세션으로 인증됩니다.
Swagger UI는 CSRF 토큰을 자동으로 붙이도록 설정되어 있습니다.

### curl로 API 호출하기 (CSRF 포함)

상태를 바꾸는 요청(POST·PUT·PATCH·DELETE)에는 CSRF 토큰이 필요합니다.
쿠키 파일에 세션과 토큰을 저장하고, 토큰 값을 헤더로 보냅니다. 비밀번호는 명령어 기록에 남지 않도록 입력받아 사용합니다.

```bash
JAR=$(mktemp)
curl -s -c "$JAR" -b "$JAR" -o /dev/null -w "csrf  [%{http_code}]\n" http://localhost:8080/api/auth/csrf
TOKEN=$(awk '$6 == "XSRF-TOKEN" {print $7}' "$JAR")
printf 'admin 비밀번호: '; read -rs PW; echo
printf '{"loginId":"admin","password":"%s"}' "$PW" | curl -s -c "$JAR" -b "$JAR" -H "X-XSRF-TOKEN: $TOKEN" -H "Content-Type: application/json" --data @- -o /dev/null -w "login [%{http_code}]\n" http://localhost:8080/api/auth/login
unset PW
```

로그인하면 토큰이 새로 발급되므로, 이후 요청 전에 **토큰을 다시 읽습니다.**

```bash
curl -s -b "$JAR" -w "\n[%{http_code}]\n" http://localhost:8080/api/privacy/access-logs
TOKEN=$(awk '$6 == "XSRF-TOKEN" {print $7}' "$JAR")
curl -s -c "$JAR" -b "$JAR" -X POST -H "X-XSRF-TOKEN: $TOKEN" -o /dev/null -w "logout [%{http_code}]\n" http://localhost:8080/api/auth/logout
rm -f "$JAR"
```

| 응답 | 의미 |
|---|---|
| `403` + `CSRF_TOKEN_INVALID` | 토큰이 없거나 오래됨 → `/api/auth/csrf`를 다시 호출하거나 로그인 후 토큰을 다시 읽기 |
| `401` + `UNAUTHORIZED` | 로그인하지 않았거나 세션 만료(30분) |

### 관리자 비밀번호 재설정

관리자 계정은 **처음 한 번만** `ADMIN_PASSWORD`로 만들어지므로, 이후 `ADMIN_PASSWORD`를 바꿔도 비밀번호는 바뀌지 않습니다.
비밀번호를 잊었을 때는 다음 순서로 재설정합니다.

1. `config/application.yml`의 `ADMIN_PASSWORD`를 새 비밀번호로 바꾸고 아래 한 줄을 추가합니다.
   ```yaml
   app.admin.reset-password: true
   ```
2. 서버를 실행하고, 로그에 비밀번호 재설정 경고가 찍혔는지 확인합니다.
3. **바로 그 줄을 삭제합니다.** (켜 둔 채로 두면 서버를 시작할 때마다 다시 재설정됩니다)

### 테스트

```bash
./mvnw test
```

계산기·마스킹·암호화 등 단위 테스트와, DB에 연결해 전체 설정을 띄우는 `contextLoads` 테스트가 포함되어 있습니다.
(`contextLoads`는 DB 컨테이너와 `config/application.yml`이 필요합니다.)

## 프로젝트 구조

```
src/main/java/io/github/iooe9094/loan
├── auth          로그인, CSRF 토큰, 직원, 관리자 계정 초기화
├── customer      고객 (마스킹·암호화·원문 조회)
├── product       대출 상품
├── application   대출 신청·심사, 상태 이력
├── account       대출 실행·계좌·상환 스케줄 계산
├── repayment     상환·연체이자 계산
├── batch         영업일, 연체 판정 배치, 실행 이력, 스케줄러
├── statistics    현황·통계
├── privacy       개인정보 접속기록
└── common        예외 처리, 보안 설정, 암호화·마스킹, 공통 DTO

db/                     스키마 SQL (01 ~ 11, 파일 이름 순서대로 적용)
docker/oracle-init/     DB 컨테이너 최초 실행 시 스키마 자동 적용 스크립트
Dockerfile              백엔드 이미지 (빌드 단계 + 실행 단계, root 아닌 사용자)
docker-compose.yml      oracle (기본) + app · web (--profile full)
.env.example            Docker 실행에 필요한 설정 항목 (실제 값은 .env, 저장소 제외)
```

## 의존성 보안 점검 기록 (2026-12-06)

| 조치 | 내용 |
|---|---|
| Spring Boot 4.0.10 → **4.1.3** | 4.0 라인 OSS 지원 종료(2026-12-31) 대응. 4.1.2는 4.0.10보다 오래된 Spring Framework를 포함해 최신 패치(4.1.3)를 선택 |
| MyBatis 스타터 4.0.1 → **4.1.0** | Boot 4.1 호환 버전 확인 후 적용 |
| Tomcat 11.0.27 → **11.0.29** 고정 | 11.0.29에서 수정된 CVE 다수 반영 (`tomcat.version` 속성) |
| `mysql-connector-j` 제거 | 사용하지 않는 의존성 제거 |

**남은 항목과 판단 근거**

| 라이브러리 | 판단 | 근거 |
|---|---|---|
| logback-classic 1.5.38 | 위험 수용 | 취약점은 `SiftingAppender`(MDC 값을 파일 경로로 사용) 관련. 이 프로젝트는 기본 콘솔 로깅만 사용. 수정판은 1.6 라인이라 Boot가 관리하는 버전으로 올릴 때 함께 해결. **SiftingAppender 도입 시 즉시 재검토** |
| Tomcat CVE-2026-133325 | 해당 없음 | Tomcat 클러스터(TLS 1.3 + TLS-PSK) 사용 시에만 영향. 내장 Tomcat 단일 서버 |
| objenesis, android-json | 해당 없음 | 테스트 범위 의존성, 운영 배포물에 포함되지 않음 |

## 실무 대비 단순화한 부분

포트폴리오 범위를 정하기 위해 실무와 다르게 단순화했습니다.

### 이자·상환
- 정상이자는 **월 단위(연이율 ÷ 12)**로 계산합니다. 실무에서는 실제 경과 일수(일할 계산)로 계산하는 경우가 많습니다.
- 상환일이 휴일인 경우의 **다음 영업일 조정**을 하지 않습니다.
- 회차별 정확한 금액만 받습니다. **일부 상환, 선납, 중도상환(수수료 포함)**은 지원하지 않습니다.

### 연체
- 연체이자는 **연체된 회차의 원리금**에만 부과합니다(약정금리 + 3%p, 최고 연 20%).
  실무에서는 일정 기간 이상 연체되면 **기한의 이익 상실**로 대출 원금 전체에 연체이자가 붙습니다.

### 영업일·배치
- 영업일은 관리자 화면·API로 앞으로만 변경합니다. **휴일 테이블과 주말 검증**은 생략했습니다.
- 일마감 배치가 도는 동안 **온라인 거래를 차단**하지 않습니다(계좌 행 잠금으로 동시성만 보장).
- 배치 중복 실행은 `RUNNING` 이력으로 막습니다. 서버가 여러 대라면 **ShedLock 같은 분산 락**이나 별도 배치 서버가 필요합니다.
- 서버가 비정상 종료되어 `RUNNING`으로 남은 이력을 정리하는 기능은 없습니다.

### 심사
- **신용평가(CB) 조회, 담보 평가, DSR 산정** 없이 직원이 승인 금액을 결정합니다.

### 통계
- **자산건전성 분류**는 연체일수만으로 단순화했습니다(30일 미만 정상, 30~89일 요주의, 90일 이상 고정이하).
  실무에서는 담보로 회수할 수 있는 금액, 차주의 신용 상태 등을 함께 반영합니다.
- 통계는 조회할 때마다 원본 테이블을 직접 집계합니다. 데이터가 많아지면 일마감 배치에서
  **집계 테이블(데이터 마트)**을 만들어 두고 조회하는 방식이 일반적입니다.

### 인증
- **관리자 1명**만 두고 역할을 나누지 않았습니다. 실무에서는 상담·심사·관리자 역할을 분리하고
  **접수자와 승인자가 같을 수 없도록(직무 분리)** 통제합니다. `staff.role` 컬럼은 이를 위한 확장 지점입니다.
- 비밀번호 변경 화면, **로그인 실패 횟수 제한(계정 잠금)**, 비밀번호 만료 정책은 구현하지 않았습니다.
- 세션은 서버 메모리에 저장됩니다. 서버가 여러 대라면 **Spring Session(Redis·JDBC)**으로 세션을 공유해야 합니다.

### 개인정보
- 실명번호 암호화 키는 설정 파일·환경 변수로 받습니다. 실무에서는 **HSM이나 KMS**에 키를 보관하고,
  **키 교체(암호문 앞의 `v1:` 버전으로 구분)** 절차를 운영합니다.
- 이력 테이블의 수정·삭제는 **DB 트리거**로 막습니다. 테이블 소유자는 트리거를 끌 수 있으므로,
  실무에서는 **소유자 계정과 애플리케이션 계정을 분리**하고 애플리케이션 계정에는 INSERT·SELECT 권한만 줍니다.
- 접속기록의 **정기 점검(이상 조회 탐지)**, **보관 기간 관리**, 개인정보 **보유 기간 경과 후 파기**는 구현하지 않았습니다.

### 빌드·인프라
- 로컬 데모라 **HTTPS를 적용하지 않았습니다.** 운영에서는 nginx나 로드밸런서에서 TLS를 종료하고,
  **HSTS**와 쿠키 **`Secure`** 속성을 함께 적용해야 합니다.
- 신뢰 프록시는 Docker 내부의 nginx IP로 고정했습니다. 운영에서는 실제 로드밸런서·프록시 구성에 맞게 다시 지정해야 합니다.
- 비밀 값은 `.env` 파일로 전달합니다. 운영에서는 **Vault·클라우드 Secret Manager** 같은 비밀 관리 도구를 사용합니다.
- DB 이미지는 `latest` 태그를 사용합니다. 운영에서는 **버전 태그를 고정**해 재현성을 확보합니다.
- 테스트 실행 시 Mockito가 JVM 에이전트를 동적으로 붙이는 경고가 나옵니다. 향후 JDK에서 기본 차단될 예정이므로,
  JDK를 올릴 때 빌드 설정에서 Mockito를 에이전트로 등록해야 합니다.