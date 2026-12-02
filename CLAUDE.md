# CLAUDE.md

## 프로젝트 목적
이커머스 도메인 기반 **시스템 디자인 면접 준비** 레포.
loop-pack-be-l2-vol3-java 템플릿(Spring Boot 3.4 / Java 멀티모듈)을 기반으로 설계·구현하며 면접 대비 자료를 쌓는다.

- Remote: https://github.com/dd-jiny/commerce-system-design.git (`origin`)
- 설계 문서 위치: `docs/design/`

## 작업 규칙 (중요)
- **git commit / push는 사용자가 직접 한다.** Claude는 절대 커밋·푸시하지 않는다.
- 작업 단위가 끝나는 적절한 시점에 멈추고, 변경 요약과 **커밋 메시지 초안**을 사용자에게 넘긴다.
- 커밋 메시지 형식: `type: subject` (chore/feat/fix/docs/refactor/test) + 본문 bullet.

## 구조
- `apps/` : 실행 가능한 SpringBootApplication (`commerce-api`, `commerce-batch`, `commerce-streamer`)
- `modules/` : 재사용 설정 (`jpa`, `redis`, `kafka`)
- `supports/` : 부가 기능 (`jackson`, `logging`, `monitoring`)
- 레이어: `interfaces` → `application`(Facade) → `domain` ← `infrastructure`
- 현재 도메인 코드는 `example` 샘플뿐.

## 아키텍처 규칙 (example 패턴 + DIP 엄격 준수)
- 모든 도메인은 `example`과 같은 4계층으로 구현: `interfaces/api/{도메인}` → `application/{도메인}` → `domain/{도메인}` ← `infrastructure/{도메인}`
- 계층별 구성 (example 기준)
  - interfaces: `XxxV1Controller`, `XxxV1ApiSpec`(Swagger 인터페이스), `XxxV1Dto`(Request/Response record)
  - application: `XxxFacade`(유스케이스 조합·여러 도메인 서비스 오케스트레이션), `XxxInfo`(계층 간 전달 record)
  - domain: `XxxModel`(엔티티·비즈니스 규칙·검증), `XxxService`, `XxxRepository`(**인터페이스**)
  - infrastructure: `XxxRepositoryImpl implements XxxRepository`, `XxxJpaRepository`
- DIP 규칙
  - `domain`은 `application`/`interfaces`/`infrastructure`를 절대 import하지 않는다.
  - 외부 기술(DB, Redis, Kafka, 외부 API, 락, 캐시 등)은 모두 domain(또는 application)에 **포트 인터페이스**를 두고 infrastructure에서 구현한다. Service/Facade는 구현체·`JpaRepository`·`RedisTemplate`·`KafkaTemplate` 등을 직접 주입받지 않는다.
  - `interfaces`는 `application`(Facade, Info)만 의존한다. Controller가 domain Service/Model을 직접 쓰지 않는다.
  - 예외(결정): domain 모델의 JPA 어노테이션(`@Entity`)은 허용한다. 도메인/영속 엔티티 분리는 하지 않음 — 설계 연습에 집중하기 위한 실용 노선.
  - 계층 경계에서는 DTO 변환: Dto ↔ Info ↔ Model. 엔티티를 API 응답으로 노출하지 않는다.

## 네이밍 (템플릿에서 변경 완료)
- rootProject: `commerce-system-design`, group/패키지: `com.commerce`
- MySQL DB: `commerce`, Kafka 기본 group: `commerce-default-consumer`
- `loopers` 문자열은 모두 제거됨 — 새 코드에도 쓰지 않는다.

## 설계 문서 규칙 (`docs/design/roundNN-주제/`)
- 라운드 순서: Notion "Loop:Pak Backend VOL.3" 발제의 Round 1~10 퀘스트 순.
- 단계별 파일 (해당 라운드에 의미가 적으면 "N/A + 한 줄 이유")
  - `00-quest.md` : 원문 퀘스트 요약 (Claude 작성)
  - `01-requirements` : FR / NFR / 범위 밖 / 모호한 점 질문 / 가정
  - `02-estimation` : 규모 추정 (DAU, QPS, 용량, 읽기/쓰기 비율 → 병목 후보)
  - `03-api-design` : 엔드포인트, Request/Response, 에러 매핑
  - `04-domain-model` : 클래스 다이어그램, 애그리거트, VO, 포트(DIP)
  - `05-erd` : 논리 ERD (테이블, 관계, 제약)
  - `06-sequence` : 유스케이스 흐름 (4계층 경계, 실패 흐름 포함)
  - `07-high-level-design` : 규모에 따른 인프라 구성과 선택 이유
  - `08-deep-dive-{쟁점}` : 핵심 쟁점, **대안 비교 필수**, 물리 모델 변경(인덱스·비정규화 등)
  - `09-wrap-up` : 트레이드오프, 한계, 10배 트래픽, 예상 꼬리질문
- 작성 사이클 (단계마다)
  1. 사용자가 `NN-xxx.md`를 직접 작성 → "다 썼어"
  2. 그 후에만 Claude가 **같은 단계의 문서를 처음부터 새로 작성**해 `NN-xxx.ref.md`로 저장한다. 비교용이므로 반드시 별도 파일로 만든다.
     - 사용자 문서(`NN-xxx.md`)는 수정하지 않는다 (오타 포함, 지적은 review에만).
     - ref는 사용자 문서를 첨삭한 것이 아니라 `00-quest.md`와 확정된 이전 단계 문서만 근거로 독립 작성한다 (같은 목차/섹션 구조로 써서 비교하기 쉽게).
     - **사용자 작성 전에 ref를 만들거나 내용을 미리 주지 않는다.**
  3. Claude가 `NN-xxx.review.md` 초안(놓친 것+원인 / 더 잘한 것 / 판단 갈린 지점 / 다음 습관) → 토론 후 최종 결정 기록
- 이후 라운드는 이전 문서를 링크하고 변경분만 작성. 구현은 모든 단계 확정 후.
- 다이어그램은 Mermaid.

## 명령어
- 로컬 인프라: `docker-compose -f ./docker/infra-compose.yml up`
- 모니터링: `docker-compose -f ./docker/monitoring-compose.yml up` (Grafana :3000, admin/admin)
- 빌드 확인: `./gradlew compileJava compileTestJava`
- 테스트: `./gradlew test` (Testcontainers 사용 → Docker 필요)
