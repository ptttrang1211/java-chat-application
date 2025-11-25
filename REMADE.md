# Chat Chat! & Whisper

## 📋 프로젝트 개요

Java Socket Programming을 이용한 멀티유저 채팅 애플리케이션입니다.
클라이언트-서버 구조를 기반으로 여러 사용자가 동시에 접속하여 실시간으로
메시지를 주고받을 수 있으며, 특정 사용자에게만 귓속말(Whisper)을 보낼 수 있는 기능을 제공합니다.

## ✨ 주요 기능

### 1. 회원 관리
- ✅ **회원가입 (REGISTER)**: userId, password, name, email
- ✅ **ID 중복 확인 (CHECK_ID)**: 가입 전 사용 가능 여부 확인
- ✅ **로그인/로그아웃**: SHA-256 + Salt 기반 보안 인증
- ✅ **중복 로그인 방지**: 동일 계정 동시 접속 차단

### 2. 채팅 기능
- 💬 **브로드캐스트**: 모든 접속자에게 메시지 전송
- 🔒 **귓속말 (Whisper)**:
    - 방법 1: GUI 체크박스 + 사용자 선택
    - 방법 2: 태그 형식 `<userId/> message`
- 👥 **온라인 사용자 목록**: 실시간 업데이트

### 3. 보안
- 🔐 SHA-256 해시 + 랜덤 솔트
- 🛡️ SQL Injection 방어 (PreparedStatement)
- 🚫 중복 로그인 차단

## 🛠️ 기술 스택

- **언어**: Java 17
- **데이터베이스**: Microsoft SQL Server
- **빌드 도구**: Maven
- **GUI**: Java Swing
- **네트워크**: Java Socket (TCP)
- **보안**: SHA-256, SecureRandom

## 📦 시스템 요구사항

- Java Development Kit (JDK) 17 이상
- Microsoft SQL Server
- Maven 3.6 이상
- Windows/Linux/macOS

## 🚀 설치 및 실행

### 1. 프로젝트 클론
```bash
git clone https://github.com/ptttrang1211/java-chat-application.git
cd java-chat-application
```

### 2. 데이터베이스 설정

#### SQL Server 설정
```sql
-- 데이터베이스 생성
CREATE DATABASE ChatJdbc;
```

#### jdbc.properties 파일 수정
```properties
jdbc.url=jdbc:sqlserver://localhost:1433;databaseName=ChatJdbc;encrypt=true;trustServerCertificate=true
jdbc.username=sa
jdbc.password=YourPassword
```

**⚠️ 주의**: `jdbc.password`를 본인의 SQL Server 비밀번호로 변경하세요.

### 3. Maven 빌드
```bash
mvn clean install
```

### 4. 서버 실행
```bash
# serverInfo.dat에 설정된 포트로 실행 (현재: 7777)
java -cp target/ChatChat_Whisper-1.0-SNAPSHOT.jar server.ChatServer

# 또는 명령줄에서 직접 포트 지정
java -cp target/ChatChat_Whisper-1.0-SNAPSHOT.jar server.ChatServer 8888
```

**서버 설정 파일** (`src/main/resources/serverInfo.dat`):
```
127.0.0.1:7777
```

**참고**:
- 서버는 먼저 `serverInfo.dat` 파일에서 포트를 읽습니다
- 파일이 없거나 읽을 수 없으면 기본 포트 12345를 사용합니다
- 명령줄 인자로 포트를 지정하면 해당 포트가 우선 적용됩니다

### 5. 클라이언트 실행

#### IDE에서 실행 (권장)
1. IntelliJ IDEA 또는 Eclipse에서 프로젝트 열기
2. `client/LoginFrame.java` 실행
3. 회원가입 또는 로그인

#### 명령어로 실행
```bash
java -cp target/ChatChat_Whisper-1.0-SNAPSHOT.jar client.LoginFrame
```

## 📖 사용 가이드

### 회원가입
1. LoginFrame에서 **"Register"** 버튼 클릭
2. 필수 정보 입력:
    - User ID (고유)
    - Password
    - Name
    - Email
3. **"Check ID"** 버튼으로 중복 확인
4. **"Register"** 버튼으로 가입 완료

### 로그인
1. User ID와 Password 입력
2. **"Login"** 버튼 클릭
3. 성공 시 ChatFrame 오픈

### 채팅
#### 일반 메시지 (브로드캐스트)
```
hello everyone!
```
→ 모든 사용자에게 전송

#### 귓속말 방법 1: GUI
1. **"Whisper"** 체크박스 선택
2. Online 목록에서 대상 사용자 선택
3. 메시지 입력 후 **"Send"**

#### 귓속말 방법 2: 태그
```
<trang1/> 안녕하세요 비밀 메시지입니다
```
→ trang1에게만 전송

### 로그아웃
1. **"Logout"** 버튼 클릭
2. 확인 다이얼로그에서 **"Yes"** 선택

## 🗂️ 프로젝트 구조
```
ChatChat_Whisper/
├── src/main/java/
│   ├── server/
│   │   ├── ChatServer.java          # 메인 서버
│   │   └── ClientHandler.java       # 클라이언트 핸들러 (Thread)
│   ├── client/
│   │   ├── LoginFrame.java          # 로그인 UI
│   │   ├── RegisterFrame.java       # 회원가입 UI
│   │   ├── ChatFrame.java           # 채팅 UI
│   │   └── ChatClientConnection.java # 서버 연결 관리
│   ├── DAO/
│   │   ├── UserDAO.java             # DAO 인터페이스
│   │   └── Impl/
│   │       └── UserDAOImpl.java     # DAO 구현
│   ├── model/
│   │   └── User.java                # 사용자 모델
│   ├── common/
│   │   ├── Protocol.java            # 프로토콜 상수
│   │   └── DbConnectionDemo.java    # DB 연결
│   ├── util/
│   │   ├── HashUtil.java            # SHA-256 해싱
│   │   └── SaltUtil.java            # 솔트 생성
│   └── Exception/
│       ├── DuplicateUserEx.java     # 중복 사용자 예외
│       └── LoginFailEx.java         # 로그인 실패 예외
├── src/main/resources/
│   ├── jdbc.properties              # DB 설정
│   └── serverInfo.dat               # 서버 주소/포트
├── pom.xml
└── README.md
```

