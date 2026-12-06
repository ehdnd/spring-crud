package io.github.ehdnd.crud.domain.member;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@ToString
public class Member {

  public static final int LOGIN_ID_MAX_LENGTH = 50;
  public static final int PASSWORD_MIN_LENGTH = 15;
  public static final int PASSWORD_MAX_LENGTH = 128;

  @Setter(AccessLevel.PACKAGE)
  private Long id;

  private final String loginId;
  @ToString.Exclude
  private String password;

  // 자바에서 직접 호출할 때도 검증하자. (HTTP를 거치지 않아도 이 상태의 객체가 만들어지면 안된다)
  public Member(String loginId, String password) {
    if (loginId == null || loginId.isBlank() || loginId.length() > LOGIN_ID_MAX_LENGTH) {
      throw new IllegalArgumentException("로그인 ID는 필수이며 최대 " + LOGIN_ID_MAX_LENGTH + "자입니다.");
    }
    validatePassword(password);
    this.loginId = loginId;
    this.password = password;
  }

  /// Member 스스로 password 수정
  public void updatePassword(String newPassword) {
    validatePassword(newPassword);
    this.password = newPassword;
  }

  private static void validatePassword(String password) {
    if (password == null || password.isBlank()
        || password.length() < PASSWORD_MIN_LENGTH || password.length() > PASSWORD_MAX_LENGTH) {
      throw new IllegalArgumentException(
          "비밀번호는 공백뿐일 수 없으며 " + PASSWORD_MIN_LENGTH + "~" + PASSWORD_MAX_LENGTH + "자여야 합니다.");
    }
  }

  public boolean matchesPassword(String password) {
    return this.password.equals(password);
  }
}
