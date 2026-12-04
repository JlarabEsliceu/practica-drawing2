package cat.esliceu.practica1.repo;

import cat.esliceu.practica1.model.Version;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;


@Repository
public class VersionRepoImpl implements VersionRepo {

    @Autowired
    JdbcTemplate db;

    @Override
    public void addVersion(Version version){
        String sql = "INSERT INTO versions (drawing_id, objects, object_count, created_at) VALUES (?,?,?,?)";
        db.update(sql, version.getDrawingId(), version.getObjects(),version.getObjectCount(),version.getCreatedAt());
    }
}
