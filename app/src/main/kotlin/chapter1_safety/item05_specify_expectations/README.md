# Item 5: 인자와 상태에 대한 기대사항을 명시하라 (Specify your expectations for arguments and state)

## 핵심 요약
함수의 제약사항과 기대사항을 명시적으로 표현하면 버그를 조기에 발견하고 코드의 의도를 명확히 할 수 있습니다.

## 주요 내용

### 1. 기대사항을 명시하는 방법

#### require: 인자 검증
```kotlin
fun withdraw(amount: Int) {
    require(amount > 0) { "출금액은 0보다 커야 합니다" }
    require(amount <= balance) { "잔액이 부족합니다" }
    balance -= amount
}
```

#### check: 상태 검증
```kotlin
fun login() {
    check(!isLoggedIn) { "이미 로그인되어 있습니다" }
    // 로그인 로직
}
```

#### assert: 디버그 모드 검증
```kotlin
fun calculateDiscount(price: Int): Int {
    assert(price >= 0) { "가격은 음수일 수 없습니다" }
    return price * 0.1.toInt()
}
```

#### requireNotNull, checkNotNull
```kotlin
val name: String = requireNotNull(user.name) { "이름은 필수입니다" }
```

### 2. 각 함수의 특징

| 함수 | 예외 타입 | 확인 대상 | 실행 환경 |
|------|----------|----------|----------|
| require | IllegalArgumentException | 인자 | 항상 |
| check | IllegalStateException | 상태 | 항상 |
| assert | AssertionError | 불변식 | 디버그 모드만 |

### 3. Elvis 연산자와 함께 사용
```kotlin
val name = user.name ?: throw IllegalArgumentException("이름이 없습니다")
// 또는
val name = user.name ?: return
```

## 실무 적용 팁
1. public API에는 require를 적극 활용
2. 내부 상태 일관성은 check로 검증
3. 의미 있는 에러 메시지 작성
4. null 검사는 requireNotNull/checkNotNull 사용

## 관련 Item
- Item 6: 커스텀 에러보다 표준 에러를 선호하라
- Item 7: nullable 또는 Result 타입을 선호하라

## 예제 코드
- [Examples.kt](./Examples.kt)
- [ExamplesTest.kt](../../../test/kotlin/chapter1_safety/item05_specify_expectations/ExamplesTest.kt)

## 블로그 작성 시 다룰 내용
- [ ] require vs check vs assert 언제 사용하나?
- [ ] 좋은 에러 메시지 작성법
- [ ] Contract와 함께 사용하기