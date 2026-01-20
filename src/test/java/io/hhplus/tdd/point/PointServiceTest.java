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
}
