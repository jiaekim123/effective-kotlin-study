# Item 4: 변수의 스코프를 최소화하라 (Minimize the scope of variables)

## 핵심 요약
변수의 가시성과 생명주기를 최소화하면 코드의 추론이 쉬워지고 버그가 줄어듭니다.

## 주요 내용

### 1. 스코프를 최소화해야 하는 이유
- 코드를 추적하기 쉬움
- 변수 재사용으로 인한 버그 방지
- 메모리 효율 향상

### 2. 스코프를 제한하는 방법

#### 변수를 사용하는 곳에서 선언
```kotlin
// 나쁜 예
val user = getUser()
// ... 많은 코드
println(user.name)

// 좋은 예
// ... 많은 코드
val user = getUser()
println(user.name)
```

#### 구조 분해 선언 활용
```kotlin
for ((index, value) in list.withIndex()) {
    // index와 value의 스코프가 for 블록으로 제한됨
}
```

#### 스코프 함수 활용
```kotlin
val result = runCatching {
    // 이 블록 안에서만 사용되는 변수
    val data = fetchData()
    processData(data)
}.getOrNull()
```

### 3. 변수 재사용 피하기
```kotlin
// 나쁜 예
var user = getUser()
println(user.name)
user = getAnotherUser() // 같은 변수 재사용
println(user.name)

// 좋은 예
val user = getUser()
println(user.name)
val anotherUser = getAnotherUser()
println(anotherUser.name)
```

## 실무 적용 팁
1. 변수는 가능한 한 늦게 초기화
2. if, when 표현식의 결과를 직접 할당
3. apply, let, run 등 스코프 함수 적극 활용

## 관련 Item
- Item 1: 가변성을 제한하라

## 예제 코드
- [Examples.kt](./Examples.kt)
- [ExamplesTest.kt](../../../test/kotlin/chapter1_safety/item04_minimize_scope/ExamplesTest.kt)

## 블로그 작성 시 다룰 내용
- [ ] 스코프 함수별 사용 시나리오
- [ ] 변수 재사용으로 인한 버그 사례
- [ ] 성능 측면에서의 이점