package io.github.ehdnd.crud.domain.memo;

import io.github.ehdnd.crud.global.error.UpdateTargetNotFoundException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class JdbcMemoRepository implements MemoRepository {

  private final JdbcClient jdbcClient;

  @Override
  public Memo save(Memo memo) {

    LocalDateTime now = LocalDateTime.now();
    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcClient.sql("""
            INSERT INTO memo (member_id, title, content, created_at, updated_at)
            VALUES (:memberId, :title, :content, :createdAt, :updatedAt)
            """)
        .param("memberId", memo.getMemberId())
        .param("title", memo.getTitle())
        .param("content", memo.getContent())
        .param("createdAt", now)
        .param("updatedAt", now)
        .update(keyHolder, "id");

    Number generatedId = keyHolder.getKey();
    // 내부 DB 에러 (서비스에서 잡지 않는다)
    if (generatedId == null) {
      throw new DataRetrievalFailureException("생성된 메모 ID를 가져올 수 없습니다.");
    }

    memo.setId(generatedId.longValue());
    memo.setCreatedAt(now);
    memo.setUpdatedAt(now);
    return memo;
  }

  @Override
  public Optional<Memo> findById(Long id) {
    return jdbcClient.sql("""
            SELECT id, member_id, title, content, created_at, updated_at
            FROM memo
            WHERE id = :id
            """)
        .param("id", id)
        .query(JdbcMemoRepository::mapRow)
        .optional();
  }

  @Override
  public List<Memo> findByMemberId(Long memberId) {
    return jdbcClient.sql("""
            SELECT id, member_id, title, content, created_at, updated_at
            FROM memo
            WHERE member_id = :memberId
            ORDER BY id
            """)
        .param("memberId", memberId)
        .query(JdbcMemoRepository::mapRow)
        .list();
  }

  @Override
  public List<Memo> findAll() {
    return jdbcClient.sql("""
            SELECT id, member_id, title, content, created_at, updated_at
            FROM memo
            ORDER BY id
            """)
        .query(JdbcMemoRepository::mapRow)
        .list();
  }

  @Override
  public void update(Memo memo) {
    int updatedRows = jdbcClient.sql("""
            UPDATE memo
            SET title = :title,
                content = :content,
                updated_at = :updatedAt
            WHERE id = :id
            """)
        .param("title", memo.getTitle())
        .param("content", memo.getContent())
        .param("updatedAt", memo.getUpdatedAt())
        .param("id", memo.getId())
        .update();

    if (updatedRows == 0) {
      throw new UpdateTargetNotFoundException(Memo.class, memo.getId());
    }
  }

  private static Memo mapRow(ResultSet rs, int rowNum) throws SQLException {
    Memo memo = new Memo(
        rs.getString("title"),
        rs.getString("content"),
        rs.getLong("member_id")
    );
    memo.setId(rs.getLong("id"));
    memo.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
    memo.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));
    return memo;
  }
}
