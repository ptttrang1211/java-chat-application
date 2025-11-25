package server;

import DAO.Impl.UserDAOImpl;
import Exception.DuplicateUserEx;
import Exception.LoginFailEx;
import common.Protocol;

import java.io.*;
import java.net.Socket;
import java.sql.SQLException;

/**
 * 각 클라이언트 연결을 처리하는 스레드
 * 클라이언트로부터 명령을 받아 처리하고 응답을 전송합니다.
 */
public class ClientHandler extends  Thread {
    private final Socket socket;
    private BufferedReader reader;// 클라이언트로부터 메시지 읽기
    private PrintWriter writer;// 클라이언트로 메시지 쓰기
    private String userId;// 로그인한 사용자 ID (null이면 미인증)
    private final UserDAOImpl userDAO = ChatServer.userDAO;

    public ClientHandler(Socket socket, BufferedReader reader, PrintWriter writer, String userId) {
        this.socket = socket;
        this.reader = reader;
        this.writer = writer;
        this.userId = userId;
    }
    public ClientHandler(Socket socket){
        this.socket = socket;
    }

    public Socket getSocket() {
        return socket;
    }

    public BufferedReader getReader() {
        return reader;
    }

    public void setReader(BufferedReader reader) {
        this.reader = reader;
    }

    public PrintWriter getWriter() {
        return writer;
    }

