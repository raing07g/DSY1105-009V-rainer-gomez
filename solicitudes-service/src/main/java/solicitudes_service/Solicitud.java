package solicitudes_service;

import jakarta.persistence.*;

@Entity
@Table(name = "solicitudes")
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombreSolicitante;
    private String correo;
    private String proyectoInteres;
    private String estado; // Ejemplo: "Pendiente", "Contactado"

    public Solicitud() {}

    public Solicitud(String nombreSolicitante, String correo, String proyectoInteres, String estado) {
        this.nombreSolicitante = nombreSolicitante;
        this.correo = correo;
        this.proyectoInteres = proyectoInteres;
        this.estado = estado;
    }

    // Getters y Setters obligatorios para Spring y Retrofit
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombreSolicitante() { return nombreSolicitante; }
    public void setNombreSolicitante(String nombreSolicitante) { this.nombreSolicitante = nombreSolicitante; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getProyectoInteres() { return proyectoInteres; }
    public void setProyectoInteres(String proyectoInteres) { this.proyectoInteres = proyectoInteres; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}