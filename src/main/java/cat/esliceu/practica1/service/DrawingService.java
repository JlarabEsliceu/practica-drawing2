package cat.esliceu.practica1.service;

import cat.esliceu.practica1.model.Draw;
import cat.esliceu.practica1.model.Version;
import cat.esliceu.practica1.repo.DrawRepo;
import cat.esliceu.practica1.repo.VersionRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
public class DrawingService {

    @Autowired
    DrawRepo drawRepo;

    @Autowired
    VersionRepo versionRepo;

    public Draw getDraw(int id){
        return drawRepo.findByDrawId(id);
    }

    public List<Draw> getDrawsByUser(String username){
        return drawRepo.findByUser(username);
    }

    public List<Draw> getAllDraws(){
        return drawRepo.findAll();
    }

    @Transactional
    public int saveDraw(int id, String name, String objects, int count, String username){
        Draw draw;

        if (name == null || name.isBlank()){
            name = "Dibuix_" + UUID.randomUUID().toString().substring(0,6);
        }
        if(id == 0) {
            draw = new Draw(name, username, objects, count);
            drawRepo.addDraw(draw);
        }
        else{
            draw = drawRepo.findByDrawId(id);
            if(draw == null || !draw.getOwner().equals(username)) {
                return 0;
            }
            updateDraw(draw, name, objects, count);
        }
        versionRepo.addVersion(new Version(draw.getId(),objects,count));
        return draw.getId();
    }

    public void deleteDraw(int id, String username){
        Draw draw = drawRepo.findByDrawId(id);
        if (draw != null && draw.getOwner().equals(username)){
            drawRepo.deleteDraw(id);
        }
    }

    private void updateDraw(Draw draw, String name, String objects, int count){
        draw.setName(name);
        draw.setUpdatedAt(LocalDateTime.now());
        draw.setObjectCount(count);
        draw.setObjects(objects);
        drawRepo.updateDraw(draw);
    }
}
