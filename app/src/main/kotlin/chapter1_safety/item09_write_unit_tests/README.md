# Item 9: 단위 테스트를 작성하라 (Write unit tests)

## 핵심 요약
단위 테스트는 코드의 정확성을 보장하고, 리팩토링을 안전하게 만들며, 문서 역할도 합니다.

## 주요 내용

### 1. 단위 테스트의 장점
- 버그 조기 발견
- 리팩토링 안정성 제공
- 코드 문서화 역할
- 설계 개선 유도

### 2. 좋은 단위 테스트의 특징

#### FIRST 원칙
- **F**ast: 빠르게 실행
- **I**ndependent: 독립적
- **R**epeatable: 반복 가능
- **S**elf-validating: 자동 검증
- **T**imely: 적시에 작성

### 3. Kotlin 테스트 작성

#### 기본 테스트
```kotlin
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class CalculatorTest {
    @Test
    fun `덧셈 테스트`() {
        val result = Calculator.add(2, 3)
        assertEquals(5, result)
    }
}
```

#### 파라미터화 테스트
```kotlin
@ParameterizedTest
@CsvSource(
    "1, 1, 2",
    "2, 3, 5",
    "10, 20, 30"
)
fun `여러 케이스 덧셈 테스트`(a: Int, b: Int, expected: Int) {
    assertEquals(expected, Calculator.add(a, b))
}
```

#### 예외 테스트
```kotlin
@Test
fun `0으로 나누면 예외 발생`() {
    assertThrows<IllegalArgumentException> {
        Calculator.divide(10, 0)
    }
}
```

### 4. Given-When-Then 패턴
```kotlin
@Test
fun `사용자 로그인 테스트`() {
    // Given: 준비
    val user = User("test@example.com", "password123")
    val loginService = LoginService()

    // When: 실행
    val result = loginService.login(user.email, user.password)

    // Then: 검증
    assertTrue(result.isSuccess)
    assertEquals(user.email, result.user?.email)
}
```

### 5. 코루틴 테스트
```kotlin
@Test
fun `비동기 함수 테스트`() = runTest {
    val result = suspendFunction()
    assertEquals(expected, result)
}
```

### 6. 테스트 더블 (Mock, Stub)
```kotlin
// Mockk 라이브러리 사용
@Test
fun `외부 의존성 테스트`() {
    val mockRepository = mockk<UserRepository>()
    every { mockRepository.findUser(any()) } returns User("test")

    val service = UserService(mockRepository)
    val user = service.getUser("123")

    assertEquals("test", user.name)
    verify { mockRepository.findUser("123") }
}
```

## 실무 적용 팁
1. 테스트하기 쉬운 코드 작성 (의존성 주입)
2. 한 테스트는 하나의 개념만 검증
3. 테스트 이름은 한글로 명확하게
4. AAA(Arrange-Act-Assert) 패턴 활용
5. 경계값 테스트 포함

## 관련 Item
- 모든 Item에 테스트 작성이 권장됨

## 예제 코드
- [Examples.kt](./Examples.kt)
- [ExamplesTest.kt](../../../test/kotlin/chapter1_safety/item09_write_unit_tests/ExamplesTest.kt)

## 블로그 작성 시 다룰 내용
- [ ] Kotlin 테스트 프레임워크 비교 (JUnit5, Kotest)
- [ ] 테스트 더블 라이브러리 비교 (Mockk, MockK)
- [ ] TDD 실전 적용 사례
- [ ] 코루틴 테스트 작성법