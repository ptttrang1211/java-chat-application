package DAO.Impl;

import DAO.UserDAO;
import Exception.DuplicateUserEx;
import Exception.LoginFailEx;
import common.DbConnectionDemo;
import model.User;
import util.HashUtil;
import util.SaltUtil;

import java.sql.*;
import java.util.Optional;

public class UserDAOImpl implements UserDAO {
    @Override
    public void initialize() {
        String sql = """
                IF OBJECT_ID('users', 'U') IS NULL
                CREATE TABLE users(
                    userId NVARCHAR(50) PRIMARY KEY,
                    passwordHash NVARCHAR(255) NOT NULL,
                    salt NVARCHAR(50) NOT NULL,
                    name NVARCHAR(100),
                    email NVARCHAR(100),
                    loggedIn INT DEFAULT 0,
                    lastLogin DATETIME
                )
                """;
        try (Connection c = DbConnectionDemo.getConnection();
             Statement st = c.createStatement()) {
            st.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public Optional<User> findById(String userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE userId = ?";
        try(Connection c = DbConnectionDemo.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setString(1, userId);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    User u = new User(
                            rs.getString("userId"),
                            rs.getString("passwordHash"),
                            rs.getString("salt"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getInt("loggedIn")==1,
                            rs.getString("lastLogin")
                    );
                    return Optional.of(u);
                }
            }catch (Exception ex){
                throw ex;
            }
        }catch (Exception e) {
            throw new SQLException(e);
        }
        return Optional.empty();
    }

    @Override
    public boolean isIdAvailable(String userId) throws SQLException {
        return findById(userId).isEmpty();
    }

    @Override
    public void register(String userId, String password, String name, String email) throws SQLException, DuplicateUserEx {
        //check duplicate
        if(findById(userId).isPresent()) throw new DuplicateUserEx("Duplicate id");

        String salt = SaltUtil.generateSalt();
        String hash = HashUtil.hash(password, salt);
        String sql = "INSERT INTO users(userId, passwordHash, salt, name, email, loggedIn) VALUES(?,?,?,?,?,0)";

        try(Connection c = DbConnectionDemo.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setString(1, userId);
            ps.setString(2, hash);
            ps.setString(3, salt);
            ps.setString(4, name);
            ps.setString(5, email);
            ps.executeUpdate();
        }catch (Exception e){
            throw new SQLException(e);
        }
    }

    /**
     * 로그인 처리
     * - 사용자 존재 확인
     * - 중복 로그인 방지
     * - 비밀번호 검증 (SHA-256 + Salt)
     * - 로그인 상태 업데이트
     *
     * @param userId 사용자 ID
     * @param password 평문 비밀번호
     * @throws SQLException 데이터베이스 오류
     * @throws LoginFailEx 로그인 실패 (사용자 없음, 중복 로그인, 비밀번호 불일치)
     */
    @Override
    public void login(String userId, String password) throws SQLException, LoginFailEx {
        Optional<User> opt = findById(userId);
        if(opt.isEmpty()) throw new LoginFailEx("User not found");

        User u = opt.get();
        // 이미 로그인 중인지 확인 (중복 로그인 방지)
        if(u.isLoggedIn()) {
            throw new LoginFailEx("User already logged in from another location");
        }
        // 비밀번호 검증: 입력받은 비밀번호를 동일한 salt로 해싱하여 비교
        String computed = HashUtil.hash(password, u.getSalt());
        if(!computed.equals(u.getPasswordHash())) throw new LoginFailEx("Invalid credentials");


        //로그인 상태 업데이트 및 마지막 로그인 시간 기록
        String sql = "UPDATE users SET loggedIn = 1, lastLogin = GETDATE() WHERE userId = ?";
        try (Connection c = DbConnectionDemo.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)){
            ps.setString(1, userId);
            ps.executeUpdate();
        }catch(Exception e){
            throw new SQLException(e);
        }
    }

    @Override
    public void logout(String userId) throws SQLException {
        String sql = "UPDATE users SET loggedIn = 0 WHERE userId = ?";
        try(Connection c = DbConnectionDemo.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setString(1, userId);
            ps.executeUpdate();
        }catch (Exception e){
            throw new SQLException(e);
        }
    }
}