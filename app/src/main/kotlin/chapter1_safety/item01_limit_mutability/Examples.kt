package chapter1_safety.item01_limit_mutability

import kotlin.properties.Delegates

/**
 * Item 1: 가변성을 제한하라 (Limit mutability)
 *
 * 이 파일은 가변성을 제한하는 다양한 방법을 보여주는 예제들을 포함합니다.
 */

// ============================================
// 1. val vs var
// ============================================

class MutableExample {
    // 나쁜 예: 가변 프로퍼티
    var balance: Int = 0
        set(value) {
            println("잔액 변경: $field -> $value")
            field = value
        }

    fun deposit(amount: Int) {
        balance += amount // 상태 변경이 여러 곳에서 일어날 수 있음
    }
}

class ImmutableExample(initialBalance: Int) {
    // 좋은 예: 불변 프로퍼티
    private var _balance: Int = initialBalance
    val balance: Int
        get() = _balance // 읽기 전용으로 노출

    fun deposit(amount: Int): ImmutableExample {
        // 새로운 인스턴스를 반환하는 방식도 고려 가능
        _balance += amount
        return this
    }
}

// ============================================
// 2. 읽기 전용 컬렉션 vs 가변 컬렉션
// ============================================

class ShoppingCart {
    // 나쁜 예: 외부에서 직접 수정 가능
    val items: MutableList<String> = mutableListOf()

    fun addItem(item: String) {
        items.add(item)
    }
}

class BetterShoppingCart {
    // 좋은 예: 읽기 전용으로 노출
    private val _items: MutableList<String> = mutableListOf()
    val items: List<String> // 읽기 전용 List로 노출
        get() = _items.toList() // 방어적 복사

    fun addItem(item: String) {
        _items.add(item)
    }

    fun removeItem(item: String): Boolean {
        return _items.remove(item)
    }
}

// ============================================
// 3. 데이터 클래스와 copy
// ============================================

// 나쁜 예: 가변 데이터 클래스
data class MutableUser(
    var name: String,
    var age: Int,
    var email: String
)

// 좋은 예: 불변 데이터 클래스
data class User(
    val name: String,
    val age: Int,
    val email: String
) {
    // 유효성 검증도 함께 수행
    init {
        require(name.isNotBlank()) { "이름은 비어있을 수 없습니다" }
        require(age >= 0) { "나이는 0 이상이어야 합니다" }
        require(email.contains("@")) { "올바른 이메일 형식이 아닙니다" }
    }
}

fun createSampleUser() = User("홍길동", 30, "hong@example.com")

// ============================================
// 4. 읽기 전용 프로퍼티의 주의사항
// ============================================

class ReadOnlyPitfall {
    // 주의: val이라도 내부 가변 상태를 가질 수 있음
    val mutableList = mutableListOf(1, 2, 3)

    // 더 안전한 방법
    private val _safeList = mutableListOf(1, 2, 3)
    val safeList: List<Int>
        get() = _safeList.toList()
}

fun demonstrateReadOnlyPitfall() {
    val obj = ReadOnlyPitfall()

    // mutableList는 val이지만 내용 변경 가능
    val list: List<Int> = obj.mutableList
    obj.mutableList.add(4) // 변경 가능!
    println("mutableList: ${obj.mutableList}") // [1, 2, 3, 4]

    // safeList는 안전
    val safeList = obj.safeList
    // obj.safeList.add(4) // 컴파일 에러!
}

// ============================================
// 5. 프로퍼티 위임을 통한 변경 추적
// ============================================

class ObservableUser {
    var name: String by Delegates.observable("초기이름") { prop, old, new ->
        println("${prop.name} 변경: $old -> $new")
    }

    var age: Int by Delegates.vetoable(0) { prop, old, new ->
        // 조건에 맞지 않으면 변경을 거부할 수 있음
        if (new < 0) {
            println("나이는 음수일 수 없습니다")
            false
        } else {
            println("${prop.name} 변경 승인: $old -> $new")
            true
        }
    }
}

// ============================================
// 6. 불변 컬렉션 빌더 패턴
// ============================================

class ImmutableCollectionExample {
    // buildList, buildSet, buildMap 활용
    val numbers: List<Int> = buildList {
        add(1)
        add(2)
        add(3)
        addAll(listOf(4, 5, 6))
    }

