package common;

import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * DbConnectionDemo - 데이터베이스 연결을 제공하는 유틸리티 클래스
 *
 * 특징:
 * - jdbc.properties 파일에서 연결 정보 로드
 * - Connection Pool 미사용 (매 요청마다 새 Connection 생성)
 * - SQL Server JDBC 드라이버 사용
 */
public class DbConnectionDemo {
    private static final Properties props = new Properties();
    // Static 초기화 블록: 클래스 로드 시 1회 실행
    static {
        try {
            // jdbc.properties 파일 로드 (src/main/resources 디렉토리)
            props.load(DbConnectionDemo.class.getClassLoader().getResourceAsStream("jdbc.properties"));
            // SQL Server JDBC 드라이버 로드
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 데이터베이스 연결 객체 생성
     *
     * @return Connection 객체
     * @throws RuntimeException 연결 실패 시
     *
     * 주의: Connection Pool을 사용하지 않으므로
     *       사용 후 반드시 close() 호출 필요
     *       (try-with-resources 권장)
     */
    public static Connection getConnection() {
        try {
            // Properties에서 연결 정보 읽기
            String url = props.getProperty("jdbc.url");
            String user = props.getProperty("jdbc.username");
            String pass = props.getProperty("jdbc.password");
            if (url == null) {
                // URL 검증
                throw new RuntimeException("jdbc.properties not loaded! URL is null!");
            }
            // DriverManager를 통한 Connection 생성
            return DriverManager.getConnection(url, user, pass);
        } catch (Exception e) {
            throw new RuntimeException("DB Connection failed: " + e.getMessage(), e);
        }
    }
}
