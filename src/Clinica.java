import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;


public class Clinica {

    
    public static final LocalTime APERTURA = LocalTime.of(9, 0);
    
    public static final LocalTime CIERRE = LocalTime.of(20, 0);

    
    private final String nombre;
   
    private final ArrayList<Veterinario> veterinarios;
    
    private final ArrayList<Mascota> mascotas;
    
    private final ArrayList<CitaVeterinaria> historial;


    public Clinica(String nombre) throws ArgumentoException {
        if (nombre == null || nombre.isBlank()) {
            throw new ArgumentoException("El nombre de la clínica no puede ser nulo ni vacío.");
        }
        this.nombre = nombre.trim();
        this.veterinarios = new ArrayList<>();
        this.mascotas = new ArrayList<>();
        this.historial = new ArrayList<>();
    }

  
    public String getNombre() {
        return nombre;
    }


    public static boolean abre(LocalDate fecha) throws ArgumentoException {
        if (fecha == null) {
            throw new ArgumentoException("La fecha no puede ser nula.");
        }
        return fecha.getDayOfWeek() != DayOfWeek.SUNDAY;
    }


    public void addVeterinario(Veterinario v) throws ClinicaException, ArgumentoException {
        if (v == null) {
            throw new ArgumentoException("El veterinario no puede ser nulo.");
        }
        if (buscarVeterinario(v.getCodigo()) != null) {
            throw new ClinicaException("Ya existe un veterinario con el código " + v.getCodigo());
        }
        veterinarios.add(v);
    }

  
    public void addMascota(Mascota m) throws ClinicaException, ArgumentoException {
        if (m == null) {
            throw new ArgumentoException("La mascota no puede ser nula.");
        }
        if (buscarMascota(m.getId()) != null) {
            throw new ClinicaException("Ya existe una mascota con el identificador " + m.getId());
        }
        mascotas.add(m);
    }

  
    public void addHistorial(CitaVeterinaria c) throws ArgumentoException {
        if (c == null) {
            throw new ArgumentoException("La cita no puede ser nula.");
        }
        historial.add(c);
    }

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

 
    public ArrayList<Veterinario> getVeterinarios() {
        return new ArrayList<>(veterinarios);
    }


    public ArrayList<Mascota> getMascotas() {
        return new ArrayList<>(mascotas);
    }


    public ArrayList<CitaVeterinaria> getHistorial() {
        return new ArrayList<>(historial);
    }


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


    private static void ordenar(ArrayList<CitaVeterinaria> citas) {
        citas.sort(Comparator.comparing(CitaVeterinaria::getFecha)
                .thenComparing(CitaVeterinaria::getInicio));
    }


    public static String euros(int centimos) {
        long abs = Math.abs((long) centimos);
        String signo = centimos < 0 ? "-" : "";
        return signo + (abs / 100) + "," + String.format("%02d", abs % 100) + " €";
    }
}
