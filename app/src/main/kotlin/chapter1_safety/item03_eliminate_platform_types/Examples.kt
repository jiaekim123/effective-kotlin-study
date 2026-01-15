package chapter1_safety.item03_eliminate_platform_types

/**
 * Item 3: 가능한 한 빨리 플랫폼 타입을 제거하라 (Eliminate platform types as soon as possible)
 *
 * Java와 상호운용할 때 발생하는 플랫폼 타입(String!)은 null 안정성을 해칩니다.
 * 가능한 한 빨리 명시적 타입으로 변환해야 합니다.
 */

// ============================================
// 1. 문제: 플랫폼 타입 사용
// ============================================

class UnsafeUserService {
    private val repository = JavaUserRepository()

    // 나쁜 예: 플랫폼 타입 그대로 사용
    fun getUserName(id: Int): String {
        // findUserById는 String!을 반환 (플랫폼 타입)
        val user = repository.findUserById(id) // NPE 위험!
        return user.uppercase() // null이면 NPE 발생
    }

    // 나쁜 예: 리스트도 플랫폼 타입
    fun getUserCount(): Int {
        val users = repository.allUsers // List<String!>!
        return users.size // null이면 NPE
    }
}

// ============================================
// 2. 해결책: 명시적 타입 지정
// ============================================

class SafeUserService {
    private val repository = JavaUserRepository()

    // 좋은 예 1: nullable 타입으로 명시
    fun getUserName(id: Int): String? {
        val user: String? = repository.findUserById(id) // 명시적 nullable
        return user?.uppercase()
    }

    // 좋은 예 2: non-null 타입으로 명시 (확신할 때만)
    fun getFirstUserName(): String {
        val user: String = repository.firstUser // 명시적 non-null
        return user.uppercase()
    }

    // 좋은 예 3: 엘비스 연산자로 기본값 제공
    fun getUserNameOrDefault(id: Int): String {
        val user: String? = repository.findUserById(id)
        return user?.uppercase() ?: "Unknown"
    }

    // 좋은 예 4: require/check로 null 검증
    fun getUserNameSafe(id: Int): String {
        val user: String? = repository.findUserById(id)
        requireNotNull(user) { "사용자를 찾을 수 없습니다: id=$id" }
        return user.uppercase()
    }
}

// ============================================
// 3. Java API를 감싸는 Kotlin 래퍼
// ============================================

/**
 * 플랫폼 타입을 제거한 안전한 래퍼 클래스
 */
class KotlinUserRepository(private val javaRepository: JavaUserRepository) {
    // 명시적으로 nullable 반환
    fun findUserById(id: Int): String? {
        return javaRepository.findUserById(id)
    }

    // 명시적으로 non-null 반환 (빈 리스트라도 null 아님)
    fun getAllUsers(): List<String> {
        val users = javaRepository.allUsers
        return users ?: emptyList() // null 방어
    }

    // nullable을 non-null로 변환
    fun getFirstUser(): String {
        return javaRepository.firstUser ?: "기본 사용자"
    }

    // 파라미터도 null 처리
    fun addUser(name: String?) {
        name?.let { javaRepository.addUser(it) }
    }
}

// ============================================
// 4. 외부 API 클라이언트 래핑
// ============================================

class SafeApiClient(private val javaClient: JavaApiClient) {
    // Result 타입으로 감싸기
    fun fetchData(endpoint: String): Result<String> {
        return runCatching {
            val data: String? = javaClient.fetchData(endpoint)
            requireNotNull(data) { "데이터를 가져올 수 없습니다" }
            data
        }
    }

    // nullable 타입으로 명시
    fun getConfig(key: String): String? {
        return javaClient.getConfig(key)
    }

    // 기본값과 함께 제공
    fun getConfigOrDefault(key: String, default: String): String {
        return javaClient.getConfig(key) ?: default
    }
}

// ============================================
// 5. 확장 함수를 사용한 플랫폼 타입 제거
// ============================================

// Java 클래스에 확장 함수 추가
fun JavaUserRepository.findUserByIdSafe(id: Int): String? {
    return this.findUserById(id) // 명시적으로 nullable 반환
}

