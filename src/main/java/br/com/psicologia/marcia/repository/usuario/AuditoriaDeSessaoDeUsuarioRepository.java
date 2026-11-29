package br.com.psicologia.marcia.repository.usuario;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.com.psicologia.marcia.model.AuditoriaDeSessaoDeUsuario;

@Repository
public interface AuditoriaDeSessaoDeUsuarioRepository
        extends JpaRepository<AuditoriaDeSessaoDeUsuario, Long> {

    /**
     * Retorna a última sessão ativa do usuário.
     */
    Optional<AuditoriaDeSessaoDeUsuario>
            findTopByLoginAndStatusOrderByDataLoginDesc(
                    String login,
                    String status
            );

    /**
     * Retorna todas as sessões de um usuário.
     */
    List<AuditoriaDeSessaoDeUsuario>
            findAllByLoginOrderByDataLoginDesc(String login);

    /**
     * Encerra todas as sessões ativas do login.
     * Mantido para compatibilidade com chamadas existentes.
     */
    @Modifying
    @Transactional
    @Query("""
        UPDATE AuditoriaDeSessaoDeUsuario s
        SET s.dataLogout = :logoutTime,
            s.status = 'ENCERRADA',
            s.motivoLogout = :motivo
        WHERE s.login = :login
          AND s.status = 'ATIVA'
        """)
    void encerrarSessaoAtiva(
            @Param("login") String login,
            @Param("logoutTime") LocalDateTime logoutTime,
            @Param("motivo") String motivo
    );

    /**
     * Encerra somente a sessão identificada, se ainda estiver ativa
     * e pertencer ao usuário informado.
     *
     * @return quantidade de registros encerrados: zero ou um.
     */
    @Modifying
    @Transactional
    @Query("""
        UPDATE AuditoriaDeSessaoDeUsuario s
        SET s.dataLogout = :logoutTime,
            s.status = 'ENCERRADA',
            s.motivoLogout = :motivo
        WHERE s.id = :sessaoId
          AND s.login = :login
          AND s.status = 'ATIVA'
        """)
    int encerrarSessaoPorId(
            @Param("sessaoId") Long sessaoId,
            @Param("login") String login,
            @Param("logoutTime") LocalDateTime logoutTime,
            @Param("motivo") String motivo
    );

    /**
     * Verifica se o usuário possui alguma sessão ativa.
     */

    /**
     * Reconcilia auditorias de execuções anteriores.
     *
     * Preserva registros iniciados após o início da instância atual.
     * Deve ser usado somente quando houver uma instância ativa
     * da aplicação conectada ao banco de dados.
     */
    @Modifying
    @Transactional
    @Query("""
        UPDATE AuditoriaDeSessaoDeUsuario s
        SET s.dataLogout = :momento,
            s.status = 'ENCERRADA',
            s.motivoLogout = 'RECONCILIACAO_NO_REINICIO'
        WHERE s.status = 'ATIVA'
          AND s.dataLogin < :limite
        """)
    int encerrarAuditoriasDeExecucoesAnteriores(
            @Param("limite") LocalDateTime limite,
            @Param("momento") LocalDateTime momento
    );

    boolean existsByLoginAndStatus(String login, String status);
}
