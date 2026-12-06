package cat.esliceu.practica1.repo;

import cat.esliceu.practica1.model.Version;

import java.util.List;

public interface VersionRepo {
    void addVersion(Version version);
    List<Version> findByDrawing(int drawingId);
    Version findById(int id);
}
