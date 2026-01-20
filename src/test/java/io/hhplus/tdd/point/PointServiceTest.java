package io.hhplus.tdd.point;

import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
}
