package org.example;

import org.example.models.Alumno;
import org.example.models.Nota;
import org.example.repositories.AlumnoRepository;
import org.example.service.AlumnoService;

import java.util.List;

public class Main {
    static void main() {
        var sf = SessionFactoryProvider.getSessionFactory();
        AlumnoService service = new AlumnoService(sf, new AlumnoRepository(sf));

        try {
            service.cargarDatosDePrueba();

            System.out.println("=== Todos los alumnos (" + service.listarTodos().size() + ") ===");
            imprimir(service.listarTodos());

            System.out.println("=== Búsqueda por nombre: Ana ===");
            List<Alumno> resultados = service.buscarPorNombre("Ana");
            if (resultados.isEmpty()) {
                System.out.println("No existe ningún alumno con ese nombre.");
            } else {
                imprimir(resultados);
            }
        } finally {
            SessionFactoryProvider.cerrar();
        }
    }

    private static void imprimir(List<Alumno> alumnos) {
        for (Alumno alumno : alumnos) {
            System.out.println(alumno.getNombre());
            for (Nota nota : alumno.getNotas()) {
                System.out.println("   - " + nota.getAsignatura() + ": " + nota.getValor());
            }
        }
    }
}
