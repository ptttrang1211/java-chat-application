package Exception;
/**
 * LoginFailEx - 로그인 실패 예외
 *
 * 발생 시점:
 * - 사용자가 존재하지 않음
 * - 비밀번호 불일치
 * - 이미 다른 곳에서 로그인 중 (중복 로그인)
 *
 * 처리:
 * - LOGIN_FAIL:reason 응답 전송
 */
public class LoginFailEx extends Exception  {
    public LoginFailEx(String msg){
        super(msg);
    }
}
