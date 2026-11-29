import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * Clínica veterinaria: guarda sus veterinarios (cada uno con su agenda), sus mascotas
 * y el historial de citas terminadas, y aplica las normas del apartado 2 antes de
 * delegar en la agenda de cada veterinario.
 *
 * <p>Invariante InvClinica(c):
 * <ol>
 *   <li>nombre no es null ni vacío.</li>
 *   <li>No hay dos veterinarios con el mismo código ni dos mascotas con el mismo
 *       identificador (sin distinguir mayúsculas).</li>
 *   <li>Toda cita pendiente está en la agenda de su propio veterinario, que es uno de
 *       los de la clínica, y su mascota es una de las de la clínica.</li>
 * </ol>
 *
 * <p>La fecha y la hora actuales nunca se leen del reloj: se pasan como argumento
 * (ahora, hoy) para que las pruebas no dependan del día en que se ejecutan.
 *
 * <p>Convención de errores: ClinicaException cuando la operación no está permitida por las
 * normas o por el estado de las agendas; ArgumentoException cuando un argumento es null o
 * imposible. Si una operación lanza una excepción, la clínica no cambia.
 */
public class Clinica {

    /** Hora de apertura de la clínica (de lunes a sábado). */
    public static final LocalTime APERTURA = LocalTime.of(9, 0);
    /** Hora de cierre de la clínica. */
    public static final LocalTime CIERRE = LocalTime.of(20, 0);

    /** Nombre de la clínica, sin espacios al principio ni al final. */
    private final String nombre;
    /** Veterinarios, en orden de alta. */
    private final ArrayList<Veterinario> veterinarios;
    /** Mascotas, en orden de alta. */
    private final ArrayList<Mascota> mascotas;
    /** Citas ya terminadas (atendidas, no presentadas y canceladas). */
    private final ArrayList<CitaVeterinaria> historial;

    /**
     * Crea una clínica sin veterinarios, mascotas ni historial.
     *
     * <p>Pre: nombre no es null ni vacío.<br>
     * Post: getNombre() = nombre.trim() y las tres listas están vacías.
     *
     * @param nombre nombre de la clínica
     * @throws ArgumentoException si el nombre es null o está vacío
     */
    public Clinica(String nombre) throws ArgumentoException {
        if (nombre == null || nombre.isBlank()) {
            throw new ArgumentoException("El nombre de la clínica no puede ser nulo ni vacío.");
        }
        this.nombre = nombre.trim();
        this.veterinarios = new ArrayList<>();
        this.mascotas = new ArrayList<>();
        this.historial = new ArrayList<>();
    }

