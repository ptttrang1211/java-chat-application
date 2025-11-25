package DAO;

import Exception.DuplicateUserEx;
import Exception.LoginFailEx;
import model.User;

import java.sql.SQLException;
import java.util.Optional;

public interface UserDAO {
    void initialize ();
    Optional<User> findById(String userId) throws SQLException;
    boolean isIdAvailable(String userId) throws SQLException;
    void register(String userId, String password, String name, String email) throws SQLException, DuplicateUserEx;
    void login(String userId, String password) throws SQLException, LoginFailEx;
    void logout (String userId) throws SQLException;

}
