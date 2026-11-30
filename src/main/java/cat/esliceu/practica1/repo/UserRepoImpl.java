package cat.esliceu.practica1.repo;


import cat.esliceu.practica1.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class UserRepoImpl implements UserRepo {

    @Autowired
    JdbcTemplate db;


    @Override
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        List<User> users = db.query(sql, this::mapUser, username);

        if(users.isEmpty()) return null;
        return users.get(0);
    }

    private User mapUser(ResultSet rs, int i) throws SQLException {
        String name = rs.getString("name");
        String username = rs.getString("username");
        String password = rs.getString("password");
        return new User(name,username,password);

    }

    @Override
    public void addUser(User user){
        String sql = "INSERT INTO users (username, name, password) VALUES (?, ?, ?)";
        db.update(sql, user.getUsername(), user.getName(), user.getPassword());
    }
}
