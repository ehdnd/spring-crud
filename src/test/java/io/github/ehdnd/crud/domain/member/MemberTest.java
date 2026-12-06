package io.github.ehdnd.crud.domain.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class MemberTest {

  @Test
  void create_accepts50CharacterLoginId() {
    String loginId = "a".repeat(50);
    assertThat(new Member(loginId, "sample passphrase").getLoginId()).isEqualTo(loginId);
  }

  @Test
  void create_preservesLoginIdCase() {
    assertThat(new Member("Alice", "sample passphrase").getLoginId()).isEqualTo("Alice");
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  void create_rejectsMissingOrBlankLoginId(String loginId) {
    assertThatIllegalArgumentException().isThrownBy(() -> new Member(loginId, "sample passphrase"));
  }

  @Test
  void create_rejects51CharacterLoginId() {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new Member("a".repeat(51), "sample passphrase"));
  }

  // 가입과 변경 모두 새 비밀번호의 양 끝값인 15자와 128자를 허용한다.
  @ParameterizedTest
  @ValueSource(ints = {15, 128})
  void create_acceptsPasswordAtLengthLimits(int length) {
    String password = "p".repeat(length);
    assertThat(new Member("loginId", password).matchesPassword(password)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {15, 128})
  void updatePassword_acceptsPasswordAtLengthLimits(int length) {
    Member member = new Member("loginId", "sample passphrase");
    String newPassword = "p".repeat(length);
    member.updatePassword(newPassword);
    assertThat(member.matchesPassword(newPassword)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {14, 129})
  void create_rejectsPasswordOutsideLengthLimits(int length) {
    assertThatIllegalArgumentException().isThrownBy(
        () -> new Member("loginId", "p".repeat(length)));
  }

  @ParameterizedTest
  @ValueSource(ints = {14, 129})
  void updatePassword_rejectsPasswordOutsideLengthLimits(int length) {
    Member member = new Member("loginId", "sample passphrase");
    assertThatIllegalArgumentException().isThrownBy(
        () -> member.updatePassword("p".repeat(length)));
  }

  // 공백만으로 최소 길이를 채워도 유효한 비밀번호가 될 수 없다.
  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"               "})
  void create_rejectsMissingOrBlankPassword(String password) {
    assertThatIllegalArgumentException().isThrownBy(() -> new Member("loginId", password));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"               "})
  void updatePassword_rejectsMissingOrBlankPassword(String password) {
    Member member = new Member("loginId", "sample passphrase");
    assertThatIllegalArgumentException().isThrownBy(() -> member.updatePassword(password));
  }

  @Test
  void updatePassword_keepsCurrentPasswordAfterRejection() {
    Member member = new Member("loginId", "sample passphrase");
    assertThatIllegalArgumentException().isThrownBy(() -> member.updatePassword("too short"));
    assertThat(member.matchesPassword("sample passphrase")).isTrue();
  }

  @Test
  void matchesPassword_treatsLeadingAndTrailingSpacesAsSignificant() {
    // 양 끝의 공백도 사용자가 정한 비밀번호에 포함된다.
    Member member = new Member("loginId", " sample passphrase ");
    assertThat(member.matchesPassword(" sample passphrase ")).isTrue();
    assertThat(member.matchesPassword("sample passphrase")).isFalse();
  }

  @Test
  void matchesPassword_returnsTrueForStoredPassword() {
    // given
    Member member = new Member("loginId", "sample passphrase");

    // when, then
    assertThat(member.matchesPassword("sample passphrase")).isTrue();
  }

  @Test
  void matchesPassword_returnsFalseForWrongPassword() {
    // given
    Member member = new Member("loginId", "sample passphrase");

    // when, then
    assertThat(member.matchesPassword("wrong")).isFalse();
  }

  @Test
  void matchesPassword_returnsFalseForNull() {
    // given
    Member member = new Member("loginId", "sample passphrase");

    // when, then
    assertThat(member.matchesPassword(null)).isFalse();
  }
}
