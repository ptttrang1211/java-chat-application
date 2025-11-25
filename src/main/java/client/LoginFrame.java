package client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.StringTokenizer;

/**
 * LoginFrame - 로그인 화면을 제공하는 GUI 클래스
 * 사용자 인증 후 ChatFrame으로 전환
 */
public class LoginFrame extends JFrame {
    private JTextField userField = new JTextField(20);// 사용자 ID 입력 필드
    private JPasswordField passField = new JPasswordField(20);// 비밀번호 입력 필드 (암호화 표시)
    private JButton loginBtn = new JButton("Login");// 로그인 버튼
    private JButton registerBtn = new JButton("Register");// 회원가입 화면으로 이동하는 버튼

    private ChatClientConnection connection;// 서버와의 소켓 연결을 관리하는 객체
    private ChatFrame chatFrame;// 로그인 성공 시 표시될 채팅 화면

    /**
     * 생성자 - LoginFrame 초기화
     */
    public LoginFrame() {
        super("Login");// 창 제목 설정
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);// X 버튼 클릭 시 프로그램 종료
        setSize(360, 170);
        setLocationRelativeTo(null);// 화면 중앙에 배치
        buildUI();// UI 구성
    }

    /**
     * UI 레이아웃 구성
     * - 상단: ID/Password 입력 폼
     * - 하단: Login/Register 버튼
     */
    private void buildUI() {
        JPanel p = new JPanel(new BorderLayout(8,8));// 메인 패널 (상하 8px 간격)
        JPanel form = new JPanel(new GridLayout(2,2,6,6));// 입력 폼 패널 (2x2 그리드: Label + TextField)
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));// 내부 여백 10px
        form.add(new JLabel("User ID:"));
        form.add(userField);
        form.add(new JLabel("Password:"));
        form.add(passField);
        // 버튼 패널
        JPanel btns = new JPanel();
        btns.add(loginBtn);
        btns.add(registerBtn);
        // 메인 패널에 배치
        p.add(form, BorderLayout.CENTER);
        p.add(btns, BorderLayout.SOUTH);
        setContentPane(p);
        // 이벤트 핸들러 등록
        loginBtn.addActionListener(e -> doLogin());
        registerBtn.addActionListener(e -> openRegister());
    }

    /**
     * 회원가입 화면 열기
     */
    private void openRegister() {
        RegisterFrame rf = new RegisterFrame();
        rf.setVisible(true);
    }

    /**
     * 로그인 처리
     * 1. 입력값 검증
     * 2. 서버 연결 (최초 1회)
     * 3. LOGIN 명령 전송
     */
    private void doLogin() {
        // 입력값 가져오기
        String id = userField.getText().trim();
        String pw = new String(passField.getPassword());
        // 입력값 검증
        if (id.isEmpty() || pw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter user and password", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 서버 연결 초기화 (최초 1회 또는 연결이 끊긴 경우)
        if (connection == null || !connection.isConnected()) {
            try {
                String[] hostPort = readServerInfo();// serverInfo.dat에서 서버 정보 읽기
                // ChatClientConnection 생성: 콜백 함수 전달
                connection = new ChatClientConnection(this::onServerLine, this::onDisconnected);
                connection.connect(hostPort[0], Integer.parseInt(hostPort[1]));
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Cannot connect to server: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        // LOGIN 명령 전송 (형식: LOGIN:userId:password)
        connection.sendLine("LOGIN:" + id + ":" + pw);
        // 서버 응답 대기 (비동기 처리 - onServerLine에서 LOGIN_OK 처리)
        loginBtn.setEnabled(false);
    }

    /**
     * 서버 연결 종료 시 처리
     * - 채팅 화면이 열리기 전에 연결이 끊긴 경우에만 경고 표시
     */
    private void onDisconnected() {
        SwingUtilities.invokeLater(() -> {
            // 채팅 화면이 아직 열리지 않은 경우에만 경고 (비정상 종료)
            if (chatFrame == null) {
                JOptionPane.showMessageDialog(this,
                        "Disconnected from server",
                        "Connection Lost",
                        JOptionPane.WARNING_MESSAGE);
            }
            loginBtn.setEnabled(true);// 로그인 버튼 재활성화
            this.setVisible(true);// 로그인 화면 다시 표시
        });
    }

    /**
     * 서버로부터 메시지 수신 시 처리
     * - LOGIN_OK: 채팅 화면 오픈
     * - LOGIN_FAIL: 오류 메시지 표시
     * @param line 서버에서 받은 한 줄의 메시지
     */
    private void onServerLine(String line) {
        System.out.println("LoginFrame received: " + line);
        // Reader Thread에서 호출되므로 EDT(Event Dispatch Thread)로 전환
        SwingUtilities.invokeLater(() -> {
            if (line.startsWith("LOGIN_OK")) {
                // 로그인 성공 - 채팅 화면 열기
                String id = userField.getText().trim();
                chatFrame = new ChatFrame(connection, id);
                chatFrame.setVisible(true);
                this.setVisible(false);// 로그인 화면 숨기기
            } else if (line.startsWith("LOGIN_FAIL")) {
                // 로그인 실패 - 오류 메시지 표시
                JOptionPane.showMessageDialog(this, "Login failed: " + line, "Login", JOptionPane.ERROR_MESSAGE);
                loginBtn.setEnabled(true);// 로그인 버튼 재활성화
            } else {
                // Unexpected messages prior to chat: ignore or show
                if (chatFrame != null) {
                    chatFrame.receiveServerLine(line);
                }
            }
        });
    }

    /**
     * serverinfo.dat 파일에서 서버 정보 읽기
     * 파일 형식: host:port (예: 127.0.0.1:12345)
     * 파일이 없거나 읽기 실패 시 기본값 사용
     * @return [0]=host, [1]=port
     */
    private String[] readServerInfo() {
        String host ="127.0.0.1";
        int port = 12345;
        File cfg = new File("src/main/resources/serverInfo.dat");
        if (cfg.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(cfg))) {
                String s = br.readLine();
                if (s != null && s.contains(":")) {
                    String[] p = s.trim().split(":");
                    host = p[0];
                    port = Integer.parseInt(p[1]);
                }
            } catch (Exception ignored) {
                // 파일 읽기 실패 시 기본값 사용
            }
        }
        return new String[]{host, String.valueOf(port)};
    }

    /**
     * 프로그램 시작점
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame lf = new LoginFrame();
            lf.setVisible(true);
        });
    }
}
