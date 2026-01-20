package io.hhplus.tdd.point;

import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PointService 단위 테스트
 */
class PointServiceTest {

    private PointService pointService;
    private UserPointTable userPointTable;
    private PointHistoryTable pointHistoryTable;

    @BeforeEach
    void setUp() {
        userPointTable = new UserPointTable();
        pointHistoryTable = new PointHistoryTable();
        pointService = new PointService(userPointTable, pointHistoryTable);
    }

    /**
     * [포인트 조회 테스트]
     * 사유: 존재하지 않는 유저의 포인트를 조회하면 기본값(0 포인트)을 반환해야 합니다.
     */
    @Test
    @DisplayName("존재하지 않는 유저의 포인트 조회 시 빈 UserPoint 반환")
    void getUserPoint_WhenUserNotExists_ReturnsEmptyUserPoint() {
        // given
        long userId = 1L;

        // when
        UserPoint userPoint = pointService.getUserPoint(userId);

        // then
        assertNotNull(userPoint);
        assertEquals(userId, userPoint.id());
        assertEquals(0, userPoint.point());
    }

    /**
     * [포인트 조회 테스트]
     * 사유: 포인트가 있는 유저를 조회하면 정확한 포인트 정보를 반환해야 합니다.
     */
    @Test
    @DisplayName("포인트가 있는 유저의 포인트 조회 성공")
    void getUserPoint_WhenUserExists_ReturnsCorrectPoint() {
        // given
        long userId = 1L;
        long amount = 1000L;
        userPointTable.insertOrUpdate(userId, amount);

        // when
        UserPoint userPoint = pointService.getUserPoint(userId);

        // then
        assertEquals(userId, userPoint.id());
        assertEquals(amount, userPoint.point());
    }

    /**
     * [포인트 충전 테스트]
     * 사유: 정상적인 금액으로 포인트를 충전하면 정확한 금액이 추가되어야 합니다.
     */
    @Test
    @DisplayName("포인트 충전 성공")
    void chargePoint_WithValidAmount_Success() {
        // given
        long userId = 1L;
        long chargeAmount = 5000L;

        // when
        UserPoint result = pointService.chargePoint(userId, chargeAmount);

        // then
        assertEquals(userId, result.id());
        assertEquals(chargeAmount, result.point());
    }

    /**
     * [포인트 충전 테스트]
     * 사유: 기존 포인트에 충전하면 기존 포인트 + 충전 금액이 되어야 합니다.
     */
    @Test
    @DisplayName("기존 포인트에 충전 시 누적")
    void chargePoint_WithExistingPoint_Accumulates() {
        // given
        long userId = 1L;
        long existingAmount = 3000L;
        long chargeAmount = 2000L;
        userPointTable.insertOrUpdate(userId, existingAmount);

        // when
        UserPoint result = pointService.chargePoint(userId, chargeAmount);

        // then
        assertEquals(existingAmount + chargeAmount, result.point());
    }

    /**
     * [포인트 충전 테스트 - 예외]
     * 사유: 0 이하의 금액으로 충전을 시도하면 예외가 발생해야 합니다.
     */
    @Test
    @DisplayName("0원 충전 시도 시 예외 발생")
    void chargePoint_WithZeroAmount_ThrowsException() {
        // given
        long userId = 1L;
        long invalidAmount = 0L;

        // when & then
        assertThrows(
                IllegalArgumentException.class,
                () -> pointService.chargePoint(userId, invalidAmount)
        );
    }

    /**
     * [포인트 충전 테스트 - 예외]
     * 사유: 음수 금액으로 충전을 시도하면 예외가 발생해야 합니다.
     */
    @Test
    @DisplayName("음수 금액 충전 시도 시 예외 발생")
    void chargePoint_WithNegativeAmount_ThrowsException() {
        // given
        long userId = 1L;
        long invalidAmount = -1000L;

        // when & then
        assertThrows(
                IllegalArgumentException.class,
                () -> pointService.chargePoint(userId, invalidAmount)
        );
    }

