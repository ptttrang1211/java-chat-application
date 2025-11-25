package Exception;
/**
 * DuplicateUserEx - 중복 사용자 예외
 *
 * 발생 시점:
 * - 회원가입 시 이미 존재하는 userId로 등록 시도
 *
 * 처리:
 * - REGISTER_FAIL:Duplicate 응답 전송
 */
public class DuplicateUserEx extends Exception{
    public DuplicateUserEx(String msg){
        super(msg);
    }
}
