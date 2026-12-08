package sistemadecargas.api.controller;

import sistemadecargas.api.dto.FaturaRequestDTO;
import sistemadecargas.api.dto.FaturaResponseDTO;
import sistemadecargas.api.service.FaturaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/faturas")
@CrossOrigin(origins = "*")
public class FaturaController {

    private final FaturaService faturaService;

    public FaturaController(FaturaService faturaService) {
        this.faturaService = faturaService;
    }

    @GetMapping
    public ResponseEntity<List<FaturaResponseDTO>> listar() {
        return ResponseEntity.ok(faturaService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FaturaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(faturaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<FaturaResponseDTO> gerarFatura(@RequestBody FaturaRequestDTO dto) {
        return ResponseEntity.ok(FaturaResponseDTO.fromEntity(faturaService.gerarFatura(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FaturaResponseDTO> atualizarFatura(
            @PathVariable Long id,
            @RequestBody FaturaRequestDTO dto) {
        return ResponseEntity.ok(FaturaResponseDTO.fromEntity(faturaService.atualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirFatura(@PathVariable Long id) {
        faturaService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/pagar")
    public ResponseEntity<FaturaResponseDTO> pagarFatura(@PathVariable Long id, @RequestParam LocalDate dataPagamento) {
        return ResponseEntity.ok(FaturaResponseDTO.fromEntity(
                faturaService.registrarPagamento(id, dataPagamento)
        ));
    }
}