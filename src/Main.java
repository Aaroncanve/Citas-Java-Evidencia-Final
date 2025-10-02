import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Sistema de administración de citas médicas (CLI) - en memoria
 * Requiere las clases: Doctor, Paciente, Cita, Admin
 */
public class Main {

    // ===== Configuración básica =====
    private static final Scanner SC = new Scanner(System.in);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // “Base de datos” en memoria
    private static final Map<String, Doctor> DOCTORES = new LinkedHashMap<>();
    private static final Map<String, Paciente> PACIENTES = new LinkedHashMap<>();
    private static final Map<String, Cita> CITAS = new LinkedHashMap<>();
    private static final Map<String, Admin> ADMINS = new LinkedHashMap<>();

    public static void main(String[] args) {
        seed(); // crea un admin y algunos datos de ejemplo opcionales

        System.out.println("=== Sistema de administración de citas médicas ===\n");

        if (!login()) {
            System.out.println("\nDemasiados intentos. Saliendo...");
            return;
        }

        menu();
        System.out.println("\nGracias por usar el sistema. ¡Hasta luego!");
    }

    // ===== Datos iniciales =====
    private static void seed() {
        // Usuario por defecto: admin / 1234
        ADMINS.put("admin", new Admin("admin", "1234"));

        // (Opcional) Datos de ejemplo para probar más rápido
        Doctor d1 = new Doctor("D-001", "Dra. Ana Gómez", "Pediatría");
        Doctor d2 = new Doctor("D-002", "Dr. Luis Ríos", "Cardiología");
        DOCTORES.put(d1.getId(), d1);
        DOCTORES.put(d2.getId(), d2);

        Paciente p1 = new Paciente("P-001", "Juan Pérez");
        Paciente p2 = new Paciente("P-002", "María López");
        PACIENTES.put(p1.getId(), p1);
        PACIENTES.put(p2.getId(), p2);
    }

    // ===== Autenticación =====
    private static boolean login() {
        System.out.println("Acceso de administradores");
        for (int i = 1; i <= 3; i++) {
            System.out.print("Usuario: ");
            String user = SC.nextLine().trim();
            System.out.print("Contraseña: ");
            String pass = SC.nextLine().trim();

            Admin admin = ADMINS.get(user);
            if (admin != null && admin.validar(pass)) {
                System.out.println("\n>> Acceso concedido. Bienvenido, " + user + ".\n");
                return true;
            }
            System.out.println("Credenciales incorrectas (intento " + i + "/3).\n");
        }
        return false;
    }

    // ===== Menú principal =====
    private static void menu() {
        while (true) {
            System.out.println("==== Menú Principal ====");
            System.out.println("1) Alta de doctor");
            System.out.println("2) Alta de paciente");
            System.out.println("3) Crear cita");
            System.out.println("4) Listar doctores");
            System.out.println("5) Listar pacientes");
            System.out.println("6) Listar citas");
            System.out.println("7) Salir");
            System.out.print("Opción: ");
            String op = SC.nextLine().trim();
            System.out.println();

            try {
                switch (op) {
                    case "1" -> altaDoctor();
                    case "2" -> altaPaciente();
                    case "3" -> crearCita();
                    case "4" -> listarDoctores();
                    case "5" -> listarPacientes();
                    case "6" -> listarCitas();
                    case "7" -> { return; }
                    default -> System.out.println("Opción inválida.\n");
                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage() + "\n");
            }
        }
    }

    // ===== Operaciones =====
    private static void altaDoctor() {
        System.out.println("-- Alta de Doctor --");
        String nombre = readNonEmpty("Nombre completo: ");
        String esp = readNonEmpty("Especialidad: ");
        String id = generarId("D", DOCTORES.size() + 1);
        Doctor d = new Doctor(id, nombre, esp);
        DOCTORES.put(id, d);
        System.out.println("Doctor creado con ID: " + id + "\n");
    }

