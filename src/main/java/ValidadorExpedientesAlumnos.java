import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;

/** Captura, valida y conserva expedientes de alumnos en un arreglo. */
public class ValidadorExpedientesAlumnos {
    private static final int MAX_EXPEDIENTES = 100;
    private static final int EDAD_MIN = 3;
    private static final int EDAD_MAX = 100;
    private static final double PROMEDIO_MIN = 0.0;
    private static final double PROMEDIO_MAX = 10.0;

    /** Entidad compuesta: los datos relacionados de un alumno se modelan juntos. */
    static final class ExpedienteAlumno {
        final String matricula;
        final String nombre;
        final LocalDate fechaNacimiento;
        final int edad;
        final double promedio;
        final boolean activo;
        final char nivel;

        ExpedienteAlumno(String matricula, String nombre, LocalDate fechaNacimiento,
                         int edad, double promedio, boolean activo, char nivel) {
            this.matricula = matricula;
            this.nombre = nombre;
            this.fechaNacimiento = fechaNacimiento;
            this.edad = edad;
            this.promedio = promedio;
            this.activo = activo;
            this.nivel = nivel;
        }

        @Override public String toString() {
            return String.format(Locale.ROOT,
                    "%s | %s | nacimiento=%s | edad=%d | promedio=%.2f | activo=%s | nivel=%c",
                    matricula, nombre, fechaNacimiento, edad, promedio, activo, nivel);
        }
    }

    static final class Resultado {
        final ExpedienteAlumno expediente;
        final String error;
        private Resultado(ExpedienteAlumno expediente, String error) {
            this.expediente = expediente;
            this.error = error;
        }
        static Resultado valido(ExpedienteAlumno e) { return new Resultado(e, null); }
        static Resultado invalido(String mensaje) { return new Resultado(null, mensaje); }
        boolean esValido() { return expediente != null; }
    }

    /**
     * Entrada: siete campos separados por punto y coma:
     * matrícula;nombre;AAAA-MM-DD;edad;promedio;true|false;P|S|U.
     * Salida: expediente validado o causa de rechazo. Revisa un número fijo de campos.
     */
    static Resultado validar(String linea) {
        if (linea == null || linea.trim().isEmpty())
            return Resultado.invalido("registro vacío");
        String[] c = linea.split(";", -1);
        if (c.length != 7)
            return Resultado.invalido("se requieren 7 campos separados por ;");
        for (int i = 0; i < c.length; i++) c[i] = c[i].trim();
        for (int i = 0; i < c.length; i++)
            if (c[i].isEmpty()) return Resultado.invalido("falta el campo " + (i + 1));

        if (!c[0].matches("[A-Za-z0-9-]{4,20}"))
            return Resultado.invalido("matrícula: use 4 a 20 letras, números o guiones");
        if (c[1].length() > 80)
            return Resultado.invalido("nombre supera 80 caracteres");
        try {
            LocalDate nacimiento = LocalDate.parse(c[2]);
            int edad = Integer.parseInt(c[3]);
            double promedio = Double.parseDouble(c[4]);
            String bool = c[5].toLowerCase(Locale.ROOT);
            if (!bool.equals("true") && !bool.equals("false"))
                return Resultado.invalido("activo debe ser true o false");
            if (c[6].length() != 1 || "PSU".indexOf(c[6].charAt(0)) < 0)
                return Resultado.invalido("nivel debe ser P, S o U");
            if (nacimiento.isAfter(LocalDate.now()))
                return Resultado.invalido("la fecha de nacimiento no puede ser futura");
            if (edad < EDAD_MIN || edad > EDAD_MAX)
                return Resultado.invalido("edad fuera del rango 3 a 100");
            if (!Double.isFinite(promedio) || promedio < PROMEDIO_MIN || promedio > PROMEDIO_MAX)
                return Resultado.invalido("promedio fuera del rango 0 a 10");
            return Resultado.valido(new ExpedienteAlumno(c[0], c[1], nacimiento, edad,
                    promedio, Boolean.parseBoolean(bool), c[6].charAt(0)));
        } catch (DateTimeParseException e) {
            return Resultado.invalido("fecha inválida; use AAAA-MM-DD");
        } catch (NumberFormatException e) {
            return Resultado.invalido("edad o promedio tiene un formato numérico inválido");
        }
    }

    public static void main(String[] args) {
        ExpedienteAlumno[] expedientes = new ExpedienteAlumno[MAX_EXPEDIENTES];
        int cantidad = 0;
        try (Scanner sc = new Scanner(System.in)) {
            System.out.println("Validador de expedientes de alumnos");
            System.out.println("Formato: matrícula;nombre;AAAA-MM-DD;edad;promedio;true|false;P|S|U");
            System.out.println("Nivel: P=primaria, S=secundaria, U=universidad.");
            System.out.println("Escriba FIN para terminar (máximo " + MAX_EXPEDIENTES + " expedientes).");
            while (cantidad < MAX_EXPEDIENTES) {
                System.out.print("> ");
                if (!sc.hasNextLine()) break;
                String linea = sc.nextLine();
                if (linea.trim().equalsIgnoreCase("FIN")) break;
                Resultado r = validar(linea);
                if (r.esValido()) {
                    boolean duplicada = false;
                    for (int i = 0; i < cantidad; i++)
                        if (expedientes[i].matricula.equalsIgnoreCase(r.expediente.matricula)) {
                            duplicada = true;
                            break;
                        }
                    if (duplicada) System.out.println("INVÁLIDO: matrícula duplicada");
                    else {
                        expedientes[cantidad++] = r.expediente;
                        System.out.println("VÁLIDO: " + r.expediente);
                    }
                } else System.out.println("INVÁLIDO: " + r.error);
            }
        }
        System.out.println("\nResumen: " + cantidad + " expediente(s) válido(s) almacenado(s).");
        for (int i = 0; i < cantidad; i++) System.out.println((i + 1) + ". " + expedientes[i]);
        if (cantidad == MAX_EXPEDIENTES) System.out.println("Se alcanzó la capacidad máxima.");
    }
}