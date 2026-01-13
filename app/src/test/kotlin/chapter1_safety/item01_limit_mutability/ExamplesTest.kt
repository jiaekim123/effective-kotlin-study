package chapter1_safety.item01_limit_mutability

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.assertThrows

/**
 * Item 1: 가변성을 제한하라 - 테스트
 */
class ExamplesTest {

    @Test
    @DisplayName("불변 객체는 값을 직접 변경할 수 없다")
    fun testImmutableObject() {
        // Given
        val user = User("홍길동", 30, "hong@example.com")

        // When & Then
        // user.age = 31 // 컴파일 에러: val은 재할당 불가

        // copy를 사용하여 새 인스턴스 생성
        val updatedUser = user.copy(age = 31)

        // 원본은 변경되지 않음
        assertEquals(30, user.age)
        // 새 인스턴스는 변경된 값을 가짐
        assertEquals(31, updatedUser.age)
    }

    @Test
    @DisplayName("읽기 전용 컬렉션은 외부에서 수정할 수 없다")
    fun testReadOnlyCollection() {
        // Given
        val cart = BetterShoppingCart()
        cart.addItem("노트북")
        cart.addItem("마우스")

        // When
        val items = cart.items

        // Then
        assertEquals(2, items.size)
        assertTrue(items.contains("노트북"))

        // items.add("키보드") // 컴파일 에러: List<String>는 add 메서드 없음
        // 내부 상태는 보호됨
    }

    @Test
    @DisplayName("방어적 복사를 통해 외부 변경으로부터 보호")
    fun testDefensiveCopy() {
        // Given
        val cart = BetterShoppingCart()
        cart.addItem("노트북")

        // When
        val items1 = cart.items
        cart.addItem("마우스")
        val items2 = cart.items

        // Then
        // 이전에 가져온 리스트는 변경되지 않음 (방어적 복사)
        assertEquals(1, items1.size)
        assertEquals(2, items2.size)
    }

    @Test
    @DisplayName("데이터 클래스의 유효성 검증")
    fun testDataClassValidation() {
        // Given & When & Then
        assertThrows<IllegalArgumentException> {
            User("", 30, "hong@example.com") // 빈 이름
        }

        assertThrows<IllegalArgumentException> {
            User("홍길동", -1, "hong@example.com") // 음수 나이
        }

        assertThrows<IllegalArgumentException> {
            User("홍길동", 30, "invalid-email") // 잘못된 이메일
        }

        // 유효한 값은 정상 생성
        assertDoesNotThrow {
            User("홍길동", 30, "hong@example.com")
        }
    }

    @Test
    @DisplayName("프로퍼티 위임 - observable")
    fun testObservableProperty() {
        // Given
        val user = ObservableUser()

        // When
        user.name = "홍길동"

        // Then
        assertEquals("홍길동", user.name)
        // 콘솔에 변경 로그가 출력됨
    }

    @Test
    @DisplayName("프로퍼티 위임 - vetoable로 유효하지 않은 값 거부")
    fun testVetoableProperty() {
        // Given
        val user = ObservableUser()

        // When
        user.age = 30 // 유효한 값
        val validAge = user.age

        user.age = -5 // 무효한 값 (거부됨)
        val afterInvalidAge = user.age

        // Then
        assertEquals(30, validAge)
        assertEquals(30, afterInvalidAge) // 이전 값 유지
    }

    @Test
    @DisplayName("주문 항목 생성 시 유효성 검증")
    fun testOrderItemValidation() {
        // Given & When & Then
        assertThrows<IllegalArgumentException> {
            OrderItem("P001", "노트북", 0, 1000000) // 수량 0
        }

        assertThrows<IllegalArgumentException> {
            OrderItem("P001", "노트북", 1, -1000) // 음수 가격
        }

        // 유효한 주문 항목
        val item = OrderItem("P001", "노트북", 2, 1000000)
        assertEquals(2000000, item.totalPrice)
    }

    @Test
    @DisplayName("주문 총액 계산")
    fun testOrderTotalAmount() {
        // Given
        val items = listOf(
            OrderItem("P001", "노트북", 1, 1500000),
            OrderItem("P002", "마우스", 2, 30000),
            OrderItem("P003", "키보드", 1, 100000)
        )

        // When
        val order = Order(
            orderId = "ORDER-001",
            customerId = "C001",
            items = items,
            status = OrderStatus.PENDING
        )

        // Then
        assertEquals(1660000, order.totalAmount)
    }

