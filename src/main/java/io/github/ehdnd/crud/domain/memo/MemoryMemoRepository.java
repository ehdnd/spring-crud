package io.github.ehdnd.crud.domain.memo;

import io.github.ehdnd.crud.global.error.BusinessException;
import io.github.ehdnd.crud.global.error.ErrorCode;
import io.github.ehdnd.crud.global.error.UpdateTargetNotFoundException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;

//@Repository
public class MemoryMemoRepository implements MemoRepository {

  private final Map<Long, Memo> store = new HashMap<>();
  private long sequence = 0L;

  @Override
  public Memo save(Memo memo) {
    LocalDateTime now = LocalDateTime.now();
    memo.setId(++sequence);
    memo.setCreatedAt(now);
    memo.setUpdatedAt(now);

    store.put(memo.getId(), memo);
    return memo;
  }

  @Override
  public Optional<Memo> findById(Long id) {
    return Optional.ofNullable(store.get(id));
  }

  @Override
  public List<Memo> findByMemberId(Long memberId) {
    return store.values().stream().filter(m -> memberId.equals(m.getMemberId())).toList();
  }

  @Override
  public List<Memo> findAll() {
    return new ArrayList<>(store.values());
  }

  @Override
  public void update(Memo memo) {
    // 여기에 개발자를 위한 예외 (IllegalArgumentException 을 던져도 좋다)

    if (store.replace(memo.getId(), memo) == null) {
      throw new UpdateTargetNotFoundException(Memo.class, memo.getId());
    }
  }
}
