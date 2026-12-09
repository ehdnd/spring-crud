# db-1

작성: 26-12-06
업데이트:

## 1. 요약

김영한 db-1 강의 수강 후 API 서버로 구현

1. 시작
2. JDBC - 커넥션 얻고 SQL 실행, 결과를 객체로 읽기
3. 커넥션 풀, DataSource - 커넥션 획득 방식, 풀의 역할
4. 트랜잭션 - DB 세션, 커밋 롤백 락
5. 스프링 트랜잭션 - 트랜잭션 매니저, 동기화, 선언적 트랜잭션
6. 자바 예외 - 체크 언체크 예외, 계층 간 의존
7. 예외 처리와 반복 제거 - DB 예외 변환, JDBC 반복 코드 정리

## 2. TODO

DB 교체 및 트랜잭션 적용

1. H2 데이터베이스로 교체

2. DataSource 적용

3. 트랜잭션 적용

- 트랜잭션 들어가야하는 게 있나? 만들어야하나

4. 스프링 추상화 예외 적용

- 이미 예외 적용되어있는데 적용할게 있으려나?

뭐해야하나ㅑ. .
현재 h2 DB 띄우기 까지 완료 crud 이름으로 띄움
sql 만들어서 넣어야하는데 - 그럼 일단 db 구조 만들어야 하는데 - 스키마 만들기 그냥 있는거 그대로 옮기면 되나? 내가?
repository 인터페이스 만들어서 DI 받게하고
메모리 구현체 리포지토리 이름 새로 주고
테스트는 어떻게 바꿔야하지? 그냥 DI 만 바꿔하게 해주면 되나.
우리 h2 jdbc? 머시기 db 구현해야하고 - 이때 jdbcTemplate 바로 써서 깔끔하게 가자.
트랜잭션 적용할 요소 있는지 확인하고 애노테이션으로 적용
테스트는 어디까지 해야할지 다시 고민

### GOAL

### 2-1. Repository 인터페이스

- [X] Repository 인터페이스 작성 및 MemoryRepository 수정
    - [X] 기존 우리 테스트 구조 다시 보자
    - [X] 테스트 수정할거 있으면 수정
        - [X] 기존 테스트는 메모리 구현체 리포지토리로 두고 JDBC 반영 테스트 추가하도록 결정
    - [X] 기존 서비스 테스트는 메모리 구현체 사용한다.
- [ ] (CURRENT) update - 조회 객체의 필드만 수정함 - JDBC는 새 객체를 만드므로 .. 수정 필요함
    - [X] (NEXT) MemoRepository 에 `void update(Memo memo)` 를 추가
        - [X] MemoryMemoRepository -> store.put(...) 으로 적용
        - [X] Jdbc -> update 구현
        - MemoSer - MemoRep - MemoryMemoRep - hashmap
        - MemoSer - MemoRep - JdbcMemoRep - JdbcTemplate - H2
        - NEW! JdbcClient - NamedParameterJdbcTemplate - JdbcTemplate - DataSource
        - QnA (codex 01a24f7c-7c58-70e3-ad98-ceb7777bf6c9)
            - 서비스는 리포지토리에 유효한 값을 보낸다 (메서드 argument)
            - 리포지토리를 쿼리를 담아서 DB 를 호출한다
            - DB는 유효한 요청이면 처리한다 (정상)
                - DB는 유효하지 않은 요청이면 에러를 준다 - 스프링이 잘 추상화
            - DB 정상 동작과 별개로 로직 실패인 경우 리포지토리에서 예외를 던진다
            - 던져진 예외는 서비스에서 잡거나 실패처리한다?
    - [X] MemberRepository 비밀번호 변경도 마찬가지
    - [ ] 테스트 시 다시 조회 시 변경된 값이 저장되었는가 확인하세요
        - [ ] eg) updateMemo()
            - [X] 다른 회원의 메모를 수정하려하면 거부 - MemoService->MemoryRepository
            - [ ] 소유자가 수정에 성공하면 다음 조회에서도 새 내용 - MemoService->JdbcMemoRepository->H2
            - [X] (repo test) 회원별 조회 SQL이 해당 회원의 메모만 가져와 - JdbcMemoRepository->H2
