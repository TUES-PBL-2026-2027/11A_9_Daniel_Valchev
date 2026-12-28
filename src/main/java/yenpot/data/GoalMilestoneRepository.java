
package yenpot.data;

import yenpot.model.GoalMilestone;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class GoalMilestoneRepository {

    private final JdbcTemplate jdbcTemplate;

    public GoalMilestoneRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Save a reached milestone
    public void save(GoalMilestone milestone) {

        String sql = """
                INSERT INTO goal_milestone
                (goal_id, percentage, reached_at)
                VALUES (?, ?, ?)
                ON CONFLICT (goal_id, percentage) DO NOTHING
                """;

        jdbcTemplate.update(
                sql,
                milestone.getGoalId(),
                milestone.getPercentage(),
                milestone.getReachedAt()
        );
    }

    // Find all milestones for a goal
    public List<GoalMilestone> findByGoalId(long goalId) {

        String sql = """
                SELECT goal_id, percentage, reached_at
                FROM goal_milestone
                WHERE goal_id = ?
                ORDER BY percentage
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new GoalMilestone(
                        rs.getLong("goal_id"),
                        rs.getInt("percentage"),
                        rs.getTimestamp("reached_at").toLocalDateTime()
                ),
                goalId
        );
    }

    // Check whether a milestone has already been reached
    public boolean exists(long goalId, int percentage) {

        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM goal_milestone
                    WHERE goal_id = ? AND percentage = ?
                )
                """;

        Boolean result = jdbcTemplate.queryForObject(
                sql,
                Boolean.class,
                goalId,
                percentage
        );

        return Boolean.TRUE.equals(result);
    }
}
