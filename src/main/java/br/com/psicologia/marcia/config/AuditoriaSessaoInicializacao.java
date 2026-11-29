package br.com.psicologia.marcia.config;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import br.com.psicologia.marcia.repository.usuario.AuditoriaDeSessaoDeUsuarioRepository;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnProperty(
        name = "auditoria.reconciliar-ao-iniciar",
        havingValue = "true",
        matchIfMissing = false
)
public class AuditoriaSessaoInicializacao implements ApplicationRunner {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(AuditoriaSessaoInicializacao.class);

    private final AuditoriaDeSessaoDeUsuarioRepository repository;

    private final LocalDateTime inicioInstancia;

    public AuditoriaSessaoInicializacao(
            AuditoriaDeSessaoDeUsuarioRepository repository) {

        this.repository = repository;
        this.inicioInstancia = LocalDateTime.now();
    }

    @Override
    public void run(ApplicationArguments args) {

        LocalDateTime agora = LocalDateTime.now();

        int quantidade = repository
                .encerrarAuditoriasDeExecucoesAnteriores(
                        inicioInstancia,
                        agora
                );

        LOGGER.info(
                "Reconciliação de auditorias na inicialização: "
                + "{} sessões anteriores encerradas.",
                quantidade
        );
    }
}
