package io.github.ehdnd.crud.domain.member;

import io.github.ehdnd.crud.global.error.UpdateTargetNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;

//@Repository
public class MemoryMemberRepository implements MemberRepository {

  private final Map<Long, Member> store = new HashMap<>();
  private long sequence = 0L;

  @Override
  public Member save(Member member) {
    member.setId(++sequence);
    store.put(member.getId(), member);
    return member;
  }

  @Override
  public Optional<Member> findById(Long id) {
    return Optional.ofNullable(store.get(id));
  }

  @Override
  public List<Member> findAll() {
    return new ArrayList<>(store.values());
  }

  @Override
  public Optional<Member> findByLoginId(String loginId) {
    return store.values().stream().filter(member -> member.getLoginId().equals(loginId))
        .findFirst();
  }

  @Override
  public void update(Member member) {
    if (store.replace(member.getId(), member) == null) {
      throw new UpdateTargetNotFoundException(Member.class, member.getId());
    }
  }
}