    /**
     * Pre: cierto. Post: r = nombre de la clínica. No lanza excepciones.
     *
     * @return el nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * La clínica abre de lunes a sábado y cierra los domingos.
     *
     * <p>Pre: fecha no es null. Post: r ⇔ fecha no es domingo.
     *
     * @param fecha día que se consulta
     * @return true si la clínica abre ese día
     * @throws ArgumentoException si la fecha es null
     */
    public static boolean abre(LocalDate fecha) throws ArgumentoException {
        if (fecha == null) {
            throw new ArgumentoException("La fecha no puede ser nula.");
        }
        return fecha.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    // ---------------------------------------------------------------- altas

    /**
     * Añade un veterinario a la clínica.
     *
     * <p>Pre: v no es null ∧ no hay otro veterinario con su código (sin distinguir mayúsculas).<br>
     * Post: v queda al final de la lista de veterinarios; el resto no cambia.
     *
     * @param v veterinario nuevo
     * @throws ArgumentoException si v es null
     * @throws ClinicaException si ya existe un veterinario con ese código (la clínica no cambia)
     */
    public void addVeterinario(Veterinario v) throws ClinicaException, ArgumentoException {
        if (v == null) {
            throw new ArgumentoException("El veterinario no puede ser nulo.");
        }
        if (buscarVeterinario(v.getCodigo()) != null) {
            throw new ClinicaException("Ya existe un veterinario con el código " + v.getCodigo());
        }
        veterinarios.add(v);
    }

    /**
     * Añade una mascota a la clínica.
     *
     * <p>Pre: m no es null ∧ no hay otra mascota con su identificador (sin distinguir mayúsculas).<br>
     * Post: m queda al final de la lista de mascotas; el resto no cambia.
     *
     * @param m mascota nueva
     * @throws ArgumentoException si m es null
     * @throws ClinicaException si ya existe una mascota con ese identificador (la clínica no cambia)
     */
    public void addMascota(Mascota m) throws ClinicaException, ArgumentoException {
        if (m == null) {
            throw new ArgumentoException("La mascota no puede ser nula.");
        }
        if (buscarMascota(m.getId()) != null) {
            throw new ClinicaException("Ya existe una mascota con el identificador " + m.getId());
        }
        mascotas.add(m);
    }

    /**
     * Añade al historial una cita ya terminada, sin comprobar nada más. Se usa al cargar
     * los datos y para preparar escenarios de prueba.
     *
     * <p>Pre: c no es null. Post: c queda al final del historial.
     *
     * @param c cita terminada
     * @throws ArgumentoException si c es null
     */
    public void addHistorial(CitaVeterinaria c) throws ArgumentoException {
        if (c == null) {
            throw new ArgumentoException("La cita no puede ser nula.");
        }
        historial.add(c);
    }

    // ---------------------------------------------------------------- búsquedas y copias

    /**
     * Pre: cierto.
     * Post: r es el veterinario con ese código (sin distinguir mayúsculas ni espacios
     * sobrantes), o null si no existe o el código es null. La clínica no cambia.
     *
     * @param codigo código buscado
     * @return el veterinario, o null
     */
    public Veterinario buscarVeterinario(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (Veterinario v : veterinarios) {
            if (v.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return v;
            }
        }
        return null;
    }

    /**
     * Pre: cierto.
     * Post: r es la mascota con ese identificador (sin distinguir mayúsculas ni espacios
     * sobrantes), o null si no existe o el identificador es null. La clínica no cambia.
     *
     * @param id identificador buscado
     * @return la mascota, o null
     */
    public Mascota buscarMascota(String id) {
        if (id == null) {
            return null;
        }
        for (Mascota m : mascotas) {
            if (m.getId().equalsIgnoreCase(id.trim())) {
                return m;
            }
        }
        return null;
    }

    /**
     * Post: r es una lista nueva con los veterinarios en orden de alta; modificarla no
     * afecta a la clínica.
     *
     * @return copia de la lista de veterinarios
     */
    public ArrayList<Veterinario> getVeterinarios() {
        return new ArrayList<>(veterinarios);
    }

    /**
     * Post: r es una lista nueva con las mascotas en orden de alta; modificarla no
     * afecta a la clínica.
     *
     * @return copia de la lista de mascotas
     */
    public ArrayList<Mascota> getMascotas() {
        return new ArrayList<>(mascotas);
    }

    /**
     * Post: r es una lista nueva con el historial en orden de inserción; modificarla no
     * afecta a la clínica.
     *
     * @return copia del historial
     */
    public ArrayList<CitaVeterinaria> getHistorial() {
        return new ArrayList<>(historial);
    }

    // ---------------------------------------------------------------- programar

    /**
     * Programa una cita: comprueba que el veterinario y la mascota son de la clínica, que
     * la cita está pendiente y que cumple las normas (comprobarNormas), y la reserva en la
     * agenda del veterinario.
     *
     * <p>Pre: cita y ahora no son null ∧ la mascota y el veterinario de la cita son los de la
     * clínica (el mismo objeto) ∧ la cita no está terminada ∧ cita.comprobarNormas(ahora) no
     * falla ∧ la agenda del veterinario puede reservarla (sin solapes y sin que la mascota
     * tenga otra cita ese día con él).<br>
     * Post: la cita está en la agenda de su veterinario; el resto no cambia.
     *
     * @param cita  cita nueva
     * @param ahora fecha y hora actuales
     * @throws ArgumentoException si cita o ahora son null
     * @throws ClinicaException si se incumple una norma o la agenda no admite la cita; el
     *         mensaje explica el motivo y la clínica no cambia
     */
    public void programar(CitaVeterinaria cita, LocalDateTime ahora)
            throws ClinicaException, ArgumentoException {
        if (cita == null) {
            throw new ArgumentoException("La cita no puede ser nula.");
        }
        if (ahora == null) {
            throw new ArgumentoException("La fecha y hora actuales no pueden ser nulas.");
        }
        Veterinario v = cita.getVeterinario();
        if (buscarVeterinario(v.getCodigo()) != v) {
            throw new ClinicaException("El veterinario " + v.getCodigo() + " no pertenece a la clínica");
        }
        Mascota m = cita.getMascota();
        if (buscarMascota(m.getId()) != m) {
            throw new ClinicaException("La mascota " + m.getId() + " no pertenece a la clínica");
        }
        if (cita.getResultado() != null) {
            throw new ClinicaException("La cita ya está terminada");
        }
        cita.comprobarNormas(ahora);
        try {
            v.getAgenda().reservar(cita);
        } catch (ArgumentoException e) {
            throw new ClinicaException("No se puede programar la cita: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- desenlaces

    /**
     * Cancela una cita pendiente antes de que empiece: la quita de la agenda de su veterinario,
     * la termina con el resultado CANCELADA (sin notas), la añade al historial y la devuelve.
     * Una cita empieza en el instante de su hora de inicio: desde ese momento ya no se puede cancelar.
     *
     * <p>Pre: los argumentos no son null (ni codigoVet ni idMascota vacíos) ∧ existen el veterinario
     * y la mascota ∧ el veterinario tiene una cita pendiente de esa mascota en esa fecha ∧
     * ahora es anterior al inicio de la cita.<br>
     * Post: la cita ya no está en la agenda, está al final del historial con resultado CANCELADA
     * y es la que se devuelve; el resto no cambia.
     *
     * @param codigoVet código del veterinario
     * @param idMascota identificador de la mascota
     * @param fecha     día de la cita
     * @param ahora     fecha y hora actuales
     * @return la cita cancelada
     * @throws ArgumentoException si algún argumento es null o está vacío
     * @throws ClinicaException si no existe la cita o ya ha empezado (la clínica no cambia)
     */
    public CitaVeterinaria cancelar(String codigoVet, String idMascota, LocalDate fecha,
                                    LocalDateTime ahora) throws ClinicaException, ArgumentoException {
        CitaVeterinaria cita = buscarPendiente(codigoVet, idMascota, fecha, ahora);
        if (haEmpezado(cita, ahora)) {
            throw new ClinicaException("No se puede cancelar una cita que ya ha empezado");
        }
        terminarYArchivar(cita, Resultado.CANCELADA, "");
        return cita;
    }

    /**
     * Atiende una cita que ya ha empezado: la quita de la agenda, la termina con el resultado
     * ATENDIDA y las notas del veterinario (pueden estar vacías), la añade al historial y la devuelve.
     * Es la única cita que se cobra: su ingreso() es su precio.
     *
     * <p>Pre: los argumentos no son null (ni codigoVet ni idMascota vacíos) ∧ existen el veterinario
     * y la mascota ∧ el veterinario tiene una cita pendiente de esa mascota en esa fecha ∧
     * la cita ya ha empezado (ahora ≥ inicio).<br>
     * Post: la cita ya no está en la agenda, está al final del historial con resultado ATENDIDA
     * y esas notas, y es la que se devuelve; el resto no cambia.
     *
     * @param codigoVet código del veterinario
     * @param idMascota identificador de la mascota
     * @param fecha     día de la cita
     * @param notas     notas de la consulta o la intervención
     * @param ahora     fecha y hora actuales
     * @return la cita atendida
     * @throws ArgumentoException si algún argumento es null o está vacío (las notas pueden estar vacías)
     * @throws ClinicaException si no existe la cita o aún no ha empezado (la clínica no cambia)
     */
    public CitaVeterinaria atender(String codigoVet, String idMascota, LocalDate fecha,
                                   String notas, LocalDateTime ahora)
            throws ClinicaException, ArgumentoException {
        if (notas == null) {
            throw new ArgumentoException("Las notas no pueden ser nulas.");
        }
        CitaVeterinaria cita = buscarPendiente(codigoVet, idMascota, fecha, ahora);
        if (!haEmpezado(cita, ahora)) {
            throw new ClinicaException("No se puede atender una cita que aún no ha empezado");
        }
        terminarYArchivar(cita, Resultado.ATENDIDA, notas);
        return cita;
    }

    /**
     * Marca una cita como no presentada porque la mascota no ha acudido: la quita de la agenda,
     * la termina con el resultado NO_PRESENTADO (sin notas), la añade al historial y la devuelve.
     * No se cobra, pero cuenta en las estadísticas.
     *
     * <p>Pre: los argumentos no son null (ni codigoVet ni idMascota vacíos) ∧ existen el veterinario
     * y la mascota ∧ el veterinario tiene una cita pendiente de esa mascota en esa fecha ∧
     * la cita ya ha empezado (ahora ≥ inicio).<br>
     * Post: la cita ya no está en la agenda, está al final del historial con resultado
     * NO_PRESENTADO y es la que se devuelve; el resto no cambia.
     *
     * @param codigoVet código del veterinario
     * @param idMascota identificador de la mascota
     * @param fecha     día de la cita
     * @param ahora     fecha y hora actuales
     * @return la cita marcada como no presentada
     * @throws ArgumentoException si algún argumento es null o está vacío
     * @throws ClinicaException si no existe la cita o aún no ha empezado (la clínica no cambia)
     */
    public CitaVeterinaria noPresentado(String codigoVet, String idMascota, LocalDate fecha,
                                        LocalDateTime ahora) throws ClinicaException, ArgumentoException {
        CitaVeterinaria cita = buscarPendiente(codigoVet, idMascota, fecha, ahora);
        if (!haEmpezado(cita, ahora)) {
            throw new ClinicaException(
                    "No se puede marcar como no presentada una cita que aún no ha empezado");
        }
        terminarYArchivar(cita, Resultado.NO_PRESENTADO, "");
        return cita;
    }

    /**
     * Busca la cita pendiente de una mascota con un veterinario en una fecha. No cambia nada.
     *
     * @throws ArgumentoException si algún argumento es null o está vacío
     * @throws ClinicaException si no existe el veterinario, la mascota o la cita
     */
    private CitaVeterinaria buscarPendiente(String codigoVet, String idMascota, LocalDate fecha,
                                            LocalDateTime ahora)
            throws ClinicaException, ArgumentoException {
        if (codigoVet == null || codigoVet.isBlank()) {
            throw new ArgumentoException("El código del veterinario no puede ser nulo ni vacío.");
        }
        if (idMascota == null || idMascota.isBlank()) {
            throw new ArgumentoException("El identificador de la mascota no puede ser nulo ni vacío.");
        }
        if (fecha == null) {
            throw new ArgumentoException("La fecha no puede ser nula.");
        }
        if (ahora == null) {
            throw new ArgumentoException("La fecha y hora actuales no pueden ser nulas.");
        }
        Veterinario v = buscarVeterinario(codigoVet);
        if (v == null) {
            throw new ClinicaException("No existe el veterinario " + codigoVet);
        }
        Mascota m = buscarMascota(idMascota);
        if (m == null) {
            throw new ClinicaException("No existe la mascota " + idMascota);
        }
        Agenda agenda = v.getAgenda();
        if (!agenda.tieneCita(m.getId(), fecha)) {
            throw new ClinicaException("No hay ninguna cita pendiente de " + m.getId()
                    + " con " + v.getCodigo() + " el " + fecha);
        }
        Cita cita = agenda.getCitaDe(m.getId(), fecha);
        if (!(cita instanceof CitaVeterinaria)) {
            throw new ClinicaException("La cita encontrada no es una cita veterinaria");
        }
        return (CitaVeterinaria) cita;
    }

    /** Una cita ha empezado cuando ahora no es anterior a su hora de inicio. */
    private static boolean haEmpezado(CitaVeterinaria cita, LocalDateTime ahora) {
        return !ahora.isBefore(LocalDateTime.of(cita.getFecha(), cita.getInicio()));
    }

    /** Termina la cita, la quita de la agenda de su veterinario y la añade al historial. */
    private void terminarYArchivar(CitaVeterinaria cita, Resultado resultado, String notas)
            throws ArgumentoException {
        cita.terminar(resultado, notas);
        cita.getVeterinario().getAgenda().cancelar(cita.getCliente(), cita.getFecha());
        historial.add(cita);
    }

    // ---------------------------------------------------------------- consultas

    /**
     * Veterinario con el hueco más temprano para una especialidad, una fecha y una duración.
     * Solo cuentan los veterinarios que pueden atender la especialidad. Si dos tienen el hueco
     * a la misma hora, gana el que se dio de alta primero.
     *
     * <p>Pre: e y fecha no son null ∧ duracion > 0.<br>
     * Post: r es el veterinario que puede atender e y cuya agenda tiene el primer hueco de
     * duracion minutos más temprano ese día; r = null si ninguno tiene hueco o si la fecha es
     * domingo. La clínica no cambia.
     *
     * @param e        especialidad exigida
     * @param fecha    día de la cita
     * @param duracion duración en minutos
     * @return el veterinario, o null
     * @throws ArgumentoException si se incumple la precondición
     */
    public Veterinario veterinarioConPrimerHueco(Especialidad e, LocalDate fecha, int duracion)
            throws ArgumentoException {
        if (e == null) {
            throw new ArgumentoException("La especialidad no puede ser nula.");
        }
        if (fecha == null) {
            throw new ArgumentoException("La fecha no puede ser nula.");
        }
        if (duracion <= 0) {
            throw new ArgumentoException("La duración debe ser positiva.");
        }
        if (!abre(fecha)) {
            return null;
        }
        Veterinario mejor = null;
        LocalTime horaMejor = null;
        for (Veterinario v : veterinarios) {
            if (!v.puedeAtender(e) || !v.getAgenda().hayHueco(fecha, duracion)) {
                continue;
            }
            LocalTime hora = v.getAgenda().primerHueco(fecha, duracion);
            if (horaMejor == null || hora.isBefore(horaMejor)) {
                mejor = v;
                horaMejor = hora;
            }
        }
        return mejor;
    }

    /**
     * Citas pendientes de todos los veterinarios con fecha en [desde, hasta].
     *
     * <p>Pre: desde y hasta no son null ∧ desde ≤ hasta.<br>
     * Post: r es una lista nueva con esas citas ordenadas por fecha y hora de inicio. La
     * clínica no cambia.
     *
     * @param desde primer día (incluido)
     * @param hasta último día (incluido)
     * @return lista nueva de citas pendientes
     * @throws ArgumentoException si se incumple la precondición
     */
    public ArrayList<CitaVeterinaria> citasEntre(LocalDate desde, LocalDate hasta)
            throws ArgumentoException {
        ArrayList<CitaVeterinaria> resultado = new ArrayList<>();
        for (Veterinario v : veterinarios) {
            for (Cita c : v.getAgenda().getCitasEntre(desde, hasta)) {
                if (c instanceof CitaVeterinaria) {
                    resultado.add((CitaVeterinaria) c);
                }
            }
        }
        ordenar(resultado);
        return resultado;
    }

    /**
     * Citas pendientes de una mascota en todas las agendas.
     *
     * <p>Pre: idMascota no es null ni vacío.<br>
     * Post: r es una lista nueva con las citas pendientes de esa mascota ordenadas por fecha y
     * hora de inicio (vacía si no tiene ninguna o no existe). La clínica no cambia.
     *
     * @param idMascota identificador de la mascota
     * @return lista nueva de citas pendientes
     * @throws ArgumentoException si el identificador es null o está vacío
     */
    public ArrayList<CitaVeterinaria> citasDe(String idMascota) throws ArgumentoException {
        if (idMascota == null || idMascota.isBlank()) {
            throw new ArgumentoException("El identificador de la mascota no puede ser nulo ni vacío.");
        }
        ArrayList<CitaVeterinaria> resultado = new ArrayList<>();
        for (Veterinario v : veterinarios) {
            Agenda agenda = v.getAgenda();
            for (int i = 0; i < agenda.getNumCitas(); i++) {
                Cita c = agenda.getCitaEn(i);
                if (c instanceof CitaVeterinaria && Agenda.mismoCliente(c.getCliente(), idMascota.trim())) {
                    resultado.add((CitaVeterinaria) c);
                }
            }
        }
        ordenar(resultado);
        return resultado;
    }

    /**
     * Citas del historial con fecha en [desde, hasta], en el orden del historial.
     *
     * <p>Pre: desde y hasta no son null ∧ desde ≤ hasta.<br>
     * Post: r es una lista nueva con esas citas. La clínica no cambia.
     *
     * @param desde primer día (incluido)
     * @param hasta último día (incluido)
     * @return lista nueva de citas del historial
     * @throws ArgumentoException si se incumple la precondición
     */
    public ArrayList<CitaVeterinaria> historialEntre(LocalDate desde, LocalDate hasta)
            throws ArgumentoException {
        if (desde == null || hasta == null) {
            throw new ArgumentoException("Las fechas no pueden ser nulas.");
        }
        if (desde.isAfter(hasta)) {
            throw new ArgumentoException("La fecha inicial no puede ser posterior a la final.");
        }
        ArrayList<CitaVeterinaria> resultado = new ArrayList<>();
        for (CitaVeterinaria c : historial) {
            if (!c.getFecha().isBefore(desde) && !c.getFecha().isAfter(hasta)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    /** Ordena por fecha y hora de inicio (el orden es estable: empata por orden de veterinario). */
    private static void ordenar(ArrayList<CitaVeterinaria> citas) {
        citas.sort(Comparator.comparing(CitaVeterinaria::getFecha)
                .thenComparing(CitaVeterinaria::getInicio));
    }

    // ---------------------------------------------------------------- formato

    /**
     * Da formato a un importe en céntimos: 1250 → "12,50 €".
     *
     * <p>Pre: cierto. Post: r = importe en euros con coma decimal y dos decimales, seguido de
     * " €"; los importes negativos llevan "-" delante.
     *
     * @param centimos importe en céntimos
     * @return el importe formateado
     */
    public static String euros(int centimos) {
        long abs = Math.abs((long) centimos);
        String signo = centimos < 0 ? "-" : "";
        return signo + (abs / 100) + "," + String.format("%02d", abs % 100) + " €";
    }
}