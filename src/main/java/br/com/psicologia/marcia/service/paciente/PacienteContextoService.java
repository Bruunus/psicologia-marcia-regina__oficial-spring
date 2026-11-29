package br.com.psicologia.marcia.service.paciente;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import br.com.psicologia.marcia.DTO.paciente.contexto.PacienteContextoDTO;
import br.com.psicologia.marcia.model.Paciente;
import br.com.psicologia.marcia.model.enums.StatusPaciente;
import br.com.psicologia.marcia.repository.paciente.ReadPacienteRepository;
import br.com.psicologia.marcia.security.TokenStore;
import br.com.psicologia.marcia.security.TokenService;

@Service
public class PacienteContextoService {

    private final ReadPacienteRepository pacienteRepository;
    private final TokenService tokenService;

    private final Map<String, ContextoRegistrado> contextos =
            new ConcurrentHashMap<>();

    private record ContextoRegistrado(
            Long pacienteId,
            String login,
            Long auditoriaId,
            long expiraEm
    ) {}

    public PacienteContextoService(
            ReadPacienteRepository pacienteRepository,
            TokenService tokenService
    ) {
        this.pacienteRepository = pacienteRepository;
        this.tokenService = tokenService;
    }

    public synchronized PacienteContextoDTO criarContexto(
            Long pacienteId,
            String login,
            String token,
            String referenciaAnterior
    ) {
        TokenStore.SessaoRegistrada sessao =
                validarSessao(login, token);

        removerContextosInvalidos();

        Paciente paciente = buscarPacienteAtivo(pacienteId);

        if (referenciaAnterior != null) {
            invalidarContexto(referenciaAnterior, login, token);
        }

        String referencia = UUID.randomUUID().toString();

        contextos.put(
                referencia,
                new ContextoRegistrado(
                        paciente.getId(),
                        login,
                        sessao.auditoriaId(),
                        tokenService.getExpiracaoEmMs(token)
                )
        );

        return montarResposta(referencia, paciente);
    }

    public PacienteContextoDTO recuperarContexto(
            String referencia,
            String login,
            String token
    ) {
        TokenStore.SessaoRegistrada sessao =
                validarSessao(login, token);

        removerContextosInvalidos();

        ContextoRegistrado contexto = referencia == null
                ? null
                : contextos.get(referencia);

        if (!contextoPertenceSessao(contexto, login, sessao)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Contexto do paciente indisponível."
            );
        }

        Paciente paciente =
                buscarPacienteAtivo(contexto.pacienteId());

        return montarResposta(referencia, paciente);
    }

    public void invalidarContexto(
            String referencia,
            String login,
            String token
    ) {
        TokenStore.SessaoRegistrada sessao =
                validarSessao(login, token);

        if (referencia == null) {
            return;
        }

        ContextoRegistrado contexto =
                contextos.get(referencia);

        if (contextoPertenceSessao(contexto, login, sessao)) {
            contextos.remove(referencia, contexto);
        }
    }

    private TokenStore.SessaoRegistrada validarSessao(
            String login,
            String token
    ) {
        TokenStore.SessaoRegistrada sessao =
                TokenStore.obterSessao(login, token);

        if (sessao == null || sessao.auditoriaId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Sessão inválida."
            );
        }

        return sessao;
    }

    private boolean contextoPertenceSessao(
            ContextoRegistrado contexto,
            String login,
            TokenStore.SessaoRegistrada sessao
    ) {
        return contexto != null
                && contexto.login().equals(login)
                && contexto.auditoriaId().equals(sessao.auditoriaId())
                && contexto.expiraEm() > System.currentTimeMillis();
    }

    private Paciente buscarPacienteAtivo(Long pacienteId) {

        if (pacienteId == null || pacienteId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Identificador do paciente inválido."
            );
        }

        return pacienteRepository
                .findByIdAndStatusPaciente(
                        pacienteId,
                        StatusPaciente.ATIVADO
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Paciente ativo não encontrado."
                ));
    }

    private PacienteContextoDTO montarResposta(
            String referencia,
            Paciente paciente
    ) {
        return new PacienteContextoDTO(
                referencia,
                paciente.getId(),
                paciente.getNomeCompleto(),
                paciente.getCpf(),
                paciente.getPerfil()
        );
    }

    private void removerContextosInvalidos() {

        long agora = System.currentTimeMillis();

        contextos.entrySet().removeIf(entry -> {

            ContextoRegistrado contexto = entry.getValue();

            TokenStore.SessaoRegistrada sessao =
                    TokenStore.obterSessaoPorLogin(
                            contexto.login()
                    );

            return contexto.expiraEm() <= agora
                    || sessao == null
                    || !contexto.auditoriaId().equals(
                            sessao.auditoriaId()
                    );
        });
    }
}
