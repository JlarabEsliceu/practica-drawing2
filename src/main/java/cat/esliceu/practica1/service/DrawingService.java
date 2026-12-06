package cat.esliceu.practica1.service;

import cat.esliceu.practica1.model.Draw;
import cat.esliceu.practica1.model.Share;
import cat.esliceu.practica1.model.Version;
import cat.esliceu.practica1.repo.DrawRepo;
import cat.esliceu.practica1.repo.ShareRepo;
import cat.esliceu.practica1.repo.UserRepo;
import cat.esliceu.practica1.repo.VersionRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DrawingService {

    @Autowired
    DrawRepo drawRepo;

    @Autowired
    VersionRepo versionRepo;

    @Autowired
    ShareRepo shareRepo;

    @Autowired
    UserRepo userRepo;

    public Draw getDraw(int id){
        return drawRepo.findByDrawId(id);
    }

    public List<Draw> getDrawsByUser(String username){
        return drawRepo.findByUser(username);
    }

    public List<Draw> getSharedDraws(String username){
        return drawRepo.findShared(username);
    }

    public List<Draw> getTrashedDraws(String username){
        return drawRepo.findTrashed(username);
    }

    // ---------- Permisos ----------

    public boolean esPropietari(Draw draw, String username){
        return draw != null && draw.getOwner().equals(username);
    }

    public boolean potVeure(Draw draw, String username){
        if (draw == null || draw.isTrashed()) return false;
        if (esPropietari(draw, username) || draw.isPublic()) return true;
        return shareRepo.findPermission(draw.getId(), username) != null;
    }

    public boolean potEscriure(Draw draw, String username){
        if (draw == null || draw.isTrashed()) return false;
        if (esPropietari(draw, username)) return true;
        return "W".equals(shareRepo.findPermission(draw.getId(), username));
    }

    // ---------- Guardar i versions ----------

    @Transactional
    public int saveDraw(int id, String name, String objects, int count, String username){
        Draw draw;

        if(id == 0) {
            if (name == null || name.isBlank()){
                name = "Dibuix_" + UUID.randomUUID().toString().substring(0,6);
            }
            draw = new Draw(name, username, objects, count);
            drawRepo.addDraw(draw);
        }
        else{
            draw = drawRepo.findByDrawId(id);
            if(!potEscriure(draw, username)) {
                return 0;
            }
            if (name == null || name.isBlank()){
                name = draw.getName();
            }
            updateDraw(draw, name, objects, count);
        }
        versionRepo.addVersion(new Version(draw.getId(),objects,count));
        return draw.getId();
    }

    public List<Version> getVersions(int drawId){
        return versionRepo.findByDrawing(drawId);
    }

    public Version getVersion(int versionId){
        return versionRepo.findById(versionId);
    }

    // Recuperar una versió = tornar-la a guardar com a versió nova (així passa a ser l'actual)
    public void recuperarVersio(int drawId, int versionId, String username){
        Version version = versionRepo.findById(versionId);
        if (version == null || version.getDrawingId() != drawId) return;
        saveDraw(drawId, null, version.getObjects(), version.getObjectCount(), username);
    }

    // Còpia: dibuix nou de l'usuari amb només la versió actual (sense historial)
    public int copiar(int id, String username){
        Draw draw = drawRepo.findByDrawId(id);
        if (!potVeure(draw, username)) return 0;
        return saveDraw(0, draw.getName() + " (còpia)", draw.getObjects(), draw.getObjectCount(), username);
    }

    // ---------- Paperera ----------

    // Esborrar = enviar a la paperera del propietari
    public void deleteDraw(int id, String username){
        Draw draw = drawRepo.findByDrawId(id);
        if (potEscriure(draw, username)){
            draw.setTrashed(true);
            drawRepo.updateDraw(draw);
        }
    }

    public void restaurar(int id, String username){
        Draw draw = drawRepo.findByDrawId(id);
        if (esPropietari(draw, username) && draw.isTrashed()){
            draw.setTrashed(false);
            drawRepo.updateDraw(draw);
        }
    }

    // Esborrat definitiu: el ON DELETE CASCADE elimina també versions i comparticions
    public void eliminarDefinitivament(int id, String username){
        Draw draw = drawRepo.findByDrawId(id);
        if (esPropietari(draw, username) && draw.isTrashed()){
            drawRepo.deleteDraw(id);
        }
    }

    // ---------- Compartir (només el propietari) ----------

    public List<Share> getShares(int drawId){
        return shareRepo.findByDrawing(drawId);
    }

    public String compartir(int id, String owner, String username, String permission){
        Draw draw = drawRepo.findByDrawId(id);
        if (!esPropietari(draw, owner)) return "Només el propietari pot compartir el dibuix";
        if (username == null || userRepo.findByUsername(username.trim()) == null) return "Aquest usuari no existeix";
        if (username.trim().equals(owner)) return "No pots compartir un dibuix amb tu mateix";
        if (!"R".equals(permission) && !"W".equals(permission)) return "Permís incorrecte";
        shareRepo.addShare(new Share(id, username.trim(), permission));
        return null;
    }

    public void treureCompartir(int id, String owner, String username){
        Draw draw = drawRepo.findByDrawId(id);
        if (esPropietari(draw, owner)){
            shareRepo.deleteShare(id, username);
        }
    }

    public void canviarPublic(int id, String owner, boolean esPublic){
        Draw draw = drawRepo.findByDrawId(id);
        if (esPropietari(draw, owner)){
            draw.setPublic(esPublic);
            drawRepo.updateDraw(draw);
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
