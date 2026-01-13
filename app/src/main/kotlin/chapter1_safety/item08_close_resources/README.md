# Item 8: 리소스는 use로 닫아라 (Close resources with use)

## 핵심 요약
리소스를 안전하게 해제하려면 use 함수를 사용하여 예외 발생 시에도 확실히 닫히도록 해야 합니다.

## 주요 내용

### 1. use 함수란?
`Closeable`을 구현한 객체를 안전하게 사용하고 자동으로 닫아주는 Kotlin 표준 라이브러리 함수

Java의 try-with-resources와 동일한 기능

### 2. 기본 사용법

#### 파일 읽기
```kotlin
// 나쁜 예
val reader = File("file.txt").bufferedReader()
try {
    val content = reader.readText()
    println(content)
} finally {
    reader.close()
}

// 좋은 예
File("file.txt").bufferedReader().use { reader ->
    val content = reader.readText()
    println(content)
}

// 더 간결한 예
val content = File("file.txt").readText() // 내부적으로 use 사용
```

#### 네트워크 연결
```kotlin
Socket("localhost", 8080).use { socket ->
    val output = socket.getOutputStream()
    output.write("Hello".toByteArray())
}
```

#### 데이터베이스 연결
```kotlin
connection.use { conn ->
    conn.prepareStatement("SELECT * FROM users").use { statement ->
        statement.executeQuery().use { resultSet ->
            while (resultSet.next()) {
                println(resultSet.getString("name"))
            }
        }
    }
}
```

### 3. useLines로 큰 파일 효율적으로 처리
```kotlin
File("large-file.txt").useLines { lines ->
    lines
        .filter { it.contains("keyword") }
        .forEach { println(it) }
}
// 파일을 한 줄씩 읽어 메모리 효율적
```

### 4. 커스텀 리소스에 use 적용
```kotlin
class DatabaseConnection : Closeable {
    init {
        println("데이터베이스 연결")
    }

    override fun close() {
        println("데이터베이스 연결 종료")
    }
}

// 사용
DatabaseConnection().use { connection ->
    // 작업 수행
}
```

### 5. use vs try-finally
```kotlin
// try-finally: 수동으로 리소스 관리
var reader: BufferedReader? = null
try {
    reader = File("file.txt").bufferedReader()
    println(reader.readText())
} finally {
    reader?.close()
}

// use: 자동으로 리소스 관리 (권장)
File("file.txt").bufferedReader().use { reader ->
    println(reader.readText())
}
```

## 실무 적용 팁
1. 파일, 네트워크, DB 등 리소스는 항상 use 사용
2. 큰 파일은 useLines로 메모리 절약
3. 커스텀 리소스는 Closeable 구현
4. 중첩된 리소스도 각각 use로 감싸기

## 관련 Item
- Item 5: 인자와 상태에 대한 기대사항을 명시하라

## 예제 코드
- [Examples.kt](./Examples.kt)
- [ExamplesTest.kt](../../../test/kotlin/chapter1_safety/item08_close_resources/ExamplesTest.kt)

## 블로그 작성 시 다룰 내용
- [ ] use 내부 동작 원리
- [ ] Java try-with-resources와 비교
- [ ] 예외 발생 시 리소스 해제 보장 메커니즘
- [ ] useLines 성능 벤치마크