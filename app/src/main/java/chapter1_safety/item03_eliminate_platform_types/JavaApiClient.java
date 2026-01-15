package chapter1_safety.item03_eliminate_platform_types;

/**
 * 외부 API 클라이언트 시뮬레이션 (Java)
 */
public class JavaApiClient {

    // 성공 시 데이터, 실패 시 null 반환
    public String fetchData(String endpoint) {
        if (endpoint.equals("/valid")) {
            return "API Response Data";
        }
        return null;
    }

    // 설정 값을 반환하지만 null 가능
    public String getConfig(String key) {
        if (key.equals("apiKey")) {
            return "SECRET_KEY_12345";
        }
        return null;
    }
}
