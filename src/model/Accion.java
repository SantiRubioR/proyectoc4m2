package model;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Accion {
    
    private String descripcion;
    private long timestamp;

    public Accion(String descripcion) {
        this.descripcion = descripcion;
        this.timestamp = System.currentTimeMillis();
    }

    
    
    public String getDescripcion() {
        return descripcion;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString(){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return "[" + sdf.format(new Date(timestamp))+"] - " + descripcion;
    }
    
}
