package cat.esliceu.practica1.model;

import java.time.LocalDateTime;

public class Version {
    private int id;
    private int drawingId;
    private String objects;
    private int objectCount;
    private LocalDateTime createdAt;

    public Version(int drawingId, String objects, int objectCount){
        this.drawingId = drawingId;
        this.objects = objects;
        this.objectCount = objectCount;
        this.createdAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDrawingId() {
        return drawingId;
    }

    public void setDrawingId(int drawingId) {
        this.drawingId = drawingId;
    }

    public String getObjects() {
        return objects;
    }

    public void setObjects(String objects) {
        this.objects = objects;
    }

    public int getObjectCount() {
        return objectCount;
    }

    public void setObjectCount(int objectCount) {
        this.objectCount = objectCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
