package client;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

public class ChatClientConnection {
    private Socket socket;// 서버와 실제 연결되는 소켓 객체
    private BufferedReader in;// 서버에서 들어오는 메시지를 읽는 입력 스트림
    private PrintWriter out;// 서버로 메시지를 보내는 출력 스트림 (auto-flush=true)
    private Thread readerThread;// 서버 메시지를 계속 수신하는 전용 스레드

    private final Consumer<String> onLineReceived;// 서버로부터 한 줄(line)을 받을 때 실행되는 콜백 함수 (UI로 전달)
    private final Runnable onDisconnected;// 연결 종료 시 실행되는 콜백 (예: LoginFrame 복귀)

    // 생성자: 콜백을 받아 저장
    // UI와 통신 로직을 분리하기 위한 구조
    public ChatClientConnection(Consumer<String> onLineReceived, Runnable onDisconnected) {
        this.onLineReceived = onLineReceived;
        this.onDisconnected = onDisconnected;
    }

    // 서버에 접속하는 함수
    // host: 서버 주소, port: 포트 번호
    public void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);// 서버에 TCP 연결 생성
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));// 서버 → 클라이언트 : UTF-8 읽기 스트림
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);// 클라이언트 → 서버 : UTF-8 쓰기 스트림 (즉시 flush)

        // 서버 메시지를 지속적으로 읽는 Reader Thread 생성
        readerThread = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {// 서버가 한 줄 보낼 때마다 읽기
                    onLineReceived.accept(line);// UI(ChatFrame)에 전달하여 화면 업데이트
                }
            } catch (IOException e) {
                // 읽는 중 오류 발생 (서버 종료 등)
            } finally {
                disconnectInternal();// 내부 리소스 정리
                onDisconnected.run();// UI에 "연결 끊김" 알림
            }
        }, "ChatClient-Reader");
        readerThread.setDaemon(true);// 백그라운드 스레드로 설정 (프로그램 종료 시 자동 종료)
        readerThread.start();// 메시지 수신 스레드 실행
    }

    // 내부적으로 스트림/소켓을 종료하는 함수
    private void disconnectInternal() {
        try { if (in != null) in.close(); } catch (IOException ignored) {}// 입력 스트림 종료
        try { if (out != null) out.close(); } catch (Exception ignored) {}// 출력 스트림 종료
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}// 소켓 종료
    }

    // 클라이언트 로그아웃 처리
    public void disconnect() {
        try {
            if (out != null) out.println("LOGOUT");// 서버에 LOGOUT 명령 전송
        } catch (Exception ignored) {}
        disconnectInternal();// 실제 연결 종료
    }

    // 현재 소켓이 정상적으로 연결되어 있는지 확인
    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    // 서버로 한 줄(line) 전송
    public void sendLine(String line) {

        if (out != null) out.println(line);// 서버에 문자열 전송
    }
}
