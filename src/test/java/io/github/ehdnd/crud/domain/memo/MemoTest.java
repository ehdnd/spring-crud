package io.github.ehdnd.crud.domain.memo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class MemoTest {

  @Test
  void create_acceptsTitleAt20Utf16Units() {
    // String.length() 기준으로 이모지 10개는 UTF-16 코드 단위 20개다.
    String title = "😀".repeat(10);
    assertThat(new Memo(title, "본문", 10L).getTitle()).isEqualTo(title);
  }

  @Test
  void create_rejectsTitleAt21Utf16Units() {
    String title = "😀".repeat(10) + "가";
    assertThatIllegalArgumentException().isThrownBy(() -> new Memo(title, "본문", 10L));
  }

  @Test
  void create_accepts1000CharacterContent() {
    String content = "가".repeat(1000);
    assertThat(new Memo("제목", content, 10L).getContent()).isEqualTo(content);
  }

  @Test
  void create_rejects1001CharacterContent() {
    assertThatIllegalArgumentException().isThrownBy(() -> new Memo("제목", "가".repeat(1001), 10L));
  }

  @Test
  void create_requiresOwner() {
    assertThatIllegalArgumentException().isThrownBy(() -> new Memo("제목", "본문", null));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  void create_rejectsMissingOrBlankTitle(String title) {
    assertThatIllegalArgumentException().isThrownBy(() -> new Memo(title, "본문", 10L));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  void create_rejectsMissingOrBlankContent(String content) {
    assertThatIllegalArgumentException().isThrownBy(() -> new Memo("제목", content, 10L));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  void update_rejectsMissingOrBlankTitle(String title) {
    Memo memo = new Memo("제목", "본문", 10L);
    assertThatIllegalArgumentException().isThrownBy(() -> memo.update(title, "새 본문"));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  void update_rejectsMissingOrBlankContent(String content) {
    Memo memo = new Memo("제목", "본문", 10L);
    assertThatIllegalArgumentException().isThrownBy(() -> memo.update("새 제목", content));
  }

  @Test
  void update_rejectsTitleAt21Utf16Units() {
    Memo memo = new Memo("제목", "본문", 10L);
    assertThatIllegalArgumentException().isThrownBy(() -> memo.update("가".repeat(21), "새 본문"));
  }

  @Test
  void update_keepsTextAndTimestampWhenContentIsTooLong() {
    Memo memo = new Memo("기존 제목", "기존 본문", 10L);
    LocalDateTime before = LocalDateTime.of(2026, 1, 1, 0, 0);
    memo.setUpdatedAt(before);

    // 본문이 거부되면 유효한 새 제목과 수정 시각도 반영되지 않아야 한다.
    assertThatIllegalArgumentException().isThrownBy(() -> memo.update("새 제목", "가".repeat(1001)));

    assertThat(memo.getTitle()).isEqualTo("기존 제목");
    assertThat(memo.getContent()).isEqualTo("기존 본문");
    assertThat(memo.getUpdatedAt()).isEqualTo(before);
  }

  @Test
  void isOwnedBy_returnsTrueForOwner() {
    // given
    Memo memo = new Memo("title", "content", 10L);

    // when, then
    assertThat(memo.isOwnedBy(10L)).isTrue();
  }

  @Test
  void isOwnedBy_returnsFalseForOtherMember() {
    // given
    Memo memo = new Memo("title", "content", 10L);

    // when, then
    assertThat(memo.isOwnedBy(20L)).isFalse();
  }

  @Test
  void isOwnedBy_returnsFalseForNull() {
    // given
    Memo memo = new Memo("title", "content", 10L);

    // when, then
    assertThat(memo.isOwnedBy(null)).isFalse();
  }

  @Test
  void update_replacesTitleAndContent() {
    // given
    Memo memo = new Memo("title", "content", 10L);

    // when
    memo.update("newTitle", "newContent");

    // then
    assertThat(memo.getTitle()).isEqualTo("newTitle");
    assertThat(memo.getContent()).isEqualTo("newContent");
  }

  @Test
  void update_refreshesUpdatedAtAndKeepsCreatedAt() {
    // given
    LocalDateTime past = LocalDateTime.of(2026, 1, 1, 0, 0);
    Memo memo = new Memo("title", "content", 10L);
    memo.setCreatedAt(past);
    memo.setUpdatedAt(past);

    // when
    memo.update("newTitle", "newContent");

    // then: 수정 시각만 갱신되고 생성 시각은 그대로
    assertThat(memo.getUpdatedAt()).isAfter(past);
    assertThat(memo.getCreatedAt()).isEqualTo(past);
  }
}
