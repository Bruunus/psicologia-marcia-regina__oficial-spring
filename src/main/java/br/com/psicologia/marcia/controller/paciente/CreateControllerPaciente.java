package br.com.psicologia.marcia.controller.paciente;

import java.util.Collections;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.psicologia.marcia.DTO.paciente.PacienteRecord;
import br.com.psicologia.marcia.error.ApiNegocioException;
import br.com.psicologia.marcia.service.paciente.CreatePacienteService;
import br.com.psicologia.marcia.service.paciente.PacienteValidationService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/paciente")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class CreateControllerPaciente {

    private static final Logger logger =
        LoggerFactory.getLogger(CreateControllerPaciente.class);

    @Autowired
    private CreatePacienteService createPacienteService;

    @PostMapping("/cadastro")
    public ResponseEntity<?> cadastroDePaciente(
            @Valid @RequestBody PacienteRecord pacienteRecord
    ) {

        Integer cadastro;

        try {

            cadastro = createPacienteService.cadastrarPaciente(
                pacienteRecord
            );

        } catch (ApiNegocioException
                | AccessDeniedException
                | AuthenticationException e) {

            throw e;

        } catch (RuntimeException e) {

            if (PacienteValidationService.violacaoUnicidadeCpf(e)) {
                throw cpfDuplicado();
            }

            logger.error(
                "Falha interna no cadastro de paciente. Tipo: {}",
                e.getClass().getSimpleName()
            );

            throw erroInternoCadastro();
        }

        if (Integer.valueOf(200).equals(cadastro)) {

            return ResponseEntity.ok(
                Collections.singletonMap(
                    "message",
                    "Cadastro realizado com sucesso"
                )
            );
        }

        if (Integer.valueOf(409).equals(cadastro)) {
            throw cpfDuplicado();
        }

        logger.error("Retorno inesperado no servico de cadastro.");

        throw erroInternoCadastro();
    }

    private ApiNegocioException cpfDuplicado() {

        return new ApiNegocioException(
            HttpStatus.CONFLICT,
            "cpf_ja_cadastrado",
            "CPF já cadastrado no sistema."
        );
    }

    private ApiNegocioException erroInternoCadastro() {

        return new ApiNegocioException(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "erro_interno_cadastro",
            "Não foi possível cadastrar o paciente. Tente novamente."
        );
    }
}
