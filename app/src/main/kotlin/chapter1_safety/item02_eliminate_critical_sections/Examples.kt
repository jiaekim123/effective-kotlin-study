package chapter1_safety.item02_eliminate_critical_sections

import kotlinx.coroutines.*
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/**
 * Item 2: 임계 영역을 제거하라 (Eliminate critical sections)
 *
 * 멀티스레드 환경에서 공유 가변 상태는 동기화 문제를 일으킵니다.
 * 가능한 한 임계 영역을 제거하거나 최소화해야 합니다.
 */

// ============================================
// 1. 문제: 동기화 없는 공유 가변 상태
// ============================================

class UnsafeCounter {
    private var count = 0

    fun increment() {
        count++ // Thread-safe하지 않음!
    }

    fun getCount(): Int = count
}

fun demonstrateRaceCondition() {
    val counter = UnsafeCounter()
    val threads = List(100) {
        thread {
            repeat(1000) {
                counter.increment()
            }
        }
    }
    threads.forEach { it.join() }

    // 예상: 100,000
    // 실제: 더 작은 값 (레이스 컨디션 발생)
    println("Unsafe Counter: ${counter.getCount()}") // 실제론 100,000보다 작음
}

// ============================================
// 2. 해결책 1: synchronized 사용
// ============================================

class SynchronizedCounter {
    private var count = 0

    @Synchronized
    fun increment() {
        count++
    }

    @Synchronized
    fun getCount(): Int = count
}

// ============================================
// 3. 해결책 2: Atomic 클래스 사용
// ============================================

class AtomicCounter {
    private val count = AtomicInteger(0)

    fun increment() {
        count.incrementAndGet()
    }

    fun getCount(): Int = count.get()
}

// ============================================
// 4. 해결책 3: 불변 객체 사용
// ============================================

data class ImmutableCounter(val count: Int = 0) {
    fun increment(): ImmutableCounter = ImmutableCounter(count + 1)
}

// 스레드별로 독립적인 카운터 사용
fun demonstrateImmutableApproach() {
    val results = mutableListOf<Int>()
    val threads = List(100) {
        thread {
            var counter = ImmutableCounter()
            repeat(1000) {
                counter = counter.increment()
            }
            synchronized(results) {
                results.add(counter.count)
            }
        }
    }
    threads.forEach { it.join() }
    println("Immutable approach total: ${results.sum()}") // 100,000
}

// ============================================
// 5. Kotlin Coroutines를 사용한 동시성
// ============================================

class CoroutineCounter {
    private var count = 0

    // 단일 디스패처를 사용하여 순차 실행 보장
    private val singleThreadDispatcher = newSingleThreadContext("CounterContext")

    suspend fun increment() {
        withContext(singleThreadDispatcher) {
            count++
        }
    }

    suspend fun getCount(): Int = withContext(singleThreadDispatcher) {
        count
    }

    fun close() {
        singleThreadDispatcher.close()
    }
}

suspend fun demonstrateCoroutineApproach() {
    val counter = CoroutineCounter()

    coroutineScope {
        repeat(100) {
            launch {
                repeat(1000) {
                    counter.increment()
                }
            }
        }
    }

    println("Coroutine Counter: ${counter.getCount()}") // 100,000
    counter.close()
}

// ============================================
// 6. 실전 예제: 은행 계좌 시스템
// ============================================

/**
 * 나쁜 예: 동기화 없는 은행 계좌
 */
class UnsafeBankAccount(private var balance: Int = 0) {
    fun deposit(amount: Int) {
        balance += amount // 임계 영역
    }

    fun withdraw(amount: Int): Boolean {
        if (balance >= amount) { // 임계 영역
            balance -= amount
            return true
        }
        return false
    }

    fun getBalance(): Int = balance
}

/**
 * 좋은 예 1: synchronized 사용
 */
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
        } else {
            false
        }
    }

    @Synchronized
    fun getBalance(): Int = balance
}

/**
 * 좋은 예 2: 불변 객체로 거래 기록 관리
 */
data class Transaction(
    val id: String,
    val amount: Int,
    val type: TransactionType,
    val timestamp: Long = System.currentTimeMillis()
)

enum class TransactionType {
    DEPOSIT, WITHDRAW
}

