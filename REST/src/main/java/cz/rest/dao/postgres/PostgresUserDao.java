package cz.rest.dao.postgres;

import cz.rest.dao.UserDao;

import cz.rest.model.User;
import org.springframework.jdbc.core.simple.JdbcClient;

public class PostgresUserDao implements UserDao {
    private final JdbcClient db;

    public PostgresUserDao(JdbcClient db) {
        this.db = db;
    }

    public User findByLogin(String username, String password) {
        return db.sql("""
                SELECT id, username, role
                FROM app_user
                WHERE username = ? AND password = ?
                """)
                .param(username)
                .param(password)
                .query(User.class)
                .optional()
                .orElse(null);
    }
}
