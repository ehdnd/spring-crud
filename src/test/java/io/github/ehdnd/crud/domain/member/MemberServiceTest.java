package io.github.ehdnd.crud.domain.member;

import static io.github.ehdnd.crud.support.ErrorCodeAssertions.assertErrorCode;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.ehdnd.crud.global.error.ErrorCode;
import java.util.List;
import org.junit.jupiter.api.Test;

class MemberServiceTest {

  MemberRepository memberRepository = new MemoryMemberRepository();
  MemberService memberService = new MemberService(memberRepository);

  @Test
  void join() {
    // given
    // when
    Member member = memberService.join("loginId", "sample passphrase");

    // then
    assertThat(member.getLoginId()).isEqualTo("loginId");
    assertThat(member.getPassword()).isEqualTo("sample passphrase");

    assertThat(memberRepository.findById(member.getId())).contains(member);
  }

  @Test
  void join_duplicateLoginId() {
    // given
    memberRepository.save(new Member("loginId", "sample passphrase"));

    // when, then
    assertErrorCode(() -> memberService.join("loginId", "another passphrase"),
        ErrorCode.DUPLICATE_LOGIN_ID);

    assertThat(memberRepository.findAll()).hasSize(1);
  }

  @Test
  void findMembers() {
    // given
    Member member1 = memberRepository.save(new Member("loginId1", "sample passphrase"));
    Member member2 = memberRepository.save(new Member("loginId2", "sample passphrase"));

    // when
    List<Member> members = memberService.findMembers();

    // then
    assertThat(members).containsExactlyInAnyOrder(member1, member2);
  }

  @Test
  void getMemberById() {
    // given
    Member member = memberRepository.save(new Member("loginId", "sample passphrase"));

    // when
    Member found = memberService.getMemberById(member.getId());

    // then
    assertThat(found).isEqualTo(member);
  }

  @Test
  void getMemberById_notFound() {
    // when, then
    assertErrorCode(() -> memberService.getMemberById(1L), ErrorCode.MEMBER_NOT_FOUND);
  }

  @Test
  void updatePassword() {
    // given
    Member member = memberRepository.save(new Member("loginId", "sample passphrase"));

    // when
    memberService.updatePassword(member.getId(), "sample passphrase", "updated passphrase");

    // then
    assertThat(member.getPassword()).isEqualTo("updated passphrase");
  }

  @Test
  void updatePassword_memberNotFound() {
    // when, then
    assertErrorCode(() -> memberService.updatePassword(1L, "old", "updated passphrase"),
        ErrorCode.UNAUTHORIZED);
  }

  @Test
  void updatePassword_wrongPassword() {
    // given
    Member member = memberRepository.save(new Member("loginId", "sample passphrase"));

    // when, then
    assertErrorCode(
        () -> memberService.updatePassword(member.getId(), "wrong", "updated passphrase"),
        ErrorCode.PASSWORD_MISMATCH);

    assertThat(member.getPassword()).isEqualTo("sample passphrase");
  }
}