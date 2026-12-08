package sistemadecargas.api.service;

import sistemadecargas.api.dto.CargaRequestDTO;
import sistemadecargas.api.dto.CargaResponseDTO;
import sistemadecargas.api.model.ServicoCarga;
import sistemadecargas.api.repository.ServicoCargaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServicoCargaService {

    private final ServicoCargaRepository repository;

    public ServicoCargaService(ServicoCargaRepository repository) {
        this.repository = repository;
    }

    public CargaResponseDTO salvarCarga(CargaRequestDTO dto) {
        ServicoCarga carga = new ServicoCarga();
        carga.setMaterial(dto.material());
        carga.setPlaca(dto.placa());
        carga.setDataServico(dto.dataServico());
        carga.setTicket(dto.ticket());
        carga.setUnidade(dto.unidade());
        carga.setQuantidade(dto.quantidade());
        carga.setValorUnitario(dto.valorUnitario());

        // Cálculo automático: Quantidade x Valor Unitário
        if (dto.quantidade() != null && dto.valorUnitario() != null) {
            BigDecimal total = dto.valorUnitario().multiply(BigDecimal.valueOf(dto.quantidade()));
            carga.setValorTotal(total);
        } else {
            carga.setValorTotal(BigDecimal.ZERO);
        }

        carga.setCnpjCliente(dto.cnpjCliente());
        carga.setNomeCliente(dto.nomeCliente());
        carga.setStatus("PENDENTE");

        ServicoCarga salva = repository.save(carga);
        return CargaResponseDTO.fromEntity(salva);
    }

    public List<CargaResponseDTO> listarTodas() {
        return repository.findAll().stream()
                .map(CargaResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<CargaResponseDTO> listarSemFatura() {
        return repository.findByFaturaIsNull().stream()
                .map(CargaResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public void deletarCarga(Long id) {
        repository.deleteById(id);
    }
}