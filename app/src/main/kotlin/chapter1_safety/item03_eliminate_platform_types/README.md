# Item 3: 플랫폼 타입을 가능한 한 빨리 제거하라 (Eliminate platform types as soon as possible)

## 핵심 요약
Java 등 다른 언어와 상호운용할 때 발생하는 플랫폼 타입은 null 안정성을 해치므로 빠르게 명시적 타입으로 변환해야 합니다.

## 주요 내용

### 1. 플랫폼 타입이란?
Java 코드에서 반환되는 타입으로, null 가능 여부를 알 수 없는 타입 (`String!` 형태)

- `String!` = nullable인지 non-null인지 알 수 없음
- Kotlin 컴파일러가 null 체크를 강제하지 않음
- 런타임 NPE 위험 존재

### 2. 문제가 되는 코드

```kotlin
// 나쁜 예: 플랫폼 타입 그대로 사용
class UnsafeUserService {
    private val repository = JavaUserRepository()

    fun getUserName(id: Int): String {
        val user = repository.findUserById(id) // String! 반환
        return user.uppercase() // null이면 NPE 발생!
    }
}
```

### 3. 해결책들

#### 해결책 1: nullable 타입으로 명시
```kotlin
fun getUserName(id: Int): String? {
    val user: String? = repository.findUserById(id) // 명시적 nullable
    return user?.uppercase()
}
```

#### 해결책 2: non-null 타입으로 명시 (확신할 때만)
```kotlin
fun getFirstUserName(): String {
    val user: String = repository.firstUser // null이면 즉시 NPE
    return user.uppercase()
}
```

#### 해결책 3: 엘비스 연산자로 기본값 제공
```kotlin
fun getUserNameOrDefault(id: Int): String {
    val user: String? = repository.findUserById(id)
    return user?.uppercase() ?: "Unknown"
}
```

#### 해결책 4: requireNotNull로 null 검증
```kotlin
fun getUserNameSafe(id: Int): String {
    val user: String? = repository.findUserById(id)
    requireNotNull(user) { "사용자를 찾을 수 없습니다: id=$id" }
    return user.uppercase()
}
```

### 4. Java API를 감싸는 Kotlin 래퍼

```kotlin
class KotlinUserRepository(private val javaRepository: JavaUserRepository) {
    // 명시적으로 nullable 반환
    fun findUserById(id: Int): String? {
        return javaRepository.findUserById(id)
    }

    // null을 빈 리스트로 변환
    fun getAllUsers(): List<String> {
        return javaRepository.allUsers ?: emptyList()
    }

    // nullable을 기본값으로 변환
    fun getFirstUser(): String {
        return javaRepository.firstUser ?: "기본 사용자"
    }
}
```

### 5. 확장 함수로 플랫폼 타입 제거

```kotlin
// Java 클래스에 확장 함수 추가
fun JavaUserRepository.findUserByIdSafe(id: Int): String? {
    return this.findUserById(id) // 명시적으로 nullable 반환
}

fun JavaUserRepository.getAllUsersSafe(): List<String> {
    return this.allUsers ?: emptyList()
}
```

### 6. Result 타입으로 감싸기

```kotlin
class SafeApiClient(private val javaClient: JavaApiClient) {
    fun fetchData(endpoint: String): Result<String> {
        return runCatching {
            val data: String? = javaClient.fetchData(endpoint)
            requireNotNull(data) { "데이터를 가져올 수 없습니다" }
            data
        }
    }
}
```

### 7. 타입 추론 시 주의사항

```kotlin
val repository = JavaUserRepository()

// 나쁜 예: 타입 추론 (플랫폼 타입)
val user1 = repository.findUserById(0) // String! (위험)

// 좋은 예: 명시적 타입 지정
val user2: String? = repository.findUserById(0) // String?
val user3: String = repository.findUserById(0)  // String (확신할 때)
```

### 8. 제네릭과 플랫폼 타입

```kotlin
class GenericWrapper<T> {
    fun wrapList(javaList: List<String>?): List<String> {
        return javaList ?: emptyList()
    }

    fun <T> wrapValue(value: T?): T {
        return requireNotNull(value) { "값이 null일 수 없습니다" }
    }
}
```

## 플랫폼 타입 제거 전략 비교

| 전략 | 장점 | 단점 | 사용 시점 |
|------|------|------|----------|
| nullable 명시 | 안전함 | 호출부에서 null 처리 필요 | null 가능성 있을 때 |
| non-null 명시 | 간단한 호출부 | 잘못되면 NPE | 절대 null 아닐 때 |
| 엘비스 연산자 | 기본값 제공 | 기본값 정의 필요 | 기본값이 의미 있을 때 |
| requireNotNull | 명확한 에러 메시지 | 예외 발생 | null이면 에러여야 할 때 |
| Result 래핑 | 실패 처리 유연 | 복잡성 증가 | API 경계에서 |

## 실무 적용 팁
1. **경계에서 즉시 제거** - Java API 호출 직후 타입 명시
2. **래퍼 클래스 작성** - 자주 사용하는 Java 라이브러리는 Kotlin 래퍼로 감싸기
3. **확장 함수 활용** - 수정 불가능한 Java 클래스에 안전한 메서드 추가
4. **타입 추론 피하기** - Java 호출 결과는 항상 명시적 타입 지정
5. **@Nullable/@NotNull 활용** - Java 코드에 어노테이션 추가 가능하면 추가

## Java 어노테이션 지원
Kotlin이 인식하는 nullability 어노테이션:
- JetBrains: `@Nullable`, `@NotNull`
- Android: `@Nullable`, `@NonNull`
- JSR-305: `@Nullable`, `@Nonnull`
- Jakarta: `@Nullable`, `@NonNull`

## 관련 Item
- Item 1: 가변성을 제한하라
- Item 7: nullable 또는 Result 타입을 선호하라

## 예제 코드
- [Examples.kt](./Examples.kt)
- [ExamplesTest.kt](../../../test/kotlin/chapter1_safety/item03_eliminate_platform_types/ExamplesTest.kt)

## 블로그 작성 시 다룰 내용
- [ ] 플랫폼 타입으로 인한 실제 버그 사례
- [ ] JSR-305 어노테이션 활용법
- [ ] Android 프로젝트에서의 주의사항
- [ ] Java 라이브러리별 Kotlin 래퍼 작성 패턴
- [ ] -Xjsr305=strict 컴파일러 옵션