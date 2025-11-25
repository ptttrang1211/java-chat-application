package util;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * HashUtil - 비밀번호 해싱 유틸리티 클래스
 *
 * SHA-256 알고리즘을 사용하여 비밀번호를 해시화
 * Salt를 적용하여 Rainbow Table 공격 방어
 */
public class HashUtil {
    /**
     * 비밀번호를 SHA-256으로 해시화
     *
     * 프로세스:
     * 1. Salt를 Base64 디코딩
     * 2. MessageDigest에 Salt 추가
     * 3. 비밀번호(UTF-8)를 해시화
     * 4. 결과를 Base64 인코딩하여 반환
     *
     * @param password 원본 비밀번호 (평문)
     * @param saltBase64 Base64 인코딩된 솔트
     * @return Base64 인코딩된 해시 값
     * @throws RuntimeException 해싱 실패 시
     */
    public static String hash(String password, String saltBase64){
        try{
            // SHA-256 해시 알고리즘 인스턴스 생성
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            // Salt를 Base64에서 바이트 배열로 디코딩
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            // MessageDigest에 Salt 추가
            md.update(salt);
            // 비밀번호를 UTF-8로 인코딩하여 해시 계산
            byte [] hashed = md.digest(password.getBytes("UTF-8"));
            // 해시 결과를 Base64로 인코딩하여 반환
            return Base64.getEncoder().encodeToString(hashed);
        } catch (Exception e) {
            // NoSuchAlgorithmException, UnsupportedEncodingException 등
            throw new RuntimeException(e);

        }
    }
}
