package sistemadecargas.api.service;

import sistemadecargas.api.dto.FaturaRequestDTO;
import sistemadecargas.api.dto.FaturaResponseDTO;
import sistemadecargas.api.model.Fatura;
import sistemadecargas.api.model.ServicoCarga;
import sistemadecargas.api.repository.FaturaRepository;
import sistemadecargas.api.repository.ServicoCargaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FaturaService {

    private final FaturaRepository faturaRepository;
    private final ServicoCargaRepository cargaRepository;

    public FaturaService(FaturaRepository faturaRepository,
                         ServicoCargaRepository cargaRepository) {
        this.faturaRepository = faturaRepository;
        this.cargaRepository = cargaRepository;
    }

    @Transactional(readOnly = true)
    public List<FaturaResponseDTO> listarTodas() {
        return faturaRepository.findAll().stream()
                .map(FaturaResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FaturaResponseDTO buscarPorId(Long id) {
        Fatura fatura = faturaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fatura não encontrada"));
        return FaturaResponseDTO.fromEntity(fatura);
    }

    @Transactional
    public Fatura atualizar(Long id, FaturaRequestDTO dto) {
        Fatura fatura = faturaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fatura não encontrada"));

        if (dto.idsCargas() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "idsCargas é obrigatório na edição da fatura");
        }

        fatura.setNumeroFatura(dto.numeroFatura());
        fatura.setCnpjCliente(dto.cnpjCliente());
        fatura.setNomeCliente(dto.nomeCliente());
        fatura.setEnderecoCliente(dto.enderecoCliente());
        fatura.setEmailCliente(dto.emailCliente());
        fatura.setDataFatura(dto.dataFatura());
        fatura.setDataVencimento(dto.dataVencimento());
        fatura.setDadosBancarios(dto.dadosBancarios());
        fatura.setAgencia(dto.agencia());
        fatura.setConta(dto.conta());
        fatura.setPix(dto.pix());
        fatura.setDesconto(dto.desconto() != null ? dto.desconto() : BigDecimal.ZERO);

        for (ServicoCarga cargaAtual : fatura.getCargas()) {
            cargaAtual.setFatura(null);
        }

        List<ServicoCarga> cargas = cargaRepository.findAllById(dto.idsCargas());
        if (cargas.size() != dto.idsCargas().stream().distinct().count()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uma ou mais cargas não foram encontradas");
        }

        BigDecimal subtotal = cargas.stream()
                .map(ServicoCarga::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        fatura.setSubtotal(subtotal);
        fatura.setTotalFaturado(subtotal.subtract(fatura.getDesconto()));

        for (ServicoCarga carga : cargas) {
            carga.setFatura(fatura);
        }
        fatura.setCargas(cargas);

        return faturaRepository.save(fatura);
    }

    @Transactional
    public void excluir(Long id) {
        Fatura fatura = faturaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fatura não encontrada"));

        for (ServicoCarga carga : fatura.getCargas()) {
            carga.setFatura(null);
        }
        fatura.getCargas().clear();
        faturaRepository.delete(fatura);
    }

    @Transactional
    public Fatura gerarFatura(FaturaRequestDTO dto) {
        Fatura fatura = new Fatura();
        fatura.setNumeroFatura(dto.numeroFatura());
        fatura.setCnpjCliente(dto.cnpjCliente());
        fatura.setNomeCliente(dto.nomeCliente());
        fatura.setEnderecoCliente(dto.enderecoCliente());
        fatura.setEmailCliente(dto.emailCliente());
        fatura.setDataFatura(dto.dataFatura());
        fatura.setDataVencimento(dto.dataVencimento());
        fatura.setDadosBancarios(dto.dadosBancarios());
        fatura.setAgencia(dto.agencia());
        fatura.setConta(dto.conta());
        fatura.setPix(dto.pix());
        fatura.setDesconto(dto.desconto() != null ? dto.desconto() : BigDecimal.ZERO);

        // Busca as cargas vinculadas a esta fatura pelos IDs informados
        List<ServicoCarga> cargas = cargaRepository.findAllById(dto.idsCargas());

        BigDecimal subtotal = cargas.stream()
                .map(ServicoCarga::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        fatura.setSubtotal(subtotal);
        fatura.setTotalFaturado(subtotal.subtract(fatura.getDesconto()));
        fatura.setStatusPagamento("PENDENTE");

        // Associa as cargas à fatura
        for (ServicoCarga carga : cargas) {
            carga.setFatura(fatura);
        }
        fatura.setCargas(cargas);

        return faturaRepository.save(fatura);
    }

    @Transactional
    public Fatura registrarPagamento(Long faturaId, LocalDate dataPagamento) {
        Fatura fatura = faturaRepository.findById(faturaId)
                .orElseThrow(() -> new RuntimeException("Fatura não encontrada"));

        fatura.setStatusPagamento("PAGO");
        fatura.setDataPagamento(dataPagamento);

        for (ServicoCarga carga : fatura.getCargas()) {
            carga.setStatus("PAGO");
            carga.setDataPagamento(dataPagamento);
        }

        return faturaRepository.save(fatura);
    }
}
