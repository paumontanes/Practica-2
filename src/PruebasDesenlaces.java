import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Pruebas de los desenlaces de una cita en Clinica: cancelar, atender y noPresentado.
 * Se ejecuta con main(). No usa assert: lanza AssertionError con comprobar().
 */
public class PruebasDesenlaces {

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

    private static Mascota toby, misi, kiwi, luna;
    private static Veterinario v1, v2, v3;

    /** Clínica del apartado 2 con las cinco citas del escenario del apartado 7 ya programadas. */
    private static Clinica escenario() throws Exception {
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
        c.programar(new Consulta(toby, v1, LUNES, LocalTime.of(9, 0), "cojera"), AHORA);
        c.programar(new Consulta(kiwi, v3, LUNES, LocalTime.of(10, 0), "revisión anual"), AHORA);
        c.programar(new Cirugia(toby, v2, MARTES, LocalTime.of(9, 0), 120, "extirpación de un quiste"), AHORA);
        c.programar(new Consulta(luna, v1, MIERCOLES, LocalTime.of(11, 0), "vómitos"), AHORA);
        c.programar(new Consulta(misi, v1, JUEVES, LocalTime.of(12, 0), "pérdida de apetito"), AHORA);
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
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        pruebasCancelar();
        pruebasCancelarYaEmpezada();
        pruebasAtender();
        pruebasNoPresentado();
        pruebasAntesDeEmpezar();
        pruebasCitaInexistenteYArgumentos();
        pruebasEscenarioCompleto();
        System.out.println("Todas las pruebas de desenlaces han pasado.");
    }

    // ------------------------------------------------------------ cancelar

    private static void pruebasCancelar() throws Exception {
        Clinica c = escenario();
        // miércoles 21/10/2026 a las 9:00 se cancela la cita 5 (Misi, jueves a las 12:00)
        LocalDateTime ahora = LocalDateTime.of(2026, 10, 21, 9, 0);
        CitaVeterinaria cita = c.cancelar("V1", "M002", JUEVES, ahora);
        comprobar(cita.getResultado() == Resultado.CANCELADA, "cancelar: resultado CANCELADA");
        comprobar(cita.ingreso() == 0, "cancelar: no se cobra");
        comprobar(cita.getNotas().isEmpty(), "cancelar: sin notas");
        comprobar(cita.getMascota() == misi, "cancelar: devuelve la cita de Misi");
        comprobar(!v1.getAgenda().tieneCita("M002", JUEVES), "cancelar: la cita sale de la agenda");
        comprobar(v1.getAgenda().getNumCitas() == 2, "cancelar: V1 se queda con 2 citas");
        comprobar(c.citasDe("M002").isEmpty(), "cancelar: Misi sin citas pendientes");
        comprobar(c.getHistorial().size() == 1 && c.getHistorial().get(0) == cita,
                "cancelar: la cita queda en el historial");
        // la cita cancelada ya no existe como pendiente: no se puede cancelar dos veces
        esperaClinica("cancelar dos veces", () -> c.cancelar("V1", "M002", JUEVES, ahora));
        // sin distinguir mayúsculas
        Clinica d = escenario();
        comprobar(d.cancelar("v1", "m002", JUEVES, ahora).getMascota() == misi, "cancelar sin mayúsculas");
    }

    private static void pruebasCancelarYaEmpezada() throws Exception {
        Clinica c = escenario();
        String antes = foto(c);
        // justo en el instante de inicio (lunes 9:00) la cita ya ha empezado
        esperaClinica("cancelar justo al empezar",
                () -> c.cancelar("V1", "M001", LUNES, LocalDateTime.of(2026, 10, 19, 9, 0)));
        // un minuto antes todavía se puede
        CitaVeterinaria cita = c.cancelar("V1", "M001", LUNES, LocalDateTime.of(2026, 10, 19, 8, 59));
        comprobar(cita.getResultado() == Resultado.CANCELADA, "cancelar un minuto antes");
        Clinica d = escenario();
        esperaClinica("cancelar una cita ya empezada",
                () -> d.cancelar("V2", "M001", MARTES, LocalDateTime.of(2026, 10, 20, 10, 30)));
        comprobar(foto(d).equals(antes), "cancelar fallido: la clínica no cambia");
    }

    // ------------------------------------------------------------ atender

    private static void pruebasAtender() throws Exception {
        Clinica c = escenario();
        // viernes 23/10/2026 a las 9:00 se atienden las citas 1 a 3
        LocalDateTime ahora = LocalDateTime.of(2026, 10, 23, 9, 0);
        CitaVeterinaria c1 = c.atender("V1", "M001", LUNES, "Esguince leve, reposo", ahora);
        comprobar(c1.getResultado() == Resultado.ATENDIDA, "atender: resultado ATENDIDA");
        comprobar(c1.getNotas().equals("Esguince leve, reposo"), "atender: guarda las notas");
        comprobar(c1.ingreso() == 3500, "atender: consulta de 35,00 €");
        comprobar(Clinica.euros(c1.ingreso()).equals("35,00 €"), "atender: importe formateado");
        comprobar(!v1.getAgenda().tieneCita("M001", LUNES), "atender: sale de la agenda");

        CitaVeterinaria c2 = c.atender("V3", "M003", LUNES, "Sano", ahora);
        comprobar(c2.ingreso() == 3500, "atender: consulta de exótico 35,00 €");

        CitaVeterinaria c3 = c.atender("V2", "M001", MARTES, "Sin complicaciones", ahora);
        comprobar(c3.ingreso() == 22200, "atender: cirugía de Toby 222,00 €");
        comprobar(Clinica.euros(c3.ingreso()).equals("222,00 €"), "atender: cirugía formateada");

        comprobar(c.getHistorial().size() == 3, "atender: tres citas en el historial");
        comprobar(c.getHistorial().get(2) == c3, "atender: el historial conserva el orden");
        // las notas pueden estar vacías
        CitaVeterinaria c4 = c.atender("V1", "M004", MIERCOLES, "", ahora);
        comprobar(c4.getNotas().isEmpty() && c4.ingreso() == 3500, "atender: notas vacías");
    }

