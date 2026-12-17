package org.example.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Nota de un alumno. Muchas notas pertenecen a un mismo alumno (lado N de la relación).
 */
@Entity
@Table(name = "nota")
@Getter
@Setter
@NoArgsConstructor
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "asignatura", nullable = false, length = 80)
    private String asignatura;

    @Column(name = "valor", nullable = false)
    private double valor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alumno_id", nullable = false)
    private Alumno alumno;

    public Nota(String asignatura, double valor) {
        this.asignatura = asignatura;
        this.valor = valor;
    }

    @Override
    public String toString() {
        return "Nota{asignatura='" + asignatura + "', valor=" + valor + "}";
    }
}
