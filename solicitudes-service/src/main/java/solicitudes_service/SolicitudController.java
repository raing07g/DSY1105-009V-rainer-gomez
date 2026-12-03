package solicitudes_service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitudes")
@CrossOrigin(origins = "*")
public class SolicitudController {

    @Autowired
    private SolicitudRepository repository;

    @PostConstruct
    public void initData() {
        if (repository.count() == 0) {
            repository.save(new Solicitud("Constructora Arauco", "innovacion@arauco.cl", "Torre Peñuelas I+D", "Aprobada"));
            repository.save(new Solicitud("Estudio Arquitectura Sur", "proyectos@sur.cl", "Ensayos Estructurales", "Pendiente"));
        }
    }

    @GetMapping
    public List<Solicitud> listarTodas() {
        return repository.findAll();
    }

    @PostMapping
    public Solicitud crear(@RequestBody Solicitud solicitud) {
        if (solicitud.getEstado() == null || solicitud.getEstado().isEmpty()) {
            solicitud.setEstado("Pendiente");
        }
        return repository.save(solicitud);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Solicitud> actualizar(@PathVariable Long id, @RequestBody Solicitud detalles) {
        return repository.findById(id)
                .map(solicitud -> {
                    solicitud.setNombreSolicitante(detalles.getNombreSolicitante());
                    solicitud.setCorreo(detalles.getCorreo());
                    solicitud.setProyectoInteres(detalles.getProyectoInteres());
                    solicitud.setEstado(detalles.getEstado());
                    return ResponseEntity.ok(repository.save(solicitud));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}