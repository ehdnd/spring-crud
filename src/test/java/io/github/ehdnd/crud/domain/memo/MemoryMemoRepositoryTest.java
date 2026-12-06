package io.github.ehdnd.crud.domain.memo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class MemoryMemoRepositoryTest {

  MemoryMemoRepository memoryMemoRepository = new MemoryMemoRepository();

  @Test
  void save() {
    // given
    Memo memo = new Memo("A", "B", 1L);

    // when
    memoryMemoRepository.save(memo);

    // then
    Memo findMemo = memoryMemoRepository.findById(memo.getId()).orElse(null);
    assertThat(findMemo).isEqualTo(memo);
  }

  @Test
  void findByMemberId() {
    // given
    Memo memoA = memoryMemoRepository.save(new Memo("A", "a", 1L));
    Memo memoB = memoryMemoRepository.save(new Memo("B", "b", 1L));
    memoryMemoRepository.save(new Memo("C", "c", 2L));

    // when
    List<Memo> result = memoryMemoRepository.findByMemberId(1L);

    // then
    assertThat(result).containsExactlyInAnyOrder(memoA, memoB);
  }

  @Test
  void findByMemberId_noMemo() {
    // given
    memoryMemoRepository.save(new Memo("A", "a", 1L));

    // when
    List<Memo> result = memoryMemoRepository.findByMemberId(2L);

    // then
    assertThat(result).isEmpty();
  }
}