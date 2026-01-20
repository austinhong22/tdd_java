package io.hhplus.tdd.point;

import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 포인트 비즈니스 로직을 처리하는 서비스
 */
@Service
public class PointService {

    private final UserPointTable userPointTable;
    private final PointHistoryTable pointHistoryTable;

    public PointService(UserPointTable userPointTable, PointHistoryTable pointHistoryTable) {
        this.userPointTable = userPointTable;
        this.pointHistoryTable = pointHistoryTable;
    }

    /**
     * 특정 유저의 포인트를 조회합니다.
     * 
     * @param id 유저 ID
     * @return 유저의 포인트 정보
     */
    public UserPoint getUserPoint(long id) {
        return userPointTable.selectById(id);
    }

    /**
     * 특정 유저의 포인트 충전/사용 내역을 조회합니다.
     * 
     * @param id 유저 ID
     * @return 포인트 내역 리스트
     */
    public List<PointHistory> getPointHistories(long id) {
        return pointHistoryTable.selectAllByUserId(id);
    }

    /**
     * 특정 유저의 포인트를 충전합니다.
     * 
     * @param id     유저 ID
     * @param amount 충전할 포인트
     * @return 충전 후 유저의 포인트 정보
     * @throws IllegalArgumentException 충전 금액이 0 이하일 경우
     */
    public UserPoint chargePoint(long id, long amount) {
        // 충전 금액 검증
        if (amount <= 0) {
            throw new IllegalArgumentException("충전 금액은 0보다 커야 합니다.");
        }

        // 현재 포인트 조회
        UserPoint currentPoint = userPointTable.selectById(id);

        // 포인트 업데이트
        long newAmount = currentPoint.point() + amount;
        UserPoint updatedPoint = userPointTable.insertOrUpdate(id, newAmount);

        // 히스토리 기록
        pointHistoryTable.insert(id, amount, TransactionType.CHARGE, updatedPoint.updateMillis());

        return updatedPoint;
    }

    /**
     * 특정 유저의 포인트를 사용합니다.
     * 
     * @param id     유저 ID
     * @param amount 사용할 포인트
     * @return 사용 후 유저의 포인트 정보
     * @throws IllegalArgumentException 사용 금액이 0 이하이거나 잔고가 부족할 경우
     */
    public UserPoint usePoint(long id, long amount) {
        // 사용 금액 검증
        if (amount <= 0) {
            throw new IllegalArgumentException("사용 금액은 0보다 커야 합니다.");
        }

        // 현재 포인트 조회
        UserPoint currentPoint = userPointTable.selectById(id);

        // 잔고 부족 검증
        if (currentPoint.point() < amount) {
            throw new IllegalArgumentException("포인트 잔고가 부족합니다.");
        }

        // 포인트 차감
        long newAmount = currentPoint.point() - amount;
        UserPoint updatedPoint = userPointTable.insertOrUpdate(id, newAmount);

        // 히스토리 기록
        pointHistoryTable.insert(id, amount, TransactionType.USE, updatedPoint.updateMillis());

        return updatedPoint;
    }
}