## 🔌 프로토콜 명세

### Client → Server

| Command | Format | Description |
|---------|--------|-------------|
| CHECK_ID | `CHECK_ID:userId` | ID 사용 가능 여부 확인 |
| REGISTER | `REGISTER:userId:password:name:email` | 회원가입 |
| LOGIN | `LOGIN:userId:password` | 로그인 |
| SEND | `SEND:message` | 브로드캐스트 메시지 |
| SEND (tag) | `SEND:<userId/>message` | 태그 형식 귓속말 |
| WHISPER | `WHISPER:targetId:message` | 직접 귓속말 |
| LOGOUT | `LOGOUT` | 로그아웃 |

### Server → Client

| Response | Format | Description |
|----------|--------|-------------|
| ID_AVAILABLE | `ID_AVAILABLE` | ID 사용 가능 |
| ID_TAKEN | `ID_TAKEN` | ID 이미 존재 |
| REGISTER_OK | `REGISTER_OK` | 회원가입 성공 |
| REGISTER_FAIL | `REGISTER_FAIL:reason` | 회원가입 실패 |
| LOGIN_OK | `LOGIN_OK` | 로그인 성공 |
| LOGIN_FAIL | `LOGIN_FAIL:reason` | 로그인 실패 |
| MESSAGE | `MESSAGE:fromUser:content` | 브로드캐스트 메시지 |
| USERLIST | `USERLIST:user1,user2,...` | 온라인 사용자 목록 |
| WHISPER_FROM | `WHISPER_FROM:fromUser:content` | 귓속말 수신 |
| WHISPER_OK | `WHISPER_OK` | 귓속말 전송 성공 |
| WHISPER_FAIL | `WHISPER_FAIL:reason` | 귓속말 실패 |
| LOGOUT_OK | `LOGOUT_OK` | 로그아웃 성공 |
| ERROR | `ERROR:message` | 오류 메시지 |

## 🗄️ 데이터베이스 스키마

### users 테이블
```sql
CREATE TABLE users (
    userId VARCHAR(50) PRIMARY KEY,
    passwordHash VARCHAR(255) NOT NULL,
    salt VARCHAR(255) NOT NULL,
    name NVARCHAR(100),
    email NVARCHAR(100),
    loggedIn BIT DEFAULT 0,
    lastLogin DATETIME
);
```

## 🧪 테스트 결과

### ✅ Test Case 1: CHECK_ID
- 사용 가능한 ID: 초록색 메시지 표시
- 이미 존재하는 ID: 빨간색 메시지 표시

### ✅ Test Case 2: 회원가입 및 로그인
- 회원가입 성공 → 데이터베이스 저장 확인
- 로그인 성공 → ChatFrame 오픈

### ✅ Test Case 3: 중복 로그인 방지
- 동일 계정 재로그인 시도 → 오류 메시지 표시

### ✅ Test Case 4: 브로드캐스트 채팅
- 3명의 사용자 → 모두 메시지 수신 확인

### ✅ Test Case 5: Whisper (체크박스)
- 송신자: WHISPER_OK 표시
- 수신자: [Whisper] 메시지 수신
- 다른 사용자: 메시지 표시 안 됨

### ✅ Test Case 6: Whisper (태그)
- `<userId/>` 형식 → 정상 귓속말 전송

### ✅ Test Case 7: Logout
- 확인 다이얼로그 → LoginFrame 재표시
- 데이터베이스: loggedIn = 0 업데이트

## 🔒 보안 기능

### 비밀번호 보안
1. **Salt 생성**: 16바이트 랜덤 솔트
2. **해싱**: SHA-256(salt + password)
3. **저장**: Hash와 Salt를 Base64로 인코딩하여 DB 저장
4. **검증**: 로그인 시 동일 Salt로 해싱하여 비교

### SQL Injection 방어
- 모든 쿼리에 PreparedStatement 사용
- 사용자 입력을 직접 SQL에 삽입하지 않음

### 중복 로그인 방지
- `loggedIn` 플래그로 접속 상태 관리
- 이미 로그인된 계정 재접속 차단

## 🚧 알려진 제한사항

1. **Connection Pool 미사용**
    - 매 DB 요청마다 새 Connection 생성/종료
    - 다수 동시 접속 시 성능 저하 가능

2. **채팅방 기능 없음**
    - 모든 사용자가 하나의 전역 채팅방에 접속
    - 다중 채팅방 생성/관리 기능 없음

3. **채팅 로그 미저장**
    - 메시지 기록이 DB에 저장되지 않음
    - 대화 내역 조회 불가

## 🔮 향후 개선 방향

- [ ] HikariCP 등 Connection Pool 도입
- [ ] 다중 채팅방 기능 추가
- [ ] 메시지 로깅 및 대화 내역 조회
- [ ] 파일 전송 기능
- [ ] 이모티콘 지원
- [ ] 알림 기능 (새 메시지, 멘션)

## 👥 개발자

- **이름**: [PHAM THI THU TRANG]
- **학교**: [Gachon University]
- **과목**: Computer Networking
- **과제**: Program Assignment #2
