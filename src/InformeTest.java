import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class InformeTest {

    @TempDir
    Path tempDir;

    @Test
    void testInformeEscenarioEjemplo() throws Exception {
        Clinica clinica = new Clinica("Clínica Veterinaria");
        Veterinario v1 = new Veterinario("V1", "Laura Martín", Especialidad.GENERAL);
        Veterinario v2 = new Veterinario("V2", "Pablo Ortega", Especialidad.CIRUGIA);
        Veterinario v3 = new Veterinario("V3", "Elena Sanz", Especialidad.EXOTICOS);
        clinica.addVeterinario(v1);
        clinica.addVeterinario(v2);
        clinica.addVeterinario(v3);

        Mascota m1 = new Mascota("M001", "Toby", "Ana García", Especie.PERRO, LocalDate.of(2020, 3, 15), 28000);
        Mascota m2 = new Mascota("M002", "Misi", "Bruno López", Especie.GATO, LocalDate.of(2022, 6, 1), 4000);
        Mascota m3 = new Mascota("M003", "Kiwi", "Carla Ruiz", Especie.EXOTICO, LocalDate.of(2024, 1, 10), 1800);
        Mascota m4 = new Mascota("M004", "Luna", "Diego Martín", Especie.PERRO, LocalDate.of(2025, 2, 20), 8000);
        clinica.addMascota(m1);
        clinica.addMascota(m2);
        clinica.addMascota(m3);
        clinica.addMascota(m4);

        CitaVeterinaria c1 = new Consulta(m1, v1, LocalDate.of(2026, 10, 19), LocalTime.of(9, 0), "Cojera");
        c1.terminar(Resultado.ATENDIDA, "Esguince leve, reposo");
        clinica.addHistorial(c1);

        CitaVeterinaria c2 = new Consulta(m3, v3, LocalDate.of(2026, 10, 19), LocalTime.of(10, 0), "Revisión anual");
        c2.terminar(Resultado.ATENDIDA, "Sano");
        clinica.addHistorial(c2);

        CitaVeterinaria c3 = new Cirugia(m1, v2, LocalDate.of(2026, 10, 20), LocalTime.of(9, 0), 120, "Extirpación quiste");
        c3.terminar(Resultado.ATENDIDA, "Sin complicaciones");
        clinica.addHistorial(c3);

        CitaVeterinaria c4 = new Consulta(m4, v1, LocalDate.of(2026, 10, 21), LocalTime.of(11, 0), "Vómitos");
        c4.terminar(Resultado.NO_PRESENTADO, "");
        clinica.addHistorial(c4);

        CitaVeterinaria c5 = new Consulta(m2, v1, LocalDate.of(2026, 10, 22), LocalTime.of(12, 0), "Pérdida de apetito");
        c5.terminar(Resultado.CANCELADA, "");
        clinica.addHistorial(c5);

        Path informe = tempDir.resolve("informe_2026-10-19_2026-10-25.txt");
        GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), informe);

        String contenido = Files.readString(informe);
        assertTrue(contenido.contains("25,0 %"));
        assertTrue(contenido.contains("3 h 15 min"));
        assertTrue(contenido.contains("292,00 €"));
        assertTrue(contenido.contains("0,8 %"));
        assertTrue(contenido.contains("3,0 %"));
        assertTrue(contenido.contains("1,1 %"));
        assertTrue(contenido.contains("M001 Toby (Perro) Ana García: 2 citas"));
    }

    @Test
    void testInformeSinActividad() throws Exception {
        Clinica clinica = new Clinica("Clínica Veterinaria");
        clinica.addVeterinario(new Veterinario("V1", "Laura Martín", Especialidad.GENERAL));

        Path informe = tempDir.resolve("informe_vacio.txt");
        GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 7), informe);

        String contenido = Files.readString(informe);
        assertTrue(contenido.contains("0,0 %"));
        assertTrue(contenido.contains("0 h 00 min"));
        assertTrue(contenido.contains("0,00 €"));
        assertTrue(contenido.contains("Ninguna"));
    }
}