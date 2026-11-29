import java.io.ObjectOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Pruebas de GestorFicheros.guardar y GestorFicheros.cargar.
 * Se ejecuta con main(). No usa assert: lanza AssertionError con comprobar().
 */
public class PruebasFicheros {

    private interface Accion {
        void ejecutar() throws Exception;
    }

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("FALLA: " + mensaje);
        }
    }

    private static void espera(Class<? extends Exception> tipo, String mensaje, Accion accion) {
        try {
            accion.ejecutar();
        } catch (Exception e) {
            if (e.getClass() == tipo) {
                return;
            }
            throw new AssertionError("FALLA: " + mensaje + " lanzó " + e.getClass().getSimpleName()
                    + " y se esperaba " + tipo.getSimpleName());
        }
        throw new AssertionError("FALLA: " + mensaje + " no lanzó " + tipo.getSimpleName());
    }

    // Fecha actual fija del escenario del enunciado: viernes 16/10/2026 a las 10:00.
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 10, 16, 10, 0);
    private static final LocalDate LUNES = LocalDate.of(2026, 10, 19);
    private static final LocalDate MARTES = LocalDate.of(2026, 10, 20);
    private static final LocalDate MIERCOLES = LocalDate.of(2026, 10, 21);
    private static final LocalDate JUEVES = LocalDate.of(2026, 10, 22);

    /** Escenario del apartado 7: dos citas pendientes y tres terminadas (cancelada, atendida y no presentada). */
    private static Clinica escenario() throws Exception {
        Clinica c = new Clinica("Clínica Veterinaria");
        Veterinario v1 = new Veterinario("V1", "Laura Martín", Especialidad.GENERAL);
        Veterinario v2 = new Veterinario("V2", "Pablo Ortega", Especialidad.CIRUGIA);
        Veterinario v3 = new Veterinario("V3", "Elena Sanz", Especialidad.EXOTICOS);
        Mascota toby = new Mascota("M001", "Toby", "Ana García", Especie.PERRO, LocalDate.of(2020, 3, 15), 28000);
        Mascota misi = new Mascota("M002", "Misi", "Bruno López", Especie.GATO, LocalDate.of(2022, 6, 1), 4000);
        Mascota kiwi = new Mascota("M003", "Kiwi", "Carla Ruiz", Especie.EXOTICO, LocalDate.of(2024, 1, 10), 1800);
        Mascota luna = new Mascota("M004", "Luna", "Diego Martín", Especie.PERRO, LocalDate.of(2025, 2, 20), 8000);
        c.addVeterinario(v1);
        c.addVeterinario(v2);
        c.addVeterinario(v3);
        c.addMascota(toby);
        c.addMascota(misi);
        c.addMascota(kiwi);
        c.addMascota(luna);
        c.programar(new Consulta(toby, v1, LUNES, LocalTime.of(9, 0), "cojera"), AHORA);
        c.programar(new Consulta(kiwi, v3, LUNES, LocalTime.of(10, 0), "revisión anual"), AHORA);
        c.programar(new Cirugia(toby, v2, MARTES, LocalTime.of(9, 0), 120, "extirpación de un quiste"), AHORA);
        c.programar(new Consulta(luna, v1, MIERCOLES, LocalTime.of(11, 0), "vómitos"), AHORA);
        c.programar(new Consulta(misi, v1, JUEVES, LocalTime.of(12, 0), "pérdida de apetito"), AHORA);
        c.cancelar("V1", "M002", JUEVES, LocalDateTime.of(2026, 10, 21, 9, 0));
        LocalDateTime viernes = LocalDateTime.of(2026, 10, 23, 9, 0);
        c.atender("V1", "M001", LUNES, "Esguince leve, reposo", viernes);
        c.noPresentado("V1", "M004", MIERCOLES, viernes);
        return c;
    }

    public static void main(String[] args) throws Exception {
        pruebasGuardar();
        pruebasCargarIgual();
        pruebasReferenciasCompartidas();
        pruebasFicherosInvalidos();
        pruebasArgumentos();
        System.out.println("Todas las pruebas de ficheros han pasado.");
    }

    private static void pruebasGuardar() throws Exception {
        Path dir = Files.createTempDirectory("clinica").resolve("datos");
        Clinica c = escenario();
        GestorFicheros.guardar(c, dir);
        comprobar(Files.size(dir.resolve(GestorFicheros.FICHERO)) > 0, "guardar crea el directorio y el fichero");
        // guardar de nuevo sobrescribe sin fallar
        GestorFicheros.guardar(c, dir);
        comprobar(c.getHistorial().size() == 3 && c.getVeterinarios().size() == 3, "guardar no cambia la clínica");
    }

    private static void pruebasCargarIgual() throws Exception {
        Path dir = Files.createTempDirectory("clinica");
        Clinica original = escenario();
        GestorFicheros.guardar(original, dir);
        Clinica c = GestorFicheros.cargar("Otra clínica", dir);

        comprobar(c.getNombre().equals("Otra clínica"), "el nombre es el que se pasa a cargar");
        comprobar(c.getVeterinarios().size() == 3, "se cargan los 3 veterinarios");
        comprobar(c.getMascotas().size() == 4, "se cargan las 4 mascotas");
        comprobar(c.getHistorial().size() == 3, "se carga el historial");
        for (Veterinario v : original.getVeterinarios()) {
            Veterinario w = c.buscarVeterinario(v.getCodigo());
            comprobar(w != null && w != v, "el veterinario " + v.getCodigo() + " es un objeto nuevo");
            comprobar(w.getNombre().equals(v.getNombre()) && w.getEspecialidad() == v.getEspecialidad(),
                    "mismos datos del veterinario " + v.getCodigo());
            comprobar(w.getAgenda().toString().equals(v.getAgenda().toString()),
                    "misma agenda de " + v.getCodigo());
            comprobar(w.getAgenda().getNumCitas() == v.getAgenda().getNumCitas(),
                    "mismas citas pendientes de " + v.getCodigo());
        }
        for (int i = 0; i < original.getHistorial().size(); i++) {
            CitaVeterinaria a = original.getHistorial().get(i);
            CitaVeterinaria b = c.getHistorial().get(i);
            comprobar(a.getResultado() == b.getResultado() && a.getNotas().equals(b.getNotas())
                            && a.getFecha().equals(b.getFecha()) && a.getInicio().equals(b.getInicio())
                            && a.getTipo().equals(b.getTipo()) && a.ingreso() == b.ingreso(),
                    "misma cita " + i + " del historial");
        }
        comprobar(c.getHistorial().get(0).ingreso() == 0, "la cita cancelada no se cobra");
        comprobar(c.getHistorial().get(1).ingreso() == 3500, "el ingreso de la cita atendida se conserva");
    }

    private static void pruebasReferenciasCompartidas() throws Exception {
        Path dir = Files.createTempDirectory("clinica");
        GestorFicheros.guardar(escenario(), dir);
        Clinica c = GestorFicheros.cargar("Clínica Veterinaria", dir);
        int pendientes = 0;
        for (Veterinario v : c.getVeterinarios()) {
            for (int i = 0; i < v.getAgenda().getNumCitas(); i++) {
                CitaVeterinaria cita = (CitaVeterinaria) v.getAgenda().getCitaEn(i);
                pendientes++;
                comprobar(cita.getMascota() == c.buscarMascota(cita.getMascota().getId()),
                        "cita pendiente apunta al mismo objeto Mascota que la lista");
                comprobar(cita.getVeterinario() == v, "cita pendiente apunta a su Veterinario");
            }
        }
        comprobar(pendientes == 2, "quedan 2 citas pendientes tras cargar");
        for (CitaVeterinaria cita : c.getHistorial()) {
            comprobar(cita.getMascota() == c.buscarMascota(cita.getMascota().getId()),
                    "cita del historial apunta al mismo objeto Mascota que la lista");
            comprobar(cita.getVeterinario() == c.buscarVeterinario(cita.getVeterinario().getCodigo()),
                    "cita del historial apunta al mismo objeto Veterinario que la lista");
        }
        // y la clínica cargada sigue funcionando: se puede atender una cita pendiente
        CitaVeterinaria atendida = c.atender("V2", "M001", MARTES, "ok", LocalDateTime.of(2026, 10, 23, 9, 0));
        comprobar(atendida.ingreso() == 22200, "la clínica cargada permite atender citas");
    }

    private static void pruebasFicherosInvalidos() throws Exception {
        Path vacio = Files.createTempDirectory("clinica");
        espera(java.nio.file.NoSuchFileException.class, "cargar sin fichero",
                () -> GestorFicheros.cargar("Clínica", vacio));

        Path otroTipo = Files.createTempDirectory("clinica");
        try (ObjectOutputStream out = new ObjectOutputStream(
                Files.newOutputStream(otroTipo.resolve(GestorFicheros.FICHERO)))) {
            out.writeObject("esto no es una clínica");
            out.writeObject("ni esto");
            out.writeObject("ni esto");
        }
        espera(ClinicaException.class, "cargar un fichero con objetos de otro tipo",
                () -> GestorFicheros.cargar("Clínica", otroTipo));

        Path listaMala = Files.createTempDirectory("clinica");
        try (ObjectOutputStream out = new ObjectOutputStream(
                Files.newOutputStream(listaMala.resolve(GestorFicheros.FICHERO)))) {
            ArrayList<String> textos = new ArrayList<>();
            textos.add("no soy un veterinario");
            out.writeObject(textos);
            out.writeObject(new ArrayList<Mascota>());
            out.writeObject(new ArrayList<CitaVeterinaria>());
        }
        espera(ClinicaException.class, "cargar una lista de veterinarios con otro tipo",
                () -> GestorFicheros.cargar("Clínica", listaMala));

        Path corrupto = Files.createTempDirectory("clinica");
        Files.writeString(corrupto.resolve(GestorFicheros.FICHERO), "datos corruptos");
        try {
            GestorFicheros.cargar("Clínica", corrupto);
            throw new AssertionError("FALLA: cargar un fichero corrupto no falló");
        } catch (IOException e) {
            // los errores de entrada/salida se propagan como IOException
        }
    }

    private static void pruebasArgumentos() throws Exception {
        Path dir = Files.createTempDirectory("clinica");
        espera(ArgumentoException.class, "guardar con clínica null", () -> GestorFicheros.guardar(null, dir));
        espera(ArgumentoException.class, "guardar con directorio null",
                () -> GestorFicheros.guardar(escenario(), null));
        espera(ArgumentoException.class, "cargar con nombre null", () -> GestorFicheros.cargar(null, dir));
        espera(ArgumentoException.class, "cargar con nombre vacío", () -> GestorFicheros.cargar("  ", dir));
        espera(ArgumentoException.class, "cargar con directorio null", () -> GestorFicheros.cargar("C", null));
    }
}
