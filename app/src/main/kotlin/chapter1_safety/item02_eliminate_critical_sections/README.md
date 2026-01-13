# Item 2: 임계 영역을 제거하라 (Eliminate critical sections)

## 핵심 요약
멀티스레드 환경에서 공유 상태를 변경하는 코드는 동기화가 필요하며, 가능한 한 임계 영역을 제거하는 것이 좋습니다.

## 주요 내용

### 1. 임계 영역(Critical Section)이란?
여러 스레드가 동시에 접근할 수 있는 공유 가변 상태를 다루는 코드 영역

### 2. 문제점
- 데드락(Deadlock)
- 레이스 컨디션(Race Condition)
- 성능 저하

### 3. 해결 방법

#### 불변성 활용
```kotlin
// 가변 상태 대신 불변 상태 사용
```

#### 스레드 로컬 사용
```kotlin
// 각 스레드가 독립적인 상태를 가짐
```

#### 적절한 동기화
```kotlin
// synchronized, @Volatile, Atomic 클래스 활용
```

## 실무 적용 팁
1. 가능한 한 불변 객체 사용
2. 공유 상태를 최소화
3. 코루틴의 구조화된 동시성 활용

## 관련 Item
- Item 1: 가변성을 제한하라

## 예제 코드
- [Examples.kt](./Examples.kt)
- [ExamplesTest.kt](../../../test/kotlin/chapter1_safety/item02_eliminate_critical_sections/ExamplesTest.kt)

## 블로그 작성 시 다룰 내용
- [ ] 실제 레이스 컨디션 사례
- [ ] Kotlin Coroutines를 활용한 동시성 제어
- [ ] synchronized vs Mutex 비교