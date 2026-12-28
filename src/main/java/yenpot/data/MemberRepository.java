
package yenpot.data;

import yenpot.model.Member;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Optional;

public class MemberRepository {

    private final JdbcTemplate jdbcTemplate;

    public MemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    //Save a new member and return its generated ID
    public long save(Member member) {

        String sql = """
                INSERT INTO member (name, email)
                VALUES (?, ?)
                RETURNING id
                """;

        return jdbcTemplate.queryForObject(
                sql,
                Long.class,
                member.getName(),
                member.getEmail()
        );
    }

    //Find a member with ID
    public Optional<Member> findById(long id) {

        String sql = """
                SELECT id, name, email
                FROM member
                WHERE id = ?
                """;

        List<Member> results = jdbcTemplate.query(sql, (rs, rowNum) ->
                new Member(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("email")
                ),
                id
        );

        return results.stream().findFirst();
    }

    //  Find a member with email
    public Optional<Member> findByEmail(String email) {

        String sql = """
                SELECT id, name, email
                FROM member
                WHERE email = ?
                """;

        List<Member> results = jdbcTemplate.query(sql, (rs, rowNum) ->
                new Member(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("email")
                ),
                email
        );

        return results.stream().findFirst();
    }

    //find all members
    public List<Member> findAll() {

        String sql = """
                SELECT id, name, email
                FROM member
                ORDER BY id
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Member(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("email")
                )
        );
    }

    // update a member
    public boolean update(Member member, long id) {

        String sql = """
                UPDATE member
                SET name = ?, email = ?
                WHERE id = ?
                """;

        int rowsAffected = jdbcTemplate.update(
                sql,
                member.getName(),
                member.getEmail(),
                id
        );

        return rowsAffected > 0;
    }

    //Delete a member
    public boolean deleteById(long id) {

        String sql = "DELETE FROM member WHERE id = ?";

        int rowsAffected = jdbcTemplate.update(sql, id);

        return rowsAffected > 0;
    }
}
