package util;

import java.security.SecureRandom;
import java.util.Base64;
/**
 * SaltUtil - 비밀번호 해싱용 랜덤 솔트 생성 유틸리티
 *
 * Salt의 목적:
 * - 동일한 비밀번호라도 다른 해시 값 생성
 * - Rainbow Table 공격 방어
 * - 데이터베이스 유출 시 비밀번호 추측 어렵게 만듦
 */
public class SaltUtil {
    /**
     * 16바이트 랜덤 솔트 생성
     *
     * 프로세스:
     * 1. SecureRandom으로 암호학적으로 안전한 랜덤 바이트 생성
     * 2. Base64로 인코딩하여 문자열로 변환
     *
     * @return Base64 인코딩된 16바이트 솔트
     *
     * 예시 출력: "k8Hf3pL9mN2qR5tU7vW1xY=="
     */
    public static String generateSalt(){
        // 16바이트 배열 생성
        byte[] s = new byte [16];

        // SecureRandom으로 랜덤 바이트 채우기
        // (일반 Random보다 암호학적으로 안전)
        new SecureRandom().nextBytes(s);

        // Base64로 인코딩하여 문자열 반환
        return Base64.getEncoder().encodeToString(s);
    }
}
