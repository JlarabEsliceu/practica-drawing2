package cat.esliceu.practica1.repo;

import cat.esliceu.practica1.model.Draw;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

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
        String sql = "INSERT INTO drawings (name, owner, is_public, trashed, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        db.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, draw.getName());
            ps.setString(2, draw.getOwner());
            ps.setBoolean(3, draw.isPublic());
            ps.setBoolean(4, draw.isTrashed());
            ps.setTimestamp(5, Timestamp.valueOf(draw.getCreatedAt()));
            ps.setTimestamp(6, Timestamp.valueOf(draw.getUpdatedAt()));
            return ps;
        }, keyHolder);
        draw.setId(keyHolder.getKey().intValue());
    }
    @Override
    public void deleteDraw(int id){
        db.update("DELETE FROM drawings WHERE id = ?",id);
    }

    @Override
    public void updateDraw(Draw draw){
        String sql = "UPDATE drawings SET name = ?, is_public = ?, trashed = ?, updated_at = ? WHERE id = ?";
        db.update(sql,draw.getName(),draw.isPublic(),draw.isTrashed(), draw.getUpdatedAt(),draw.getId());
    }

    @Override
    public List<Draw> findByUser(String user) {
        String sql = "SELECT d.*, v.objects, v.object_count FROM drawings d LEFT JOIN versions v ON v.id = (SELECT MAX(id) FROM  versions WHERE drawing_id = d.id) WHERE d.owner = ? AND d.trashed = FALSE";
        return db.query(sql, this::mapDraw, user);
    }

    // Dibuixos d'altres usuaris que són públics o que s'han compartit amb mi
    @Override
    public List<Draw> findShared(String user){
        String sql = "SELECT d.*, v.objects, v.object_count, s.permission FROM drawings d " +
                "LEFT JOIN versions v ON v.id = (SELECT MAX(id) FROM versions WHERE drawing_id = d.id) " +
                "LEFT JOIN shares s ON s.drawing_id = d.id AND s.username = ? " +
                "WHERE d.trashed = FALSE AND d.owner <> ? AND (d.is_public = TRUE OR s.username IS NOT NULL)";
        return db.query(sql, this::mapSharedDraw, user, user);
    }

    // Igual que mapDraw però guardant també el permís que tinc sobre el dibuix ('R', 'W' o null si és públic)
    private Draw mapSharedDraw(ResultSet rs, int i) throws SQLException {
        Draw draw = mapDraw(rs, i);
        draw.setPermis(rs.getString("permission"));
        return draw;
    }

    // Dibuixos de l'usuari que estan a la paperera
    @Override
    public List<Draw> findTrashed(String user){
        String sql = "SELECT d.*, v.objects, v.object_count FROM drawings d LEFT JOIN versions v ON v.id = (SELECT MAX(id) FROM versions WHERE drawing_id = d.id) WHERE d.owner = ? AND d.trashed = TRUE";
        return db.query(sql, this::mapDraw, user);
    }


}
