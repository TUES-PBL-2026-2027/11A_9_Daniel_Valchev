
package yenpot.data;

import yenpot.model.Goal;

import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class GoalRepository {

    private final JdbcTemplate jdbcTemplate;

    public GoalRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Save a new goal and return its generated ID
    public long save(Goal goal) {

        String sql = """
                INSERT INTO goal (name, target_amount_cents, deadline)
                VALUES (?, ?, ?)
                RETURNING id
                """;

        return jdbcTemplate.queryForObject(
                sql,
                Long.class,
                goal.getName(),
                goal.getTargetAmountCents(),
                goal.getDeadline()
        );
    }

    // Find a goal by its ID
    public Optional<Goal> findById(long id) {

        String sql = """
                SELECT id, name, target_amount_cents, deadline, created_at
                FROM goal
                WHERE id = ?
                """;

        List<Goal> results = jdbcTemplate.query(sql, (rs, rowNum) ->
                new Goal(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getLong("target_amount_cents"),
                        rs.getObject("deadline", LocalDate.class),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ),
                id
        );

        return results.stream().findFirst();
    }

    // Find all goals
    public List<Goal> findAll() {

        String sql = """
                SELECT id, name, target_amount_cents, deadline, created_at
                FROM goal
                ORDER BY id
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Goal(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getLong("target_amount_cents"),
                        rs.getObject("deadline", LocalDate.class),
                        rs.getTimestamp("created_at").toLocalDateTime()
                )
        );
    }

    // Update an existing goal
    public boolean update(Goal goal, long id) {

        String sql = """
                UPDATE goal
                SET name = ?, target_amount_cents = ?, deadline = ?
                WHERE id = ?
                """;

        int rowsAffected = jdbcTemplate.update(
                sql,
                goal.getName(),
                goal.getTargetAmountCents(),
                goal.getDeadline(),
                id
        );

        return rowsAffected > 0;
    }

    // Delete a goal
    public boolean deleteById(long id) {

        String sql = "DELETE FROM goal WHERE id = ?";

        int rowsAffected = jdbcTemplate.update(sql, id);

        return rowsAffected > 0;
    }
}
