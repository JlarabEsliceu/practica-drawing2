package cat.esliceu.practica1.repo;

import cat.esliceu.practica1.model.Share;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class ShareRepoImpl implements ShareRepo {

    @Autowired
    JdbcTemplate db;

    private Share mapShare(ResultSet rs, int i) throws SQLException {
        return new Share(rs.getInt("drawing_id"), rs.getString("username"), rs.getString("permission"));
    }

    @Override
    public String findPermission(int drawingId, String username){
        List<Share> shares = db.query("SELECT * FROM shares WHERE drawing_id = ? AND username = ?", this::mapShare, drawingId, username);
        if (shares.isEmpty()) return null;
        return shares.get(0).getPermission();
    }

    @Override
    public List<Share> findByDrawing(int drawingId){
        return db.query("SELECT * FROM shares WHERE drawing_id = ?", this::mapShare, drawingId);
    }

    @Override
    public void addShare(Share share){
        // si ja estava compartit amb aquest usuari, només canviam el permís
        String sql = "INSERT INTO shares (drawing_id, username, permission) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE permission = ?";
        db.update(sql, share.getDrawingId(), share.getUsername(), share.getPermission(), share.getPermission());
    }

    @Override
    public void deleteShare(int drawingId, String username){
        db.update("DELETE FROM shares WHERE drawing_id = ? AND username = ?", drawingId, username);
    }
}
