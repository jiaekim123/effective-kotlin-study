package chapter1_safety.item03_eliminate_platform_types;

import java.util.ArrayList;
import java.util.List;

/**
 * 플랫폼 타입 문제를 시연하기 위한 Java 클래스
 * Null 안정성 정보가 없음
 */
public class JavaUserRepository {
    private List<String> users = new ArrayList<>();

    public JavaUserRepository() {
        users.add("홍길동");
        users.add("김철수");
        users.add("이영희");
    }

    // null을 반환할 수 있지만 명시되지 않음
    public String findUserById(int id) {
        if (id >= 0 && id < users.size()) {
            return users.get(id);
        }
        return null; // NPE 위험!
    }

    // 리스트를 반환하지만 null 가능 여부 불명확
    public List<String> getAllUsers() {
        return users;
    }

    // null을 반환할 수 있음
    public String getFirstUser() {
        return users.isEmpty() ? null : users.get(0);
    }

    // 파라미터가 null일 수 있는지 불명확
    public void addUser(String name) {
        if (name != null) {
            users.add(name);
        }
    }
}
