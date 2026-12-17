package br.com.psicologia.marcia.service.faturamento;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.psicologia.marcia.DTO.faturamento.ListarMeuFaturamentoRequest;
import br.com.psicologia.marcia.DTO.faturamento.MeuFaturamentoPacienteResponse;
import br.com.psicologia.marcia.DTO.faturamento.MeuFaturamentoResponse;
import br.com.psicologia.marcia.model.enums.StatusDelete;
import br.com.psicologia.marcia.model.enums.StatusPagamento;
import br.com.psicologia.marcia.repository.faturamento.MeuFaturamentoRepository;
import br.com.psicologia.marcia.repository.faturamento.MeuFaturamentoRepository.ContagemPorPaciente;
import br.com.psicologia.marcia.repository.faturamento.MeuFaturamentoRepository.RendimentoPorPaciente;

@Service
public class MeuFaturamentoService {

    private final MeuFaturamentoRepository repository;

    public MeuFaturamentoService(
            MeuFaturamentoRepository repository
    ) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public MeuFaturamentoResponse listar(
            ListarMeuFaturamentoRequest request
    ) {

        String nomePaciente = request == null
                ? ""
                : normalizarNome(request.getNomePaciente());

        List<RendimentoPorPaciente> rendimentos =
                repository.listarRendimentos(
                        nomePaciente,
                        StatusPagamento.EM_ABERTO,
                        StatusDelete.NAO_DELETADO
                );

        if (rendimentos.isEmpty()) {
            return new MeuFaturamentoResponse(
                    List.of(),
                    0L,
                    0L,
                    0L,
                    BigDecimal.ZERO
            );
        }

        List<Long> pacienteIds = rendimentos.stream()
                .map(RendimentoPorPaciente::getPacienteId)
                .toList();

        Map<Long, Long> consultas = mapearContagens(
                repository.listarConsultas(
                        pacienteIds,
                        StatusDelete.NAO_DELETADO
                )
        );

        Map<Long, Long> acompanhamentos = mapearContagens(
                repository.listarAcompanhamentos(
                        pacienteIds,
                        StatusDelete.NAO_DELETADO
                )
        );

        Map<Long, Long> relatorios = mapearContagens(
                repository.listarRelatorios(pacienteIds)
        );

        List<MeuFaturamentoPacienteResponse> linhas =
                new ArrayList<>(rendimentos.size());

        long totalConsultas = 0L;
        long totalAcompanhamentos = 0L;
        long totalRelatorios = 0L;

        BigDecimal rendimentoTotal = BigDecimal.ZERO;

        for (RendimentoPorPaciente item : rendimentos) {

            Long pacienteId = item.getPacienteId();

            Long consultasRealizadas =
                    consultas.getOrDefault(pacienteId, 0L);

            Long acompanhamentosRealizados =
                    acompanhamentos.getOrDefault(pacienteId, 0L);

            Long relatoriosGerados =
                    relatorios.getOrDefault(pacienteId, 0L);

            BigDecimal rendimento = item.getRendimento();

            StatusPagamento status =
                    item.getPagamentosEmAberto() != null
                    && item.getPagamentosEmAberto() > 0
                            ? StatusPagamento.EM_ABERTO
                            : StatusPagamento.PAGO;

            MeuFaturamentoPacienteResponse linha =
                    new MeuFaturamentoPacienteResponse(
                            pacienteId,
                            item.getPaciente(),
                            consultasRealizadas,
                            acompanhamentosRealizados,
                            relatoriosGerados,
                            rendimento
                    );

            linha.setStatus(status);

            linhas.add(linha);

            totalConsultas += consultasRealizadas;
            totalAcompanhamentos += acompanhamentosRealizados;
            totalRelatorios += relatoriosGerados;

            rendimentoTotal = rendimentoTotal.add(rendimento);
        }

        return new MeuFaturamentoResponse(
                linhas,
                totalConsultas,
                totalAcompanhamentos,
                totalRelatorios,
                rendimentoTotal
        );
    }

    private Map<Long, Long> mapearContagens(
            List<ContagemPorPaciente> registros
    ) {
        Map<Long, Long> resultado = new HashMap<>();

        for (ContagemPorPaciente registro : registros) {

            Long quantidade = registro.getQuantidade();

            resultado.put(
                    registro.getPacienteId(),
                    quantidade == null ? 0L : quantidade
            );
        }

        return resultado;
    }

    private String normalizarNome(String nomePaciente) {
        return nomePaciente == null
                ? ""
                : nomePaciente.trim();
    }
}
