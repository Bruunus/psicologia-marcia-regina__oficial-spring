package br.com.psicologia.marcia.controller.paciente;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.psicologia.marcia.DTO.paciente.contexto.PacienteContextoDTO;
import br.com.psicologia.marcia.security.JwtCookieService;
import br.com.psicologia.marcia.service.paciente.PacienteContextoService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/paciente/contexto")
public class PacienteContextoController {

    private final PacienteContextoService contextoService;
    private final JwtCookieService jwtCookieService;

    public PacienteContextoController(
            PacienteContextoService contextoService,
            JwtCookieService jwtCookieService
    ) {
        this.contextoService = contextoService;
        this.jwtCookieService = jwtCookieService;
    }

    public record CriarContextoRequest(
            Long pacienteId,
            String referenciaAnterior
    ) {}

    public record ReferenciaContextoRequest(
            String referencia
    ) {}

    @PostMapping("/criar")
    public ResponseEntity<PacienteContextoDTO> criar(
            @RequestBody CriarContextoRequest dados,
            Authentication authentication,
            HttpServletRequest request
    ) {
        PacienteContextoDTO contexto =
                contextoService.criarContexto(
                        dados.pacienteId(),
                        authentication.getName(),
                        jwtCookieService.lerToken(request),
                        dados.referenciaAnterior()
                );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(contexto);
    }

    @PostMapping("/recuperar")
    public ResponseEntity<PacienteContextoDTO> recuperar(
            @RequestBody ReferenciaContextoRequest dados,
            Authentication authentication,
            HttpServletRequest request
    ) {
        PacienteContextoDTO contexto =
                contextoService.recuperarContexto(
                        dados.referencia(),
                        authentication.getName(),
                        jwtCookieService.lerToken(request)
                );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(contexto);
    }

    @PostMapping("/invalidar")
    public ResponseEntity<Void> invalidar(
            @RequestBody ReferenciaContextoRequest dados,
            Authentication authentication,
            HttpServletRequest request
    ) {
        contextoService.invalidarContexto(
                dados.referencia(),
                authentication.getName(),
                jwtCookieService.lerToken(request)
        );

        return ResponseEntity.noContent()
                .cacheControl(CacheControl.noStore())
                .build();
    }
}
