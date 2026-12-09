package io.github.ehdnd.crud.domain.member;

import io.github.ehdnd.crud.global.error.UpdateTargetNotFoundException;
import java.sql.ResultSet;
import java.sql.SQLException;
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
public class JdbcMemberRepository implements MemberRepository {

  private final JdbcClient jdbcClient;

  @Override
  public Member save(Member member) {
    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcClient.sql("""
            INSERT INTO member (login_id, password)
            VALUES (:loginId, :password)
            """)
        .param("loginId", member.getLoginId())
        .param("password", member.getPassword())
        .update(keyHolder, "id");

    Number generatedId = keyHolder.getKey();
    if (generatedId == null) {
      throw new DataRetrievalFailureException("생성된 멤버 ID를 가져올 수 없습니다.");
    }

    member.setId(generatedId.longValue());
    return member;
  }

  @Override
  public Optional<Member> findById(Long id) {
    return jdbcClient.sql("""
            SELECT id, login_id, password
            FROM member
            WHERE id = :id
            """)
        .param("id", id)
        .query(JdbcMemberRepository::mapRow)
        .optional();
  }

  @Override
  public List<Member> findAll() {
    return jdbcClient.sql("""
            SELECT id, login_id, password
            FROM member
            ORDER BY id
            """)
        .query(JdbcMemberRepository::mapRow)
        .list();
  }

  @Override
  public Optional<Member> findByLoginId(String loginId) {
    return jdbcClient.sql("""
            SELECT id, login_id, password
            FROM member
            WHERE login_id = :loginId
            """)
        .param("loginId", loginId)
        .query(JdbcMemberRepository::mapRow)
        .optional();
  }

  @Override
  public void update(Member member) {
    int updatedRows = jdbcClient.sql("""
            UPDATE member
            SET password = :password
            WHERE id = :id
            """)
        .param("password", member.getPassword())
        .param("id", member.getId())
        .update();

    if (updatedRows == 0) {
      throw new UpdateTargetNotFoundException(Member.class, member.getId());
    }
  }

  private static Member mapRow(ResultSet rs, int rowNum) throws SQLException {
    Member member = new Member(
        rs.getString("login_id"),
        rs.getString("password")
    );
    member.setId(rs.getLong("id"));
    return member;
  }
}