fun JavaUserRepository.getAllUsersSafe(): List<String> {
    return this.allUsers ?: emptyList()
}

// ============================================
// 6. 실전 예제: 데이터베이스 레이어 래핑
// ============================================

// Java로 작성된 DAO 시뮬레이션
@Suppress("unused")
class JavaUserDao {
    fun findById(id: Long): JavaUser? = null
    fun findAll(): List<JavaUser>? = null
    fun save(user: JavaUser): JavaUser? = null
}

data class JavaUser(val id: Long, val name: String)

// Kotlin 래퍼로 플랫폼 타입 제거
class KotlinUserDao(private val javaDao: JavaUserDao) {
    fun findById(id: Long): JavaUser? {
        // 명시적 nullable 반환
        return javaDao.findById(id)
    }

    fun findAll(): List<JavaUser> {
        // null을 빈 리스트로 변환
        return javaDao.findAll() ?: emptyList()
    }

    fun save(user: JavaUser): JavaUser {
        // null을 예외로 변환
        return javaDao.save(user)
            ?: throw IllegalStateException("사용자 저장 실패")
    }
}

// ============================================
// 7. 타입 추론 시 주의사항
// ============================================

fun demonstrateTypeInference() {
    val repository = JavaUserRepository()

    // 나쁜 예: 타입 추론 (플랫폼 타입)
    val user1 = repository.findUserById(0) // String! (위험)

    // 좋은 예: 명시적 타입 지정
    val user2: String? = repository.findUserById(0) // String?
    val user3: String = repository.findUserById(0) // String (확신할 때)
}

// ============================================
// 8. 제네릭과 플랫폼 타입
// ============================================

class GenericWrapper<T> {
    // Java에서 받은 제네릭도 플랫폼 타입일 수 있음
    fun wrapList(javaList: List<String>?): List<String> {
        // 명시적으로 처리
        return javaList ?: emptyList()
    }

    // 제네릭 타입도 명시
    fun <T> wrapValue(value: T?): T {
        // null 체크
        return requireNotNull(value) { "값이 null일 수 없습니다" }
    }
}

// ============================================
// 메인 함수 - 예제 실행
// ============================================

fun main() {
    println("=".repeat(50))
    println("Item 3: 플랫폼 타입을 제거하라")
    println("=".repeat(50))

    // 1. Unsafe 사용 (위험)
    println("\n[1] 플랫폼 타입 사용 (위험)")
    val unsafeService = UnsafeUserService()
    try {
        println("사용자 0: ${unsafeService.getUserName(0)}")
        // println("사용자 999: ${unsafeService.getUserName(999)}") // NPE 발생!
    } catch (e: NullPointerException) {
        println("NPE 발생: ${e.message}")
    }

    // 2. Safe 사용 (안전)
    println("\n[2] 명시적 타입 지정 (안전)")
    val safeService = SafeUserService()
    println("사용자 0: ${safeService.getUserName(0)}")
    println("사용자 999: ${safeService.getUserName(999)}") // null 안전
    println("사용자 999 (기본값): ${safeService.getUserNameOrDefault(999)}")

    // 3. Kotlin 래퍼 사용
    println("\n[3] Kotlin 래퍼 사용")
    val repository = JavaUserRepository()
    val kotlinRepo = KotlinUserRepository(repository)
    println("첫 번째 사용자: ${kotlinRepo.getFirstUser()}")
    println("전체 사용자: ${kotlinRepo.getAllUsers()}")

    // 4. API 클라이언트 래핑
    println("\n[4] API 클라이언트 래핑")
    val apiClient = SafeApiClient(JavaApiClient())
    val result = apiClient.fetchData("/valid")
    result.onSuccess { println("데이터: $it") }
        .onFailure { println("실패: ${it.message}") }

    val config = apiClient.getConfigOrDefault("apiKey", "DEFAULT_KEY")
    println("설정값: $config")

    // 5. 확장 함수 사용
    println("\n[5] 확장 함수 사용")
    val userSafe = repository.findUserByIdSafe(1)
    println("사용자 1: $userSafe")

    println("\n" + "=".repeat(50))
}
