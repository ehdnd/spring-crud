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
        - [X] 기존 테스트는 메모리 구현체 리포지토리로 두고 JDBC 반영 테스트 추가하는게 맞다는데.
    - [X] 기존 서비스 테스트는 메모리 구현체 사용한다.
- [ ] update - 조회 객체의 필드만 수정함 - JDBC는 새 객체를 만드므로 .. 수정 필요함
    - [ ] MemoRepository 에 update(Memo memo) 를 추가
    - [ ] MemberRepository 비밀번호 변경도 마찬가지
    - [ ] 테스트 시 다시 조회 시 변경된 값이 저장되었는가 확인하세요
        - [ ] eg) updateMemo()
            - [ ] 다른 회원의 메모를 수정하려하면 거부 - MemoService->MemoryRepository
            - [ ] 소유자가 수정에 성공하면 다음 조회에서도 새 내용 - MemoService->JdbcMemoRepository->H2
            - [ ] (repo test) 회원별 조회 SQL이 해당 회원의 메모만 가져와 - JdbcMemoRepository->H2
- [X] 테스트 범위 관련해서
    - 기존 서비스 테스트는 메모리 구현체 사용
    - 직접 작성한 SQL 은 H2로 테스트
    - 메모 수정, 비밀번호 변경 - 서비스 호출 뒤 H2 다시 조회하는 테스트
    - 테스트 목적에 따라 선택한다
        - 빠르고 결정적으로 실행 가능 - 실제 구현, 비용이 크다 - fake, 재현 어려움 - mock
    - 테스트 전용 인메모리 H2 -> 앱과 같은 schema.sql 적용 - `@JdbcTest`
    - (Non Goal) 운영 DB 변경 시 Testcontainers 로 같은 종류의 DB에서 돌리면 된다
- [ ] DTO, 도메인, DB 제약 조건 수정
    - [ ] 도메인
        - Member.loginId
        - Member.password - NIST 관례
            - `String.length()` 그대로 사용. 결국 추후에는 salt 하게 될것이니 간단하게 가자.
        - Memo.title / Memo.content
        - Memo.memberId
        - (Memo.createdAt / Memo.updatedAt)
    - (LoginId, MemoTItle 같은 값 객체로 분리할 수도 있대. 지금은 짧은 검증메서드로 충분)
    - DTO + 도메인 생성 수정 검증 + DB 제약

### 2-2. JDBC

- [ ] Member / Memo schema.sql 작성
    - [ ] PK, UNIQUE(login_id), 등등 작성 - 도메인 제한과 일치하게 DB 정의 작성
    - [ ] 유일성과 참조 무결정에 주의해서 옮겨라
    - [ ] 스키마 작성하며 자바 객체 제약조건 추가하자
        - [ ] member - loginId 최대 길이
        - [ ] member - password 최대 길이
        - [ ] memo - request 객체에는 제한이 있는데 memo 자체에는 제한이 없네 뭐가 맞는거지?
- [ ] JDBC starter + H2
    - [ ] spring-boot-starter-jdbc
    - [ ] com.h2database:h2 드라이버 의존성
- [ ] JdbcRepository 구현
    - [ ] Member 부터 시작
        - [ ] 
    - [ ] Memo 구현 시작 - Member FK
    - [ ] Jdbc 빈으로 등록
    - [ ] H2 테스트에서 회원을 먼저 저장해라

### 2-3. 예외, 트랜잭션

- [ ] 중복 가입 예외 변환 +a
    - [ ] 사전 검증은 서비스에서 하지만 최종 보장은 DB UNIQUE(login_id) 제약으로
        - [ ] 실패 경로 구분 + 무결성 오류가 중복 가입으로 처리되지 않도록 해라? (몰라 일단 조언이래)
    - [ ] 중복 키 예외를 BusinessException 에 연결
- [ ] 서비스 트랜잭션 적용 및 실패 경로 검증
    - [ ] 이따 고민하자

## 3. NON GOAL

JDBC 순수 재구현 