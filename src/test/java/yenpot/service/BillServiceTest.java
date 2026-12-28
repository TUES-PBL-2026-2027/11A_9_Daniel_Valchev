
package yenpot.service;

import yenpot.data.BillRepository;
import yenpot.data.BillShareRepository;
import yenpot.data.GoalMemberRepository;
import yenpot.model.Bill;
import yenpot.model.BillShare;
import yenpot.model.GoalMember;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BillServiceTest {

    private BillRepository billRepository;
    private BillShareRepository billShareRepository;
    private GoalMemberRepository goalMemberRepository;
    private PlatformTransactionManager transactionManager;
    private BillService billService;

    @BeforeEach
    void setUp() {
        billRepository = mock(BillRepository.class);
        billShareRepository = mock(BillShareRepository.class);
        goalMemberRepository = mock(GoalMemberRepository.class);
        transactionManager = mock(PlatformTransactionManager.class);

        TransactionStatus transactionStatus =
                mock(TransactionStatus.class);

        when(transactionManager.getTransaction(
                any(TransactionDefinition.class)
        )).thenReturn(transactionStatus);

        doNothing().when(transactionManager)
                .commit(any(TransactionStatus.class));

        billService = new BillService(
                billRepository,
                billShareRepository,
                goalMemberRepository,
                transactionManager
        );

        when(goalMemberRepository.findByGoalId(1L))
                .thenReturn(List.of(
                        new GoalMember(
                                1L, 10L, BigDecimal.ONE
                        ),
                        new GoalMember(
                                1L, 20L, BigDecimal.ONE
                        )
                ));
    }

    @Test
    void shouldCreateEqualBillAndShares() {
        when(billRepository.save(any(Bill.class)))
                .thenReturn(50L);

        long billId = billService.createBill(
                1L,
                10L,
                "Restaurant",
                1_000L,
                "EQUAL",
                Map.of()
        );

        assertEquals(50L, billId);

        verify(billRepository).save(any(Bill.class));
        verify(billShareRepository, times(2))
                .save(any(BillShare.class));
        verify(transactionManager)
                .commit(any(TransactionStatus.class));
    }

    @Test
    void shouldRejectBillWithNoMembers() {
        when(goalMemberRepository.findByGoalId(1L))
                .thenReturn(List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> billService.createBill(
                        1L, 10L, "Restaurant",
                        1_000L, "EQUAL", Map.of()
                )
        );

        verify(billRepository, never())
                .save(any(Bill.class));
    }

    @Test
    void shouldRejectPayerOutsideGoal() {
        assertThrows(
                IllegalArgumentException.class,
                () -> billService.createBill(
                        1L, 99L, "Restaurant",
                        1_000L, "EQUAL", Map.of()
                )
        );

        verify(billRepository, never())
                .save(any(Bill.class));
    }

    @Test
    void shouldRejectZeroAmount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> billService.createBill(
                        1L, 10L, "Restaurant",
                        0, "EQUAL", Map.of()
                )
        );
    }

    @Test
    void shouldRejectNegativeAmount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> billService.createBill(
                        1L, 10L, "Restaurant",
                        -500L, "EQUAL", Map.of()
                )
        );
    }

    @Test
    void shouldRejectBlankDescription() {
        assertThrows(
                IllegalArgumentException.class,
                () -> billService.createBill(
                        1L, 10L, " ",
                        1_000L, "EQUAL", Map.of()
                )
        );
    }

    @Test
    void shouldRejectUnsupportedSplitMethod() {
        assertThrows(
                IllegalArgumentException.class,
                () -> billService.createBill(
                        1L, 10L, "Restaurant",
                        1_000L, "RANDOM", Map.of()
                )
        );
    }

    @Test
    void shouldRejectCustomSharesWithIncorrectTotal() {
        assertThrows(
                IllegalArgumentException.class,
                () -> billService.createBill(
                        1L,
                        10L,
                        "Restaurant",
                        1_000L,
                        "CUSTOM",
                        Map.of(
                                10L, 400L,
                                20L, 400L
                        )
                )
        );

        verify(billRepository, never())
                .save(any(Bill.class));
    }

    @Test
    void shouldCreateBillWithCustomShares() {
        when(billRepository.save(any(Bill.class)))
                .thenReturn(51L);

        long billId = billService.createBill(
                1L,
                10L,
                "Restaurant",
                1_000L,
                "CUSTOM",
                Map.of(
                        10L, 300L,
                        20L, 700L
                )
        );

        assertEquals(51L, billId);

        verify(billRepository).save(any(Bill.class));
        verify(billShareRepository, times(2))
                .save(any(BillShare.class));
    }
}
