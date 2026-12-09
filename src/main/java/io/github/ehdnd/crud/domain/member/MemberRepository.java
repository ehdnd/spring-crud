package io.github.ehdnd.crud.domain.member;

import java.util.List;
import java.util.Optional;

public interface MemberRepository {

  Member save(Member member);

  Optional<Member> findById(Long id);

  List<Member> findAll();

  Optional<Member> findByLoginId(String loginId);

  void update(Member member);
}
