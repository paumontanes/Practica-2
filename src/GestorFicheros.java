import java.io.BufferedWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

public class GestorFicheros {

    public static final String FICHERO = "clinica.dat";

    private GestorFicheros() {
    }

    /**
     * Guarda los datos de la clínica en el fichero clinica.dat del directorio indicado, con un
     * único ObjectOutputStream. Escribe, en este orden: la lista de veterinarios (con su agenda y
     * sus citas pendientes), la lista de mascotas y el historial. Se usa un único flujo para que
     * se conserven las referencias compartidas: las citas apuntan a los mismos objetos Mascota y
     * Veterinario que las listas. El nombre de la clínica no se guarda.
     *
     * <p>Pre: clinica y directorio no son null.<br>
     * Post: el directorio existe y contiene clinica.dat con los datos de la clínica; la clínica no
     * cambia.
     *
     * @param clinica   clínica que se guarda
     * @param directorio directorio donde se escribe clinica.dat (se crea si no existe)
     * @throws IOException si falla la escritura
     * @throws ArgumentoException si clinica o directorio son null
     */
    public static void guardar(Clinica clinica, Path directorio)
            throws IOException, ArgumentoException {
        if (clinica == null || directorio == null) {
            throw new ArgumentoException("La clínica y el directorio no pueden ser null.");
        }
        Files.createDirectories(directorio);
        try (ObjectOutputStream out =
                     new ObjectOutputStream(Files.newOutputStream(directorio.resolve(FICHERO)))) {
            out.writeObject(clinica.getVeterinarios());
            out.writeObject(clinica.getMascotas());
            out.writeObject(clinica.getHistorial());
        }
    }

