package io.github.ehdnd.crud.domain.memo;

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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

@JdbcTest
@Import(JdbcMemoRepository.class)
class JdbcMemoRepositoryTest {

  @Autowired
  private JdbcMemoRepository memoRepository;

  @Autowired
  private JdbcClient jdbcClient;

  @Test
  void saveAndFindById() {
    Long memberId = insertMember("user1", "password1234567");

    Memo saved = memoRepository.save(new Memo("제목", "본문", memberId));
    Memo found = memoRepository.findById(saved.getId()).orElseThrow();

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getCreatedAt()).isNotNull();
    assertThat(saved.getUpdatedAt()).isEqualTo(saved.getCreatedAt());
    assertThat(found.getId()).isEqualTo(saved.getId());
    assertThat(found.getMemberId()).isEqualTo(memberId);
    assertThat(found.getTitle()).isEqualTo("제목");
    assertThat(found.getContent()).isEqualTo("본문");
    assertThat(found.getCreatedAt()).isEqualTo(saved.getCreatedAt());
    assertThat(found.getUpdatedAt()).isEqualTo(saved.getUpdatedAt());
  }

  @Test
  void save_failsWhenMemberDoesNotExist() {
    Memo memo = new Memo("제목", "본문", 999L);

    assertThatThrownBy(() -> memoRepository.save(memo))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void findById_returnsEmptyWhenNotFound() {
    Optional<Memo> found = memoRepository.findById(999L);

    assertThat(found).isEmpty();
  }

  @Test
  void findByMemberId_returnsOnlyMemosOfMember() {
    Long member1Id = insertMember("user1", "password1234567");
    Long member2Id = insertMember("user2", "password1234567");
    Memo memo1 = memoRepository.save(new Memo("제목1", "본문1", member1Id));
    Memo memo2 = memoRepository.save(new Memo("제목2", "본문2", member1Id));
    memoRepository.save(new Memo("다른회원", "본문3", member2Id));

    List<Memo> memos = memoRepository.findByMemberId(member1Id);

    assertThat(memos)
        .extracting(Memo::getId, Memo::getTitle, Memo::getMemberId)
        .containsExactly(
            tuple(memo1.getId(), "제목1", member1Id),
            tuple(memo2.getId(), "제목2", member1Id)
        );
  }

  @Test
  void findAll_returnsAllMemos() {
    Long member1Id = insertMember("user1", "password1234567");
    Long member2Id = insertMember("user2", "password1234567");
    Memo memo1 = memoRepository.save(new Memo("제목1", "본문1", member1Id));
    Memo memo2 = memoRepository.save(new Memo("제목2", "본문2", member2Id));

    List<Memo> memos = memoRepository.findAll();

    assertThat(memos)
        .extracting(Memo::getId)
        .containsExactly(memo1.getId(), memo2.getId());
  }

  @Test
  void update_persistsChangedFieldsAndKeepsCreatedAt() {
    Long memberId = insertMember("user1", "password1234567");
    Memo saved = memoRepository.save(new Memo("기존 제목", "기존 본문", memberId));
    Memo loaded = memoRepository.findById(saved.getId()).orElseThrow();

    loaded.update("수정 제목", "수정 본문");
    memoRepository.update(loaded);

    Memo reloaded = memoRepository.findById(saved.getId()).orElseThrow();
    assertThat(reloaded.getTitle()).isEqualTo("수정 제목");
    assertThat(reloaded.getContent()).isEqualTo("수정 본문");
    assertThat(reloaded.getMemberId()).isEqualTo(memberId);
    assertThat(reloaded.getCreatedAt()).isEqualTo(saved.getCreatedAt());
    assertThat(reloaded.getUpdatedAt()).isEqualTo(loaded.getUpdatedAt());
  }

  @Test
  void update_throwsWhenTargetDoesNotExist() {
    Long memberId = insertMember("user1", "password1234567");
    Memo unsaved = new Memo("제목", "본문", memberId);
    unsaved.setId(999L);
    unsaved.update("수정 제목", "수정 본문");

    assertThatThrownBy(() -> memoRepository.update(unsaved))
        .isInstanceOf(UpdateTargetNotFoundException.class);
  }

  private Long insertMember(String loginId, String password) {
    KeyHolder keyHolder = new GeneratedKeyHolder();
    jdbcClient.sql("""
            INSERT INTO member (login_id, password)
            VALUES (:loginId, :password)
            """)
        .param("loginId", loginId)
        .param("password", password)
        .update(keyHolder, "id");
    return keyHolder.getKey().longValue();
  }
}