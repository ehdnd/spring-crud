package io.github.ehdnd.crud.global.error;

/**
 * 저장소가 ID로 한 건을 수정하려 했지만 해당 ID의 대상이 없을 때 던진다.
 * 서비스가 호출 목적에 맞는 비즈니스 오류를 결정한다.
 * 여러 저장소 예외를 한꺼번에 처리할 호출자가 생기면 공통 부모 타입을 도입한다.
 */
public class UpdateTargetNotFoundException extends RuntimeException {

  public UpdateTargetNotFoundException(Class<?> entityType, Long id) {
    super("수정 대상을 찾을 수 없습니다. (type=%s, id=%s)".formatted(entityType.getSimpleName(), id));
  }
}
