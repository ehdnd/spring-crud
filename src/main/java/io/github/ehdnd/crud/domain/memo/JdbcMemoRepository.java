package io.github.ehdnd.crud.domain.memo;

import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcMemoRepository implements MemoRepository {

  private final JdbcTemplate template;

  public JdbcMemoRepository(DataSource dataSource) {
    this.template = new JdbcTemplate(dataSource);
  }

  @Override
  public Memo save(Memo memo) {

    // TODO SQL
    String sql = "";
    return null;
  }

  @Override
  public Optional<Memo> findById(Long id) {

    // TODO SQL
    String sql = "";
    return Optional.empty();
  }

  @Override
  public List<Memo> findByMemberId(Long memberId) {

    // TODO SQL
    String sql = "";
    return List.of();
  }

  @Override
  public List<Memo> findAll() {

    // TODO SQL
    String sql = "";
    return List.of();
  }

  @Override
  public void update(Memo memo) {
    // 필수로 호출해야한다. Jdbc 는 새 객체를 넘겨주더라.
    // TODO SQL
    String sql = "";
  }
}
