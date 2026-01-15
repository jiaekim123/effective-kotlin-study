package chapter1_safety.item02_eliminate_critical_sections

import kotlinx.coroutines.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import kotlin.concurrent.thread

/**
 * Item 2: 임계 영역을 제거하라 - 테스트
 */
class ExamplesTest {

    @Test
    @DisplayName("Synchronized 카운터는 동시성 환경에서 안전하다")
    fun testSynchronizedCounter() {
        // Given
        val counter = SynchronizedCounter()

        // When
        val threads = List(100) {
            thread {
                repeat(1000) {
                    counter.increment()
                }
            }
        }
        threads.forEach { it.join() }

        // Then
        assertEquals(100_000, counter.getCount())
    }

    @Test
    @DisplayName("Atomic 카운터는 동시성 환경에서 안전하다")
    fun testAtomicCounter() {
        // Given
        val counter = AtomicCounter()

        // When
        val threads = List(100) {
            thread {
                repeat(1000) {
                    counter.increment()
                }
            }
        }
        threads.forEach { it.join() }

        // Then
        assertEquals(100_000, counter.getCount())
    }

    @Test
    @DisplayName("불변 카운터는 새 인스턴스를 반환한다")
    fun testImmutableCounter() {
        // Given
        val counter = ImmutableCounter(0)

        // When
        val incremented = counter.increment()

        // Then
        assertEquals(0, counter.count) // 원본 불변
        assertEquals(1, incremented.count) // 새 인스턴스
    }

    @Test
    @DisplayName("Coroutine 카운터는 동시성 환경에서 안전하다")
    fun testCoroutineCounter() = runBlocking {
        // Given
        val counter = CoroutineCounter()

        // When
        coroutineScope {
            repeat(100) {
                launch {
                    repeat(1000) {
                        counter.increment()
                    }
                }
            }
        }

        // Then
        assertEquals(100_000, counter.getCount())
        counter.close()
    }

    @Test
    @DisplayName("안전한 은행 계좌는 입금이 정확히 처리된다")
    fun testSafeBankAccountDeposit() {
        // Given
        val account = SafeBankAccount(1000)

        // When
        val threads = List(10) {
            thread {
                repeat(10) {
                    account.deposit(100)
                }
            }
        }
        threads.forEach { it.join() }

        // Then
        assertEquals(11_000, account.getBalance())
    }

    @Test
    @DisplayName("안전한 은행 계좌는 출금이 정확히 처리된다")
    fun testSafeBankAccountWithdraw() {
        // Given
        val account = SafeBankAccount(10_000)

        // When
        val threads = List(10) {
            thread {
                repeat(10) {
                    account.withdraw(50)
                }
            }
        }
        threads.forEach { it.join() }

        // Then
        assertEquals(5_000, account.getBalance())
    }

    @Test
    @DisplayName("안전한 은행 계좌는 잔액 부족 시 출금 실패")
    fun testSafeBankAccountInsufficientFunds() {
        // Given
        val account = SafeBankAccount(100)

        // When
        val result = account.withdraw(200)

        // Then
        assertFalse(result)
        assertEquals(100, account.getBalance())
    }

    @Test
    @DisplayName("불변 은행 계좌는 입금 시 새 인스턴스 반환")
    fun testImmutableBankAccountDeposit() {
        // Given
        val account = ImmutableBankAccount(1000)

        // When
        val newAccount = account.deposit("TX001", 500)

        // Then
        assertEquals(1000, account.balance) // 원본 불변
        assertEquals(1500, newAccount.balance)
        assertEquals(0, account.transactions.size)
        assertEquals(1, newAccount.transactions.size)
    }

    @Test
    @DisplayName("불변 은행 계좌는 출금 시 새 인스턴스 반환")
    fun testImmutableBankAccountWithdraw() {
        // Given
        val account = ImmutableBankAccount(1000)

        // When
        val newAccount = account.withdraw("TX001", 300)

        // Then
        assertNotNull(newAccount)
        assertEquals(1000, account.balance) // 원본 불변
        assertEquals(700, newAccount?.balance)
    }

    @Test
    @DisplayName("불변 은행 계좌는 잔액 부족 시 null 반환")
    fun testImmutableBankAccountInsufficientFunds() {
        // Given
        val account = ImmutableBankAccount(100)

        // When
        val result = account.withdraw("TX001", 200)

        // Then
        assertNull(result)
        assertEquals(100, account.balance) // 원본 유지
    }

    @Test
    @DisplayName("거래 내역이 올바르게 기록된다")
    fun testTransactionHistory() {
        // Given
        var account = ImmutableBankAccount(1000)

        // When
        account = account.deposit("TX001", 500)
        account = account.withdraw("TX002", 300) ?: account
        account = account.deposit("TX003", 200)

        // Then
        assertEquals(1400, account.balance)
        assertEquals(3, account.transactions.size)

        val transactions = account.transactions
        assertEquals("TX001", transactions[0].id)
        assertEquals(TransactionType.DEPOSIT, transactions[0].type)
        assertEquals(500, transactions[0].amount)

        assertEquals("TX002", transactions[1].id)
        assertEquals(TransactionType.WITHDRAW, transactions[1].type)
        assertEquals(300, transactions[1].amount)

        assertEquals("TX003", transactions[2].id)
        assertEquals(TransactionType.DEPOSIT, transactions[2].type)
        assertEquals(200, transactions[2].amount)
    }

    @Test
    @DisplayName("SafeResource는 순서대로 잠금을 획득한다")
    fun testSafeResourceLocking() {
        // Given
        val resource1 = SafeResource("Resource1", 1)
        val resource2 = SafeResource("Resource2", 2)

        // When & Then (데드락이 발생하지 않아야 함)
        val threads = listOf(
            thread {
                repeat(10) {
                    resource1.useWith(resource2)
                }
            },
            thread {
                repeat(10) {
                    resource2.useWith(resource1)
                }
            }
        )

        // 타임아웃 없이 정상 종료되어야 함
        threads.forEach { it.join(5000) }
        threads.forEach { assertFalse(it.isAlive) }
    }

    @Test
    @DisplayName("동시에 여러 스레드가 입출금해도 잔액이 정확하다")
    fun testConcurrentDepositAndWithdraw() {
        // Given
        val account = SafeBankAccount(10_000)

        // When
        val depositThreads = List(5) {
            thread {
                repeat(100) {
                    account.deposit(10)
                }
            }
        }
        val withdrawThreads = List(5) {
            thread {
                repeat(100) {
                    account.withdraw(10)
                }
            }
        }

        (depositThreads + withdrawThreads).forEach { it.join() }

        // Then
        // 초기 10,000 + (5 * 100 * 10) - (5 * 100 * 10) = 10,000
        assertEquals(10_000, account.getBalance())
    }

    @Test
    @DisplayName("Coroutine에서 동시에 여러 작업 수행")
    fun testCoroutineConcurrency() = runBlocking {
        // Given
        val counter = CoroutineCounter()

        // When
        val jobs = List(1000) {
            launch {
                counter.increment()
            }
        }
        jobs.forEach { it.join() }

        // Then
        assertEquals(1000, counter.getCount())
        counter.close()
    }
}
