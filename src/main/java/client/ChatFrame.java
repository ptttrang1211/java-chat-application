package client;

import javax.swing.*;
import java.awt.*;

/**
 * ChatFrame - 메인 채팅 화면을 제공하는 GUI 클래스
 * 기능:
 * - 브로드캐스트 메시지 송수신
 * - Whisper (귓속말) 기능
 * - 온라인 사용자 목록 표시
 * - 로그아웃
 */
public class ChatFrame extends JFrame {
    private final ChatClientConnection connection;// 서버 연결 객체
    private final String myId;// 현재 로그인한 사용자 ID

    private JTextArea messageArea = new JTextArea();// 채팅 메시지 표시 영역 (읽기 전용)
    private JTextField inputField = new JTextField(40);// 메시지 입력 필드
    private JButton sendBtn = new JButton("Send");// 전송 버튼
    private JButton logoutBtn = new JButton("Logout");// 로그아웃 버튼
    private DefaultListModel<String> listModel = new DefaultListModel<>();// 사용자 목록 모델
    private JList<String> userList = new JList<>(listModel);// 온라인 사용자 목록 표시
    private JCheckBox whisperCheck = new JCheckBox("Whisper");// Whisper 모드 체크박스

    /**
     * 생성자 - ChatFrame 초기화
     * @param connection 서버 연결 객체
     * @param myId 현재 사용자 ID
     */
    public ChatFrame(ChatClientConnection connection, String myId) {
        super("Chat - " + myId);// 창 제목에 사용자 ID 표시
        this.connection = connection;
        this.myId = myId;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);// X 버튼 클릭 시 프로그램 종료
        setSize(800, 500);// 창 크기
        setLocationRelativeTo(null);// 화면 중앙 배치
        buildUI();
        hookupConnection();// 연결 설정
    }

    /**
     * UI 레이아웃 구성
     * - 중앙: 메시지 표시 영역 (스크롤 가능)
     * - 오른쪽: 온라인 사용자 목록
     * - 하단: Whisper 체크박스 + 입력 필드 + 버튼들
     */
    private void buildUI() {
        // 메시지 표시 영역 (읽기 전용, 스크롤 가능)
        messageArea.setEditable(false);
        JScrollPane msgScroll = new JScrollPane(messageArea);
        // 오른쪽 패널: 온라인 사용자 목록
        JPanel right = new JPanel(new BorderLayout(6,6));
        right.setPreferredSize(new Dimension(180, 0));// 고정 너비 180px
        right.setBorder(BorderFactory.createTitledBorder("Online"));// 테두리 + 제목
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);// 한 명만 선택 가능
        right.add(new JScrollPane(userList), BorderLayout.CENTER);

        // 하단 패널: 입력 영역
        JPanel bottom = new JPanel();
        bottom.add(whisperCheck);
        bottom.add(inputField);
        bottom.add(sendBtn);
        bottom.add(logoutBtn);

        // 메인 레이아웃
        add(msgScroll, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        // 이벤트 핸들러 등록
        sendBtn.addActionListener(e -> sendMessage());// Send 버튼 클릭
        inputField.addActionListener(e -> sendMessage());// Enter 키 입력
        logoutBtn.addActionListener(e -> doLogout());// Logout 버튼 클릭
    }

    /**
     * 연결 설정 (현재는 빈 메서드)
     * 연결은 LoginFrame에서 이미 설정되었으므로 추가 작업 불필요
     */
    private void hookupConnection() {
        // Connection은 LoginFrame에서 이미 초기화됨
        // 서버 메시지는 onServerLine 콜백으로 전달됨
    }

    /**
     * 서버로부터 메시지 수신 시 처리
     * LoginFrame의 onServerLine 콜백에서 호출됨
     * @param line 서버에서 받은 메시지
     */
    public void receiveServerLine(String line) {
        if (line == null) return;
        // 메시지 타입별 처리
        if (line.startsWith("USERLIST:")) {
            // 온라인 사용자 목록 업데이트
            String list = line.substring("USERLIST:".length());
            SwingUtilities.invokeLater(() -> updateUserList(list));
        } else if (line.startsWith("MESSAGE")) {
            // 브로드캐스트 메시지 (형식: MESSAGE:fromUser:content)
            String payload = line.substring(8);// "MESSAGE:" 제거
            append(payload);
        } else if (line.startsWith("WHISPER_FROM:") || line.startsWith("WHISPERFROM:") || line.startsWith("WHISPER_FROM")) {
            // Whisper 메시지 수신 (다양한 형식 허용)
            String payload = line.substring("WHISPER_FROM:".length());
            append("[Whisper] " + payload);
        } else {
            // 기타 메시지 (예: 직접 "alice: hi" 형식)
            append(line);
        }
    }

    /**
     * 온라인 사용자 목록 업데이트
     * @param csv 쉼표로 구분된 사용자 ID 목록 (예: "alice,bob,charlie")
     */
    private void updateUserList(String csv) {
        listModel.clear();// 기존 목록 삭제
        if (csv == null || csv.isEmpty()) return;
        // 쉼표로 분리하여 목록에 추가
        String[] users = csv.split(",");
        for (String u : users) {
            if (!u.trim().isEmpty()) listModel.addElement(u.trim());
        }
    }

    /**
     * 메시지 영역에 텍스트 추가
     * EDT(Event Dispatch Thread)에서 안전하게 실행
     * @param s 추가할 메시지
     */
    private void append(String s) {
        SwingUtilities.invokeLater(() -> {
            messageArea.append(s + "\n");
            // 자동 스크롤 (가장 최근 메시지로 이동)
            messageArea.setCaretPosition(messageArea.getDocument().getLength());
        });
    }

    /**
     * 메시지 전송 처리
     * 1. Whisper 체크박스 확인
     * 2-1. Whisper 모드: 선택된 사용자에게만 전송
     * 2-2. 일반 모드: 브로드캐스트 또는 태그 형식 Whisper
     */
    private void sendMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;// 빈 메시지 무시

        if (whisperCheck.isSelected()) {
            // Whisper 모드: 체크박스 + 사용자 선택 방식
            String target = userList.getSelectedValue();
            // 타겟 검증 (선택 안 함 또는 자기 자신 선택)
            if (target == null || target.equals(myId)) {
                JOptionPane.showMessageDialog(this, "Select a target user for whisper (cannot whisper to yourself).");
                return;
            }
            // WHISPER 명령 전송 (형식: WHISPER:targetId:message)
            connection.sendLine("WHISPER:" + target + ":" + text);
            append("(Whisper to " + target + "): " + text);
        } else {
            // 일반 모드: 브로드캐스트 또는 태그 형식 Whisper
            // 태그 형식 확인: <userId/> message
            if (text.startsWith("<") && text.contains("/>")) {
                int end = text.indexOf("/>");
                String target = text.substring(1, end).trim();// <와 /> 사이의 userId 추출
                String msg = text.substring(end + 2).trim();// /> 이후의 메시지
                // 태그 형식 Whisper 전송
                connection.sendLine("WHISPER:" + target + ":" + msg);

                append("(Whisper to " + target + "): " + msg);
            } else {
                // 일반 브로드캐스트 메시지 (형식: SEND:message)
                connection.sendLine("SEND:" + text);
            }
        }

        inputField.setText("");
    }

    /**
     * 로그아웃 처리
     * 1. 확인 다이얼로그 표시
     * 2. Yes 선택 시:
     *    - LOGOUT 명령 전송
     *    - 연결 종료
     *    - 채팅 창 닫기
     *    - LoginFrame 다시 열기
     */
    private void doLogout() {
        // 확인 다이얼로그
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            connection.sendLine("LOGOUT");
            connection.disconnect();// 연결 종료
            this.dispose();// 채팅 창 닫기
            // LoginFrame 다시 열기
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }
}
