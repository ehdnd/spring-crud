package io.github.ehdnd.crud.domain.memo;

import java.util.List;
import java.util.Optional;

public interface MemoRepository {

  Memo save(Memo memo);

  Optional<Memo> findById(Long id);

  List<Memo> findByMemberId(Long memberId);

  List<Memo> findAll();

  void update(Memo memo);
}
