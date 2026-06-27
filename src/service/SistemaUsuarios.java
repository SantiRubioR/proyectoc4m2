package service;

import model.Roles;
import model.Usuario;

public class SistemaUsuarios {
    private Usuario[]usuarios=new Usuario[50];
    private int totalUsuarios=0;

    public boolean crearUsuario(Usuario usuarioActual, String fullName, String userName, String password, Integer id, Roles rol){
        //Verificamos si la lista de total usuarios está llena
        if(usuarioActual !=null && usuarioActual.getRol()!=Roles.ADMINISTRADOR){
            System.out.println("Error: Solo los administradores pueden crear usuarios");
            return false;
        }
        if(totalUsuarios>=usuarios.length)
            return false;

        //Verificamos ID unic
        if (buscarPorId(id)!=null || buscarPorUsername(userName)!=null){
            System.out.println("Error: El ID o Username ya se encuentra registrado.");
            return false;
        }

        usuarios[totalUsuarios]=new Usuario(fullName, userName, 
            password, id, rol);
        totalUsuarios++;
        return true;

    }

    public void registrarAdminInicial(String fullName, String userName, String password, Integer id){
        if (totalUsuarios<usuarios.length){
            usuarios[totalUsuarios]=new Usuario(fullName, userName, password, id, Roles.ADMINISTRADOR);
            totalUsuarios++;
        }
    }

        public Usuario buscarPorId(Integer id){
        for (int i = 0; i < totalUsuarios; i++) {
            if(usuarios[i].getId().equals(id)){
                return usuarios[i];
            }
        }
        return null;
    }

    public Usuario buscarPorUsername(String userName){
        for (int i = 0; i < totalUsuarios; i++) {
            if(usuarios[i].getUserName().equals(userName)){
                return usuarios[i];
            }
        }
        return null;
    }

    public Boolean eliminarUsuario(Usuario usuarioActual, Integer idAEliminar){
        
        if(usuarioActual.getRol()!=Roles.ADMINISTRADOR){
            System.out.println("Error: Permiso denegado. Solo administradores.");
            return false;
        }

        for (int i = 0; i < totalUsuarios; i++) {
            if(usuarios[i].getId().equals(idAEliminar)){

                for (int j = i; j < totalUsuarios-1; j++) {
                    usuarios[j]=usuarios[j+1];
                }

                usuarios[totalUsuarios-1]=null;
                totalUsuarios--;
                return true;
            }
        }
        return false;
    }

    public boolean actualizarUsuario(Usuario usuarioActual, Integer idAActualizar, String nuevoNombre, String passwordActual, String nuevaPassword){
        
        Usuario usuarioObjetivo=buscarPorId(idAActualizar);

        if(usuarioObjetivo==null){
            System.out.println("Usuario no encontrado.");
            return false;
        }

        if(usuarioActual.getRol()!=Roles.ADMINISTRADOR){
            if (!usuarioActual.getId().equals((usuarioObjetivo.getId()))){
                System.out.println("Error: No tienes permisos para modificar a otros usuarios.");
                return false;
            }
        //Actualizar nombre
        } if(nuevoNombre !=null && !nuevoNombre.trim().isEmpty()){
            usuarioObjetivo.setFullName(nuevoNombre);
        }
        //Actualizar contraseña
        if (nuevaPassword!=null && !nuevaPassword.trim().isEmpty()){
            if(usuarioObjetivo.getPassword().equals(passwordActual)){
                usuarioObjetivo.setPassword(nuevaPassword);
        }else{
            System.out.println("Error: La contraseña actual es incorrecta.");
            return false;
        }      
    }
    return true;           
}

    public Usuario login(String userName, String password){
        Usuario usuario=buscarPorUsername(userName);
        if(usuario!=null && usuario.getPassword().equals(password)){
            return usuario;
        }
        return null;
    }
}
