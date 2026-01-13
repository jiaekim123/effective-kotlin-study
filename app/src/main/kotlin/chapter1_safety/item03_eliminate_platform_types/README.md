# Item 3: 플랫폼 타입을 가능한 한 빨리 제거하라 (Eliminate platform types as soon as possible)

## 핵심 요약
Java 등 다른 언어와 상호운용할 때 발생하는 플랫폼 타입은 null 안정성을 해치므로 빠르게 명시적 타입으로 변환해야 합니다.

## 주요 내용

### 1. 플랫폼 타입이란?
Java 코드에서 반환되는 타입으로, null 가능 여부를 알 수 없는 타입 (`String!` 형태)

### 2. 문제점
- Null 안정성이 보장되지 않음
- NPE 발생 가능
- 타입 추론 시 예상치 못한 동작

### 3. 해결 방법

#### 명시적 타입 지정
```kotlin
// 나쁜 예
val text = javaClass.getText() // Platform type

// 좋은 예
val text: String = javaClass.getText()
val nullableText: String? = javaClass.getText()
```

#### Java에 어노테이션 추가
```java
@Nullable
@NotNull
```

## 실무 적용 팁
1. Java 상호운용 시 항상 타입을 명시
2. @Nullable, @NotNull 어노테이션 활용
3. 경계에서 플랫폼 타입 제거

## 관련 Item
- Item 7: nullable 또는 Result 타입을 선호하라

## 예제 코드
- [Examples.kt](./Examples.kt)
- [ExamplesTest.kt](../../../test/kotlin/chapter1_safety/item03_eliminate_platform_types/ExamplesTest.kt)

## 블로그 작성 시 다룰 내용
- [ ] 플랫폼 타입으로 인한 실제 버그 사례
- [ ] JSR-305 어노테이션 활용법
- [ ] Android 프로젝트에서의 주의사항