package cz.rest.dao.csv;

import cz.rest.dao.UserDao;
import cz.rest.model.User;

public class CsvUserDao implements UserDao {
    private final CsvStore store;

    public CsvUserDao(CsvStore store) { this.store = store; }

    @Override
    public User findByLogin(String username, String password) {
        for (String[] row : store.read("app_user")) {
            if (row[1].equals(username) && row[2].equals(password)) {
                return new User(Integer.parseInt(row[0]), row[1], row[3]);
            }
        }
        return null;
    }
}
