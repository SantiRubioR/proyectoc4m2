package model;

public class Usuario {
    private String fullName;
    private String userName;
    private String password;
    private Integer id;
    private Roles rol;
    private Accion[]historial;
    private int totalAcciones=0;


    
    public Usuario(String fullName, String userName, String password, Integer id, Roles rol) {
        this.fullName = fullName;
        this.userName = userName;
        this.password = password;
        this.id = id;
        this.rol = rol;
        this.historial = new Accion[100];
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getId() {
        return id;
    }

    public Roles getRol() {
        return rol;
    }

    public Accion[] getHistorial() {
        return historial;
    }

    public int getTotalAcciones() {
        return totalAcciones;
    }

    public boolean registrarAccion(String descripcion){
        
        if (totalAcciones>=historial.length){
            return false;
        }
        historial[totalAcciones]=new Accion(descripcion);
        totalAcciones++;
        return true;
    }

    public void mostrarHistorial(){
        System.out.println("\n--- Historial de acciones de: "+userName+" ---");
        if (totalAcciones == 0){
            System.out.println("No hay acciones registradas");
            return;
        }
        for (int i=0;i<totalAcciones;i++){
            System.out.println(historial[i]);
        }
    }
}