class ImmutableBankAccount(
    val balance: Int = 0,
    val transactions: List<Transaction> = emptyList()
) {
    fun deposit(transactionId: String, amount: Int): ImmutableBankAccount {
        val transaction = Transaction(transactionId, amount, TransactionType.DEPOSIT)
        return ImmutableBankAccount(
            balance = balance + amount,
            transactions = transactions + transaction
        )
    }

    fun withdraw(transactionId: String, amount: Int): ImmutableBankAccount? {
        return if (balance >= amount) {
            val transaction = Transaction(transactionId, amount, TransactionType.WITHDRAW)
            ImmutableBankAccount(
                balance = balance - amount,
                transactions = transactions + transaction
            )
        } else {
            null // 잔액 부족
        }
    }
}

// ============================================
// 7. 데드락 위험이 있는 코드
// ============================================

class Resource(val name: String) {
    @Synchronized
    fun useWith(other: Resource) {
        println("${Thread.currentThread().name}: $name 사용 시작")
        Thread.sleep(10)

        synchronized(other) { // 데드락 위험!
            println("${Thread.currentThread().name}: $name 과 ${other.name} 함께 사용")
        }
    }
}

fun demonstrateDeadlockRisk() {
    val resource1 = Resource("Resource1")
    val resource2 = Resource("Resource2")

    val thread1 = thread(name = "Thread-1") {
        resource1.useWith(resource2)
    }

    val thread2 = thread(name = "Thread-2") {
        resource2.useWith(resource1)
    }

    // 주의: 실제로 데드락이 발생할 수 있음
    thread1.join(1000)
    thread2.join(1000)
}

// ============================================
// 8. 올바른 잠금 순서로 데드락 방지
// ============================================

class SafeResource(val name: String, private val id: Int) {
    fun useWith(other: SafeResource) {
        // ID 순서로 잠금을 획득하여 데드락 방지
        val first = if (this.id < other.id) this else other
        val second = if (this.id < other.id) other else this

        synchronized(first) {
            println("${Thread.currentThread().name}: ${first.name} 잠금 획득")
            Thread.sleep(10)

            synchronized(second) {
                println("${Thread.currentThread().name}: ${first.name}과 ${second.name} 함께 사용")
            }
        }
    }
}

// ============================================
// 메인 함수 - 예제 실행
// ============================================

fun main() = runBlocking {
    println("=".repeat(50))
    println("Item 2: 임계 영역을 제거하라")
    println("=".repeat(50))

    // 1. 레이스 컨디션 시연
    println("\n[1] 레이스 컨디션 발생")
    demonstrateRaceCondition()

    // 2. Synchronized 카운터
    println("\n[2] Synchronized Counter")
    val syncCounter = SynchronizedCounter()
    val syncThreads = List(100) {
        thread {
            repeat(1000) {
                syncCounter.increment()
            }
        }
    }
    syncThreads.forEach { it.join() }
    println("Synchronized Counter: ${syncCounter.getCount()}") // 100,000

    // 3. Atomic 카운터
    println("\n[3] Atomic Counter")
    val atomicCounter = AtomicCounter()
    val atomicThreads = List(100) {
        thread {
            repeat(1000) {
                atomicCounter.increment()
            }
        }
    }
    atomicThreads.forEach { it.join() }
    println("Atomic Counter: ${atomicCounter.getCount()}") // 100,000

    // 4. 불변 객체 접근법
    println("\n[4] 불변 객체 접근법")
    demonstrateImmutableApproach()

    // 5. Coroutine 접근법
    println("\n[5] Coroutine 접근법")
    demonstrateCoroutineApproach()

    // 6. 은행 계좌 예제
    println("\n[6] 안전한 은행 계좌")
    val account = SafeBankAccount(1000)
    val depositThreads = List(10) {
        thread {
            repeat(10) {
                account.deposit(100)
            }
        }
    }
    depositThreads.forEach { it.join() }
    println("최종 잔액: ${account.getBalance()}원") // 11,000원

    // 7. 불변 은행 계좌
    println("\n[7] 불변 은행 계좌")
    var immutableAccount = ImmutableBankAccount(1000)
    immutableAccount = immutableAccount.deposit("TX001", 500)
    immutableAccount = immutableAccount.withdraw("TX002", 300) ?: immutableAccount
    println("잔액: ${immutableAccount.balance}원")
    println("거래 내역: ${immutableAccount.transactions.size}건")

    println("\n" + "=".repeat(50))
}
