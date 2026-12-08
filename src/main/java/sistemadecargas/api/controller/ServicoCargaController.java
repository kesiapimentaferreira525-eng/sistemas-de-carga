package sistemadecargas.api.controller;

import sistemadecargas.api.dto.CargaRequestDTO;
import sistemadecargas.api.dto.CargaResponseDTO;
import sistemadecargas.api.service.ServicoCargaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cargas")
@CrossOrigin(origins = "*")
public class ServicoCargaController {

    private final ServicoCargaService service;

    public ServicoCargaController(ServicoCargaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CargaResponseDTO> criar(@RequestBody CargaRequestDTO dto) {
        CargaResponseDTO novaCarga = service.salvarCarga(dto);
        return ResponseEntity.ok(novaCarga);
    }

    @GetMapping
    public ResponseEntity<List<CargaResponseDTO>> listar() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/disponiveis")
    public ResponseEntity<List<CargaResponseDTO>> listarSemFatura() {
        return ResponseEntity.ok(service.listarSemFatura());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletarCarga(id);
        return ResponseEntity.noContent().build();
    }
}