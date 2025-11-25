package client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;

/**
 * RegisterFrame - 회원가입 화면을 제공하는 GUI 클래스
 * CHECK_ID 기능으로 ID 중복 확인 가능
 */
public class RegisterFrame extends JFrame {
    private JTextField userField = new JTextField(20);// 사용자 ID 입력
    private JPasswordField passField = new JPasswordField(20);// 비밀번호 입력
    private JTextField nameField = new JTextField(20);// 이름 입력
    private JTextField emailField = new JTextField(20);// 이메일 입력
    private JButton registerBtn = new JButton("Register");// 회원가입 버튼
    private JButton cancelBtn = new JButton("Cancel");// 취소 버튼
    private JButton checkIdBtn = new JButton("Check ID");// ID 중복 확인 버튼
    private JLabel statusLabel = new JLabel(" ");// 상태 메시지 표시 (사용 가능 / 이미 존재)

    /**
     * 생성자 - RegisterFrame 초기화
     */
    public RegisterFrame() {
        super("Register");// 창 제목
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);// X 버튼 클릭 시 이 창만 닫기
        setSize(420, 230);// 창 크기
        setLocationRelativeTo(null);// 화면 중앙 배치
        buildUI();// UI 구성
    }

    /**
     * UI 레이아웃 구성
     * 5행 2열 그리드: User ID, Password, Name, Email, Status
     */
    private void buildUI() {
        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Row 1: User ID + Check ID 버튼
        // BorderLayout을 사용하여 TextField와 버튼을 한 줄에 배치
        JPanel userIdPanel = new JPanel(new BorderLayout(5, 0));
        userIdPanel.add(userField, BorderLayout.CENTER);// ID 입력 필드
        userIdPanel.add(checkIdBtn, BorderLayout.EAST);// Check ID 버튼

        form.add(new JLabel("User ID:"));
        form.add(userIdPanel);
        // Row 2: Password
        form.add(new JLabel("Password:"));
        form.add(passField);
        // Row 3: Name
        form.add(new JLabel("Name:"));
        form.add(nameField);
        // Row 4: Email
        form.add(new JLabel("Email:"));
        form.add(emailField);
        // Row 5: Status
        form.add(new JLabel("Status:"));
        form.add(statusLabel);

        //button panel
        JPanel btns = new JPanel();
        btns.add(registerBtn);
        btns.add(cancelBtn);

        // 메인 레이아웃
        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);

        // 이벤트 핸들러 등록
        checkIdBtn.addActionListener(e -> checkId());// ID 중복 확인
        registerBtn.addActionListener(e -> doRegister()); // 회원가입
        cancelBtn.addActionListener(e -> dispose());// 창 닫기
    }

    /**
     * ID 중복 확인 처리
     * 1. 서버에 일시적 연결 생성
     * 2. CHECK_ID 명령 전송
     * 3. 응답에 따라 상태 메시지 표시
     */
    private void checkId() {
        String id = userField.getText().trim();
        // 입력값 검증
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter User ID first");
            return;
        }
        // 서버 정보 읽기
        String[] hostPort = readServerInfo();
        // 일시적 소켓 연결 생성 (try-with-resources로 자동 닫기)
        try (Socket s = new Socket(hostPort[0], Integer.parseInt(hostPort[1]));
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), "UTF-8"), true)) {

            s.setSoTimeout(3000);// 3초 타임아웃 설정
            in.readLine(); // welcome 메시지 읽기 (서버가 처음 보내는 인사말)
            // CHECK_ID 명령 전송 (형식: CHECK_ID:userId)
            out.println("CHECK_ID:" + id);

            // 서버 응답 읽기
            String response = in.readLine();
            System.out.println(" " + response);

            // 응답에 따라 상태 메시지 표시
            if (response != null && response.startsWith("ID_AVAILABLE")) {
                statusLabel.setText("사용 가능한 ID입니다 ");
                statusLabel.setForeground(Color.GREEN);// 녹색으로 표시
            } else {
                statusLabel.setText("이미 존재하는 ID입니다. 다시 입력해주세요.");
                statusLabel.setForeground(Color.RED);// 빨간색으로 표시
            }
        } catch (Exception e) {
            // 네트워크 오류 또는 서버 연결 실패
            statusLabel.setText("Error: " + e.getMessage());
            statusLabel.setForeground(Color.RED);
        }
    }

    /**
     * 회원가입 처리
     * 1. 입력값 검증
     * 2. REGISTER 명령 전송
     * 3. 성공 시 창 닫기, 실패 시 오류 표시
     */
    private void doRegister() {
        // 입력값 가져오기
        String id = userField.getText().trim();
        String pw = new String(passField.getPassword());
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();

        // 필수 필드 검증 (ID, Password)
        if (id.isEmpty() || pw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "User ID and password required", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // 서버 정보 읽기
        String[] hostPort = readServerInfo();
        // 일시적 소켓 연결 생성
        try (java.net.Socket s = new java.net.Socket(hostPort[0], Integer.parseInt(hostPort[1]));
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), "UTF-8"), true)) {

            s.setSoTimeout(3000);
            in.readLine(); // read welcome message

            // REGISTER 명령 전송 (형식: REGISTER:userId:password:name:email)
            out.println("REGISTER:" + id + ":" + pw + ":" + name + ":" + email);

            // 서버 응답 읽기
            String response = in.readLine();
            System.out.println( response);

            // 응답 처리
            if (response != null && response.startsWith("REGISTER_OK")) {
                // 회원가입 성공
                JOptionPane.showMessageDialog(this, "Register OK. You may login now.");
                dispose();
            } else {
                // 회원가입 실패
                JOptionPane.showMessageDialog(this, "Register failed: " + response, "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            // 네트워크 오류
            JOptionPane.showMessageDialog(this, "Cannot register: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * connectTemp는 사용되지 않음 (간단한 소켓 연결 방식 사용)
     * ChatClientConnection 대신 직접 Socket을 사용하여 일회성 요청 처리
     */
    private ChatClientConnection connectTemp(String host, int port) throws Exception {
        ChatClientConnection c = new ChatClientConnection(line -> {
        }, () -> {
        });
        c.connect(host, port);
        return c;
    }

    /**
     * serverinfo.dat 파일에서 서버 정보 읽기
     * @return [0]=host, [1]=port
     */

    private String[] readServerInfo() {
        String host = "127.0.0.1";// 기본 호스트
        int port = 12345;// 기본 포트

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
            }
        }

        return new String[]{host, String.valueOf(port)};
    }
}