    private static void altaPaciente() {
        System.out.println("-- Alta de Paciente --");
        String nombre = readNonEmpty("Nombre completo: ");
        String id = generarId("P", PACIENTES.size() + 1);
        Paciente p = new Paciente(id, nombre);
        PACIENTES.put(id, p);
        System.out.println("Paciente creado con ID: " + id + "\n");
    }

    private static void crearCita() {
        System.out.println("-- Crear Cita --");
        if (DOCTORES.isEmpty() || PACIENTES.isEmpty()) {
            System.out.println("Se requiere al menos 1 doctor y 1 paciente registrados.\n");
            return;
        }

        // Seleccionar doctor
        listarDoctores();
        String doctorId = readNonEmpty("Escribe el ID del doctor: ");
        Doctor doctor = DOCTORES.get(doctorId);
        if (doctor == null) throw new IllegalArgumentException("Doctor no existe: " + doctorId);

        // Seleccionar paciente
        listarPacientes();
        String pacienteId = readNonEmpty("Escribe el ID del paciente: ");
        Paciente paciente = PACIENTES.get(pacienteId);
        if (paciente == null) throw new IllegalArgumentException("Paciente no existe: " + pacienteId);

        // Fecha/hora y motivo
        String fechaStr = readNonEmpty("Fecha y hora (yyyy-MM-dd HH:mm): ");
        LocalDateTime fechaHora = parseFechaHora(fechaStr);
        String motivo = readNonEmpty("Motivo: ");

        // Validar conflictos por mismo horario para doctor o paciente
        for (Cita c : CITAS.values()) {
            // toString de Cita usa FMT, aquí comparamos por LocalDateTime
            // Necesitamos acceder a sus campos; si tu Cita no tiene getters, puedes evitar validar o agregar getters
        }

        // Validación manual de conflictos (revisando por string formateado)
        for (Cita c : CITAS.values()) {
            String fhCita = c.toString(); // contiene fecha formateada
            boolean mismoDoctor = fhCita.contains("Dr: " + doctor.getNombreCompleto());
            boolean mismoPaciente = fhCita.contains("Paciente: " + paciente.getNombreCompleto());
            boolean mismaFecha = fhCita.contains(fechaHora.format(FMT));
            if (mismaFecha && (mismoDoctor || mismoPaciente)) {
                throw new IllegalStateException("Conflicto: ya existe una cita para ese doctor o paciente a esa hora.");
            }
        }

        String id = generarId("C", CITAS.size() + 1);
        Cita cita = new Cita(id, fechaHora, motivo, doctor, paciente);
        CITAS.put(id, cita);
        System.out.println("Cita creada con ID: " + id + "\n");
    }

    private static void listarDoctores() {
        System.out.println("-- Doctores --");
        if (DOCTORES.isEmpty()) { System.out.println("(sin registros)\n"); return; }
        DOCTORES.values().forEach(d -> System.out.println(" • " + d));
        System.out.println();
    }

    private static void listarPacientes() {
        System.out.println("-- Pacientes --");
        if (PACIENTES.isEmpty()) { System.out.println("(sin registros)\n"); return; }
        PACIENTES.values().forEach(p -> System.out.println(" • " + p));
        System.out.println();
    }

    private static void listarCitas() {
        System.out.println("-- Citas --");
        if (CITAS.isEmpty()) { System.out.println("(sin registros)\n"); return; }
        CITAS.values().forEach(c -> System.out.println(" • " + c));
        System.out.println();
    }

    // ===== Utilidades =====
    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = SC.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("No puede estar vacío. Intenta de nuevo.");
        }
    }

    private static LocalDateTime parseFechaHora(String s) {
        try { return LocalDateTime.parse(s, FMT); }
        catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Formato inválido. Usa: yyyy-MM-dd HH:mm");
        }
    }

    private static String generarId(String prefijo, int num) {
        return String.format("%s-%03d", prefijo, num);
    }
}