    public void setWriter(PrintWriter writer) {
        this.writer = writer;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public UserDAOImpl getUserDAO() {
        return userDAO;
    }

    /**
     * 클라이언트에게 메시지 전송
     * @param msg 전송할 메시지
     */
    public void sendMessage(String msg){
        if(writer != null) writer.println(msg);
    }

    /**
     * 클라이언트 연결 처리 메인 루프
     * 클라이언트로부터 명령을 받아 파싱하고 실행합니다.
     */
    @Override
    public void run() {
        try {
            // UTF-8 인코딩으로 입출력 스트림 초기화
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream(),"UTF-8" ));
            writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            writer.println("Wellcome");// 연결 환영 메시지
            String line;
            while ((line = reader.readLine()) != null){
                if(line.isBlank()) continue;
                System.out.println("From" + socket.getRemoteSocketAddress() + ": " + line);
                // 명령어 파싱 및 처리
                if (line.startsWith(Protocol.CMD_REGISTER + ":")) {
                    handleRegister(line.substring((Protocol.CMD_REGISTER + ":").length()));// 회원가입 처리
                } else if (line.startsWith(Protocol.CMD_CHECK_ID + ":")) {
                    String userId = line.substring((Protocol.CMD_CHECK_ID + ":").length());// ID 중복 확인 처리
                    try {
                        boolean available = userDAO.isIdAvailable(userId);
                        writer.println(available ? Protocol.RESP_CHECK_ID_OK : Protocol.RESP_CHECK_ID_FAIL);
                    } catch (SQLException e) {
                        writer.println("ERROR:Server error");
                    }
                } else if (line.startsWith(Protocol.CMD_LOGIN + ":")) {
                    handleLogin(line.substring((Protocol.CMD_LOGIN + ":").length()));// 로그인 처리
                } else if (line.startsWith(Protocol.CMD_SEND + ":")) {
                    if (userId == null) { writer.println("ERROR:Not logged in"); continue; }
                    String msg = line.substring((Protocol.CMD_SEND + ":").length());// 메시지 전송 처리
                    // 태그 형식 귓속말 확인: <userId/> message
                    if (msg.trim().startsWith("<") && msg.contains("/>")) {
                        int endTag = msg.indexOf("/>");
                        if (endTag > 1) {
                            String targetId = msg.substring(1, endTag).trim();
                            String whisperMsg = msg.substring(endTag + 2).trim();
                            boolean ok = ChatServer.whisper(targetId, whisperMsg, userId);
                            writer.println(ok ? "WHISPER_OK" : "WHISPER_FAIL");
                            continue;
                        }
                    }
                    ChatServer.broadcast(msg, userId);// 일반 브로드캐스트 메시지
                } else if (line.startsWith(Protocol.CMD_WHISPER + ":")) {
                    // 직접 귓속말 처리 (GUI 체크박스 방식)
                    if (userId == null) { writer.println("ERROR:Not logged in"); continue; }
                    String[] p = line.split(":", 3);// 형식: WHISPER:targetId:message
                    if (p.length < 3) { writer.println("ERROR:Bad whisper format"); continue; }
                    String target = p[1], msg = p[2];
                    boolean ok = ChatServer.whisper(target, msg, userId);
                    writer.println(ok ? "WHISPER_OK" : "WHISPER_FAIL:User offline");
                } else if (line.equals(Protocol.CMD_LOGOUT)) {
                    handleLogout();// 로그아웃 처리
                    break;// 연결 종료
                } else {
                    writer.println("ERROR:Unknown command");// 알 수 없는 명령어
                }
            }
        } catch (IOException | LoginFailEx | SQLException e) {
            System.out.println("Connection error: " + e.getMessage());
        } finally {
                cleanup();// 연결 종료 시 정리 작업
        }
    }

    /**
     * 로그인 요청 처리
     * @param payload "userId:password" 형식
     */
    private void handleLogin(String payload) throws LoginFailEx, SQLException {
        String[] p = payload.split(":", 2);
        if(p.length < 2 ){
            writer.println(Protocol.RESP_LOGIN_FAIL + ":Bad format ");
            return;
        }
        String id = p[0], pw = p[1];
        try{
            userDAO.login(id, pw);// 데이터베이스 인증
            this.userId = id;
            writer.println(Protocol.RESP_LOGIN_OK);
            ChatServer.broadcastUserList();// 로그인 성공 시 모든 클라이언트에게 업데이트된 사용자 목록 전송
        }catch(LoginFailEx ex){
            writer.println(Protocol.RESP_LOGIN_FAIL + ": " +  ex.getMessage());

        }catch(SQLException ex){
            ex.printStackTrace();
            writer.println(Protocol.RESP_LOGIN_FAIL + ":Server Error");
        }

    }

    /**
     * 로그아웃 요청 처리
     */
    private void handleLogout() {
        if(this.userId != null){
            try{
                userDAO.logout(this.userId);// 데이터베이스에서 로그아웃 상태 업데이트
                System.out.println("From/" + socket.getInetAddress().getHostAddress() + ":"
                        + socket.getPort() + ": LOGOUT");
                System.out.println("User logged out: " + this.userId);
                writer.println(Protocol.RESP_LOGOUT_OK);
                this.userId = null;
            } catch (SQLException e) {
                e.printStackTrace();
            }
            writer.println(Protocol.RESP_LOGOUT_OK);
            this.userId = null;
        }else{
            writer.println("Error : not logged in");
        }
        
    }

    /**
     * 회원가입 요청 처리
     * @param payload "userId:password:name:email" 형식
     */
    private void handleRegister(String payload) {
        String[] p = payload.split(":", 4);
        if (p.length < 4) { writer.println(Protocol.RESP_REGISTER_FAIL + ":Bad format"); return; }
        String id = p[0], pw = p[1], name = p[2], email = p[3];
        try {
            userDAO.register(id, pw, name, email);// 데이터베이스에 사용자 등록
            writer.println(Protocol.RESP_REGISTER_OK);
        } catch (DuplicateUserEx ex) {
            writer.println(Protocol.RESP_REGISTER_FAIL + ":Duplicate");
        } catch (SQLException ex) {
            ex.printStackTrace();
            writer.println(Protocol.RESP_REGISTER_FAIL + ":ServerError");
        }
    }

    /**
     * 연결 종료 시 정리 작업
     * - 자동 로그아웃
     * - 클라이언트 목록에서 제거
     * - 소켓 닫기
     */
    private void cleanup() {
        try {
            if(userId != null){
                try {
                    userDAO.logout(userId);
                    System.out.println("User logged out: " + userId);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }finally{
            ChatServer.removeClient(this);
            try{
                socket.close();
                System.out.println("Client disconnected");
            }catch(Exception ignored){
                System.out.println("Close connection: " + socket.getRemoteSocketAddress());
            }
        }
    }

    @Override
    public String toString() {
        return "ClientHandler{" +
                "socket=" + socket +
                ", reader=" + reader +
                ", writer=" + writer +
                ", userId='" + userId + '\'' +
                ", userDAO=" + userDAO +
                '}';
    }
}
