import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Pruebas de Clinica: altas, búsquedas, programar (normas), consultas y euros.
 * Se ejecuta con main(). No usa assert: lanza AssertionError con comprobar().
 */
public class PruebasClinica {

    private interface Accion {
        void ejecutar() throws Exception;
    }

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("FALLA: " + mensaje);
        }
    }

    private static void esperaClinica(String mensaje, Accion accion) {
        try {
            accion.ejecutar();
        } catch (ClinicaException e) {
            comprobar(e.getMessage() != null && !e.getMessage().isBlank(), mensaje + ": mensaje vacío");
            return;
        } catch (Exception e) {
            throw new AssertionError("FALLA: " + mensaje + " lanzó " + e.getClass().getSimpleName());
        }
        throw new AssertionError("FALLA: " + mensaje + " no lanzó ClinicaException");
    }

    private static void esperaArgumento(String mensaje, Accion accion) {
        try {
            accion.ejecutar();
        } catch (ArgumentoException e) {
            return;
        } catch (Exception e) {
            throw new AssertionError("FALLA: " + mensaje + " lanzó " + e.getClass().getSimpleName());
        }
        throw new AssertionError("FALLA: " + mensaje + " no lanzó ArgumentoException");
    }

    // Fecha actual fija del escenario del enunciado: viernes 16/10/2026 a las 10:00.
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 10, 16, 10, 0);
    private static final LocalDate LUNES = LocalDate.of(2026, 10, 19);
    private static final LocalDate MARTES = LocalDate.of(2026, 10, 20);
    private static final LocalDate MIERCOLES = LocalDate.of(2026, 10, 21);
    private static final LocalDate JUEVES = LocalDate.of(2026, 10, 22);
    private static final LocalDate SABADO = LocalDate.of(2026, 10, 24);
    private static final LocalDate DOMINGO = LocalDate.of(2026, 10, 25);

    private static Mascota toby, misi, kiwi, luna;
    private static Veterinario v1, v2, v3;

    /** Clínica del apartado 2: tres veterinarios y cuatro mascotas. */
    private static Clinica nuevaClinica() throws Exception {
        Clinica c = new Clinica("Clínica Veterinaria");
        v1 = new Veterinario("V1", "Laura Martín", Especialidad.GENERAL);
        v2 = new Veterinario("V2", "Pablo Ortega", Especialidad.CIRUGIA);
        v3 = new Veterinario("V3", "Elena Sanz", Especialidad.EXOTICOS);
        toby = new Mascota("M001", "Toby", "Ana García", Especie.PERRO, LocalDate.of(2020, 3, 15), 28000);
        misi = new Mascota("M002", "Misi", "Bruno López", Especie.GATO, LocalDate.of(2022, 6, 1), 4000);
        kiwi = new Mascota("M003", "Kiwi", "Carla Ruiz", Especie.EXOTICO, LocalDate.of(2024, 1, 10), 1800);
        luna = new Mascota("M004", "Luna", "Diego Martín", Especie.PERRO, LocalDate.of(2025, 2, 20), 8000);
        c.addVeterinario(v1);
        c.addVeterinario(v2);
        c.addVeterinario(v3);
        c.addMascota(toby);
        c.addMascota(misi);
        c.addMascota(kiwi);
        c.addMascota(luna);
        return c;
    }

    /** Foto del estado: agendas de los veterinarios y tamaño del historial. */
    private static String foto(Clinica c) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (Veterinario v : c.getVeterinarios()) {
            sb.append(v.getCodigo()).append(':').append(v.getAgenda().getNumCitas()).append('\n')
                    .append(v.getAgenda()).append('\n');
        }
        sb.append("historial:").append(c.getHistorial().size());
        sb.append(" mascotas:").append(c.getMascotas().size());
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        pruebasCreacion();
        pruebasAbre();
        pruebasAltas();
        pruebasBusquedasYCopias();
        pruebasProgramarCorrecto();
        pruebasNormas();
        pruebasNormasCirugia();
        pruebasProgramarConflictos();
        pruebasPrimerHueco();
        pruebasCitasEntreYCitasDe();
        pruebasHistorialEntre();
        pruebasEuros();
        System.out.println("Todas las pruebas de Clinica han pasado.");
    }

    // ------------------------------------------------------------ creación

    private static void pruebasCreacion() throws Exception {
        comprobar(Clinica.APERTURA.equals(LocalTime.of(9, 0)), "APERTURA 9:00");
        comprobar(Clinica.CIERRE.equals(LocalTime.of(20, 0)), "CIERRE 20:00");
        Clinica c = new Clinica("  Mi clínica ");
        comprobar(c.getNombre().equals("Mi clínica"), "el nombre se recorta");
        comprobar(c.getVeterinarios().isEmpty() && c.getMascotas().isEmpty() && c.getHistorial().isEmpty(),
                "empieza vacía");
        esperaArgumento("nombre null", () -> new Clinica(null));
        esperaArgumento("nombre vacío", () -> new Clinica(""));
        esperaArgumento("nombre en blanco", () -> new Clinica("   "));
    }

    private static void pruebasAbre() throws Exception {
        comprobar(Clinica.abre(LUNES), "abre el lunes");
        comprobar(Clinica.abre(SABADO), "abre el sábado");
        comprobar(!Clinica.abre(DOMINGO), "cierra el domingo");
        esperaArgumento("abre(null)", () -> Clinica.abre(null));
    }

    // ------------------------------------------------------------ altas

    private static void pruebasAltas() throws Exception {
        Clinica c = nuevaClinica();
        comprobar(c.getVeterinarios().size() == 3, "3 veterinarios");
        comprobar(c.getMascotas().size() == 4, "4 mascotas");
        comprobar(c.getVeterinarios().get(0) == v1 && c.getVeterinarios().get(2) == v3, "orden de alta");

        String antes = foto(c);
        esperaClinica("código repetido",
                () -> c.addVeterinario(new Veterinario("V1", "Otro", Especialidad.GENERAL)));
        esperaClinica("código repetido sin distinguir mayúsculas",
                () -> c.addVeterinario(new Veterinario("v2", "Otro", Especialidad.GENERAL)));
        esperaClinica("id repetido",
                () -> c.addMascota(new Mascota("M001", "Otro", "X", Especie.GATO, LocalDate.of(2020, 1, 1), 3000)));
        esperaClinica("id repetido sin distinguir mayúsculas",
                () -> c.addMascota(new Mascota("m002", "Otro", "X", Especie.GATO, LocalDate.of(2020, 1, 1), 3000)));
        esperaArgumento("veterinario null", () -> c.addVeterinario(null));
        esperaArgumento("mascota null", () -> c.addMascota(null));
        comprobar(foto(c).equals(antes), "los errores no cambian la clínica");

        esperaArgumento("addHistorial(null)", () -> c.addHistorial(null));
        CitaVeterinaria terminada = new Consulta(toby, v1, LUNES, LocalTime.of(9, 0), "cojera");
        terminada.terminar(Resultado.ATENDIDA, "ok");
        c.addHistorial(terminada);
        comprobar(c.getHistorial().size() == 1 && c.getHistorial().get(0) == terminada, "addHistorial");
        comprobar(v1.getAgenda().getNumCitas() == 0, "addHistorial no toca las agendas");
    }

    // ------------------------------------------------------------ búsquedas y copias

    private static void pruebasBusquedasYCopias() throws Exception {
        Clinica c = nuevaClinica();
        comprobar(c.buscarVeterinario("V2") == v2, "buscarVeterinario");
        comprobar(c.buscarVeterinario("v2") == v2, "buscarVeterinario sin distinguir mayúsculas");
        comprobar(c.buscarVeterinario("V9") == null, "veterinario inexistente → null");
        comprobar(c.buscarVeterinario(null) == null, "buscarVeterinario(null) → null");
        comprobar(c.buscarMascota("M003") == kiwi, "buscarMascota");
        comprobar(c.buscarMascota("m003") == kiwi, "buscarMascota sin distinguir mayúsculas");
        comprobar(c.buscarMascota("M999") == null, "mascota inexistente → null");
        comprobar(c.buscarMascota(null) == null, "buscarMascota(null) → null");

        ArrayList<Veterinario> vets = c.getVeterinarios();
        vets.clear();
        ArrayList<Mascota> pets = c.getMascotas();
        pets.clear();
        ArrayList<CitaVeterinaria> hist = c.getHistorial();
        hist.add(new Consulta(toby, v1, LUNES, LocalTime.of(9, 0), "x"));
        comprobar(c.getVeterinarios().size() == 3, "getVeterinarios devuelve una copia");
        comprobar(c.getMascotas().size() == 4, "getMascotas devuelve una copia");
        comprobar(c.getHistorial().isEmpty(), "getHistorial devuelve una copia");
    }

    // ------------------------------------------------------------ programar

    private static void pruebasProgramarCorrecto() throws Exception {
        Clinica c = nuevaClinica();
        // escenario del apartado 7
        c.programar(new Consulta(toby, v1, LUNES, LocalTime.of(9, 0), "cojera"), AHORA);
        c.programar(new Consulta(kiwi, v3, LUNES, LocalTime.of(10, 0), "revisión anual"), AHORA);
        c.programar(new Cirugia(toby, v2, MARTES, LocalTime.of(9, 0), 120, "extirpación de un quiste"), AHORA);
        c.programar(new Consulta(luna, v1, MIERCOLES, LocalTime.of(11, 0), "vómitos"), AHORA);
        c.programar(new Consulta(misi, v1, JUEVES, LocalTime.of(12, 0), "pérdida de apetito"), AHORA);
        comprobar(v1.getAgenda().getNumCitas() == 3, "V1 tiene 3 citas");
        comprobar(v2.getAgenda().getNumCitas() == 1, "V2 tiene 1 cita");
        comprobar(v3.getAgenda().getNumCitas() == 1, "V3 tiene 1 cita");
        comprobar(v1.getAgenda().getCitaDe("M001", LUNES) instanceof Consulta, "la cita está en la agenda");

        // un veterinario generalista atiende a Kiwi? No: Kiwi exige Exóticos
        // y un veterinario de Exóticos atiende a un perro (General)
        c.programar(new Consulta(luna, v3, JUEVES, LocalTime.of(9, 0), "revisión"), AHORA);
        comprobar(v3.getAgenda().getNumCitas() == 2, "Exóticos atiende General");
    }

    private static void pruebasNormas() throws Exception {
        // domingo
        Clinica c = nuevaClinica();
        String antes = foto(c);
        esperaClinica("domingo", () -> c.programar(
                new Consulta(toby, v1, DOMINGO, LocalTime.of(10, 0), "x"), AHORA));
        comprobar(foto(c).equals(antes), "domingo: la clínica no cambia");
        c.programar(new Consulta(toby, v1, SABADO, LocalTime.of(10, 0), "x"), AHORA); // sábado sí

        // horario: empezar antes de las 9:00, empezar a las 9:00 y terminar justo a las 20:00
        Clinica h = nuevaClinica();
        String antesH = foto(h);
        esperaClinica("empieza antes de las 9:00", () -> h.programar(
                new Consulta(toby, v1, LUNES, LocalTime.of(8, 30), "x"), AHORA));
        esperaClinica("termina después de las 20:00", () -> h.programar(
                new Consulta(toby, v1, LUNES, LocalTime.of(19, 45), "x"), AHORA));
        esperaClinica("empieza después del cierre", () -> h.programar(
                new Consulta(toby, v1, LUNES, LocalTime.of(20, 30), "x"), AHORA));
        esperaClinica("la cita cruza la medianoche", () -> h.programar(
                new Consulta(toby, v1, LUNES, LocalTime.of(23, 45), "x"), AHORA));
        comprobar(foto(h).equals(antesH), "horario: la clínica no cambia");
        h.programar(new Consulta(toby, v1, LUNES, LocalTime.of(9, 0), "x"), AHORA);           // justo a las 9:00
        h.programar(new Consulta(luna, v1, LUNES, LocalTime.of(19, 30), "x"), AHORA);         // termina justo a las 20:00
        comprobar(h.citasEntre(LUNES, LUNES).size() == 2, "límites de horario admitidos");

        // pasado
        Clinica p = nuevaClinica();
        String antesP = foto(p);
        esperaClinica("cita en el pasado (otro día)", () -> p.programar(
                new Consulta(toby, v1, LocalDate.of(2026, 10, 15), LocalTime.of(10, 0), "x"), AHORA));
        esperaClinica("cita en el pasado (hoy, antes de ahora)", () -> p.programar(
                new Consulta(toby, v1, LocalDate.of(2026, 10, 16), LocalTime.of(9, 30), "x"), AHORA));
        comprobar(foto(p).equals(antesP), "pasado: la clínica no cambia");
        p.programar(new Consulta(toby, v1, LocalDate.of(2026, 10, 16), LocalTime.of(10, 0), "x"), AHORA); // justo ahora

        // especialidad
        Clinica e = nuevaClinica();
        String antesE = foto(e);
        esperaClinica("consulta de exótico con un generalista", () -> e.programar(
                new Consulta(kiwi, v1, LUNES, LocalTime.of(10, 0), "x"), AHORA));
        esperaClinica("consulta de exótico con cirugía", () -> e.programar(
                new Consulta(kiwi, v2, LUNES, LocalTime.of(10, 0), "x"), AHORA));
        esperaClinica("cirugía con un generalista", () -> e.programar(
                new Cirugia(toby, v1, MARTES, LocalTime.of(9, 0), 60, "x"), AHORA));
        esperaClinica("cirugía con exóticos", () -> e.programar(
                new Cirugia(toby, v3, MARTES, LocalTime.of(9, 0), 60, "x"), AHORA));
        comprobar(foto(e).equals(antesE), "especialidad: la clínica no cambia");
        e.programar(new Consulta(kiwi, v3, LUNES, LocalTime.of(10, 0), "x"), AHORA);
        e.programar(new Consulta(toby, v2, LUNES, LocalTime.of(10, 0), "x"), AHORA);          // cirugía atiende General
    }

    private static void pruebasNormasCirugia() throws Exception {
        Clinica c = nuevaClinica();
        String antes = foto(c);
        // antelación: al menos el día anterior
        esperaClinica("cirugía el mismo día", () -> c.programar(
                new Cirugia(toby, v2, LocalDate.of(2026, 10, 16), LocalTime.of(11, 0), 60, "x"), AHORA));
        comprobar(foto(c).equals(antes), "cirugía el mismo día: la clínica no cambia");
        c.programar(new Cirugia(toby, v2, LocalDate.of(2026, 10, 17), LocalTime.of(9, 0), 60, "x"), AHORA); // día siguiente

        // terminar como muy tarde a las 14:00
        Clinica f = nuevaClinica();
        String antesF = foto(f);
        esperaClinica("cirugía que termina a las 14:30", () -> f.programar(
                new Cirugia(toby, v2, MARTES, LocalTime.of(12, 30), 120, "x"), AHORA));
        esperaClinica("cirugía que empieza a las 14:00", () -> f.programar(
                new Cirugia(toby, v2, MARTES, LocalTime.of(14, 0), 30, "x"), AHORA));
        comprobar(foto(f).equals(antesF), "cirugía tarde: la clínica no cambia");
        f.programar(new Cirugia(toby, v2, MARTES, LocalTime.of(12, 0), 120, "x"), AHORA);   // termina justo a las 14:00

        // duración de 30 a 240 en tramos de 30
        Clinica d = nuevaClinica();
        String antesD = foto(d);
        esperaClinica("duración 0 < 30 (15 min)", () -> d.programar(
                new Cirugia(toby, v2, MARTES, LocalTime.of(9, 0), 15, "x"), AHORA));
        esperaClinica("duración 45 (no es tramo de 30)", () -> d.programar(
                new Cirugia(toby, v2, MARTES, LocalTime.of(9, 0), 45, "x"), AHORA));
        esperaClinica("duración 270 > 240", () -> d.programar(
                new Cirugia(toby, v2, MARTES, LocalTime.of(9, 0), 270, "x"), AHORA));
        comprobar(foto(d).equals(antesD), "duración: la clínica no cambia");
        d.programar(new Cirugia(toby, v2, MARTES, LocalTime.of(9, 0), 30, "x"), AHORA);     // mínima
        d.programar(new Cirugia(luna, v2, MIERCOLES, LocalTime.of(9, 0), 240, "x"), AHORA); // máxima
        comprobar(d.citasEntre(MARTES, MIERCOLES).size() == 2, "duraciones límite admitidas");
    }

    private static void pruebasProgramarConflictos() throws Exception {
        Clinica c = nuevaClinica();
        c.programar(new Consulta(toby, v1, LUNES, LocalTime.of(9, 0), "x"), AHORA);
        String antes = foto(c);

        esperaClinica("solapa con otra cita del veterinario", () -> c.programar(
                new Consulta(luna, v1, LUNES, LocalTime.of(9, 15), "x"), AHORA));
        esperaClinica("la misma mascota con el mismo veterinario el mismo día", () -> c.programar(
                new Consulta(toby, v1, LUNES, LocalTime.of(11, 0), "x"), AHORA));
        comprobar(foto(c).equals(antes), "conflictos: la clínica no cambia");
        c.programar(new Consulta(luna, v1, LUNES, LocalTime.of(9, 30), "x"), AHORA);   // justo después: sin solape

        // veterinario o mascota que no son de la clínica (aunque tengan el mismo código)
        Veterinario ajeno = new Veterinario("V1", "Laura Martín", Especialidad.GENERAL);
        Mascota ajena = new Mascota("M001", "Toby", "Ana García", Especie.PERRO, LocalDate.of(2020, 3, 15), 28000);
        Veterinario sinAlta = new Veterinario("V7", "Sin alta", Especialidad.GENERAL);
        Mascota sinAltaM = new Mascota("M777", "Fantasma", "Nadie", Especie.GATO, LocalDate.of(2020, 1, 1), 3000);
        String antes2 = foto(c);
        esperaClinica("veterinario con otro objeto", () -> c.programar(
                new Consulta(misi, ajeno, MARTES, LocalTime.of(9, 0), "x"), AHORA));
        esperaClinica("veterinario sin dar de alta", () -> c.programar(
                new Consulta(misi, sinAlta, MARTES, LocalTime.of(9, 0), "x"), AHORA));
        esperaClinica("mascota con otro objeto", () -> c.programar(
                new Consulta(ajena, v1, MARTES, LocalTime.of(9, 0), "x"), AHORA));
        esperaClinica("mascota sin dar de alta", () -> c.programar(
                new Consulta(sinAltaM, v1, MARTES, LocalTime.of(9, 0), "x"), AHORA));
        comprobar(foto(c).equals(antes2), "ajenos: la clínica no cambia");

        // cita ya terminada
        CitaVeterinaria hecha = new Consulta(misi, v1, MARTES, LocalTime.of(9, 0), "x");
        hecha.terminar(Resultado.ATENDIDA, "");
        esperaClinica("cita ya terminada", () -> c.programar(hecha, AHORA));
        comprobar(foto(c).equals(antes2), "terminada: la clínica no cambia");

        // argumentos null
        esperaArgumento("cita null", () -> c.programar(null, AHORA));
        esperaArgumento("ahora null", () -> c.programar(
                new Consulta(misi, v1, MARTES, LocalTime.of(9, 0), "x"), null));
        comprobar(foto(c).equals(antes2), "null: la clínica no cambia");
    }

    // ------------------------------------------------------------ consultas

    private static void pruebasPrimerHueco() throws Exception {
        Clinica c = nuevaClinica();
        // sin citas: todos tienen hueco a las 9:00; empata el primero que se dio de alta que puede atender
        comprobar(c.veterinarioConPrimerHueco(Especialidad.GENERAL, LUNES, 30) == v1, "General: gana V1 (primero dado de alta)");
        comprobar(c.veterinarioConPrimerHueco(Especialidad.CIRUGIA, LUNES, 60) == v2, "Cirugía: solo V2");
        comprobar(c.veterinarioConPrimerHueco(Especialidad.EXOTICOS, LUNES, 45) == v3, "Exóticos: solo V3");

        // V1 ocupa a las 9:00: para General, el hueco más temprano (9:00) es de V2
        c.programar(new Consulta(toby, v1, LUNES, LocalTime.of(9, 0), "x"), AHORA);
        comprobar(c.veterinarioConPrimerHueco(Especialidad.GENERAL, LUNES, 30) == v2, "General: V1 ocupado, gana V2");
        // V2 también ocupado a las 9:00; V3 libre
        c.programar(new Cirugia(luna, v2, LUNES, LocalTime.of(9, 0), 60, "x"), AHORA);
        comprobar(c.veterinarioConPrimerHueco(Especialidad.GENERAL, LUNES, 30) == v3, "General: gana V3");
        // todos ocupados a las 9:00: el hueco más temprano es 9:30 (V1)
        c.programar(new Consulta(kiwi, v3, LUNES, LocalTime.of(9, 0), "x"), AHORA);
        comprobar(c.veterinarioConPrimerHueco(Especialidad.GENERAL, LUNES, 30) == v1, "General: V1 queda libre a las 9:30");
        // con 45 min también gana V1 (9:30); V3 tendría hueco a las 9:45 y V2 a las 10:00
        comprobar(c.veterinarioConPrimerHueco(Especialidad.GENERAL, LUNES, 45) == v1, "45 min: gana V1 (9:30)");

        // domingo: la clínica cierra
        comprobar(c.veterinarioConPrimerHueco(Especialidad.GENERAL, DOMINGO, 30) == null, "domingo → null");
        // un día sin citas es otro día libre
        comprobar(c.veterinarioConPrimerHueco(Especialidad.GENERAL, MARTES, 30) == v1, "martes: gana V1");

        // sin hueco: Elena atiende Exóticos; con una cita a las 10:00 no cabe una duración de 600 min
        c.programar(new Consulta(kiwi, v3, MARTES, LocalTime.of(10, 0), "x"), AHORA);
        comprobar(c.veterinarioConPrimerHueco(Especialidad.EXOTICOS, MARTES, 600) == null, "sin hueco → null");
        comprobar(c.veterinarioConPrimerHueco(Especialidad.EXOTICOS, MARTES, 60) == v3, "con hueco → V3");
        comprobar(c.veterinarioConPrimerHueco(Especialidad.GENERAL, MARTES, 700) == null, "más que la jornada → null");

        // argumentos inválidos
        esperaArgumento("especialidad null", () -> c.veterinarioConPrimerHueco(null, LUNES, 30));
        esperaArgumento("fecha null", () -> c.veterinarioConPrimerHueco(Especialidad.GENERAL, null, 30));
        esperaArgumento("duración 0", () -> c.veterinarioConPrimerHueco(Especialidad.GENERAL, LUNES, 0));
        esperaArgumento("duración negativa", () -> c.veterinarioConPrimerHueco(Especialidad.GENERAL, LUNES, -5));
    }

    private static void pruebasCitasEntreYCitasDe() throws Exception {
        Clinica c = nuevaClinica();
        comprobar(c.citasEntre(LUNES, DOMINGO).isEmpty(), "sin citas");
        c.programar(new Consulta(toby, v1, LUNES, LocalTime.of(9, 0), "cojera"), AHORA);
        c.programar(new Consulta(kiwi, v3, LUNES, LocalTime.of(10, 0), "revisión anual"), AHORA);
        c.programar(new Cirugia(toby, v2, MARTES, LocalTime.of(9, 0), 120, "quiste"), AHORA);
        c.programar(new Consulta(luna, v1, MIERCOLES, LocalTime.of(11, 0), "vómitos"), AHORA);
        c.programar(new Consulta(misi, v1, JUEVES, LocalTime.of(12, 0), "pérdida de apetito"), AHORA);

        ArrayList<CitaVeterinaria> semana = c.citasEntre(LUNES, DOMINGO);
        comprobar(semana.size() == 5, "5 citas pendientes en la semana");
        comprobar(semana.get(0).getMascota() == toby && semana.get(0).getInicio().equals(LocalTime.of(9, 0)), "orden: 1ª");
        comprobar(semana.get(1).getMascota() == kiwi, "orden: 2ª");
        comprobar(semana.get(2) instanceof Cirugia, "orden: 3ª es la cirugía");
        comprobar(semana.get(3).getMascota() == luna && semana.get(4).getMascota() == misi, "orden: 4ª y 5ª");
        comprobar(c.citasEntre(LUNES, LUNES).size() == 2, "límites incluidos (solo el lunes)");
        comprobar(c.citasEntre(MARTES, MIERCOLES).size() == 2, "martes y miércoles");
        comprobar(c.citasEntre(SABADO, DOMINGO).isEmpty(), "fin de semana vacío");
        semana.clear();
        comprobar(c.citasEntre(LUNES, DOMINGO).size() == 5, "citasEntre devuelve una lista nueva");
        // el orden es por hora, no por veterinario: V3 a las 9:00 va antes que V1 a las 10:00
        Clinica o = nuevaClinica();
        o.programar(new Consulta(toby, v1, LUNES, LocalTime.of(10, 0), "x"), AHORA);
        o.programar(new Consulta(kiwi, v3, LUNES, LocalTime.of(9, 0), "x"), AHORA);
        ArrayList<CitaVeterinaria> ordenadas = o.citasEntre(LUNES, LUNES);
        comprobar(ordenadas.get(0).getMascota() == kiwi && ordenadas.get(1).getMascota() == toby,
                "citasEntre ordena por hora de inicio");
        esperaArgumento("desde > hasta", () -> c.citasEntre(DOMINGO, LUNES));
        esperaArgumento("desde null", () -> c.citasEntre(null, LUNES));
        esperaArgumento("hasta null", () -> c.citasEntre(LUNES, null));

        ArrayList<CitaVeterinaria> deToby = c.citasDe("M001");
        comprobar(deToby.size() == 2, "Toby tiene 2 citas (en dos agendas)");
        comprobar(deToby.get(0) instanceof Consulta && deToby.get(1) instanceof Cirugia, "citasDe en orden");
        comprobar(c.citasDe("m001").size() == 2, "citasDe sin distinguir mayúsculas");
        comprobar(c.citasDe("M002").size() == 1, "Misi tiene 1");
        comprobar(c.citasDe("M999").isEmpty(), "mascota inexistente → lista vacía");
        deToby.clear();
        comprobar(c.citasDe("M001").size() == 2, "citasDe devuelve una lista nueva");
        esperaArgumento("citasDe(null)", () -> c.citasDe(null));
        esperaArgumento("citasDe vacío", () -> c.citasDe(" "));

        // lo terminado sale de las pendientes solo cuando la clínica lo mueve (Parte 2); aquí
        // comprobamos que el historial no cuenta como pendiente
        CitaVeterinaria vieja = new Consulta(misi, v1, LocalDate.of(2026, 9, 1), LocalTime.of(10, 0), "x");
        vieja.terminar(Resultado.ATENDIDA, "");
        c.addHistorial(vieja);
        comprobar(c.citasEntre(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30)).isEmpty(),
                "el historial no cuenta como pendiente");
        comprobar(c.citasDe("M002").size() == 1, "el historial no cuenta en citasDe");
    }

    private static void pruebasHistorialEntre() throws Exception {
        Clinica c = nuevaClinica();
        CitaVeterinaria a = new Consulta(toby, v1, LUNES, LocalTime.of(9, 0), "x");
        CitaVeterinaria b = new Cirugia(toby, v2, MARTES, LocalTime.of(9, 0), 60, "x");
        CitaVeterinaria d = new Consulta(kiwi, v3, DOMINGO.plusDays(1), LocalTime.of(9, 0), "x"); // lunes 26
        a.terminar(Resultado.ATENDIDA, "ok");
        b.terminar(Resultado.CANCELADA, "");
        d.terminar(Resultado.NO_PRESENTADO, "");
        c.addHistorial(a);
        c.addHistorial(b);
        c.addHistorial(d);
        comprobar(c.historialEntre(LUNES, DOMINGO).size() == 2, "historial de la semana");
        comprobar(c.historialEntre(LUNES, DOMINGO).get(0) == a, "orden del historial");
        comprobar(c.historialEntre(LUNES, LUNES).size() == 1, "ambas fechas incluidas (lunes)");
        comprobar(c.historialEntre(MARTES, MARTES).size() == 1, "ambas fechas incluidas (martes)");
        comprobar(c.historialEntre(DOMINGO.plusDays(1), DOMINGO.plusDays(1)).get(0) == d, "una sola fecha");
        comprobar(c.historialEntre(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)).isEmpty(), "periodo sin actividad");
        esperaArgumento("desde > hasta", () -> c.historialEntre(DOMINGO, LUNES));
        esperaArgumento("desde null", () -> c.historialEntre(null, LUNES));
    }

    // ------------------------------------------------------------ euros

    private static void pruebasEuros() {
        comprobar(Clinica.euros(1250).equals("12,50 €"), "1250 → " + Clinica.euros(1250));
        comprobar(Clinica.euros(0).equals("0,00 €"), "0");
        comprobar(Clinica.euros(5).equals("0,05 €"), "5");
        comprobar(Clinica.euros(99).equals("0,99 €"), "99");
        comprobar(Clinica.euros(100).equals("1,00 €"), "100");
        comprobar(Clinica.euros(3500).equals("35,00 €"), "3500");
        comprobar(Clinica.euros(22200).equals("222,00 €"), "22200");
        comprobar(Clinica.euros(29200).equals("292,00 €"), "29200");
        comprobar(Clinica.euros(-1250).equals("-12,50 €"), "-1250");
    }
}
