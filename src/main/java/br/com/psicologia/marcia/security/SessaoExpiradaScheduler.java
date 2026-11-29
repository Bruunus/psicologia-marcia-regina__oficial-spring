package br.com.psicologia.marcia.security;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import br.com.psicologia.marcia.service.usuario.InvalidacaoSessaoUsuarioService;

@Component
public class SessaoExpiradaScheduler {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(SessaoExpiradaScheduler.class);

    private final TokenService tokenService;
    private final InvalidacaoSessaoUsuarioService invalidacaoService;

    public SessaoExpiradaScheduler(
            TokenService tokenService,
            InvalidacaoSessaoUsuarioService invalidacaoService) {

        this.tokenService = tokenService;
        this.invalidacaoService = invalidacaoService;
    }

    @Scheduled(
        fixedDelayString = "${sessao.limpeza.intervalo-ms:60000}",
        initialDelayString = "${sessao.limpeza.atraso-inicial-ms:60000}"
    )
    public void limparSessoesExpiradas() {

        Map<String, TokenStore.SessaoRegistrada> sessoes =
                TokenStore.snapshotSessoes();

        for (Map.Entry<String, TokenStore.SessaoRegistrada> entrada
                : sessoes.entrySet()) {

            String login = entrada.getKey();
            TokenStore.SessaoRegistrada sessao = entrada.getValue();

            try {
                TokenService.DadosTokenLogout dados =
                        tokenService.getDadosParaLogout(
                                sessao.token()
                        );

                if (!dados.expirado()) {
                    continue;
                }

                if (!login.equals(dados.login())) {
                    LOGGER.error(
                            "Inconsistência entre login e JWT registrado."
                    );
                    continue;
                }

                if (sessao.auditoriaId() == null) {
                    LOGGER.error(
                            "Sessão expirada sem identificador de auditoria."
                    );
                    continue;
                }

                invalidacaoService.invalidarSessao(
                        login,
                        sessao.token(),
                        sessao.auditoriaId(),
                        "TOKEN_EXPIRADO"
                );

            } catch (RuntimeException e) {
                LOGGER.error(
                        "Falha ao processar limpeza de sessão.",
                        e
                );
            }
        }
    }
}
