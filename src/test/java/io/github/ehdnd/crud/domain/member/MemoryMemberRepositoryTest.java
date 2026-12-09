package io.github.ehdnd.crud.domain.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.ehdnd.crud.global.error.UpdateTargetNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MemoryMemberRepositoryTest {

  private final MemberRepository memberRepository = new MemoryMemberRepository();

  @Test
  void save() {
    // given
    Member alice = new Member("alice", "sample passphrase");
    Member bob = new Member("bob", "sample passphrase");

    // when
    Member savedAlice = memberRepository.save(alice);
    Member savedBob = memberRepository.save(bob);

    // then
    assertThat(savedAlice.getId()).isNotNull();
    assertThat(savedBob.getId()).isNotNull().isNotEqualTo(savedAlice.getId());
  }

  @Test
  void findById() {
    // given
    memberRepository.save(new Member("alice", "sample passphrase"));
    Member bob = memberRepository.save(new Member("bob", "sample passphrase"));

    // when
    Optional<Member> found = memberRepository.findById(bob.getId());

    // then
    assertThat(found).hasValueSatisfying(member -> {
      assertThat(member.getId()).isEqualTo(bob.getId());
      assertThat(member.getLoginId()).isEqualTo("bob");
    });
  }

  @Test
  void findById_notFound() {
    // given
    Member member = memberRepository.save(new Member("alice", "sample passphrase"));
    long missingId = member.getId() + 1;

    // when
    Optional<Member> found = memberRepository.findById(missingId);

    // then
    assertThat(found).isEmpty();
  }

  @Test
  void findAll() {
    // given
    memberRepository.save(new Member("alice", "sample passphrase"));
    memberRepository.save(new Member("bob", "sample passphrase"));

    // when
    List<Member> members = memberRepository.findAll();

    // then
    assertThat(members).extracting(Member::getLoginId).containsExactlyInAnyOrder("alice", "bob");
  }

  @Test
  void findByLoginId() {
    // given
    memberRepository.save(new Member("alice", "sample passphrase"));
    Member bob = memberRepository.save(new Member("Bob", "sample passphrase"));

    // when
    Optional<Member> found = memberRepository.findByLoginId("Bob");

    // then
    assertThat(found).hasValueSatisfying(member -> {
      assertThat(member.getId()).isEqualTo(bob.getId());
      assertThat(member.getLoginId()).isEqualTo("Bob");
    });
  }

  @Test
  void findByLoginId_differentCase() {
    // given
    memberRepository.save(new Member("Alice", "sample passphrase"));

    // when
    Optional<Member> found = memberRepository.findByLoginId("alice");

    // then
    assertThat(found).isEmpty();
  }

  @Test
  void update() {
    // given
    Member saved = memberRepository.save(new Member("alice", "sample passphrase"));
    saved.updatePassword("updated passphrase");

    // when
    memberRepository.update(saved);

    // then
    Member found = memberRepository.findById(saved.getId()).orElseThrow();
    assertThat(found.getPassword()).isEqualTo("updated passphrase");
  }

  @Test
  void update_throwsWhenTargetDoesNotExist() {
    // given
    Member unsaved = new Member("alice", "sample passphrase");
    unsaved.setId(999L);

    // when, then
    assertThatThrownBy(() -> memberRepository.update(unsaved))
        .isInstanceOf(UpdateTargetNotFoundException.class);
  }
}