    val userData: Map<String, Any> = buildMap {
        put("name", "홍길동")
        put("age", 30)
        put("city", "서울")
    }
}

// ============================================
// 7. 실전 예제: 주문 시스템
// ============================================

/**
 * 불변 주문 항목
 */
data class OrderItem(
    val productId: String,
    val productName: String,
    val quantity: Int,
    val price: Int
) {
    init {
        require(quantity > 0) { "수량은 1 이상이어야 합니다" }
        require(price > 0) { "가격은 0보다 커야 합니다" }
    }

    val totalPrice: Int
        get() = quantity * price
}

/**
 * 불변 주문
 */
data class Order(
    val orderId: String,
    val customerId: String,
    val items: List<OrderItem>, // 읽기 전용
    val status: OrderStatus
) {
    val totalAmount: Int
        get() = items.sumOf { it.totalPrice }

    // 상태 변경은 새 인스턴스 반환
    fun updateStatus(newStatus: OrderStatus): Order {
        return copy(status = newStatus)
    }

    // 항목 추가도 새 인스턴스 반환
    fun addItem(item: OrderItem): Order {
        return copy(items = items + item)
    }
}

enum class OrderStatus {
    PENDING,    // 대기 중
    CONFIRMED,  // 확인됨
    SHIPPED,    // 배송 중
    DELIVERED,  // 배송 완료
    CANCELLED   // 취소됨
}

/**
 * 주문 관리자 - 불변 객체를 사용한 상태 관리
 */
class OrderManager {
    private val _orders = mutableMapOf<String, Order>()
    val orders: Map<String, Order>
        get() = _orders.toMap() // 방어적 복사

    fun createOrder(customerId: String, items: List<OrderItem>): Order {
        val orderId = generateOrderId()
        val order = Order(
            orderId = orderId,
            customerId = customerId,
            items = items.toList(), // 방어적 복사
            status = OrderStatus.PENDING
        )
        _orders[orderId] = order
        return order
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus): Order? {
        val order = _orders[orderId] ?: return null
        val updatedOrder = order.updateStatus(newStatus)
        _orders[orderId] = updatedOrder
        return updatedOrder
    }

    private var orderCounter = 0
    private fun generateOrderId(): String = "ORDER-${++orderCounter}"
}

// ============================================
// 메인 함수 - 예제 실행
// ============================================

fun main() {
    println("=".repeat(50))
    println("Item 1: 가변성을 제한하라")
    println("=".repeat(50))

    // 1. val vs var
    println("\n[1] val vs var")
    val immutable = ImmutableExample(1000)
    println("초기 잔액: ${immutable.balance}")
    immutable.deposit(500)
    println("입금 후 잔액: ${immutable.balance}")

    // 2. 읽기 전용 컬렉션
    println("\n[2] 읽기 전용 컬렉션")
    val cart = BetterShoppingCart()
    cart.addItem("노트북")
    cart.addItem("마우스")
    println("장바구니: ${cart.items}")
    // cart.items.add("키보드") // 컴파일 에러!

    // 3. 데이터 클래스와 copy
    println("\n[3] 데이터 클래스와 copy")
    val user = User("홍길동", 30, "hong@example.com")
    val updatedUser = user.copy(age = 31)
    println("원본: $user")
    println("수정본: $updatedUser")

    // 4. 읽기 전용 프로퍼티의 주의사항
    println("\n[4] 읽기 전용 프로퍼티 주의사항")
    demonstrateReadOnlyPitfall()

    // 5. 프로퍼티 위임
    println("\n[5] 프로퍼티 위임 - 변경 추적")
    val observableUser = ObservableUser()
    observableUser.name = "홍길동"
    observableUser.age = 30
    observableUser.age = -5 // 거부됨

    // 6. 실전 예제: 주문 시스템
    println("\n[6] 실전 예제: 주문 시스템")
    val orderManager = OrderManager()

    val items = listOf(
        OrderItem("P001", "노트북", 1, 1500000),
        OrderItem("P002", "마우스", 2, 30000)
    )

    val order = orderManager.createOrder("C001", items)
    println("주문 생성: $order")
    println("총 금액: ${order.totalAmount}원")

    val updatedOrder = orderManager.updateOrderStatus(order.orderId, OrderStatus.CONFIRMED)
    println("상태 변경: ${updatedOrder?.status}")

    println("\n" + "=".repeat(50))
}