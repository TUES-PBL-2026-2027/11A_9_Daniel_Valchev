package yenpot.data;

import yenpot.model.GoalMember;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.List;

public class GoalMemberRepository {

    private final JdbcTemplate jdbcTemplate;

    public GoalMemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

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
                        rs.getBigDecimal("weight")
                ), goalId);
    }

    public boolean exists(long goalId, long memberId) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1 FROM goal_member
                    WHERE goal_id = ? AND member_id = ?
                )
                """;

        Boolean result = jdbcTemplate.queryForObject(
                sql, Boolean.class, goalId, memberId
        );

        return Boolean.TRUE.equals(result);
    }

    public boolean updateWeight(
            long goalId,
            long memberId,
            BigDecimal weight) {

        if (weight == null || weight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Weight must be greater than zero"
            );
        }

        String sql = """
                UPDATE goal_member
                SET weight = ?
                WHERE goal_id = ? AND member_id = ?
                """;

        return jdbcTemplate.update(
                sql, weight, goalId, memberId
        ) > 0;
    }
}