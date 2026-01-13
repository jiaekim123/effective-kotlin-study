# Item 6: 커스텀 에러보다 표준 에러를 선호하라 (Prefer standard errors to custom ones)

## 핵심 요약
표준 예외를 사용하면 다른 개발자들이 쉽게 이해하고 적절히 처리할 수 있습니다.

## 주요 내용

### 1. 주요 표준 예외

#### IllegalArgumentException
```kotlin
// 잘못된 인자가 전달되었을 때
fun setAge(age: Int) {
    require(age >= 0) { "나이는 0 이상이어야 합니다" }
}
```

#### IllegalStateException
```kotlin
// 객체의 상태가 메서드 호출에 적합하지 않을 때
fun logout() {
    check(isLoggedIn) { "로그인 상태가 아닙니다" }
}
```

#### IndexOutOfBoundsException
```kotlin
// 인덱스가 범위를 벗어났을 때
fun getElement(index: Int): Element {
    if (index !in list.indices) {
        throw IndexOutOfBoundsException("인덱스: $index, 크기: ${list.size}")
    }
    return list[index]
}
```

#### UnsupportedOperationException
```kotlin
// 지원하지 않는 작업을 요청했을 때
override fun add(element: T): Boolean {
    throw UnsupportedOperationException("읽기 전용 컬렉션입니다")
}
```

#### NoSuchElementException
```kotlin
// 요청한 요소가 존재하지 않을 때
fun first(): T = list.firstOrNull()
    ?: throw NoSuchElementException("리스트가 비어있습니다")
```

### 2. 커스텀 예외를 만들어야 하는 경우

#### 도메인 특화 예외
```kotlin
// 비즈니스 로직에 특화된 예외
class InsufficientBalanceException(
    val balance: Int,
    val requested: Int
) : Exception("잔액 부족: 현재 $balance, 요청 $requested")
```

#### 복구 가능한 예외
```kotlin
class NetworkException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)
```

## 실무 적용 팁
1. 먼저 표준 예외로 표현 가능한지 검토
2. 도메인 특화 정보가 필요한 경우에만 커스텀 예외 생성
3. 커스텀 예외는 적절한 표준 예외를 상속
4. 의미 있는 에러 메시지와 컨텍스트 제공

## 관련 Item
- Item 5: 인자와 상태에 대한 기대사항을 명시하라
- Item 7: nullable 또는 Result 타입을 선호하라

## 예제 코드
- [Examples.kt](./Examples.kt)
- [ExamplesTest.kt](../../../test/kotlin/chapter1_safety/item06_prefer_standard_errors/ExamplesTest.kt)

## 블로그 작성 시 다룰 내용
- [ ] 표준 예외 종류와 사용 시나리오
- [ ] 커스텀 예외 설계 가이드
- [ ] Kotlin의 Result 타입과 예외 처리