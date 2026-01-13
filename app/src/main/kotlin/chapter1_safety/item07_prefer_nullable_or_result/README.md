# Item 7: 결과가 없을 수 있다면 nullable 또는 Result 타입을 선호하라 (Prefer a nullable or Result result type when the lack of a result is possible)

## 핵심 요약
예외는 예외적인 상황에서만 사용하고, 정상적으로 결과가 없을 수 있는 경우는 nullable 또는 Result 타입으로 표현합니다.

## 주요 내용

### 1. 결과가 없는 상황 처리 방법

#### nullable 타입 (null 반환)
```kotlin
// 값을 찾지 못한 것이 정상적인 경우
fun findUser(id: String): User? {
    return users.find { it.id == id }
}

// 사용
val user = findUser("123")
if (user != null) {
    println(user.name)
}
```

#### Result 타입 (성공/실패)
```kotlin
// 실패 이유가 중요한 경우
fun fetchData(): Result<Data> {
    return runCatching {
        // 네트워크 호출 등
        api.getData()
    }
}

// 사용
fetchData()
    .onSuccess { data -> println(data) }
    .onFailure { error -> println("에러: ${error.message}") }
```

#### 예외 던지기 (예외적인 상황)
```kotlin
// 프로그래밍 오류나 예외적인 상황
fun getUser(id: String): User {
    require(id.isNotBlank()) { "ID는 공백일 수 없습니다" }
    return users[id] ?: error("사용자를 찾을 수 없습니다")
}
```

### 2. 각 방법의 특징

| 방법 | 사용 시기 | 장점 | 단점 |
|------|----------|------|------|
| nullable | 값이 없는 것이 정상 | 간단, 명확 | 실패 이유를 알 수 없음 |
| Result | 실패 이유가 중요 | 에러 정보 포함 | 조금 더 복잡 |
| 예외 | 예외적 상황 | 즉시 중단 | 성능 오버헤드, 추적 어려움 |

### 3. 실제 사용 예시

#### 컬렉션 조회
```kotlin
// nullable 사용 (표준 라이브러리)
val first: T? = list.firstOrNull()
val element: T? = list.getOrNull(5)

// 예외 사용 (예외적 상황)
val first: T = list.first() // NoSuchElementException
```

#### API 호출
```kotlin
// Result 사용
suspend fun loadUser(id: String): Result<User> {
    return runCatching {
        api.getUser(id)
    }
}
```

#### Sealed class로 더 풍부한 결과 표현
```kotlin
sealed class UserResult {
    data class Success(val user: User) : UserResult()
    data class NotFound(val id: String) : UserResult()
    data class NetworkError(val exception: Exception) : UserResult()
}

fun fetchUser(id: String): UserResult {
    // ...
}
```

## 실무 적용 팁
1. 값이 없는 것이 정상이면 nullable 사용
2. 실패 원인이 여러 가지면 Result 또는 sealed class 사용
3. 프로그래밍 오류는 예외로 처리
4. getOrNull, firstOrNull 등 safe variant 메서드 활용

## 관련 Item
- Item 5: 인자와 상태에 대한 기대사항을 명시하라
- Item 6: 커스텀 에러보다 표준 에러를 선호하라

## 예제 코드
- [Examples.kt](./Examples.kt)
- [ExamplesTest.kt](../../../test/kotlin/chapter1_safety/item07_prefer_nullable_or_result/ExamplesTest.kt)

## 블로그 작성 시 다룰 내용
- [ ] nullable vs Result vs 예외 선택 기준
- [ ] Result 타입 활용 패턴
- [ ] Arrow의 Either와 비교
- [ ] 성능 비교 (예외 vs nullable vs Result)