    @Test
    @DisplayName("주문 상태 변경 시 새 인스턴스 반환")
    fun testOrderStatusUpdate() {
        // Given
        val order = Order(
            orderId = "ORDER-001",
            customerId = "C001",
            items = listOf(OrderItem("P001", "노트북", 1, 1500000)),
            status = OrderStatus.PENDING
        )

        // When
        val updatedOrder = order.updateStatus(OrderStatus.CONFIRMED)

        // Then
        // 원본은 변경되지 않음
        assertEquals(OrderStatus.PENDING, order.status)
        // 새 인스턴스는 변경된 상태를 가짐
        assertEquals(OrderStatus.CONFIRMED, updatedOrder.status)
        // 다른 필드는 동일
        assertEquals(order.orderId, updatedOrder.orderId)
        assertEquals(order.customerId, updatedOrder.customerId)
    }

    @Test
    @DisplayName("주문에 항목 추가 시 새 인스턴스 반환")
    fun testAddItemToOrder() {
        // Given
        val order = Order(
            orderId = "ORDER-001",
            customerId = "C001",
            items = listOf(OrderItem("P001", "노트북", 1, 1500000)),
            status = OrderStatus.PENDING
        )

        // When
        val newItem = OrderItem("P002", "마우스", 1, 30000)
        val updatedOrder = order.addItem(newItem)

        // Then
        // 원본은 변경되지 않음
        assertEquals(1, order.items.size)
        // 새 인스턴스는 항목이 추가됨
        assertEquals(2, updatedOrder.items.size)
        assertEquals(1530000, updatedOrder.totalAmount)
    }

    @Test
    @DisplayName("주문 관리자 - 주문 생성 및 조회")
    fun testOrderManagerCreateAndRead() {
        // Given
        val manager = OrderManager()
        val items = listOf(
            OrderItem("P001", "노트북", 1, 1500000)
        )

        // When
        val order = manager.createOrder("C001", items)

        // Then
        assertNotNull(order)
        assertEquals("C001", order.customerId)
        assertEquals(OrderStatus.PENDING, order.status)

        // 관리자에서 조회 가능
        val orders = manager.orders
        assertTrue(orders.containsKey(order.orderId))
    }

    @Test
    @DisplayName("주문 관리자 - 상태 변경")
    fun testOrderManagerUpdateStatus() {
        // Given
        val manager = OrderManager()
        val items = listOf(OrderItem("P001", "노트북", 1, 1500000))
        val order = manager.createOrder("C001", items)

        // When
        val updatedOrder = manager.updateOrderStatus(order.orderId, OrderStatus.SHIPPED)

        // Then
        assertNotNull(updatedOrder)
        assertEquals(OrderStatus.SHIPPED, updatedOrder?.status)

        // 관리자의 주문도 업데이트됨
        val storedOrder = manager.orders[order.orderId]
        assertEquals(OrderStatus.SHIPPED, storedOrder?.status)
    }

    @Test
    @DisplayName("주문 관리자 - 존재하지 않는 주문 처리")
    fun testOrderManagerNonExistentOrder() {
        // Given
        val manager = OrderManager()

        // When
        val result = manager.updateOrderStatus("INVALID-ID", OrderStatus.CONFIRMED)

        // Then
        assertNull(result)
    }

    @Test
    @DisplayName("불변 컬렉션 빌더 패턴")
    fun testImmutableCollectionBuilder() {
        // Given
        val example = ImmutableCollectionExample()

        // When & Then
        assertEquals(6, example.numbers.size)
        assertTrue(example.numbers.contains(1))
        // example.numbers.add(7) // 컴파일 에러

        assertEquals(3, example.userData.size)
        assertEquals("홍길동", example.userData["name"])
        // example.userData["email"] = "test@example.com" // 컴파일 에러
    }

    @Test
    @DisplayName("읽기 전용 프로퍼티 주의사항 - 내부 가변 상태")
    fun testReadOnlyPropertyPitfall() {
        // Given
        val obj = ReadOnlyPitfall()

        // When
        val originalSize = obj.mutableList.size
        obj.mutableList.add(4) // val이지만 내부 변경 가능!
        val newSize = obj.mutableList.size

        // Then
        assertEquals(3, originalSize)
        assertEquals(4, newSize)

        // safeList는 안전
        val safeList1 = obj.safeList
        val safeList2 = obj.safeList
        // 매번 새로운 복사본을 반환하므로 독립적
        assertNotSame(safeList1, safeList2)
    }
}