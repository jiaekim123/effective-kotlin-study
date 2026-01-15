# Item 2: 임계 영역을 제거하라 (Eliminate critical sections)

## 핵심 요약
멀티스레드 환경에서 공유 가변 상태는 동기화 문제를 일으킵니다. 가능한 한 임계 영역을 제거하거나 최소화해야 합니다.

## 주요 내용

### 1. 임계 영역의 문제점
- 레이스 컨디션(Race Condition) 발생
- 데드락(Deadlock) 위험
- 코드 복잡성 증가
- 디버깅이 어려움 (비결정적 버그)

### 2. 문제가 되는 코드

```kotlin
// 나쁜 예: Thread-safe하지 않음
class UnsafeCounter {
    private var count = 0

    fun increment() {
        count++ // 임계 영역!
    }
}
```

100개 스레드가 각각 1000번씩 increment() 호출 시:
- 예상 결과: 100,000
- 실제 결과: 더 작은 값 (레이스 컨디션 발생)

### 3. 해결책들

#### 해결책 1: @Synchronized 사용
```kotlin
class SynchronizedCounter {
    private var count = 0

    @Synchronized
    fun increment() {
        count++
    }

    @Synchronized
    fun getCount(): Int = count
}
```

#### 해결책 2: Atomic 클래스 사용
```kotlin
class AtomicCounter {
    private val count = AtomicInteger(0)

    fun increment() {
        count.incrementAndGet()
    }

    fun getCount(): Int = count.get()
}
```

#### 해결책 3: 불변 객체 사용
```kotlin
data class ImmutableCounter(val count: Int = 0) {
    fun increment(): ImmutableCounter = ImmutableCounter(count + 1)
}
```

#### 해결책 4: Coroutines 단일 스레드 컨텍스트
```kotlin
class CoroutineCounter {
    private var count = 0
    private val singleThreadDispatcher = newSingleThreadContext("CounterContext")

    suspend fun increment() {
        withContext(singleThreadDispatcher) {
            count++
        }
    }
}
```

### 4. 데드락 방지

#### 데드락 위험 코드
```kotlin
// 나쁜 예: 데드락 가능
class Resource(val name: String) {
    @Synchronized
    fun useWith(other: Resource) {
        synchronized(other) { // 순서 보장 안됨 -> 데드락!
            // ...
        }
    }
}
```

#### 올바른 잠금 순서로 데드락 방지
```kotlin
// 좋은 예: ID 순서로 잠금 획득
class SafeResource(val name: String, private val id: Int) {
    fun useWith(other: SafeResource) {
        val first = if (this.id < other.id) this else other
        val second = if (this.id < other.id) other else this

        synchronized(first) {
            synchronized(second) {
                // 항상 같은 순서로 잠금 획득 -> 데드락 방지
            }
        }
    }
}
```

### 5. 실전 예제: 은행 계좌

#### 동기화 사용
```kotlin
class SafeBankAccount(private var balance: Int = 0) {
    @Synchronized
    fun deposit(amount: Int) {
        balance += amount
    }

    @Synchronized
    fun withdraw(amount: Int): Boolean {
        return if (balance >= amount) {
            balance -= amount
            true
        } else false
    }
}
```

#### 불변 객체로 설계
```kotlin
class ImmutableBankAccount(
    val balance: Int = 0,
    val transactions: List<Transaction> = emptyList()
) {
    fun deposit(transactionId: String, amount: Int): ImmutableBankAccount {
        return ImmutableBankAccount(
            balance = balance + amount,
            transactions = transactions + Transaction(transactionId, amount, DEPOSIT)
        )
    }
}
```

## 동기화 방법 비교

| 방법 | 장점 | 단점 | 사용 시점 |
|------|------|------|----------|
| synchronized | 간단함 | 성능 저하 가능 | 간단한 동기화 |
| Atomic 클래스 | 락 프리, 고성능 | 복잡한 연산 어려움 | 단일 변수 동기화 |
| 불변 객체 | 스레드 안전 보장 | 메모리 사용 증가 | 상태 관리 |
| Coroutines | Kotlin 친화적 | 학습 필요 | 비동기 처리 |

## 실무 적용 팁
1. **가능하면 공유 가변 상태를 피하라** - 가장 좋은 임계 영역은 없는 것
2. **불변 객체를 우선 고려** - 스레드 안전성 자동 보장
3. **Atomic 클래스 활용** - 단순한 카운터나 플래그에 적합
4. **잠금 순서 규칙 정하기** - 데드락 방지를 위해 일관된 순서 유지
5. **Coroutines 활용** - Kotlin에서 권장하는 동시성 처리 방법

## 관련 Item
- Item 1: 가변성을 제한하라
- Item 4: 변수의 스코프를 최소화하라

## 예제 코드
- [Examples.kt](./Examples.kt)
- [ExamplesTest.kt](../../../test/kotlin/chapter1_safety/item02_eliminate_critical_sections/ExamplesTest.kt)

## 블로그 작성 시 다룰 내용
- [ ] Java의 synchronized vs Kotlin의 @Synchronized
- [ ] Atomic 클래스의 내부 동작 원리 (CAS)
- [ ] Kotlin Coroutines의 Mutex와 Actor 패턴
- [ ] 실제 프로덕션에서의 동시성 버그 사례
- [ ] 성능 벤치마크: synchronized vs Atomic vs 불변 객체