    /**
     * [포인트 사용 테스트]
     * 사유: 충분한 잔고가 있을 때 포인트를 사용하면 정확한 금액이 차감되어야 합니다.
     */
    @Test
    @DisplayName("포인트 사용 성공")
    void usePoint_WithSufficientBalance_Success() {
        // given
        long userId = 1L;
        long existingAmount = 10000L;
        long useAmount = 3000L;
        userPointTable.insertOrUpdate(userId, existingAmount);

        // when
        UserPoint result = pointService.usePoint(userId, useAmount);

        // then
        assertEquals(userId, result.id());
        assertEquals(existingAmount - useAmount, result.point());
    }

    /**
     * [포인트 사용 테스트]
     * 사유: 보유한 포인트를 모두 사용하면 잔액이 0이 되어야 합니다.
     */
    @Test
    @DisplayName("전액 사용 시 잔액 0")
    void usePoint_UseAllPoints_ResultsInZero() {
        // given
        long userId = 1L;
        long existingAmount = 5000L;
        userPointTable.insertOrUpdate(userId, existingAmount);

        // when
        UserPoint result = pointService.usePoint(userId, existingAmount);

        // then
        assertEquals(0, result.point());
    }

    /**
     * [포인트 사용 테스트 - 예외]
     * 사유: 잔고가 부족한 상태에서 포인트를 사용하려고 하면 예외가 발생해야 합니다. (요구사항 필수)
     */
    @Test
    @DisplayName("잔고 부족 시 포인트 사용 실패")
    void usePoint_WithInsufficientBalance_ThrowsException() {
        // given
        long userId = 1L;
        long existingAmount = 1000L;
        long useAmount = 2000L;
        userPointTable.insertOrUpdate(userId, existingAmount);

        // when & then
        assertThrows(
                IllegalArgumentException.class,
                () -> pointService.usePoint(userId, useAmount)
        );
    }

    /**
     * [포인트 사용 테스트 - 예외]
     * 사유: 포인트가 없는 상태에서 사용을 시도하면 예외가 발생해야 합니다.
     */
    @Test
    @DisplayName("포인트가 없는 상태에서 사용 시도 시 예외 발생")
    void usePoint_WithZeroBalance_ThrowsException() {
        // given
        long userId = 1L;
        long useAmount = 1000L;

        // when & then
        assertThrows(
                IllegalArgumentException.class,
                () -> pointService.usePoint(userId, useAmount)
        );
    }

    /**
     * [포인트 사용 테스트 - 예외]
     * 사유: 0 이하의 금액으로 사용을 시도하면 예외가 발생해야 합니다.
     */
    @Test
    @DisplayName("0원 사용 시도 시 예외 발생")
    void usePoint_WithZeroAmount_ThrowsException() {
        // given
        long userId = 1L;
        long invalidAmount = 0L;
        userPointTable.insertOrUpdate(userId, 10000L);

        // when & then
        assertThrows(
                IllegalArgumentException.class,
                () -> pointService.usePoint(userId, invalidAmount)
        );
    }

    /**
     * [포인트 사용 테스트 - 예외]
     * 사유: 음수 금액으로 사용을 시도하면 예외가 발생해야 합니다.
     */
    @Test
    @DisplayName("음수 금액 사용 시도 시 예외 발생")
    void usePoint_WithNegativeAmount_ThrowsException() {
        // given
        long userId = 1L;
        long invalidAmount = -1000L;
        userPointTable.insertOrUpdate(userId, 10000L);

        // when & then
        assertThrows(
                IllegalArgumentException.class,
                () -> pointService.usePoint(userId, invalidAmount)
        );
    }

    /**
     * [포인트 내역 조회 테스트]
     * 사유: 거래 내역이 없는 유저는 빈 리스트를 반환해야 합니다.
     */
    @Test
    @DisplayName("거래 내역이 없는 유저의 내역 조회 시 빈 리스트 반환")
    void getPointHistories_WhenNoHistory_ReturnsEmptyList() {
        // given
        long userId = 1L;

        // when
        List<PointHistory> histories = pointService.getPointHistories(userId);

        // then
        assertNotNull(histories);
        assertTrue(histories.isEmpty());
    }