    // ------------------------------------------------------------ no presentado

    private static void pruebasNoPresentado() throws Exception {
        Clinica c = escenario();
        // viernes 23/10/2026 a las 9:00 se marca la cita 4 (Luna) como no presentada
        LocalDateTime ahora = LocalDateTime.of(2026, 10, 23, 9, 0);
        CitaVeterinaria cita = c.noPresentado("V1", "M004", MIERCOLES, ahora);
        comprobar(cita.getResultado() == Resultado.NO_PRESENTADO, "noPresentado: resultado");
        comprobar(cita.ingreso() == 0, "noPresentado: no se cobra");
        comprobar(cita.getMascota() == luna, "noPresentado: devuelve la cita de Luna");
        comprobar(!v1.getAgenda().tieneCita("M004", MIERCOLES), "noPresentado: sale de la agenda");
        comprobar(c.getHistorial().size() == 1 && c.getHistorial().get(0) == cita,
                "noPresentado: queda en el historial");
        // justo en el instante de inicio ya ha empezado
        Clinica d = escenario();
        CitaVeterinaria e = d.noPresentado("V1", "M004", MIERCOLES, LocalDateTime.of(2026, 10, 21, 11, 0));
        comprobar(e.getResultado() == Resultado.NO_PRESENTADO, "noPresentado justo al empezar");
    }

    // ------------------------------------------------------------ fallos

    private static void pruebasAntesDeEmpezar() throws Exception {
        Clinica c = escenario();
        String antes = foto(c);
        // la cita de Toby con V1 es el lunes 19 a las 9:00: a las 8:59 aún no ha empezado
        LocalDateTime temprano = LocalDateTime.of(2026, 10, 19, 8, 59);
        esperaClinica("atender antes de empezar", () -> c.atender("V1", "M001", LUNES, "notas", temprano));
        esperaClinica("noPresentado antes de empezar", () -> c.noPresentado("V1", "M001", LUNES, temprano));
        esperaClinica("atender hoy una cita futura", () -> c.atender("V1", "M001", LUNES, "notas", AHORA));
        comprobar(foto(c).equals(antes), "atender o no presentado fallidos: la clínica no cambia");
        comprobar(v1.getAgenda().getCitaDe("M001", LUNES).getClass() == Consulta.class
                        && ((CitaVeterinaria) v1.getAgenda().getCitaDe("M001", LUNES)).getResultado() == null,
                "la cita sigue pendiente tras el fallo");
    }

    private static void pruebasCitaInexistenteYArgumentos() throws Exception {
        Clinica c = escenario();
        String antes = foto(c);
        LocalDateTime ahora = LocalDateTime.of(2026, 10, 23, 9, 0);
        esperaClinica("atender cita de otro día", () -> c.atender("V1", "M001", MARTES, "n", ahora));
        esperaClinica("atender con otro veterinario", () -> c.atender("V3", "M001", LUNES, "n", ahora));
        esperaClinica("veterinario inexistente", () -> c.atender("V9", "M001", LUNES, "n", ahora));
        esperaClinica("mascota inexistente", () -> c.noPresentado("V1", "M999", LUNES, ahora));
        esperaClinica("cancelar cita inexistente", () -> c.cancelar("V1", "M003", LUNES, AHORA));

        esperaArgumento("código null", () -> c.atender(null, "M001", LUNES, "n", ahora));
        esperaArgumento("código vacío", () -> c.cancelar("  ", "M001", LUNES, AHORA));
        esperaArgumento("mascota null", () -> c.noPresentado("V1", null, LUNES, ahora));
        esperaArgumento("fecha null", () -> c.atender("V1", "M001", null, "n", ahora));
        esperaArgumento("notas null", () -> c.atender("V1", "M001", LUNES, null, ahora));
        esperaArgumento("ahora null", () -> c.cancelar("V1", "M001", LUNES, null));
        comprobar(foto(c).equals(antes), "los fallos no cambian la clínica");
    }

    // ------------------------------------------------------------ escenario del apartado 7

    private static void pruebasEscenarioCompleto() throws Exception {
        Clinica c = escenario();
        c.cancelar("V1", "M002", JUEVES, LocalDateTime.of(2026, 10, 21, 9, 0));
        LocalDateTime viernes = LocalDateTime.of(2026, 10, 23, 9, 0);
        c.atender("V1", "M001", LUNES, "Esguince leve, reposo", viernes);
        c.atender("V3", "M003", LUNES, "Sano", viernes);
        c.atender("V2", "M001", MARTES, "Sin complicaciones", viernes);
        c.noPresentado("V1", "M004", MIERCOLES, viernes);

        comprobar(c.getHistorial().size() == 5, "escenario: cinco citas en el historial");
        comprobar(c.citasEntre(LUNES, JUEVES).isEmpty(), "escenario: no quedan citas pendientes");
        int ingresos = 0;
        for (CitaVeterinaria cita : c.getHistorial()) {
            ingresos += cita.ingreso();
        }
        comprobar(ingresos == 29200, "escenario: ingresos de 292,00 €");
        comprobar(c.historialEntre(LUNES, LocalDate.of(2026, 10, 25)).size() == 5,
                "escenario: historialEntre ve las cinco citas");
    }
}