    /**
     * Carga una clínica de clinica.dat con un único ObjectInputStream, leyendo en el mismo orden
     * que guardar, y la reconstruye con addVeterinario, addMascota y addHistorial.
     *
     * <p>Pre: nombre no es null ni vacío ∧ directorio no es null ∧ existe directorio/clinica.dat y
     * contiene una clínica guardada por esta versión del programa.<br>
     * Post: r es una clínica con ese nombre, los mismos veterinarios (con sus agendas), mascotas e
     * historial que se guardaron; cada cita apunta a los mismos objetos Mascota y Veterinario que
     * las listas de r.
     *
     * @param nombre    nombre de la clínica (no se guarda en el fichero)
     * @param directorio directorio donde está clinica.dat
     * @return la clínica cargada
     * @throws IOException si falla la lectura o el fichero no existe
     * @throws ClinicaException si el fichero no contiene una clínica (clase desconocida, objeto
     *         de otro tipo o datos incoherentes)
     * @throws ArgumentoException si nombre o directorio no son válidos
     */
    public static Clinica cargar(String nombre, Path directorio)
            throws IOException, ClinicaException, ArgumentoException {
        if (nombre == null || nombre.isBlank() || directorio == null) {
            throw new ArgumentoException("El nombre y el directorio no pueden ser null ni vacíos.");
        }
        Path fichero = directorio.resolve(FICHERO);
        Object veterinarios;
        Object mascotas;
        Object historial;
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(fichero))) {
            veterinarios = in.readObject();
            mascotas = in.readObject();
            historial = in.readObject();
        } catch (ClassNotFoundException e) {
            throw new ClinicaException("El fichero " + FICHERO + " no contiene una clínica: "
                    + "clase desconocida " + e.getMessage());
        }
        if (!(veterinarios instanceof ArrayList<?>) || !(mascotas instanceof ArrayList<?>)
                || !(historial instanceof ArrayList<?>)) {
            throw new ClinicaException("El fichero " + FICHERO + " no contiene una clínica");
        }
        Clinica clinica = new Clinica(nombre);
        for (Object o : (ArrayList<?>) veterinarios) {
            if (!(o instanceof Veterinario)) {
                throw new ClinicaException("El fichero " + FICHERO + " no contiene veterinarios válidos");
            }
            clinica.addVeterinario((Veterinario) o);
        }
        for (Object o : (ArrayList<?>) mascotas) {
            if (!(o instanceof Mascota)) {
                throw new ClinicaException("El fichero " + FICHERO + " no contiene mascotas válidas");
            }
            clinica.addMascota((Mascota) o);
        }
        for (Object o : (ArrayList<?>) historial) {
            if (!(o instanceof CitaVeterinaria)) {
                throw new ClinicaException("El fichero " + FICHERO + " no contiene un historial válido");
            }
            clinica.addHistorial((CitaVeterinaria) o);
        }
        return clinica;
    }

    public static void escribirInforme(Clinica clinica, LocalDate desde, LocalDate hasta, Path fichero)
            throws IOException, ArgumentoException {
        if (clinica == null || desde == null || hasta == null || fichero == null) {
            throw new ArgumentoException("Ningún argumento para generar el informe puede ser null.");
        }
        if (desde.isAfter(hasta)) {
            throw new ArgumentoException("La fecha 'desde' no puede ser posterior a 'hasta'.");
        }

        ArrayList<CitaVeterinaria> citas = clinica.historialEntre(desde, hasta);

        int atendidas = 0;
        int noPresentados = 0;
        int canceladas = 0;
        int minutosTotales = 0;
        int ingresosTotales = 0;

        int numConsultas = 0;
        int ingresosConsultas = 0;
        int numCirugias = 0;
        int ingresosCirugias = 0;

        int[] citasPorEspecie = new int[Especie.values().length];

        for (CitaVeterinaria c : citas) {
            if (c.getResultado() == Resultado.ATENDIDA) {
                atendidas++;
                minutosTotales += c.getDuracion();
                ingresosTotales += c.ingreso();

                if (c instanceof Consulta) {
                    numConsultas++;
                    ingresosConsultas += c.ingreso();
                } else if (c instanceof Cirugia) {
                    numCirugias++;
                    ingresosCirugias += c.ingreso();
                }

                Especie esp = c.getMascota().getEspecie();
                citasPorEspecie[esp.ordinal()]++;
            } else if (c.getResultado() == Resultado.NO_PRESENTADO) {
                noPresentados++;
            } else if (c.getResultado() == Resultado.CANCELADA) {
                canceladas++;
            }
        }

        double tasaNoPresentados = (atendidas + noPresentados) > 0
                ? (noPresentados * 100.0) / (atendidas + noPresentados)
                : 0.0;

        int diasApertura = contarDiasApertura(desde, hasta);
        int minutosJornada = (int) Clinica.APERTURA.until(Clinica.CIERRE, java.time.temporal.ChronoUnit.MINUTES);
        int capacidadTotalVet = diasApertura * minutosJornada;

        // Mascota con más citas atendidas (en caso de empate, la primera dada de alta)
        Mascota mejorMascota = null;
        int maxCitasMascota = 0;
        for (Mascota m : clinica.getMascotas()) {
            int cuenta = 0;
            for (CitaVeterinaria c : citas) {
                if (c.getResultado() == Resultado.ATENDIDA && c.getMascota().equals(m)) {
                    cuenta++;
                }
            }
            if (cuenta > maxCitasMascota) {
                maxCitasMascota = cuenta;
                mejorMascota = m;
            }
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        if (fichero.getParent() != null) {
            Files.createDirectories(fichero.getParent());
        }

        Locale es = Locale.forLanguageTag("es-ES");
        String linea = "=".repeat(70);

        try (BufferedWriter out = Files.newBufferedWriter(fichero)) {
            out.write(linea);
            out.newLine();
            out.write("INFORME DE ACTIVIDAD - " + clinica.getNombre());
            out.newLine();
            out.write("Periodo: " + desde.format(fmt) + " a " + hasta.format(fmt));
            out.newLine();
            out.write(linea);
            out.newLine();
            out.newLine();

            out.write("RESUMEN");
            out.newLine();
            out.write(String.format("  %-28s%12s", "Citas atendidas", atendidas));
            out.newLine();
            out.write(String.format("  %-28s%12s", "No presentados", noPresentados));
            out.newLine();
            out.write(String.format("  %-28s%12s", "Canceladas", canceladas));
            out.newLine();
            out.write(String.format("  %-28s%12s", "Tasa de no presentados",
                    String.format(es, "%.1f %%", tasaNoPresentados)));
            out.newLine();
            out.write(String.format("  %-28s%12s", "Tiempo atendido", formatearTiempo(minutosTotales)));
            out.newLine();
            out.write(String.format("  %-28s%12s", "INGRESOS", Clinica.euros(ingresosTotales)));
            out.newLine();
            out.newLine();

            out.write("ACTIVIDAD POR VETERINARIO");
            out.newLine();
            out.write(String.format("  %-5s %-20s %9s %12s %10s %10s",
                    "Cód.", "Nombre", "Atendidas", "Tiempo", "Ocupación", "Ingresos"));
            out.newLine();

            for (Veterinario v : clinica.getVeterinarios()) {
                int vetAtendidas = 0;
                int vetMinutos = 0;
                int vetIngresos = 0;
                for (CitaVeterinaria c : citas) {
                    if (c.getResultado() == Resultado.ATENDIDA && c.getVeterinario().equals(v)) {
                        vetAtendidas++;
                        vetMinutos += c.getDuracion();
                        vetIngresos += c.ingreso();
                    }
                }
                double ocupacion = capacidadTotalVet > 0
                        ? (vetMinutos * 100.0) / capacidadTotalVet
                        : 0.0;

                out.write(String.format("  %-5s %-20s %9d %12s %10s %10s",
                        v.getCodigo(),
                        v.getNombre(),
                        vetAtendidas,
                        formatearTiempo(vetMinutos),
                        String.format(es, "%.1f %%", ocupacion),
                        Clinica.euros(vetIngresos)));
                out.newLine();
            }
            out.newLine();

            out.write("CITAS ATENDIDAS POR TIPO");
            out.newLine();
            out.write(String.format("  %-16s%2d%12s", "Consulta", numConsultas, Clinica.euros(ingresosConsultas)));
            out.newLine();
            out.write(String.format("  %-16s%2d%12s", "Cirugía", numCirugias, Clinica.euros(ingresosCirugias)));
            out.newLine();
            out.newLine();

            out.write("CITAS ATENDIDAS POR ESPECIE");
            out.newLine();
            for (Especie e : Especie.values()) {
                out.write(String.format("  %-16s%2d", e.getNombre(), citasPorEspecie[e.ordinal()]));
                out.newLine();
            }
            out.newLine();

            out.write("MASCOTA CON MÁS CITAS ATENDIDAS");
            out.newLine();
            if (mejorMascota == null) {
                out.write("  Ninguna");
            } else {
                out.write(String.format("  %s %s (%s) %s: %d %s",
                        mejorMascota.getId(),
                        mejorMascota.getNombre(),
                        mejorMascota.getEspecie().getNombre(),
                        mejorMascota.getPropietario(),
                        maxCitasMascota,
                        maxCitasMascota == 1 ? "cita" : "citas"));
            }
            out.newLine();
        }
    }

    private static int contarDiasApertura(LocalDate desde, LocalDate hasta) throws ArgumentoException {
        int dias = 0;
        for (LocalDate f = desde; !f.isAfter(hasta); f = f.plusDays(1)) {
            if (Clinica.abre(f)) {
                dias++;
            }
        }
        return dias;
    }

    private static String formatearTiempo(int minutos) {
        int h = minutos / 60;
        int m = minutos % 60;
        return String.format("%d h %02d min", h, m);
    }
}