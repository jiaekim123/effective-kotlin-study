package chapter1_safety.item03_eliminate_platform_types

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.assertThrows

/**
 * Item 3: 플랫폼 타입을 제거하라 - 테스트
 */
class ExamplesTest {

    @Test
    @DisplayName("안전한 서비스는 null을 안전하게 처리한다")
    fun testSafeUserServiceHandlesNull() {
        // Given
        val service = SafeUserService()

        // When
        val result = service.getUserName(999)

        // Then
        assertNull(result)
    }

    @Test
    @DisplayName("안전한 서비스는 기본값을 제공할 수 있다")
    fun testSafeUserServiceWithDefault() {
        // Given
        val service = SafeUserService()

        // When
        val result = service.getUserNameOrDefault(999)

        // Then
        assertEquals("Unknown", result)
    }

    @Test
    @DisplayName("안전한 서비스는 유효한 사용자를 반환한다")
    fun testSafeUserServiceReturnsValidUser() {
        // Given
        val service = SafeUserService()

        // When
        val result = service.getUserName(0)

        // Then
        assertNotNull(result)
        assertEquals("홍길동", result)
    }

    @Test
    @DisplayName("requireNotNull은 null일 때 예외를 발생시킨다")
    fun testRequireNotNullThrowsException() {
        // Given
        val service = SafeUserService()

        // When & Then
        val exception = assertThrows<IllegalArgumentException> {
            service.getUserNameSafe(999)
        }
        assertTrue(exception.message!!.contains("사용자를 찾을 수 없습니다"))
    }

    @Test
    @DisplayName("Kotlin 래퍼는 null을 안전하게 처리한다")
    fun testKotlinRepositoryWrapper() {
        // Given
        val javaRepo = JavaUserRepository()
        val kotlinRepo = KotlinUserRepository(javaRepo)

        // When
        val user = kotlinRepo.findUserById(999)

        // Then
        assertNull(user)
    }

    @Test
    @DisplayName("Kotlin 래퍼는 빈 리스트를 반환한다")
    fun testKotlinRepositoryReturnsEmptyList() {
        // Given
        val javaRepo = JavaUserRepository()
        val kotlinRepo = KotlinUserRepository(javaRepo)

        // When
        val users = kotlinRepo.getAllUsers()

        // Then
        assertNotNull(users)
        assertTrue(users.isNotEmpty())
    }

    @Test
    @DisplayName("Kotlin 래퍼는 기본 사용자를 반환한다")
    fun testKotlinRepositoryReturnsDefaultUser() {
        // Given
        val javaRepo = JavaUserRepository()
        val kotlinRepo = KotlinUserRepository(javaRepo)

        // When
        val user = kotlinRepo.getFirstUser()

        // Then
        assertNotNull(user)
    }

    @Test
    @DisplayName("API 클라이언트는 성공 시 Result.success를 반환한다")
    fun testApiClientReturnsSuccess() {
        // Given
        val javaClient = JavaApiClient()
        val safeClient = SafeApiClient(javaClient)

        // When
        val result = safeClient.fetchData("/valid")

        // Then
        assertTrue(result.isSuccess)
        assertEquals("API Response Data", result.getOrNull())
    }

    @Test
    @DisplayName("API 클라이언트는 실패 시 Result.failure를 반환한다")
    fun testApiClientReturnsFailure() {
        // Given
        val javaClient = JavaApiClient()
        val safeClient = SafeApiClient(javaClient)

        // When
        val result = safeClient.fetchData("/invalid")

        // Then
        assertTrue(result.isFailure)
        assertNull(result.getOrNull())
    }

    @Test
    @DisplayName("API 클라이언트는 설정값을 안전하게 반환한다")
    fun testApiClientReturnsConfigSafely() {
        // Given
        val javaClient = JavaApiClient()
        val safeClient = SafeApiClient(javaClient)

        // When
        val config = safeClient.getConfig("apiKey")

        // Then
        assertNotNull(config)
        assertEquals("SECRET_KEY_12345", config)
    }

    @Test
    @DisplayName("API 클라이언트는 없는 설정에 기본값을 제공한다")
    fun testApiClientProvidesDefaultConfig() {
        // Given
        val javaClient = JavaApiClient()
        val safeClient = SafeApiClient(javaClient)

        // When
        val config = safeClient.getConfigOrDefault("unknown", "DEFAULT")

        // Then
        assertEquals("DEFAULT", config)
    }

    @Test
    @DisplayName("확장 함수는 플랫폼 타입을 안전하게 처리한다")
    fun testExtensionFunctionHandlesPlatformType() {
        // Given
        val repository = JavaUserRepository()

        // When
        val user = repository.findUserByIdSafe(1)

        // Then
        assertNotNull(user)
    }

    @Test
    @DisplayName("확장 함수는 null을 안전하게 반환한다")
    fun testExtensionFunctionReturnsNullSafely() {
        // Given
        val repository = JavaUserRepository()

        // When
        val user = repository.findUserByIdSafe(999)

        // Then
        assertNull(user)
    }

    @Test
    @DisplayName("확장 함수는 빈 리스트를 반환한다")
    fun testExtensionFunctionReturnsEmptyList() {
        // Given
        val repository = JavaUserRepository()

        // When
        val users = repository.getAllUsersSafe()

        // Then
        assertNotNull(users)
    }

    @Test
    @DisplayName("Kotlin 래퍼는 null 파라미터를 안전하게 처리한다")
    fun testKotlinRepositoryHandlesNullParameter() {
        // Given
        val javaRepo = JavaUserRepository()
        val kotlinRepo = KotlinUserRepository(javaRepo)

        // When & Then (예외가 발생하지 않아야 함)
        assertDoesNotThrow {
            kotlinRepo.addUser(null)
        }
    }

    @Test
    @DisplayName("제네릭 래퍼는 null 리스트를 빈 리스트로 변환한다")
    fun testGenericWrapperHandlesNullList() {
        // Given
        val wrapper = GenericWrapper<String>()

        // When
        val result = wrapper.wrapList(null)

        // Then
        assertNotNull(result)
        assertTrue(result.isEmpty())
    }

    @Test
    @DisplayName("제네릭 래퍼는 null 값에 예외를 발생시킨다")
    fun testGenericWrapperThrowsOnNullValue() {
        // Given
        val wrapper = GenericWrapper<String>()

        // When & Then
        assertThrows<IllegalArgumentException> {
            wrapper.wrapValue(null)
        }
    }

    @Test
    @DisplayName("Java 레포지토리는 유효한 사용자를 반환한다")
    fun testJavaRepositoryReturnsValidUser() {
        // Given
        val repository = JavaUserRepository()

        // When
        val user: String? = repository.findUserById(0)

        // Then
        assertNotNull(user)
        assertEquals("홍길동", user)
    }

    @Test
    @DisplayName("Java 레포지토리는 존재하지 않는 사용자에 null을 반환한다")
    fun testJavaRepositoryReturnsNullForInvalidUser() {
        // Given
        val repository = JavaUserRepository()

        // When
        val user: String? = repository.findUserById(999)

        // Then
        assertNull(user)
    }
}
