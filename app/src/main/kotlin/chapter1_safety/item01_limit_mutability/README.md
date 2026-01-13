# Item 1: 가변성을 제한하라 (Limit mutability)

## 핵심 요약
가변 상태를 제한하면 코드의 예측 가능성이 높아지고 버그를 줄일 수 있습니다.

## 주요 내용

### 1. 가변성의 문제점
- 프로그램의 상태를 추적하기 어려움
- 멀티스레드 환경에서 동기화 필요
- 테스트가 어려워짐
- 코드 추론이 복잡해짐

### 2. 가변성을 제한하는 방법

#### val 사용하기
```kotlin
// 나쁜 예
var mutableValue = 10

// 좋은 예
val immutableValue = 10
```

#### 읽기 전용 컬렉션 사용하기
```kotlin
// 나쁜 예
val mutableList = mutableListOf(1, 2, 3)

// 좋은 예
val immutableList = listOf(1, 2, 3)
```

#### 데이터 클래스의 copy 활용
```kotlin
data class User(val name: String, val age: Int)

// 불변 객체를 수정하려면 copy 사용
val user = User("김지애", 25)
val updatedUser = user.copy(age = 26)
```

### 3. 가변 컬렉션과 불변 컬렉션

#### 읽기 전용 vs 불변
- `List`, `Set`, `Map`: 읽기 전용 인터페이스
- `MutableList`, `MutableSet`, `MutableMap`: 변경 가능한 인터페이스

주의: 읽기 전용이 완전한 불변을 보장하지는 않음

```kotlin
val list = mutableListOf(1, 2, 3)
val readOnlyList: List<Int> = list
list.add(4) // readOnlyList도 변경됨
```

### 4. 변경 지점 제한하기

#### 프로퍼티 위임 활용
```kotlin
var name: String by Delegates.observable("초기값") { prop, old, new ->
    println("$old -> $new")
}
```

## 실무 적용 팁
1. 기본적으로 `val`과 불변 컬렉션을 사용
2. 꼭 필요한 경우에만 `var`와 가변 컬렉션 사용
3. 가변 상태의 스코프를 최소화
4. 데이터 클래스는 불변으로 설계하고 `copy` 활용

## 관련 Item
- Item 2: 크리티컬 섹션을 제거하라
- Item 4: 변수의 스코프를 최소화하라

## 예제 코드
- [Examples.kt](./Examples.kt)
- [ExamplesTest.kt](../../../test/kotlin/chapter1_safety/item01_limit_mutability/ExamplesTest.kt)

## 블로그 작성 시 다룰 내용
- [ ] 가변성이 문제가 되는 실제 사례
- [ ] Kotlin의 불변 컬렉션이 Java와 다른 점
- [ ] 멀티스레드 환경에서 불변성의 장점
- [ ] copy vs 직접 수정 성능 비교
