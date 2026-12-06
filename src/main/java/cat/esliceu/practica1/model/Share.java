package cat.esliceu.practica1.model;

public class Share {
    private int drawingId;
    private String username;
    private String permission; // 'R' = lectura, 'W' = escriptura

    public Share(int drawingId, String username, String permission){
        this.drawingId = drawingId;
        this.username = username;
        this.permission = permission;
    }

    public int getDrawingId() {
        return drawingId;
    }

    public void setDrawingId(int drawingId) {
        this.drawingId = drawingId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPermission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }
}
