import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class PruebasPolimorfismo {

    public static void main(String[] args) throws Exception {

        Mascota mascota = new Mascota("M001", "Toby", "Ana García",
                Especie.PERRO, LocalDate.of(2020, 3, 15), 28000);

        Veterinario veterinario = new Veterinario("V1", "Laura Martín",
                Especialidad.CIRUGIA);

        LocalDate fecha = LocalDate.of(2026, 12, 1);

        CitaVeterinaria consulta = new Consulta(mascota, veterinario,
                fecha, LocalTime.of(10, 0), "Revisión");

        CitaVeterinaria cirugia = new Cirugia(mascota, veterinario,
                fecha, LocalTime.of(11, 0), 60, "Esterilización");

        System.out.println(consulta.getTipo() + ": " + consulta.precio());
        System.out.println(cirugia.getTipo() + ": " + cirugia.precio());

        if (consulta.precio() != 3500 || cirugia.precio() != 13200) {
            throw new AssertionError("Error en los precios");
        }

        System.out.println("Prueba de precios correcta");

        Cita nuevaConsulta = consulta.conInicio(LocalTime.of(12, 0));
        Cita nuevaCirugia = cirugia.conInicio(LocalTime.of(12, 0));

        if (!(nuevaConsulta instanceof Consulta) || !(nuevaCirugia instanceof Cirugia)) {
            throw new AssertionError("Error en el polimorfismo");
        }

        if (!nuevaConsulta.getInicio().equals(LocalTime.of(12, 0)) ||
                !nuevaCirugia.getInicio().equals(LocalTime.of(12, 0))) {
            throw new AssertionError("Error en conInicio");
        }

        System.out.println("Prueba de polimorfismo correcta");

        LocalDateTime ahora = LocalDateTime.of(2026, 11, 30, 10, 0);

        consulta.comprobarNormas(ahora);
        cirugia.comprobarNormas(ahora);

        System.out.println("Prueba de normas correcta");

        boolean error = false;

        try {
            CitaVeterinaria cirugiaInvalida = new Cirugia(
                    mascota, veterinario, fecha,
                    LocalTime.of(13, 30), 60, "Operación");

            cirugiaInvalida.comprobarNormas(ahora);

        } catch (ClinicaException e) {
            error = true;
        }

        if (!error) {
            throw new AssertionError("Se permitió una cirugía fuera de horario");
        }

        System.out.println("Prueba de cirugía fuera de horario correcta");

        error = false;

        try {
            cirugia.comprobarNormas(LocalDateTime.of(2026, 12, 1, 8, 0));
        } catch (ClinicaException e) {
            error = true;
        }

        if (!error) {
            throw new AssertionError("Se permitió una cirugía programada el mismo día");
        }

        System.out.println("Prueba de antelación correcta");

        error = false;

        try {
            CitaVeterinaria cirugiaLarga = new Cirugia(mascota, veterinario, fecha,
                    LocalTime.of(10, 0), 45, "Operación");

            cirugiaLarga.comprobarNormas(ahora);

        } catch (ClinicaException e) {
            error = true;
        }

        if (!error) {
            throw new AssertionError("Se permitió una duración incorrecta");
        }

        System.out.println("Prueba de duración correcta");


        Mascota gato = new Mascota("M002", "Misi", "Bruno López",
                Especie.GATO, LocalDate.of(2022, 6, 1), 4000);

        CitaVeterinaria consultaGato = new Consulta(gato, veterinario,
                fecha, LocalTime.of(13, 0), "Revisión");

        if (consultaGato.precio() != 3500
                || !consultaGato.getTipo().equals("Consulta")
                || consultaGato.getDuracion() != 30
                || consultaGato.especialidadRequerida() != Especialidad.GENERAL) {
            throw new AssertionError("Error en consulta de gato");
        }

        System.out.println("Prueba de consulta de gato correcta");

        Mascota exotico = new Mascota("M003", "Kiwi", "Carlos López",
                Especie.EXOTICO, LocalDate.of(2022, 5, 10), 1800);

        CitaVeterinaria consultaExotico = new Consulta(exotico, veterinario,
                fecha, LocalTime.of(14, 0), "Revisión");

        if (consultaExotico.precio() != 3500
                || !consultaExotico.getTipo().equals("Consulta")
                || consultaExotico.getDuracion() != 45
                || consultaExotico.especialidadRequerida() != Especialidad.EXOTICOS) {
            throw new AssertionError("Error en consulta de animal exótico");
        }

        System.out.println("Prueba de consulta de exótico correcta");

        // Comprobamos que al retrasar una consulta conserva su tipo.
        Agenda agendaPrueba = new Agenda(LocalTime.of(9, 0), LocalTime.of(20, 0));

        agendaPrueba.reservar(consulta);
        agendaPrueba.retrasar("M001", fecha, 15);

        Cita citaRetrasada = agendaPrueba.getCitaDe("M001", fecha);

        if (!(citaRetrasada instanceof Consulta)
                || !citaRetrasada.getInicio().equals(LocalTime.of(10, 15))
                || !consulta.getInicio().equals(LocalTime.of(10, 0))) {
            throw new AssertionError("Error al retrasar la consulta");
        }

        System.out.println("Prueba de retraso correcta");

        // Comprobamos que la clínica no permite citas los domingos.
        boolean errorDomingo = false;

        try {
            CitaVeterinaria consultaDomingo = new Consulta(
                    mascota, veterinario, LocalDate.of(2026, 12, 6),
                    LocalTime.of(10, 0), "Revisión");

            consultaDomingo.comprobarNormas(ahora);

        } catch (ClinicaException e) {
            errorDomingo = true;
        }

        if (!errorDomingo) {
            throw new AssertionError("Se permitió una cita en domingo");
        }

        System.out.println("Prueba de domingo correcta");

        // Comprobamos que no se permiten citas antes de las 9:00.
        boolean errorHorario = false;

        try {
            CitaVeterinaria consultaTemprana = new Consulta(
                    mascota, veterinario, fecha,
                    LocalTime.of(8, 30), "Revisión");

            consultaTemprana.comprobarNormas(ahora);

        } catch (ClinicaException e) {
            errorHorario = true;
        }

        if (!errorHorario) {
            throw new AssertionError("Se permitió una cita fuera del horario");
        }

        System.out.println("Prueba de horario correcta");

        // Comprobamos que el veterinario tenga la especialidad necesaria.
        boolean errorEspecialidad = false;

        try {
            consultaExotico.comprobarNormas(ahora);
        } catch (ClinicaException e) {
            errorEspecialidad = true;
        }

        if (!errorEspecialidad) {
            throw new AssertionError("Se permitió una especialidad incorrecta");
        }

        System.out.println("Prueba de especialidad correcta");

        // Una cita pendiente no genera ingresos.
        if (consulta.ingreso() != 0 || consulta.getResultado() != null) {
            throw new AssertionError("Error en cita pendiente");
        }

// Finalizamos la consulta como atendida.
        consulta.terminar(Resultado.ATENDIDA, "Revision realizada");

        if (consulta.getResultado() != Resultado.ATENDIDA
                || consulta.ingreso() != 3500
                || !consulta.getNotas().equals("Revision realizada")) {
            throw new AssertionError("Error al finalizar la consulta");
        }

        System.out.println("Prueba de terminar e ingreso correcta");

        // Comprobamos que una cita no se puede finalizar dos veces.
        boolean errorDobleTerminar = false;

        try {
            consulta.terminar(Resultado.NO_PRESENTADO, "Cambio de resultado");
        } catch (ArgumentoException e) {
            errorDobleTerminar = true;
        }

        if (!errorDobleTerminar
                || consulta.getResultado() != Resultado.ATENDIDA
                || consulta.ingreso() != 3500) {
            throw new AssertionError("Error al finalizar dos veces una cita");
        }

        System.out.println("Prueba de doble finalización correcta");

        // Comprobamos que unas notas nulas no modifiquen la cita.
        CitaVeterinaria consultaNotas = new Consulta(
                mascota, veterinario, fecha,
                LocalTime.of(15, 0), "Revisión");

        boolean errorNotas = false;

        try {
            consultaNotas.terminar(Resultado.ATENDIDA, null);
        } catch (ArgumentoException e) {
            errorNotas = true;
        }

        if (!errorNotas || consultaNotas.getResultado() != null
                || consultaNotas.ingreso() != 0) {
            throw new AssertionError("Error al finalizar con notas nulas");
        }

        System.out.println("Prueba de notas nulas correcta");

    }


}

