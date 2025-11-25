package server;

import DAO.Impl.UserDAOImpl;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CopyOnWriteArrayList;
/**
 * 멀티스레드 채팅 서버
 * 여러 클라이언트의 동시 접속을 처리하고 메시지를 브로드캐스트합니다.
 */
public class ChatServer {
    public static final int DEFAULT_PORT = 12345;// 기본 포트 번호 (serverInfo.dat 파일이 없을 경우 사용)
    // 연결된 모든 클라이언트 핸들러를 저장하는 스레드 안전 리스트
    // CopyOnWriteArrayList: 동시 접근 시 안전성 보장
    public static final CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();
    // 사용자 데이터베이스 접근을 위한 DAO 객체
    public static final UserDAOImpl userDAO = new UserDAOImpl();

    /**
     * 서버 메인 메소드
     * @param args 명령줄 인자 (포트 번호)
     */
    public static void main(String[] args) {
        int port;
        if(args.length > 0){// 포트 결정 로직: 명령줄 인자 > serverInfo.dat > 기본값
            try{
                port = Integer.parseInt(args[0]);
            }catch (NumberFormatException ignored){
                port = readPortFromFile();// 인자가 숫자가 아니면 파일에서 읽기
            }
        } else {
            port = readPortFromFile();// 인자가 없으면 파일에서 읽기
        }
        userDAO.initialize();// 데이터베이스 초기화 (테이블 생성)
        // 서버 소켓 시작
        try(ServerSocket serverSocket = new ServerSocket(port)){
            System.out.println("ChatServer started on port : " + port);
            while(true){// 무한 루프: 클라이언트 연결 대기
                // 클라이언트 연결 수락 (blocking)
                Socket client = serverSocket.accept();
                System.out.println("accepted: " + client.getRemoteSocketAddress());
                // 각 클라이언트를 처리할 핸들러 스레드 생성 및 시작
                ClientHandler handler = new ClientHandler(client);
                clients.add(handler);
                handler.start();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * serverInfo.dat 파일에서 포트 번호 읽기
     * 형식: "호스트:포트" (예: 127.0.0.1:7777)
     * @return 읽은 포트 번호, 실패 시 기본 포트
     */
    private static int readPortFromFile() {
        int port = DEFAULT_PORT;
        File cfg = new File("src/main/resources/serverInfo.dat");
        if(cfg.exists()) {
            try(BufferedReader br = new BufferedReader(new FileReader(cfg))) {
                String line = br.readLine();
                if(line != null && line.contains(":")) {
                    String[] parts = line.trim().split(":");
                    port = Integer.parseInt(parts[1]);
                }
            } catch(Exception ex) {
                ex.printStackTrace();
            }
        }
        return port;
    }

    /**
     * 모든 연결된 클라이언트에게 메시지 브로드캐스트
     * @param message 전송할 메시지 내용
     * @param fromUser 메시지를 보낸 사용자 ID
     */
    public static void broadcast (String message, String fromUser){
        String payload = "MESSAGE:" + fromUser + ":" + message;
        for(ClientHandler c : clients){// 모든 클라이언트에게 메시지 전송
            if(c.getWriter() != null) c.sendMessage(payload);
        }
    }

    /**
     * 특정 사용자에게만 귓속말 전송 (1:1 메시지)
     * @param targetUserId 수신자 사용자 ID
     * @param message 전송할 메시지
     * @param fromUser 발신자 사용자 ID
     * @return 전송 성공 여부
     */
    public static boolean whisper(String targetUserId, String message, String fromUser ){
        for (ClientHandler c : clients){
            if(targetUserId.equals(c.getUserId())){
                c.sendMessage("WHISPER_FROM:" + fromUser + ": " + message);// 대상 사용자를 찾으면 귓속말 전송
                return true;

            }
        }
        return false;// 대상 사용자가 온라인이 아닌 경우

    }

    /**
     * 현재 온라인인 모든 사용자 목록을 모든 클라이언트에게 브로드캐스트
     */
    public static void broadcastUserList(){
        StringBuilder sb = new StringBuilder("USERLIST:");
        boolean first = true ;
        for (ClientHandler c : clients){// 로그인한 사용자들의 ID를 쉼표로 구분하여 연결
            if(c.getUserId() != null){
                if(!first)  sb.append(",");
                sb.append(c.getUserId());
                first = false;
            }
        }
        String payload = sb.toString();
        for(ClientHandler c : clients)// 모든 클라이언트에게 업데이트된 사용자 목록 전송
            c.sendMessage(payload);

    }

    /**
     * 연결이 끊긴 클라이언트 제거 및 사용자 목록 업데이트
     * @param c 제거할 클라이언트 핸들러
     */
    public static void removeClient(ClientHandler c){
        clients.remove(c);
        broadcastUserList();// 사용자 목록 갱신

    }
}
