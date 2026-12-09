package io.github.ehdnd.crud.domain.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import io.github.ehdnd.crud.global.error.UpdateTargetNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;

@JdbcTest
@Import(JdbcMemberRepository.class)
class JdbcMemberRepositoryTest {

  @Autowired
  private JdbcMemberRepository memberRepository;

  @Test
  void saveAndFindById() {
    Member saved = memberRepository.save(new Member("alice", "sample passphrase"));
    Member found = memberRepository.findById(saved.getId()).orElseThrow();

    assertThat(saved.getId()).isNotNull();
    assertThat(found.getId()).isEqualTo(saved.getId());
    assertThat(found.getLoginId()).isEqualTo("alice");
    assertThat(found.getPassword()).isEqualTo("sample passphrase");
  }

  @Test
  void save_failsWhenLoginIdIsDuplicated() {
    memberRepository.save(new Member("alice", "sample passphrase"));

    assertThatThrownBy(() -> memberRepository.save(new Member("alice", "another passphrase")))
        .isInstanceOf(DuplicateKeyException.class);
  }

  @Test
  void findById_returnsEmptyWhenNotFound() {
    Optional<Member> found = memberRepository.findById(999L);

    assertThat(found).isEmpty();
  }

  @Test
  void findByLoginId_returnsMember() {
    memberRepository.save(new Member("alice", "sample passphrase"));
    Member bob = memberRepository.save(new Member("Bob", "bob passphrase!!"));

    Optional<Member> found = memberRepository.findByLoginId("Bob");

    assertThat(found).hasValueSatisfying(member -> {
      assertThat(member.getId()).isEqualTo(bob.getId());
      assertThat(member.getLoginId()).isEqualTo("Bob");
      assertThat(member.getPassword()).isEqualTo("bob passphrase!!");
    });
  }

  @Test
  void findByLoginId_isCaseSensitive() {
    memberRepository.save(new Member("Alice", "sample passphrase"));

    Optional<Member> found = memberRepository.findByLoginId("alice");

    assertThat(found).isEmpty();
  }

  @Test
  void findAll_returnsAllMembersInIdOrder() {
    Member alice = memberRepository.save(new Member("alice", "sample passphrase"));
    Member bob = memberRepository.save(new Member("bob", "another passphrase"));

    List<Member> members = memberRepository.findAll();

    assertThat(members)
        .extracting(Member::getId, Member::getLoginId)
        .containsExactly(
            tuple(alice.getId(), "alice"),
            tuple(bob.getId(), "bob")
        );
  }

  @Test
  void update_persistsNewPasswordAndKeepsLoginId() {
    Member saved = memberRepository.save(new Member("alice", "sample passphrase"));
    Member loaded = memberRepository.findById(saved.getId()).orElseThrow();

    loaded.updatePassword("updated passphrase");
    memberRepository.update(loaded);

    Member reloaded = memberRepository.findById(saved.getId()).orElseThrow();
    assertThat(reloaded.getId()).isEqualTo(saved.getId());
    assertThat(reloaded.getLoginId()).isEqualTo("alice");
    assertThat(reloaded.getPassword()).isEqualTo("updated passphrase");
  }

  @Test
  void update_throwsWhenTargetDoesNotExist() {
    Member unsaved = new Member("alice", "sample passphrase");
    unsaved.setId(999L);

    assertThatThrownBy(() -> memberRepository.update(unsaved))
        .isInstanceOf(UpdateTargetNotFoundException.class);
  }
}
