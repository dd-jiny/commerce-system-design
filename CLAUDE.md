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

## 명령어
- 로컬 인프라: `docker-compose -f ./docker/infra-compose.yml up`
- 모니터링: `docker-compose -f ./docker/monitoring-compose.yml up` (Grafana :3000, admin/admin)
- 빌드 확인: `./gradlew compileJava compileTestJava`
- 테스트: `./gradlew test` (Testcontainers 사용 → Docker 필요)
