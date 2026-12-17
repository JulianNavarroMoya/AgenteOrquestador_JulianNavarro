package org.example.service;

import org.example.models.Alumno;
import org.example.models.Nota;
import org.example.repositories.AlumnoRepository;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class AlumnoService {

    private final SessionFactory sf;
    private final AlumnoRepository alumnoRepository;

    public AlumnoService(SessionFactory sf, AlumnoRepository alumnoRepository) {
        this.sf = sf;
        this.alumnoRepository = alumnoRepository;
    }

    /**
     * Inserta los 4 alumnos de prueba con sus notas. Es idempotente: si un alumno
     * ya existe (por nombre) no se vuelve a insertar, así que ejecutarlo dos veces no duplica datos.
     */
    public void cargarDatosDePrueba() {
        ejecutarEnTransaccion(() -> {
            for (Alumno alumno : crearDatosDePrueba()) {
                boolean yaExiste = alumnoRepository.buscarPorNombre(alumno.getNombre()).stream()
                        .anyMatch(a -> a.getNombre().equalsIgnoreCase(alumno.getNombre()));
                if (!yaExiste) {
                    alumnoRepository.guardar(alumno);
                }
            }
        });
    }

    public List<Alumno> listarTodos() {
        return ejecutarConResultado(alumnoRepository::listarTodos);
    }

    /**
     * @param texto parte del nombre a buscar; no puede ser nulo ni estar vacío
     * @return alumnos cuyo nombre contiene el texto (lista vacía si no hay ninguno)
     */
    public List<Alumno> buscarPorNombre(String texto) {
        validarTexto(texto, "El nombre a buscar no puede estar vacío");
        return ejecutarConResultado(() -> alumnoRepository.buscarPorNombre(texto.trim()));
    }

    private static List<Alumno> crearDatosDePrueba() {
        List<Alumno> alumnos = new ArrayList<>();

        Alumno ana = new Alumno("Ana García");
        ana.addNota(new Nota("Programación", 8.5));
        ana.addNota(new Nota("Bases de datos", 9.0));
        ana.addNota(new Nota("Interfaces", 7.0));
        alumnos.add(ana);

        Alumno luis = new Alumno("Luis Martín");
        luis.addNota(new Nota("Programación", 6.0));
        luis.addNota(new Nota("Bases de datos", 5.5));
        alumnos.add(luis);

        Alumno marta = new Alumno("Marta López");
        marta.addNota(new Nota("Programación", 9.5));
        marta.addNota(new Nota("Bases de datos", 8.0));
        marta.addNota(new Nota("Interfaces", 9.0));
        alumnos.add(marta);

        Alumno pedro = new Alumno("Pedro Ruiz");
        pedro.addNota(new Nota("Programación", 4.5));
        pedro.addNota(new Nota("Interfaces", 6.5));
        pedro.addNota(new Nota("Bases de datos", 5.0));
        alumnos.add(pedro);

        // 30 alumnos adicionales. Las notas se calculan de forma fija (sin azar)
        // para que cada ejecución genere exactamente los mismos datos.
        String[] nombres = {
                "Carlos Sánchez", "Lucía Fernández", "Javier Moreno", "Elena Díaz",
                "Miguel Torres", "Sofía Navarro", "Daniel Romero", "Laura Jiménez",
                "Alejandro Gil", "Paula Herrera", "David Vega", "Claudia Ortiz",
                "Sergio Castro", "Irene Ramos", "Adrián Molina", "Noelia Suárez",
                "Hugo Prieto", "Carmen Delgado", "Pablo Ibáñez", "Rocío Medina",
                "Álvaro Cano", "Patricia Cruz", "Raúl Flores", "Beatriz León",
                "Iván Cabrera", "Marina Campos", "Óscar Vidal", "Silvia Santos",
                "Mario Rubio", "Andrea Peña"
        };
        String[] asignaturas = {"Programación", "Bases de datos", "Interfaces"};

        for (int i = 0; i < nombres.length; i++) {
            Alumno alumno = new Alumno(nombres[i]);
            for (int j = 0; j < asignaturas.length; j++) {
                double valor = 4.0 + ((i * 3 + j * 5) % 61) / 10.0; // entre 4.0 y 10.0
                alumno.addNota(new Nota(asignaturas[j], valor));
            }
            alumnos.add(alumno);
        }

        return alumnos;
    }

    private void ejecutarEnTransaccion(Runnable operacion) {
        ejecutarConResultado(() -> {
            operacion.run();
            return null;
        });
    }

    private <T> T ejecutarConResultado(Supplier<T> operacion) {
        Transaction tx = null;
        try {
            tx = sf.getCurrentSession().beginTransaction();
            T resultado = operacion.get();
            tx.commit();
            return resultado;
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    private static void validarTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
    }
}
