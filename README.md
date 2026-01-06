# HH Plus TDD Java 과제

## 📝 과제 개요

TDD 방식으로 포인트 관리 시스템을 구현하는 과제입니다.

## 🎯 요구사항

### 1. `/point` 패키지 (디렉토리) 내에 TODO 기본 기능 작성

총 4가지 기본 기능 (포인트 조회, 포인트 충전/사용 내역 조회, 충전, 사용) 을 구현합니다.

#### API 명세

- **PATCH `/point/{id}/charge`** : 포인트를 충전한다.
- **PATCH `/point/{id}/use`** : 포인트를 사용한다.
- **GET `/point/{id}`** : 포인트를 조회한다.
- **GET `/point/{id}/histories`** : 포인트 내역을 조회한다.

#### 제약사항

- **잔고가 부족할 경우, 포인트 사용은 실패하여야 합니다.**
- `/database` 패키지의 구현체는 수정하지 않고, 이를 활용해 기능을 구현

### 2. 각 기능에 대한 단위 테스트 작성

- 테스트 케이스의 작성 및 작성 이유를 주석으로 작성하도록 합니다.
- 분산 환경은 고려하지 않습니다.

## 🏗️ 프로젝트 구조

```
src/main/java/io/hhplus/tdd/
├── point/
│   ├── PointController.java      # REST API 컨트롤러 (TODO 구현 필요)
│   ├── UserPoint.java             # 유저 포인트 엔티티
│   ├── PointHistory.java          # 포인트 내역 엔티티
│   └── TransactionType.java      # 거래 타입 (CHARGE/USE)
└── database/
    ├── UserPointTable.java        # 유저 포인트 저장소 (수정 금지)
    └── PointHistoryTable.java     # 포인트 내역 저장소 (수정 금지)
```

## 🚀 실행 방법

### 애플리케이션 실행
```bash
./gradlew bootRun
```

### 테스트 실행
```bash
./gradlew test
```

## 📋 구현 가이드

### 포인트 조회 (GET `/point/{id}`)
- 특정 유저의 현재 포인트를 조회합니다.
- `UserPointTable.selectById()` 메서드를 활용합니다.

### 포인트 충전 (PATCH `/point/{id}/charge`)
- 특정 유저의 포인트를 충전합니다.
- 충전 금액 검증이 필요합니다.
- `UserPointTable.insertOrUpdate()` 메서드를 활용합니다.
- `PointHistoryTable.insert()` 메서드로 충전 내역을 기록합니다.

### 포인트 사용 (PATCH `/point/{id}/use`)
- 특정 유저의 포인트를 사용합니다.
- **잔고 부족 시 실패 처리가 필수입니다.**
- 사용 금액 검증이 필요합니다.
- `UserPointTable.insertOrUpdate()` 메서드를 활용합니다.
- `PointHistoryTable.insert()` 메서드로 사용 내역을 기록합니다.

### 포인트 내역 조회 (GET `/point/{id}/histories`)
- 특정 유저의 포인트 충전/사용 내역을 조회합니다.
- `PointHistoryTable.selectAllByUserId()` 메서드를 활용합니다.

## 🧪 테스트 작성 가이드

### 작성해야 할 테스트 케이스 예시

#### 포인트 조회 테스트
- 존재하지 않는 유저 조회 시 처리
- 포인트가 있는 유저 조회 성공

#### 포인트 충전 테스트
- 정상 충전 성공
- 기존 포인트에 충전 시 누적
- 유효하지 않은 충전 금액 (음수, 0 등) 처리

#### 포인트 사용 테스트
- 정상 사용 성공
- **잔고 부족 시 예외 발생 (필수)**
- 유효하지 않은 사용 금액 (음수, 0 등) 처리

#### 포인트 내역 조회 테스트
- 거래 내역이 없는 경우
- 충전/사용 내역이 올바르게 기록되는지 확인

### 테스트 작성 시 주의사항
- 각 테스트 케이스의 작성 이유를 주석으로 명확히 작성합니다.
- Given-When-Then 패턴을 활용합니다.
- 단위 테스트는 독립적으로 실행 가능해야 합니다.

## 🔧 기술 스택

- Java 17
- Spring Boot 3.x
- JUnit 5
- Gradle 8.4

## ⚠️ 제약 사항

- `/database` 패키지의 구현체는 수정하지 않습니다.
- 분산 환경은 고려하지 않습니다 (동시성 처리 불필요).
- 인메모리 데이터 저장소 사용 (재시작 시 데이터 소실).

