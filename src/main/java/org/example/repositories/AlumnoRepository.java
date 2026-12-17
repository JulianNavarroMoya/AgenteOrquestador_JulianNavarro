package org.example.repositories;

import org.example.models.Alumno;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de {@link Alumno} con los métodos necesarios: guardar, listar y buscar por nombre.
 *
 * <p>Usa {@code getCurrentSession()}: requiere transacción activa, que abre y cierra el servicio.</p>
 */
public class AlumnoRepository {

    private final SessionFactory sessionFactory;

    public AlumnoRepository(SessionFactory sf) {
        this.sessionFactory = sf;
    }

    /** Guarda el alumno y, por cascada, sus notas. */
    public void guardar(Alumno alumno) {
        sessionFactory.getCurrentSession().persist(alumno);
    }

    /** Devuelve todos los alumnos con sus notas cargadas (JOIN FETCH evita LazyInitializationException). */
    public List<Alumno> listarTodos() {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT DISTINCT a FROM Alumno a LEFT JOIN FETCH a.notas ORDER BY a.nombre",
                        Alumno.class)
                .getResultList();
    }

    /** Busca alumnos cuyo nombre contenga el texto (sin distinguir mayúsculas), con sus notas cargadas. */
    public List<Alumno> buscarPorNombre(String texto) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT DISTINCT a FROM Alumno a LEFT JOIN FETCH a.notas " +
                        "WHERE lower(a.nombre) LIKE lower(:texto) ORDER BY a.nombre", Alumno.class)
                .setParameter("texto", "%" + texto + "%")
                .getResultList();
    }
}
