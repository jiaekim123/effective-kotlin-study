# Effective Kotlin Study (개정판)

Effective Kotlin 개정판의 모든 Item(총 60개)을 직접 코드로 실습하고 학습하는 프로젝트입니다.

> 📚 **참고**: [Effective Kotlin 개정판 (알라딘)](https://www.aladin.co.kr/shop/wproduct.aspx?ItemId=364986580)

## 프로젝트 구조

```
effective-kotlin-study/
├── app/src/main/kotlin/
│   ├── chapter1_safety/           # Chapter 1: 안전성
│   │   ├── item01_limit_mutability/
│   │   │   ├── README.md          # 학습 노트
│   │   │   └── Examples.kt        # 예제 코드
│   │   └── ...
│   ├── chapter2_readability/      # Chapter 2: 가독성
│   └── ...
├── app/src/test/kotlin/            # 각 Item별 테스트 코드
└── README.md                       # 전체 목차 (현재 파일)
```

## 학습 방법

1. 각 Item의 README.md를 읽고 핵심 개념 파악
2. Examples.kt의 예제 코드 분석 및 실행
3. ExamplesTest.kt의 테스트 코드로 학습 내용 검증
4. 블로그 글 작성을 위한 체크리스트 확인

---

# 1부 좋은 코드

## Chapter 1: 안전성 (Safety)

안전한 코드를 작성하기 위한 원칙들

### Item 1: 가변성을 제한하라
**핵심**: val, 읽기 전용 컬렉션, 데이터 클래스의 copy 활용

📖 [학습 노트](./app/src/main/kotlin/chapter1_safety/item01_limit_mutability/README.md) |
💻 [예제 코드](./app/src/main/kotlin/chapter1_safety/item01_limit_mutability/Examples.kt) |
✅ [테스트](./app/src/test/kotlin/chapter1_safety/item01_limit_mutability/ExamplesTest.kt)

### Item 2: 임계 영역을 제거하라
**핵심**: 공유 가변 상태를 최소화하고 적절한 동기화 사용

📖 [학습 노트](./app/src/main/kotlin/chapter1_safety/item02_eliminate_critical_sections/README.md) |
💻 [예제 코드](./app/src/main/kotlin/chapter1_safety/item02_eliminate_critical_sections/Examples.kt) |
✅ [테스트](./app/src/test/kotlin/chapter1_safety/item02_eliminate_critical_sections/ExamplesTest.kt)

### Item 3: 가능한 한 빨리 플랫폼 타입을 제거하라
**핵심**: Java 상호운용 시 명시적 타입 지정으로 null 안정성 확보

📖 [학습 노트](./app/src/main/kotlin/chapter1_safety/item03_eliminate_platform_types/README.md) |
💻 [예제 코드](./app/src/main/kotlin/chapter1_safety/item03_eliminate_platform_types/Examples.kt) |
✅ [테스트](./app/src/test/kotlin/chapter1_safety/item03_eliminate_platform_types/ExamplesTest.kt)

### Item 4: 변수의 스코프를 최소화하라
**핵심**: 변수는 사용하는 곳에서 선언하고 재사용을 피하라

📖 [학습 노트](./app/src/main/kotlin/chapter1_safety/item04_minimize_scope/README.md) |
💻 [예제 코드](./app/src/main/kotlin/chapter1_safety/item04_minimize_scope/Examples.kt) |
✅ [테스트](./app/src/test/kotlin/chapter1_safety/item04_minimize_scope/ExamplesTest.kt)

### Item 5: 인수와 상태에 대한 기대치를 명시하라
**핵심**: require, check, assert로 제약사항 명시

📖 [학습 노트](./app/src/main/kotlin/chapter1_safety/item05_specify_expectations/README.md) |
💻 [예제 코드](./app/src/main/kotlin/chapter1_safety/item05_specify_expectations/Examples.kt) |
✅ [테스트](./app/src/test/kotlin/chapter1_safety/item05_specify_expectations/ExamplesTest.kt)

### Item 6: 사용자 정의 오류보다 표준 오류를 선호하라
**핵심**: IllegalArgumentException, IllegalStateException 등 표준 예외 활용

📖 [학습 노트](./app/src/main/kotlin/chapter1_safety/item06_prefer_standard_errors/README.md) |
💻 [예제 코드](./app/src/main/kotlin/chapter1_safety/item06_prefer_standard_errors/Examples.kt) |
✅ [테스트](./app/src/test/kotlin/chapter1_safety/item06_prefer_standard_errors/ExamplesTest.kt)

### Item 7: 결과가 없을 가능성이 있는 경우 널 가능 또는 Result 반환 타입을 선호하라
**핵심**: 예외는 예외적 상황에만, 정상적인 실패는 nullable/Result로

📖 [학습 노트](./app/src/main/kotlin/chapter1_safety/item07_prefer_nullable_or_result/README.md) |
💻 [예제 코드](./app/src/main/kotlin/chapter1_safety/item07_prefer_nullable_or_result/Examples.kt) |
✅ [테스트](./app/src/test/kotlin/chapter1_safety/item07_prefer_nullable_or_result/ExamplesTest.kt)

### Item 8: use를 사용하여 리소스를 닫아라
**핵심**: Closeable 리소스는 use 함수로 안전하게 해제

📖 [학습 노트](./app/src/main/kotlin/chapter1_safety/item08_close_resources/README.md) |
💻 [예제 코드](./app/src/main/kotlin/chapter1_safety/item08_close_resources/Examples.kt) |
✅ [테스트](./app/src/test/kotlin/chapter1_safety/item08_close_resources/ExamplesTest.kt)

### Item 9: 단위 테스트를 작성하라
**핵심**: 테스트로 코드 안정성 확보 및 문서화

📖 [학습 노트](./app/src/main/kotlin/chapter1_safety/item09_write_unit_tests/README.md) |
💻 [예제 코드](./app/src/main/kotlin/chapter1_safety/item09_write_unit_tests/Examples.kt) |
✅ [테스트](./app/src/test/kotlin/chapter1_safety/item09_write_unit_tests/ExamplesTest.kt)

---

## Chapter 2: 가독성 (Readability)

> 🚧 준비 중...

<details>
<summary>📋 Item 목록 보기 (10-18)</summary>

- Item 10: 가독성을 목표로 설계하라
- Item 11: 연산자의 의미는 함수의 이름과 일치해야 한다
- Item 12: 가독성을 높이려면 연산자를 사용하라
- Item 13: 타입 명시를 고려하라
- Item 14: 리시버를 명시적으로 참조하라
- Item 15: 프로퍼티는 동작이 아닌 상태를 나타내야 한다
- Item 16: Unit?을 반환이나 연산에 사용하지 말라
- Item 17: 이름 있는 인수 사용을 고려하라
- Item 18: 코딩 컨벤션을 준수하라

</details>

---

# 2부 코드 설계

## Chapter 3: 재사용성 (Reusability)

> 🚧 준비 중...

<details>
<summary>📋 Item 목록 보기 (19-24)</summary>

- Item 19: knowledge를 반복하지 말라
- Item 20: 일반적인 알고리즘을 반복하지 말라
- Item 21: 일반적인 알고리즘을 구현할 때 제네릭을 사용하라
- Item 22: 타입 매개변수의 섀도잉을 피하라
- Item 23: 제네릭 타입에 대한 변성 한정자 사용을 고려하라
- Item 24: 공통 모듈을 추출해서 여러 플랫폼에서 재사용하라

</details>

---

## Chapter 4: 추상화 설계 (Abstraction Design)

> 🚧 준비 중...

<details>
<summary>📋 Item 목록 보기 (25-31)</summary>

- Item 25: 각각의 함수는 하나의 추상화 수준으로 작성하라
- Item 26: 변경으로부터 코드를 보호하려면 추상화를 사용하라
- Item 27: API 안정성을 명시하라
- Item 28: 외부 API를 래핑하는 것을 고려하라
- Item 29: 가시성을 최소화하라
- Item 30: 문서로 규약을 정의하라
- Item 31: 추상화 규약을 준수하라

</details>

---

## Chapter 5: 객체 생성 (Object Creation)

> 🚧 준비 중...

<details>
<summary>📋 Item 목록 보기 (32-35)</summary>

- Item 32: 보조 생성자 대신 팩토리 함수를 고려하라
- Item 33: 이름 있는 선택적 인수를 갖는 기본 생성자 사용을 고려하라
- Item 34: 복잡한 객체 생성을 위해 DSL 정의를 고려하라
- Item 35: 의존성 주입을 고려하라

</details>

---

## Chapter 6: 클래스 설계 (Class Design)

> 🚧 준비 중...

<details>
<summary>📋 Item 목록 보기 (36-46)</summary>

- Item 36: 상속보다 합성을 선호하라
- Item 37: 데이터 묶음을 표현할 때 data 한정자를 사용하라
- Item 38: 연산과 행동을 전달하려면 함수 타입이나 함수형 인터페이스를 사용하라
- Item 39: 제한된 계층구조를 표현하기 위해 sealed 클래스와 sealed 인터페이스를 사용하라
- Item 40: 태그 클래스 대신 클래스 계층구조를 선호하라
- Item 41: 열거형 클래스를 사용해서 값 목록을 나타내라
- Item 42: equals의 규약을 준수하라
- Item 43: hashCode의 규약을 준수하라
- Item 44: compareTo의 규약을 준수하라
- Item 45: API의 필수적이지 않은 부분을 확장으로 추출하는 것을 고려하라
- Item 46: 멤버 확장 함수를 피하라

</details>

---

# 3부 효율성

## Chapter 7: 비용 줄이기 (Make it Cheap)

> 🚧 준비 중...

<details>
<summary>📋 Item 목록 보기 (47-53)</summary>

- Item 47: 불필요한 객체 생성을 피하라
- Item 48: 객체 선언 사용을 고려하라
- Item 49: 가능하면 캐싱을 사용하라
- Item 50: 재사용 가능한 객체를 추출하라
- Item 51: 함수형 타입 매개변수를 갖는 함수에 inline 한정자를 사용하라
- Item 52: 인라인 값 클래스 사용을 고려하라
- Item 53: 더 이상 사용하지 않는 객체 참조를 삭제하라

</details>

---

## Chapter 8: 효율적인 컬렉션 처리 (Efficient Collection Processing)

> 🚧 준비 중...

<details>
<summary>📋 Item 목록 보기 (54-60)</summary>

- Item 54: 처리 단계가 둘 이상인 대규모 컬렉션의 경우 시퀀스를 선호하라
- Item 55: 요소들을 맵으로 묶는 것을 고려하라
- Item 56: groupBy 대신 groupingBy 사용을 고려하라
- Item 57: 연산 횟수를 제한하라
- Item 58: 성능이 중요한 작업에서는 원시형 배열의 사용을 고려하라
- Item 59: 가변 컬렉션 사용을 고려하라
- Item 60: 적절한 컬렉션 타입을 사용하라

</details>

---

## 프로젝트 실행 방법

이 프로젝트는 [Gradle](https://gradle.org/)을 사용합니다.

### 빌드 및 실행
```bash
# 애플리케이션 빌드 및 실행
./gradlew run

# 빌드만 수행
./gradlew build

# 테스트 실행
./gradlew test

# 모든 체크 실행 (테스트 포함)
./gradlew check

# 빌드 결과물 정리
./gradlew clean
```

### 특정 Item 테스트 실행
```bash
# 예: Item 1 테스트만 실행
./gradlew test --tests "*item01*"

# 예: Chapter 1 전체 테스트 실행
./gradlew test --tests "*chapter1*"
```

## 학습 진행 상황

### Part 1: 좋은 코드
- **Chapter 1 (안전성)**:
  - ✅ Item 1: 가변성을 제한하라 (예제 + 테스트 완료)
  - 🚧 Item 2-9: 학습 노트 작성 완료, 예제 코드 작성 예정
- **Chapter 2 (가독성)**: 🚧 준비 중

### Part 2: 코드 설계
- **Chapter 3-6**: 🚧 준비 중

### Part 3: 효율성
- **Chapter 7-8**: 🚧 준비 중

## 참고 자료

- [Effective Kotlin 개정판 (알라딘)](https://www.aladin.co.kr/shop/wproduct.aspx?ItemId=364986580)
- [Effective Kotlin 공식 사이트](https://kt.academy/book/effectivekotlin)
- [Kotlin 공식 문서](https://kotlinlang.org/docs/home.html)
- [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)

## 블로그 글 작성

각 Item의 학습 노트 하단에 "블로그 작성 시 다룰 내용" 체크리스트가 있습니다.
이를 참고하여 실무 경험과 함께 심도 있는 글을 작성할 수 있습니다.

---

**목적**: Effective Kotlin 개정판 (전 60개 Item) 학습 및 기술 블로그 작성
**버전**: 개정판 (2025)
