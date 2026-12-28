
package yenpot.data;

import yenpot.model.BillShare;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class BillShareRepository {

    private final JdbcTemplate jdbcTemplate;

    public BillShareRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Save a member's share of a bill
    public void save(BillShare share) {

        String sql = """
                INSERT INTO bill_share
                (bill_id, goal_id, member_id, amount_cents,
                 is_settled, settled_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        jdbcTemplate.update(
                sql,
                share.getBillId(),
                share.getGoalId(),
                share.getMemberId(),
                share.getAmountCents(),
                share.isSettled(),
                share.getSettledAt()
        );
    }

    // Find all shares for a bill
    public List<BillShare> findByBillId(long billId) {

        String sql = """
                SELECT bill_id, goal_id, member_id, amount_cents,
                       is_settled, settled_at
                FROM bill_share
                WHERE bill_id = ?
                ORDER BY member_id
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            java.sql.Timestamp settledAt =
                    rs.getTimestamp("settled_at");

            return new BillShare(
                    rs.getLong("bill_id"),
                    rs.getLong("goal_id"),
                    rs.getLong("member_id"),
                    rs.getLong("amount_cents"),
                    rs.getBoolean("is_settled"),
                    settledAt == null ? null : settledAt.toLocalDateTime()
            );
        }, billId);
    }

    // Find all unpaid shares for a member
    public List<BillShare> findUnsettledByMemberId(long memberId) {

        String sql = """
                SELECT bill_id, goal_id, member_id, amount_cents,
                       is_settled, settled_at
                FROM bill_share
                WHERE member_id = ? AND is_settled = FALSE
                ORDER BY bill_id
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new BillShare(
                        rs.getLong("bill_id"),
                        rs.getLong("goal_id"),
                        rs.getLong("member_id"),
                        rs.getLong("amount_cents"),
                        rs.getBoolean("is_settled"),
                        null
                ),
                memberId
        );
    }

    // Mark a member's share as settled
    public boolean markAsSettled(long billId, long memberId) {

        String sql = """
                UPDATE bill_share
                SET is_settled = TRUE, settled_at = CURRENT_TIMESTAMP
                WHERE bill_id = ?
                  AND member_id = ?
                  AND is_settled = FALSE
                """;

        int rowsAffected = jdbcTemplate.update(sql, billId, memberId);

        return rowsAffected > 0;
    }
}
