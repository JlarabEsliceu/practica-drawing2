package cat.esliceu.practica1.repo;

import cat.esliceu.practica1.model.Draw;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class DrawRepoImpl implements DrawRepo{

    @Autowired
    JdbcTemplate db;


    private Draw mapDraw(ResultSet rs, int i) throws SQLException {
        Draw draw = new Draw(rs.getString("name"),rs.getString("owner"), rs.getString("objects"),rs.getInt("object_count"));

        draw.setId(rs.getInt("id"));
        draw.setPublic(rs.getBoolean("is_public"));
        draw.setTrashed(rs.getBoolean("trashed"));
        draw.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        draw.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return draw;
    }

    @Override
    public Draw findByDrawId(int id){
        String sql = "SELECT d.*, v.objects, v.object_count FROM drawings d LEFT JOIN versions v ON v.id = (SELECT MAX(id) FROM  versions WHERE drawing_id = d.id) WHERE d.id = ?";
        List<Draw> draws = db.query(sql, this::mapDraw, id);
        if(draws.isEmpty()) return null;
        return draws.get(0);
    }

    @Override
    public void addDraw(Draw draw){
        String sql = "INSERT INTO drawings"
    }
    @Override
    public void deleteDraw(int id){
        draws.remove(id);
    }

    @Override
    public List<Draw> findByUser(String user) {
        String sql = "SELECT d.*, v.objects, v.object_count FROM drawings d LEFT JOIN versions v ON v.id = (SELECT MAX(id) FROM  versions WHERE drawing_id = d.id) WHERE d.owner = ? AND d.trashed = FALSE";
        return db.query(sql, this::mapDraw, user);
    }

    @Override
    public List<Draw> findAll(){
        List<Draw> allDraws = new ArrayList<>();
        allDraws.addAll(draws.values());
        return allDraws;
    }


}
