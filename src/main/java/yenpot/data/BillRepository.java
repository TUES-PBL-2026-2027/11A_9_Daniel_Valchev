
package yenpot.data;

import yenpot.model.Bill;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Optional;

public class BillRepository {

    private final JdbcTemplate jdbcTemplate;

    public BillRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // save a new bill
    public long save(Bill bill) {

        String sql = """
                INSERT INTO bill
                (goal_id, paid_by_member_id, description,
                 total_amount_cents, split_method)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        return jdbcTemplate.queryForObject(
                sql,
                Long.class,
                bill.getGoalId(),
                bill.getPaidByMemberId(),
                bill.getDescription(),
                bill.getTotalAmountCents(),
                bill.getSplitMethod()
        );
    }

    // Find a bill with ID
    public Optional<Bill> findById(long id) {

        String sql = """
                SELECT id, goal_id, paid_by_member_id, description,
                       total_amount_cents, split_method, created_at
                FROM bill
                WHERE id = ?
                """;

        List<Bill> results = jdbcTemplate.query(sql, (rs, rowNum) ->
                new Bill(
                        rs.getLong("id"),
                        rs.getLong("goal_id"),
                        rs.getLong("paid_by_member_id"),
                        rs.getString("description"),
                        rs.getLong("total_amount_cents"),
                        rs.getString("split_method"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ),
                id
        );

        return results.stream().findFirst();
    }

    // Find all the  bills for a goal
    public List<Bill> findByGoalId(long goalId) {

        String sql = """
                SELECT id, goal_id, paid_by_member_id, description,
                       total_amount_cents, split_method, created_at
                FROM bill
                WHERE goal_id = ?
                ORDER BY created_at
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Bill(
                        rs.getLong("id"),
                        rs.getLong("goal_id"),
                        rs.getLong("paid_by_member_id"),
                        rs.getString("description"),
                        rs.getLong("total_amount_cents"),
                        rs.getString("split_method"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ),
                goalId
        );
    }
}
