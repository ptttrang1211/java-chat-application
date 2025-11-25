package model;

public class User {
    private final String userId;// 사용자 고유 ID (Primary Key)
    private final String passwordHash;// SHA-256 해시된 비밀번호
    private final String salt; // 비밀번호 해싱에 사용된 랜덤 솔트
    private final String name;// 사용자 이름
    private final String email;// 이메일 주소
    private final boolean loggedIn; // 현재 로그인 상태 (true: 로그인 중, false: 로그아웃)
    private final String lastLogin;// 마지막 로그인 시간 (DATETIME)


    /**
     * 생성자 - User 객체 생성
     * @param userId 사용자 ID
     * @param passwordHash 해시된 비밀번호
     * @param salt 솔트 값
     * @param name 이름
     * @param email 이메일
     * @param loggedIn 로그인 상태
     * @param lastLogin 마지막 로그인 시간
     */
    public User(String userId, String passwordHash, String salt, String name, String email, boolean loggedIn, String lastLogin) {
        this.userId = userId;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.name = name;
        this.email = email;
        this.loggedIn = loggedIn;
        this.lastLogin = lastLogin;
    }

    public String getUserId() {
        return userId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getSalt() {
        return salt;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    public String getLastLogin() {
        return lastLogin;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", passwordHash='" + passwordHash + '\'' +
                ", salt='" + salt + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", loggedIn=" + loggedIn +
                ", lastLogin='" + lastLogin + '\'' +
                '}';
    }
}

