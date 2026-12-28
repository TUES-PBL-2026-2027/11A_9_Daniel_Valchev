
package yenpot.data;

import yenpot.model.Spending;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class SpendingRepository {

    private final JdbcTemplate jdbcTemplate;

    public SpendingRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    //Save a new spending
    public long save(Spending spending) {

        String sql = """
                INSERT INTO spending (goal_id, description, amount_cents)
                VALUES (?, ?, ?)
                RETURNING id
                """;

        return jdbcTemplate.queryForObject(
                sql,
                Long.class,
                spending.getGoalId(),
                spending.getDescription(),
                spending.getAmountCents()
        );
    }

    //Find all spending records for a goal
    public List<Spending> findByGoalId(long goalId) {

        String sql = """
                SELECT id, goal_id, description, amount_cents, spending_date
                FROM spending
                WHERE goal_id = ?
                ORDER BY spending_date
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Spending(
                        rs.getLong("id"),
                        rs.getLong("goal_id"),
                        rs.getString("description"),
                        rs.getLong("amount_cents"),
                        rs.getTimestamp("spending_date").toLocalDateTime()
                ),
                goalId
        );
    }

    //Calculate total spending for a goal
    public long getTotalByGoalId(long goalId) {

        String sql = """
                SELECT COALESCE(SUM(amount_cents), 0)
                FROM spending
                WHERE goal_id = ?
                """;

        return jdbcTemplate.queryForObject(
                sql,
                Long.class,
                goalId
        );
    }
}
