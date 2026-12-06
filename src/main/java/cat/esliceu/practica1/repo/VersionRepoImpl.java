package cat.esliceu.practica1.repo;

import cat.esliceu.practica1.model.Version;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;


@Repository
public class VersionRepoImpl implements VersionRepo {

    @Autowired
    JdbcTemplate db;

    private Version mapVersion(ResultSet rs, int i) throws SQLException {
        Version version = new Version(rs.getInt("drawing_id"), rs.getString("objects"), rs.getInt("object_count"));
        version.setId(rs.getInt("id"));
        version.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return version;
    }

    @Override
    public void addVersion(Version version){
        String sql = "INSERT INTO versions (drawing_id, objects, object_count, created_at) VALUES (?,?,?,?)";
        db.update(sql, version.getDrawingId(), version.getObjects(),version.getObjectCount(),version.getCreatedAt());
    }

    @Override
    public List<Version> findByDrawing(int drawingId){
        String sql = "SELECT * FROM versions WHERE drawing_id = ? ORDER BY id DESC";
        return db.query(sql, this::mapVersion, drawingId);
    }

    @Override
    public Version findById(int id){
        List<Version> versions = db.query("SELECT * FROM versions WHERE id = ?", this::mapVersion, id);
        if (versions.isEmpty()) return null;
        return versions.get(0);
    }
}