- [ ] 흠
    - [X] MemoryMemberRepositoryTest 언제 적을래
    - [ ] Memo 삭제는 언제 할래
- [X] 테스트 범위 관련해서
    - 기존 서비스 테스트는 메모리 구현체 사용
    - 직접 작성한 SQL 은 H2로 테스트
    - 메모 수정, 비밀번호 변경 - 서비스 호출 뒤 H2 다시 조회하는 테스트
    - 테스트 목적에 따라 선택한다
        - 빠르고 결정적으로 실행 가능 - 실제 구현, 비용이 크다 - fake, 재현 어려움 - mock
    - 테스트 전용 인메모리 H2 -> 앱과 같은 schema.sql 적용 - `@JdbcTest`
    - (Non Goal) 운영 DB 변경 시 Testcontainers 로 같은 종류의 DB에서 돌리면 된다
- [X] DTO, 도메인, DB 제약 조건 수정
    - [X] data-contrac.md 에 작성함
    - [X] 도메인
        - [X] member - loginId
        - [X] member - password + 길이 검증에는 String.length() 그대로 사용
        - [X] memo - DTO 도메인 모두 동일하게 적용한다
    - (LoginId, MemoTItle 같은 값 객체로 분리할 수도 있대. 지금은 짧은 검증메서드로 충분)
    - DTO + 도메인 생성 수정 검증 + DB 제약
- [X] 그 외
    - [X] Memo와 Member 자체에 예외 추가 - 내부 자바 코드 직접 호출 가능성
    - [X] 서비스를 컨트롤러 외 다른 호출자를 가지는가?
        - 일단은 없다고 하고 가자
        - if 존재 -> (eg. csv 리더) 서비스가 호출자가 구분 가능한 검증 결과 제공필요

### 2-2. JDBC

- [X] Member / Memo schema.sql 작성
    - [X] PK, UNIQUE(login_id), 등등 작성 - 도메인 제한과 일치하게 DB 정의 작성
    - [X] 유일성과 참조 무결정에 주의해서 옮겨라?
    - [X] 스키마 작성하며 자바 객체 제약조건 추가하자
    - [ ] 개발 DB에 적용 아직 안함
    - [ ] 테스트 전용 (인메모리 H2) application.propeties
- [ ] JDBC starter + H2 +a 의존성 관련
    - [X] 설정에 URL, USERNAME, PASSWORD 추가
    - [X] spring-boot-starter-jdbc
    - [X] com.h2database:h2 드라이버 의존성
    - [X] spring-boot-jdbc-test 추가 `@JdbcTest` 사용
    - [ ] 조건) 앱으로 가입한 회원이 보인다, TCP 서버를 꺼도 전체 테스트가 통과한다
- [X] JdbcRepository 구현
    - [X] Member 부터 시작
    - [X] Memo 구현 시작 - Member FK
        - [X] sql 관련해서 DDL - schema.sql 등록하면 인텔리제이가 검사해준다
    - [X] Jdbc 빈으로 등록
    - [X] H2 테스트에서 회원을 먼저 저장해라

### 2-3. 예외, 트랜잭션

- [ ] 중복 가입 예외 변환 +a
    - [ ] 사전 검증은 서비스에서 하지만 최종 보장은 DB UNIQUE(login_id) 제약으로
    - [ ] 중복 키 예외를 BusinessException 에 연결
        - [ ] DuplicateKeyException 만 (부모 DataIntegrityVol..말고) 잡아서 변환
- [ ] 서비스 트랜잭션 적용 및 실패 경로 검증
    - [ ] 이따 고민하자

## 3. NON GOAL

JDBC 순수 재구현 