// LOS IMPORTS DEBEN IR ARRIBA DEL TODO (Fuera de la clase)
import java.util.Scanner;
import model.Roles;
import model.Usuario;
import service.SistemaUsuarios;

// LA CLASE PRINCIPAL
public class App {
    
    // LAS VARIABLES GLOBALES (ESTATICAS) DEBEN IR AQUI
    private static SistemaUsuarios sistema = new SistemaUsuarios();
    private static Scanner scanner = new Scanner(System.in);
    private static Usuario usuarioLogueado = null;

    // EL METODO MAIN (psvm)
    public static void main(String[] args) {
        // Registramos un administrador inicial de prueba
        sistema.registrarAdminInicial("Administrador Root", "admin", "1234", 999);

        boolean ejecutarSistema = true;
        while (ejecutarSistema) {
            if (usuarioLogueado == null) {
                menuInvitado();
            } else {
                menuUsuarioLogueado();
            }
        }
    }

    // --- MENU PRINCIPAL (SIN LOGUEAR) ---
    private static void menuInvitado() {
        System.out.println("\n=== SISTEMA DE GESTION DE CLIENTES ===");
        System.out.println("1. Iniciar Sesion");
        System.out.println("2. Salir");
        System.out.print("Seleccione una opcion: ");
        
        int opcion = leerEntero();
        switch (opcion) {
            case 1:
                ejecutarLogin();
                break;
            case 2:
                System.out.println("Saliendo del sistema... ¡Hasta luego!");
                System.exit(0);
                break;
            default:
                System.out.println("Opcion invalida.");
        }
    }

    // --- MENU DE OPERACIONES (USUARIO AUTENTICADO) ---
    private static void menuUsuarioLogueado() {
        System.out.println("\n--- BIENVENIDO: " + usuarioLogueado.getFullName() + " (" + usuarioLogueado.getRol() + ") ---");
        System.out.println("1. Ver mi Perfil y mi historial");
        System.out.println("2. Actualizar mis datos (Nombre / Contraseña)");
        
        if (usuarioLogueado.getRol() == Roles.ADMINISTRADOR) {
            System.out.println("3. Crear Nuevo Usuario");
            System.out.println("4. Buscar Usuario (Por ID o Username)");
            System.out.println("5. Eliminar un Usuario");
            System.out.println("6. Ver Historial de otro Usuario");
        }
        System.out.println("0. Cerrar Sesion");
        System.out.print("Seleccione una opcion: ");

        int opcion = leerEntero();
        
        if (usuarioLogueado.getRol() != Roles.ADMINISTRADOR && opcion > 2) {
            System.out.println("Opcion no valida para tu rol.");
            return;
        }

        switch (opcion) {
            case 1:
                usuarioLogueado.mostrarHistorial();
                break;
            case 2:
                solicitarActualizacion(usuarioLogueado.getId());
                break;
            case 3:
                solicitarCreacionUsuario();
                break;
            case 4:
                solicitarBusqueda();
                break;
            case 5:
                solicitarEliminacion();
                break;
            case 6:
                solicitarHistorialAjeno();
                break;
            case 0:
                usuarioLogueado.registrarAccion("Cerro sesion");
                System.out.println("Sesion cerrada.");
                usuarioLogueado = null;
                break;
            default:
                System.out.println("Opcion no valida.");
        }
    }

    // --- METODOS DE FLUJO POR TECLADO ---

    private static void ejecutarLogin() {
        System.out.println("\n--- INICIO DE SESION ---");
        System.out.print("Username: ");
        String user = scanner.nextLine();
        System.out.print("Contraseña: ");
        String pass = scanner.nextLine();

        Usuario usuario = sistema.login(user, pass);
        if (usuario != null) {
            usuarioLogueado = usuario;
            usuarioLogueado.registrarAccion("Inicio de sesion con exito");
            System.out.println("¡Login Exitoso!");
        } else {
            System.out.println("Credenciales incorrectas. Intente de nuevo.");
        }
    }

