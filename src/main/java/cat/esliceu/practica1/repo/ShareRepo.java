package cat.esliceu.practica1.repo;

import cat.esliceu.practica1.model.Share;

import java.util.List;

public interface ShareRepo {
    String findPermission(int drawingId, String username);
    List<Share> findByDrawing(int drawingId);
    void addShare(Share share);
    void deleteShare(int drawingId, String username);
}
