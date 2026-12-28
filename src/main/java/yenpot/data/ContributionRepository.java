
package yenpot.data;

import yenpot.model.Contribution;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class ContributionRepository {

    private final JdbcTemplate jdbcTemplate;

    public ContributionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // save a new contribution
    public long save(Contribution contribution) {

        String sql = """
                INSERT INTO contribution
                (goal_id, member_id, amount_cents)
                VALUES (?, ?, ?)
                RETURNING id
                """;

        return jdbcTemplate.queryForObject(
                sql,
                Long.class,
                contribution.getGoalId(),
                contribution.getMemberId(),
                contribution.getAmountCents()
        );
    }

    // Find all contributions for a goal
    public List<Contribution> findByGoalId(long goalId) {

        String sql = """
                SELECT id, goal_id, member_id, amount_cents,
                       contribution_date
                FROM contribution
                WHERE goal_id = ?
                ORDER BY contribution_date
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Contribution(
                        rs.getLong("id"),
                        rs.getLong("goal_id"),
                        rs.getLong("member_id"),
                        rs.getLong("amount_cents"),
                        rs.getTimestamp("contribution_date").toLocalDateTime()
                ),
                goalId
        );
    }

    // Find all contributions made by a member
    public List<Contribution> findByMemberId(long memberId) {

        String sql = """
                SELECT id, goal_id, member_id, amount_cents,
                       contribution_date
                FROM contribution
                WHERE member_id = ?
                ORDER BY contribution_date
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Contribution(
                        rs.getLong("id"),
                        rs.getLong("goal_id"),
                        rs.getLong("member_id"),
                        rs.getLong("amount_cents"),
                        rs.getTimestamp("contribution_date").toLocalDateTime()
                ),
                memberId
        );
    }

    // Calculate the total contributions for a goal
    public long getTotalByGoalId(long goalId) {

        String sql = """
                SELECT COALESCE(SUM(amount_cents), 0)
                FROM contribution
                WHERE goal_id = ?
                """;

        return jdbcTemplate.queryForObject(
                sql,
                Long.class,
                goalId
        );
    }
}
