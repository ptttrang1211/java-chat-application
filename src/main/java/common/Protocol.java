package common;

/**
 * Protocol - 클라이언트-서버 간 통신 프로토콜 상수 정의
 * 명령어 형식:
 * - Client → Server: CMD_XXX:param1:param2:...
 * - Server → Client: RESP_XXX 또는 RESP_XXX:reason
 */
public class Protocol {
    // Private 생성자: 인스턴스 생성 방지 (유틸리티 클래스)
    private Protocol() {}
    // ===== Client → Server 명령어 =====
    /**
     * 회원가입 명령
     * 형식: REGISTER:userId:password:name:email
     */
    public static final String CMD_REGISTER = "REGISTER";

    /**
     * 로그인 명령
     * 형식: LOGIN:userId:password
     */
    public static final String CMD_LOGIN = "LOGIN";

    /**
     * 로그아웃 명령
     * 형식: LOGOUT
     */
    public static final String CMD_LOGOUT = "LOGOUT";

    /**
     * 메시지 전송 명령 (브로드캐스트 또는 태그 형식 Whisper)
     * 형식: SEND:message 또는 SEND:<userId/> message
     */
    public static final String CMD_SEND = "SEND";

    /**
     * Whisper (귓속말) 명령
     * 형식: WHISPER:targetUserId:message
     */
    public static final String CMD_WHISPER = "WHISPER";

    /**
     * ID 중복 확인 명령
     * 형식: CHECK_ID:userId
     */
    public static final String CMD_CHECK_ID = "CHECK_ID";

    // ===== Server → Client 응답 =====

    /**
     * 회원가입 성공
     * 형식: REGISTER_OK
     */
    public static final String RESP_REGISTER_OK = "REGISTER_OK";


    /**
     * 회원가입 실패
     * 형식: REGISTER_FAIL:reason
     */
    public static final String RESP_REGISTER_FAIL = "REGISTER_FAIL";

    /**
     * 로그인 성공
     * 형식: LOGIN_OK
     */
    public static final String RESP_LOGIN_OK = "LOGIN_OK";

    /**
     * 로그인 실패
     * 형식: LOGIN_FAIL:reason
     */
    public static final String RESP_LOGIN_FAIL = "LOGIN_FAIL";

    /**
     * 로그아웃 성공
     * 형식: LOGOUT_OK
     */
    public static final String RESP_LOGOUT_OK = "LOGOUT_OK";

    /**
     * ID 사용 가능 (중복 없음)
     * 형식: ID_AVAILABLE
     */
    public static final String RESP_CHECK_ID_OK = "ID_AVAILABLE";

    /**
     * ID 이미 존재 (중복)
     * 형식: ID_TAKEN
     */
    public static final String RESP_CHECK_ID_FAIL = "ID_TAKEN";

            ;
}
