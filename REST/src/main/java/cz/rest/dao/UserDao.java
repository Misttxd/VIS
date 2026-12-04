package cz.rest.dao;

import cz.rest.model.User;

public interface UserDao {
    User findByLogin(String username, String password);
}