    private static void solicitarCreacionUsuario() {
        System.out.println("\n--- REGISTRAR NUEVO USUARIO ---");
        System.out.print("ID Único (Numerico): ");
        int id = leerEntero();
        System.out.print("Nombre Completo: ");
        String nombre = scanner.nextLine();
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Contraseña: ");
        String password = scanner.nextLine();
        
        System.out.println("Seleccione Rol: 1. ADMINISTRADOR | 2. ESTANDAR");
        int opcionRol = leerEntero();
        Roles rolAsignado = (opcionRol == 1) ? Roles.ADMINISTRADOR : Roles.ESTANDAR;

        boolean exito = sistema.crearUsuario(usuarioLogueado, nombre, username, password, id, rolAsignado);
        if (exito) {
            usuarioLogueado.registrarAccion("Creo al usuario: " + username);
            System.out.println("Usuario registrado exitosamente.");
        }
    }

    private static void solicitarBusqueda() {
        System.out.println("\n¿Como desea buscar? 1. Por ID | 2. Por Username");
        int criterio = leerEntero();
        Usuario encontrado = null;

        if (criterio == 1) {
            System.out.print("Ingrese ID: ");
            int id = leerEntero();
            encontrado = sistema.buscarPorId(id);
        } else {
            System.out.print("Ingrese Username: ");
            String user = scanner.nextLine();
            encontrado = sistema.buscarPorUsername(user);
        }

        if (encontrado != null) {
            System.out.println("\n[Usuario Encontrado]");
            System.out.println("ID: " + encontrado.getId() + " | Nombre: " + encontrado.getFullName() + " | Rol: " + encontrado.getRol());
            usuarioLogueado.registrarAccion("Buscó al usuario ID/Username: " + encontrado.getUserName());
        } else {
            System.out.println("Usuario no encontrado.");
        }
    }

    private static void solicitarActualizacion(int idPorDefecto) {
        System.out.println("\n--- ACTUALIZACION DE DATOS ---");
        int idAActualizar = idPorDefecto;
        
        if (usuarioLogueado.getRol() == Roles.ADMINISTRADOR) {
            System.out.print("Ingrese el ID del usuario que desea modificar (O presione ENTER para el suyo [" + idPorDefecto + "]): ");
            String inputId = scanner.nextLine();
            if (!inputId.trim().isEmpty()) {
                idAActualizar = Integer.parseInt(inputId);
            }
        }

        System.out.print("Nuevo Nombre Completo (Dejar vacio para no cambiar): ");
        String nuevoNombre = scanner.nextLine();
        
        System.out.print("¿Desea cambiar la contraseña? (S/N): ");
        String cambiarPass = scanner.nextLine();
        String passActual = null;
        String nuevaPass = null;

        if (cambiarPass.equalsIgnoreCase("S")) {
            System.out.print("Ingrese Contraseña Actual: ");
            passActual = scanner.nextLine();
            System.out.print("Ingrese Nueva Contraseña: ");
            nuevaPass = scanner.nextLine();
        }

        boolean exito = sistema.actualizarUsuario(usuarioLogueado, idAActualizar, nuevoNombre, passActual, nuevaPass);
        if (exito) {
            usuarioLogueado.registrarAccion("Actualizo informacion del perfil ID: " + idAActualizar);
            System.out.println("Informacion actualizada correctamente.");
        }
    }

    private static void solicitarEliminacion() {
        System.out.print("\nIngrese el ID del usuario a eliminar: ");
        int id = leerEntero();
        
        Usuario objetivo = sistema.buscarPorId(id);
        if (objetivo != null) {
            String usernameEliminado = objetivo.getUserName();
            boolean exito = sistema.eliminarUsuario(usuarioLogueado, id);
            if (exito) {
                usuarioLogueado.registrarAccion("Elimino al usuario: " + usernameEliminado);
                System.out.println("Usuario eliminado.");
            }
        } else {
            System.out.println("El usuario no existe.");
        }
    }

    private static void solicitarHistorialAjeno() {
        System.out.print("\nIngrese el ID del usuario para auditar su historial: ");
        int id = leerEntero();
        Usuario objetivo = sistema.buscarPorId(id);
        if (objetivo != null) {
            objetivo.mostrarHistorial();
            usuarioLogueado.registrarAccion("Consulto historial de: " + objetivo.getUserName());
        } else {
            System.out.println("Usuario no encontrado.");
        }
    }

    // --- METODO PARA LEER ENTEROS SIN ERRORES ---
    private static int leerEntero() {
        while (true) {
            try {
                int numero = Integer.parseInt(scanner.nextLine());
                return numero;
            } catch (NumberFormatException e) {
                System.out.print("Entrada invalida. Ingrese un numero entero: ");
            }
        }
    }
}