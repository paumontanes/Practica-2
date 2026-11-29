import java.time.LocalDate;
import java.time.LocalTime;

import java.time.LocalDateTime;
import java.nio.file.Path;

public class Main {


    public static void main(String[] args) throws ArgumentoException {


        Clinica clinica = null;

        try {
            clinica = GestorFicheros.cargar(
                    "Clínica Veterinaria", java.nio.file.Path.of("datos"));
            IO.println("Datos cargados correctamente");

        } catch (java.nio.file.NoSuchFileException e) {
            IO.println("No hay datos guardados");

        } catch (Exception e) {
            IO.println("Error al cargar: " + e.getMessage());
        }

        if (clinica == null) {
            clinica = new Clinica("Clínica Veterinaria");

            try {
                clinica.addVeterinario(new Veterinario(
                        "V1", "Laura Martín", Especialidad.GENERAL));
                clinica.addVeterinario(new Veterinario(
                        "V2", "Pablo Ortega", Especialidad.CIRUGIA));
                clinica.addVeterinario(new Veterinario(
                        "V3", "Elena Sanz", Especialidad.EXOTICOS));

                clinica.addMascota(new Mascota("M001", "Toby", "Ana García",
                        Especie.PERRO, LocalDate.of(2020, 3, 15), 28000));
                clinica.addMascota(new Mascota("M002", "Misi", "Bruno López",
                        Especie.GATO, LocalDate.of(2022, 6, 1), 4000));
                clinica.addMascota(new Mascota("M003", "Kiwi", "Carla Ruiz",
                        Especie.EXOTICO, LocalDate.of(2024, 1, 10), 1800));
                clinica.addMascota(new Mascota("M004", "Luna", "Diego Martín",
                        Especie.PERRO, LocalDate.of(2025, 2, 20), 8000));

            } catch (ClinicaException e) {
                IO.println(e.getMessage());
                return;
            }
        }


        int opcion = -1;

        while (opcion != 0) {
            mostrarMenu();

            String entrada = IO.readln("Elige una opción: ");

            try {
                opcion = Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                IO.println("Debes introducir un número");
                continue;
            }


            if (opcion == 0) {
                try {
                    GestorFicheros.guardar(clinica, Path.of("datos"));
                    IO.println("Datos guardados correctamente");
                    IO.println("Saliendo del programa...");
                } catch (Exception e) {
                    IO.println("Error al guardar: " + e.getMessage());
                    opcion = -1;
                }
            } else if (opcion == 1) {
                for (Veterinario v : clinica.getVeterinarios()) {
                    IO.println(v);
                }
            } else if (opcion == 2) {
                for (Mascota m : clinica.getMascotas()) {
                    IO.println(m + ", edad: " + m.getEdad(LocalDate.now()) + " años");
                }

            } else if (opcion == 3) {

                boolean correcto = false;

                while (!correcto) {
                    try {
                        String id = IO.readln("Identificador: ");
                        String nombre = IO.readln("Nombre: ");
                        String propietario = IO.readln("Propietario: ");

                        String tipo = IO.readln("Especie (PERRO, GATO, EXOTICO): ");
                        Especie especie = Especie.valueOf(tipo.toUpperCase());

                        String fecha = IO.readln("Nacimiento (AAAA-MM-DD): ");
                        LocalDate nacimiento = LocalDate.parse(fecha);

                        int peso = Integer.parseInt(IO.readln("Peso en gramos: "));

                        Mascota mascotaNueva = new Mascota(
                                id, nombre, propietario, especie, nacimiento, peso);

                        clinica.addMascota(mascotaNueva);

                        IO.println("Mascota añadida correctamente");
                        correcto = true;

                    } catch (Exception e) {
                        IO.println("Datos incorrectos: " + e.getMessage());
                        IO.println("Vuelve a intentarlo");
                    }
                }

            } else if (opcion == 4) {

                boolean correcto = false;

                while (!correcto) {
                    try {
                        String codigo = IO.readln("Código del veterinario: ");
                        Veterinario v = clinica.buscarVeterinario(codigo);

                        if (v == null) {
                            IO.println("Veterinario no encontrado");
                        } else {
                            String textoFecha = IO.readln("Fecha (AAAA-MM-DD): ");
                            LocalDate fechaAgenda = LocalDate.parse(textoFecha);

                            for (Cita c : v.getAgenda().getCitasDel(fechaAgenda)) {
                                IO.println(c);
                            }

                            IO.println("Tiempo libre: " +
                                    v.getAgenda().getTiempoLibre(fechaAgenda) + " minutos");

                            correcto = true;
                        }

                    } catch (Exception e) {
                        IO.println("Datos incorrectos: " + e.getMessage());
                    }
                }


            } else if (opcion == 5) {

                boolean correcto = false;

                while (!correcto) {
                    try {
                        String tipo = IO.readln("Tipo (1 Consulta, 2 Cirugía): ");
                        String codigo = IO.readln("Código del veterinario: ");
                        String id = IO.readln("Identificador de la mascota: ");

                        Veterinario v = clinica.buscarVeterinario(codigo);
                        Mascota m = clinica.buscarMascota(id);

                        if (v == null || m == null) {
                            IO.println("Veterinario o mascota no encontrados");
                            continue;
                        }

                        LocalDate fecha = LocalDate.parse(
                                IO.readln("Fecha (AAAA-MM-DD): "));

                        LocalTime hora = LocalTime.parse(
                                IO.readln("Hora (HH:mm): "));

                        CitaVeterinaria citaNueva;

                        if (tipo.equals("1")) {
                            String motivo = IO.readln("Motivo: ");
                            citaNueva = new Consulta(m, v, fecha, hora, motivo);

                        } else if (tipo.equals("2")) {
                            int duracion = Integer.parseInt(
                                    IO.readln("Duración en minutos: "));

                            String intervencion = IO.readln("Intervención: ");

                            citaNueva = new Cirugia(m, v, fecha, hora,
                                    duracion, intervencion);

                        } else {
                            IO.println("Tipo incorrecto");
                            continue;
                        }

                        clinica.programar(citaNueva, LocalDateTime.now());

                        IO.println("Cita reservada correctamente");
                        correcto = true;

                    } catch (ClinicaException e) {
                        IO.println(e.getMessage());
                        correcto = true;

                    } catch (Exception e) {
                        IO.println("Datos incorrectos. Inténtalo otra vez");
                    }
                }

            } else if (opcion == 6) {

                boolean correcto = false;

                while (!correcto) {
                    try {
                        String codigo = IO.readln("Código del veterinario: ");
                        String id = IO.readln("Identificador de la mascota: ");

                        LocalDate fecha = LocalDate.parse(
                                IO.readln("Fecha de la cita (AAAA-MM-DD): "));

                        clinica.cancelar(codigo, id, fecha, LocalDateTime.now());

                        IO.println("Cita cancelada correctamente");
                        correcto = true;

                    } catch (ClinicaException e) {
                        IO.println(e.getMessage());
                        correcto = true;

                    } catch (Exception e) {
                        IO.println("Datos incorrectos. Inténtalo otra vez");
                    }
                }


            } else if (opcion == 7) {

                boolean correcto = false;

                while (!correcto) {
                    try {
                        String codigo = IO.readln("Código del veterinario: ");
                        String id = IO.readln("Identificador de la mascota: ");

                        LocalDate fecha = LocalDate.parse(
                                IO.readln("Fecha de la cita (AAAA-MM-DD): "));

                        String notas = IO.readln("Notas de la consulta: ");

                        CitaVeterinaria cita = clinica.atender(
                                codigo, id, fecha, notas, LocalDateTime.now());

                        IO.println("Cita atendida correctamente");
                        IO.println("Ingreso: " + Clinica.euros(cita.ingreso()));

                        correcto = true;

                    } catch (ClinicaException e) {
                        IO.println(e.getMessage());
                        correcto = true;

                    } catch (Exception e) {
                        IO.println("Datos incorrectos. Inténtalo otra vez");
                    }
                }

            } else if (opcion == 8) {

                boolean correcto = false;

                while (!correcto) {
                    try {
                        String codigo = IO.readln("Código del veterinario: ");
                        String id = IO.readln("Identificador de la mascota: ");

                        LocalDate fecha = LocalDate.parse(
                                IO.readln("Fecha de la cita (AAAA-MM-DD): "));

                        clinica.noPresentado(codigo, id, fecha, LocalDateTime.now());

                        IO.println("Cita marcada como no presentada");
                        correcto = true;

                    } catch (ClinicaException e) {
                        IO.println(e.getMessage());
                        correcto = true;

                    } catch (Exception e) {
                        IO.println("Datos incorrectos. Inténtalo otra vez");
                    }
                }


            } else if (opcion == 9) {

                boolean correcto = false;

                while (!correcto) {
                    try {
                        Especialidad e = Especialidad.valueOf(
                                IO.readln("Especialidad (GENERAL, CIRUGIA, EXOTICOS): ").toUpperCase());

                        LocalDate fecha = LocalDate.parse(
                                IO.readln("Fecha (AAAA-MM-DD): "));

                        int duracion = Integer.parseInt(IO.readln("Duración: "));

                        Veterinario v = clinica.veterinarioConPrimerHueco(e, fecha, duracion);

                        if (v == null) {
                            IO.println("No hay huecos disponibles");
                        } else {
                            IO.println("Veterinario: " + v.getNombre());
                            IO.println("Hora: " + v.getAgenda().primerHueco(fecha, duracion));
                        }

                        correcto = true;

                    } catch (IllegalArgumentException e) {
                        IO.println("Dato incorrecto. Inténtalo otra vez");

                    } catch (java.time.format.DateTimeParseException e) {
                        IO.println("Fecha incorrecta. Inténtalo otra vez");

                    } catch (Exception e) {
                        IO.println("Error: " + e.getMessage());
                        correcto = true;
                    }
                }
            } else if (opcion == 10) {

                String id = IO.readln("Identificador de la mascota: ");
                boolean encontrada = false;

                for (CitaVeterinaria c : clinica.getHistorial()) {
                    if (c.getMascota().getId().equals(id)) {
                        IO.println(c);
                        encontrada = true;
                    }
                }

                if (!encontrada) {
                    IO.println("No hay historial");
                }


            } else if (opcion == 11) {

                boolean correcto = false;

                while (!correcto) {
                    try {
                        LocalDate desde = LocalDate.parse(
                                IO.readln("Fecha inicial (AAAA-MM-DD): "));
                        LocalDate hasta = LocalDate.parse(
                                IO.readln("Fecha final (AAAA-MM-DD): "));

                        GestorFicheros.escribirInforme(clinica, desde, hasta,
                                Path.of("datos", "informe_" + desde + "_" + hasta + ".txt"));

                        IO.println("Informe guardado correctamente");
                        correcto = true;

                    } catch (java.time.format.DateTimeParseException e) {
                        IO.println("Fecha incorrecta. Inténtalo otra vez");

                    } catch (Exception e) {
                        IO.println("Error: " + e.getMessage());
                        correcto = true;
                    }
                }


            } else {
                IO.println("Opción no válida");
            }
        }


    }


    private static void mostrarMenu() {
        System.out.println("\n--- CLÍNICA VETERINARIA ---");
        System.out.println("1. Ver veterinarios");
        System.out.println("2. Ver mascotas");
        System.out.println("3. Dar de alta una mascota");
        System.out.println("4. Ver la agenda de un veterinario");
        System.out.println("5. Pedir cita");
        System.out.println("6. Cancelar una cita");
        System.out.println("7. Atender una cita");
        System.out.println("8. Marcar como no presentada");
        System.out.println("9. Buscar el primer hueco");
        System.out.println("10. Ver el historial clínico");
        System.out.println("11. Informe de actividad");
        System.out.println("0. Guardar y salir");
    }

}