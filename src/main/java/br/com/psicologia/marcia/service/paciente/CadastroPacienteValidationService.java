package br.com.psicologia.marcia.service.paciente;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.time.LocalDate;
import java.time.Period;

import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import br.com.psicologia.marcia.DTO.paciente.PacienteRecord;
import br.com.psicologia.marcia.error.ApiNegocioException;

@Service
public class CadastroPacienteValidationService {

    private final Validator validator;

    public CadastroPacienteValidationService(Validator validator) {
        this.validator = validator;
    }

    private record EmailCadastro(@Email String email) {}

    private static final Set<String> UFS = Set.of(
        "AC", "AL", "AP", "AM", "BA", "CE", "DF",
        "ES", "GO", "MA", "MT", "MS", "MG", "PA",
        "PB", "PR", "PE", "PI", "RJ", "RN", "RS",
        "RO", "RR", "SC", "SP", "SE", "TO"
    );


    public void validarEstrutura(PacienteRecord paciente) {

        if (paciente == null) {
            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "cadastro_invalido",
                "Informe os dados do paciente."
            );
        }

        if (paciente.endereco() == null) {
            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "endereco_ausente",
                "A estrutura dos dados de endereço não foi informada."
            );
        }

        if (paciente.queixa() == null) {
            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "queixa_ausente",
                "A estrutura dos dados da queixa não foi informada."
            );
        }
    }

    public void validarLimites(PacienteRecord paciente) {

        validarTamanho(paciente.nomeCompleto(), "Nome completo", 255);
        validarTamanho(paciente.responsavel(), "Responsável", 255);
        validarTamanho(paciente.rg(), "RG", 255);
        validarTamanho(paciente.orgaoSsp(), "Órgão SSP", 255);
        validarTamanho(paciente.email(), "E-mail", 255);
        validarTamanho(paciente.telefone(), "Telefone", 255);
        validarTamanho(paciente.telefoneContato(), "Telefone de contato", 255);
        validarTamanho(paciente.nomeDoContato(), "Nome do contato", 255);
        validarTamanho(paciente.estadoCivil(), "Estado civil", 255);
        validarTamanho(paciente.grauEscolaridade(), "Grau de escolaridade", 255);
        validarTamanho(paciente.profissao(), "Profissão", 255);

        var endereco = paciente.endereco();

        validarTamanho(endereco.logradouro(), "Logradouro", 255);
        validarTamanho(endereco.numero(), "Número", 255);
        validarTamanho(endereco.complemento(), "Complemento", 255);
        validarTamanho(endereco.bairro(), "Bairro", 255);
        validarTamanho(endereco.cidade(), "Cidade", 255);
        validarTamanho(endereco.uf(), "UF", 255);
        validarTamanho(endereco.cep(), "CEP", 255);

        validarTamanhoQueixa(paciente.queixa().queixa());

    }

    private void validarTamanho(
            String valor,
            String campo,
            int limite
    ) {

        if (valor != null
                && valor.codePointCount(0, valor.length()) > limite) {

            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "campo_tamanho_invalido",
                campo + " deve conter no máximo "
                    + limite + " caracteres."
            );
        }
    }


    private void validarTamanhoQueixa(String queixa) {

        if (queixa != null
                && queixa.getBytes(StandardCharsets.UTF_8).length > 65535) {

            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "queixa_tamanho_invalido",
                "O texto da queixa excede o limite permitido."
            );
        }
    }


    public void validarFormatos(PacienteRecord paciente) {

        validarEmail(paciente.email());

        validarTelefone(
            paciente.telefone(),
            "Telefone",
            "telefone_invalido"
        );

        validarTelefone(
            paciente.telefoneContato(),
            "Telefone de contato",
            "telefone_contato_invalido"
        );

        var endereco = paciente.endereco();

        if (possuiValor(endereco.cep())
                && !endereco.cep().strip().matches("[0-9]{5}-?[0-9]{3}")) {

            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "cep_invalido",
                "O CEP deve conter 8 dígitos numéricos."
            );
        }

        if (possuiValor(endereco.uf())
                && !UFS.contains(endereco.uf().strip())) {

            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "uf_invalida",
                "Informe uma UF válida."
            );
        }
    }

    private void validarEmail(String email) {

        if (possuiValor(email)
                && !validator.validateValue(
                    EmailCadastro.class,
                    "email",
                    email.strip()
                ).isEmpty()) {

            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "email_invalido",
                "Informe um e-mail válido."
            );
        }
    }

    private void validarTelefone(
            String telefone,
            String campo,
            String codigo
    ) {

        if (!possuiValor(telefone)) {
            return;
        }

        String valor = telefone.strip();

        boolean semMascara = valor.matches("[0-9]{11}");

        boolean comMascara = valor.matches(
            "\\([0-9]{2}\\) ?[0-9]{5}-?[0-9]{4}"
        );

        if (!semMascara && !comMascara) {

            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                codigo,
                campo + " deve conter 11 dígitos, incluindo o DDD."
            );
        }
    }

    private boolean possuiValor(String valor) {
        return valor != null && !valor.isBlank();
    }


    public void validarDatasENumeros(PacienteRecord paciente) {

        if (paciente.dataNascimento() != null
                && paciente.dataNascimento().isAfter(LocalDate.now())) {

            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "data_nascimento_invalida",
                "A data de nascimento não pode ser futura."
            );
        }

        if (paciente.idade() != null && paciente.idade() < 0) {

            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "idade_invalida",
                "A idade não pode ser negativa."
            );
        }

        if (paciente.qtdFilhos() != null && paciente.qtdFilhos() < 0) {

            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "quantidade_filhos_invalida",
                "A quantidade de filhos não pode ser negativa."
            );
        }
    }


    public void validarObrigatoriedadeCondicional(PacienteRecord paciente) {

        if (paciente.dataNascimento() == null) {
            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "data_nascimento_obrigatoria",
                "Informe a data de nascimento do paciente."
            );
        }

        int idadeCalculada = Period.between(
            paciente.dataNascimento(),
            LocalDate.now()
        ).getYears();

        if (idadeCalculada < 18
                && !possuiValor(paciente.responsavel())) {

            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "responsavel_obrigatorio",
                "Informe o responsável pelo paciente menor de idade."
            );
        }

        Short quantidade = paciente.qtdFilhos();

        if (Boolean.TRUE.equals(paciente.filhos())) {

            if (quantidade == null || quantidade < 1) {
                throw new ApiNegocioException(
                    HttpStatus.BAD_REQUEST,
                    "quantidade_filhos_obrigatoria",
                    "Informe a quantidade de filhos."
                );
            }

        } else if (quantidade != null && quantidade > 0) {

            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "quantidade_filhos_inconsistente",
                "A quantidade de filhos deve corresponder à opção informada."
            );
        }
    }


    public void validarCamposObrigatorios(PacienteRecord paciente) {

        validarObrigatorio(
            paciente.nomeCompleto(),
            "nome_completo_obrigatorio",
            "nome completo"
        );

        validarObrigatorio(paciente.rg(), "rg_obrigatorio", "RG");
        validarObrigatorio(paciente.orgaoSsp(), "orgao_ssp_obrigatorio", "órgão SSP");
        validarObrigatorio(paciente.email(), "email_obrigatorio", "e-mail");
        validarObrigatorio(paciente.telefone(), "telefone_obrigatorio", "telefone");
        validarObrigatorio(paciente.nomeDoContato(), "nome_contato_obrigatorio", "nome do contato");
        validarObrigatorio(paciente.estadoCivil(), "estado_civil_obrigatorio", "estado civil");
        validarObrigatorio(paciente.grauEscolaridade(), "escolaridade_obrigatoria", "grau de escolaridade");
        validarObrigatorio(paciente.profissao(), "profissao_obrigatoria", "profissão");

        if (paciente.perfil() == null) {
            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "perfil_obrigatorio",
                "Selecione o perfil do paciente."
            );
        }

        var endereco = paciente.endereco();

        validarObrigatorio(endereco.cep(), "cep_obrigatorio", "CEP");
        validarObrigatorio(endereco.logradouro(), "logradouro_obrigatorio", "logradouro");
        validarObrigatorio(endereco.numero(), "numero_obrigatorio", "número");
        validarObrigatorio(endereco.bairro(), "bairro_obrigatorio", "bairro");
        validarObrigatorio(endereco.cidade(), "cidade_obrigatoria", "cidade");
        validarObrigatorio(endereco.uf(), "uf_obrigatoria", "UF");
    }

    private void validarObrigatorio(
            String valor,
            String codigo,
            String campo
    ) {
        if (!possuiValor(valor)) {
            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                codigo,
                "Preencha o campo: " + campo + "."
            );
        }
    }

}