    /**
     * [포인트 내역 조회 테스트]
     * 사유: 충전 후 내역 조회 시 충전 내역이 기록되어야 합니다.
     */
    @Test
    @DisplayName("충전 후 내역 조회 시 CHARGE 타입의 내역 존재")
    void getPointHistories_AfterCharge_ReturnsChargeHistory() {
        // given
        long userId = 1L;
        long chargeAmount = 5000L;
        pointService.chargePoint(userId, chargeAmount);

        // when
        List<PointHistory> histories = pointService.getPointHistories(userId);

        // then
        assertEquals(1, histories.size());
        PointHistory history = histories.get(0);
        assertEquals(userId, history.userId());
        assertEquals(chargeAmount, history.amount());
        assertEquals(TransactionType.CHARGE, history.type());
    }

    /**
     * [포인트 내역 조회 테스트]
     * 사유: 사용 후 내역 조회 시 사용 내역이 기록되어야 합니다.
     */
    @Test
    @DisplayName("사용 후 내역 조회 시 USE 타입의 내역 존재")
    void getPointHistories_AfterUse_ReturnsUseHistory() {
        // given
        long userId = 1L;
        long chargeAmount = 10000L;
        long useAmount = 3000L;
        pointService.chargePoint(userId, chargeAmount);
        pointService.usePoint(userId, useAmount);

        // when
        List<PointHistory> histories = pointService.getPointHistories(userId);

        // then
        assertEquals(2, histories.size());
        
        // 충전 내역 확인
        PointHistory chargeHistory = histories.get(0);
        assertEquals(TransactionType.CHARGE, chargeHistory.type());
        assertEquals(chargeAmount, chargeHistory.amount());
        
        // 사용 내역 확인
        PointHistory useHistory = histories.get(1);
        assertEquals(TransactionType.USE, useHistory.type());
        assertEquals(useAmount, useHistory.amount());
    }

    /**
     * [포인트 내역 조회 테스트]
     * 사유: 여러 번의 거래 후 모든 내역이 순서대로 조회되어야 합니다.
     */
    @Test
    @DisplayName("여러 거래 후 모든 내역 조회")
    void getPointHistories_MultipleTransactions_ReturnsAllHistories() {
        // given
        long userId = 1L;
        pointService.chargePoint(userId, 5000L);
        pointService.chargePoint(userId, 3000L);
        pointService.usePoint(userId, 2000L);
        pointService.usePoint(userId, 1000L);

        // when
        List<PointHistory> histories = pointService.getPointHistories(userId);

        // then
        assertEquals(4, histories.size());
        assertEquals(TransactionType.CHARGE, histories.get(0).type());
        assertEquals(TransactionType.CHARGE, histories.get(1).type());
        assertEquals(TransactionType.USE, histories.get(2).type());
        assertEquals(TransactionType.USE, histories.get(3).type());
    }

    /**
     * [포인트 내역 조회 테스트]
     * 사유: 특정 유저의 내역만 조회되어야 하며, 다른 유저의 내역은 포함되지 않아야 합니다.
     */
    @Test
    @DisplayName("특정 유저의 내역만 조회")
    void getPointHistories_OnlyReturnsSpecificUserHistory() {
        // given
        long userId1 = 1L;
        long userId2 = 2L;
        pointService.chargePoint(userId1, 5000L);
        pointService.chargePoint(userId2, 3000L);

        // when
        List<PointHistory> user1Histories = pointService.getPointHistories(userId1);
        List<PointHistory> user2Histories = pointService.getPointHistories(userId2);

        // then
        assertEquals(1, user1Histories.size());
        assertEquals(userId1, user1Histories.get(0).userId());
        
        assertEquals(1, user2Histories.size());
        assertEquals(userId2, user2Histories.get(0).userId());
    }
}
