package io.github.ehdnd.crud.domain.memo;

import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
public class Memo {

  public static final int TITLE_MAX_LENGTH = 20;
  public static final int CONTENT_MAX_LENGTH = 1000;

  // 리포지토리(같은 패키지)만 세팅. JPA 라면 @Id 생성 / Auditing 이 하는 일
  @Setter(AccessLevel.PACKAGE)
  private Long id;

  private String title;
  private String content;
  private final Long memberId;

  @Setter(AccessLevel.PACKAGE)
  private LocalDateTime createdAt;

  @Setter(AccessLevel.PACKAGE)
  private LocalDateTime updatedAt;
  
  public Memo(String title, String content, Long memberId) {
    if (memberId == null) {
      throw new IllegalArgumentException("메모 소유자는 필수입니다.");
    }
    validateText(title, content);
    this.title = title;
    this.content = content;
    this.memberId = memberId;
  }

  public boolean isOwnedBy(Long memberId) {
    return memberId != null && memberId.equals(this.memberId);
  }

  /**
   * 수정 가능한 값(title, content)은 이 메서드로만 바뀐다.
   */
  public void update(String title, String content) {
    validateText(title, content);
    this.title = title;
    this.content = content;
    this.updatedAt = LocalDateTime.now();
  }

  private static void validateText(String title, String content) {
    if (title == null || title.isBlank() || title.length() > TITLE_MAX_LENGTH) {
      throw new IllegalArgumentException("메모 제목은 필수이며 최대 " + TITLE_MAX_LENGTH + "자입니다.");
    }
    if (content == null || content.isBlank() || content.length() > CONTENT_MAX_LENGTH) {
      throw new IllegalArgumentException("메모 본문은 필수이며 최대 " + CONTENT_MAX_LENGTH + "자입니다.");
    }
  }
}
