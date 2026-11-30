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
        Draw draw = new Draw(rs.getString("name"),rs.getString("owner"), null,0);

        draw.setId(rs.getInt("id"));
        draw.setPublic(rs.getBoolean("is_public"));
        draw.setTrashed(rs.getBoolean("trashed"));
        draw.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        draw.setUpdatedAt(rs.getTimestamp("update_at").toLocalDateTime());
        return draw;
    }

    @Override
    public Draw findByDrawId(int id){
        Draw draw = draws.get(id);
        if (draw == null) return null;
        return draw;
    }

    @Override
    public void addDraw(Draw draw){
        if (draw.getId() == 0){
            contador++;
            draw.setId(contador);
        }
        draws.put(draw.getId(),draw);
    }
    @Override
    public void deleteDraw(int id){
        draws.remove(id);
    }

    @Override
    public List<Draw> findByUser(String user) {
      List<Draw> drawsByUser = new ArrayList<>();
      for (Draw draw : draws.values()){
          if (draw.getOwner().equals(user)){
              drawsByUser.add(draw);
          }
      }
      return drawsByUser;
    }

    @Override
    public List<Draw> findAll(){
        List<Draw> allDraws = new ArrayList<>();
        allDraws.addAll(draws.values());
        return allDraws;
    }


}
