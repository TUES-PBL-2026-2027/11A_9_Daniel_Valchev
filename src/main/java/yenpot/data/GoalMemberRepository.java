
package yenpot.data;

import yenpot.model.GoalMember;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class GoalMemberRepository {

    private final JdbcTemplate jdbcTemplate;

    public GoalMemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Add a member to a goal
    public void save(GoalMember goalMember) {

        String sql = """
                INSERT INTO goal_member (goal_id, member_id, weight)
                VALUES (?, ?, ?)
                """;

        jdbcTemplate.update(
                sql,
                goalMember.getGoalId(),
                goalMember.getMemberId(),
                goalMember.getWeight()
        );
    }

    // Find all members participating in a goal
    public List<GoalMember> findByGoalId(long goalId) {

        String sql = """
                SELECT goal_id, member_id, weight
                FROM goal_member
                WHERE goal_id = ?
                ORDER BY member_id
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new GoalMember(
                        rs.getLong("goal_id"),
                        rs.getLong("member_id"),
                        rs.getDouble("weight")
                ),
                goalId
        );
    }

    // Check whether a member belongs to a goal
    public boolean exists(long goalId, long memberId) {

        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM goal_member
                    WHERE goal_id = ? AND member_id = ?
                )
                """;

        Boolean result = jdbcTemplate.queryForObject(
                sql,
                Boolean.class,
                goalId,
                memberId
        );

        return Boolean.TRUE.equals(result);
    }

    // Update a member's contribution weight
    public boolean updateWeight(long goalId, long memberId, double weight) {

        if (weight <= 0) {
            throw new IllegalArgumentException(
                    "Weight must be greater than zero"
            );
        }

        String sql = """
                UPDATE goal_member
                SET weight = ?
                WHERE goal_id = ? AND member_id = ?
                """;

        int rowsAffected = jdbcTemplate.update(
                sql,
                weight,
                goalId,
                memberId
        );

        return rowsAffected > 0;
    }
}
