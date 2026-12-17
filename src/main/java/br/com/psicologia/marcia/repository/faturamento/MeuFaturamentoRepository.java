package br.com.psicologia.marcia.repository.faturamento;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import br.com.psicologia.marcia.model.PagamentoPaciente;
import br.com.psicologia.marcia.model.enums.StatusDelete;
import br.com.psicologia.marcia.model.enums.StatusPagamento;

public interface MeuFaturamentoRepository
        extends Repository<PagamentoPaciente, Long> {

    interface RendimentoPorPaciente {

        Long getPacienteId();

        String getPaciente();

        BigDecimal getRendimento();

        Long getPagamentosEmAberto();
    }

    interface ContagemPorPaciente {

        Long getPacienteId();

        Long getQuantidade();
    }

    @Query("""
        SELECT
            paciente.id AS pacienteId,
            paciente.nomeCompleto AS paciente,
            SUM(p.valorSessao * p.quantidadeSessao) AS rendimento,
            SUM(
                CASE
                    WHEN p.statusPagamento = :statusEmAberto THEN 1
                    ELSE 0
                END
            ) AS pagamentosEmAberto
        FROM PagamentoPaciente p
        JOIN p.paciente paciente
        WHERE p.statusDelete = :statusDelete
          AND (
              :nomePaciente = ''
              OR LOCATE(
                  LOWER(:nomePaciente),
                  LOWER(paciente.nomeCompleto)
              ) > 0
          )
        GROUP BY paciente.id, paciente.nomeCompleto
        ORDER BY paciente.nomeCompleto ASC
    """)
    List<RendimentoPorPaciente> listarRendimentos(
            @Param("nomePaciente") String nomePaciente,
            @Param("statusEmAberto") StatusPagamento statusEmAberto,
            @Param("statusDelete") StatusDelete statusDelete
    );

    @Query("""
        SELECT
            p.paciente.id AS pacienteId,
            SUM(p.quantidadeSessao) AS quantidade
        FROM PagamentoPaciente p
        WHERE p.paciente.id IN (:pacienteIds)
          AND p.statusDelete = :statusDelete
        GROUP BY p.paciente.id
    """)
    List<ContagemPorPaciente> listarConsultas(
            @Param("pacienteIds") List<Long> pacienteIds,
            @Param("statusDelete") StatusDelete statusDelete
    );

    @Query("""
        SELECT
            a.paciente.id AS pacienteId,
            COUNT(a) AS quantidade
        FROM AcompanhamentoPaciente a
        WHERE a.paciente.id IN (:pacienteIds)
          AND a.pacienteAusente = false
          AND a.statusDelete = :statusDelete
        GROUP BY a.paciente.id
    """)
    List<ContagemPorPaciente> listarAcompanhamentos(
            @Param("pacienteIds") List<Long> pacienteIds,
            @Param("statusDelete") StatusDelete statusDelete
    );

    @Query("""
        SELECT
            r.paciente.id AS pacienteId,
            COUNT(r) AS quantidade
        FROM RelatorioPsicologico r
        WHERE r.paciente.id IN (:pacienteIds)
        GROUP BY r.paciente.id
    """)
    List<ContagemPorPaciente> listarRelatorios(
            @Param("pacienteIds") List<Long> pacienteIds
    );
}
