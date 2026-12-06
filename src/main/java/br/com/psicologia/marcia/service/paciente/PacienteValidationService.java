package br.com.psicologia.marcia.service.paciente;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.hibernate.exception.ConstraintViolationException;
import java.sql.SQLException;
import java.util.Locale;
import br.com.psicologia.marcia.error.ApiNegocioException;

import br.com.psicologia.marcia.repository.paciente.ReadPacienteRepository;
/**
 * 
 * @author Bruno Fernandes dos Santos - Desenvolvedor Java Fullstack
 *
 */
@Service
public class PacienteValidationService  {

    public static boolean violacaoUnicidadeCpf(Throwable erro) {

        for (Throwable causa = erro;
             causa != null;
             causa = causa.getCause()) {

            if (causa instanceof ConstraintViolationException violacao) {
                String restricao = violacao.getConstraintName();

                if (restricao != null) {
                    restricao = restricao.replace("`", "")
                        .toLowerCase(Locale.ROOT);

                    if (restricao.equals("uk_paciente_cpf")
                        || restricao.endsWith(".uk_paciente_cpf")) {
                        return true;
                    }
                }
            }

            if (causa instanceof SQLException sql
                && sql.getErrorCode() == 1062
                && sql.getMessage() != null) {

                String mensagem =
                    sql.getMessage().toLowerCase(Locale.ROOT).trim();

                if (mensagem.endsWith("for key 'uk_paciente_cpf'")
                    || mensagem.endsWith("for key 'paciente.uk_paciente_cpf'")) {
                    return true;
                }
            }
        }

        return false;
    }

    static String normalizarCpf(String cpf) {

        if (cpf == null || cpf.isBlank()) {
            throw new ApiNegocioException(
                HttpStatus.BAD_REQUEST,
                "cpf_obrigatorio",
                "Informe o CPF do paciente."
            );
        }

        if (cpf.matches("[0-9]{11}")) {
            return cpf;
        }

        if (cpf.matches("[0-9]{3}[.][0-9]{3}[.][0-9]{3}-[0-9]{2}")) {
            return cpf.replace(".", "").replace("-", "");
        }

        throw new ApiNegocioException(
            HttpStatus.BAD_REQUEST,
            "cpf_invalido",
            "O CPF deve conter 11 dígitos numéricos."
        );
    }


	@Autowired
	private ReadPacienteRepository readPacienteRepository;
	
	
	/**
	 * Método de serviço de validação de paciente. Este método valida os dados vindos da request consultando
	 * no banco de dados se os mesmos já contém registro, a busca é feita realizando um COUNT SQL para varrer 
	 * todos os registros, se a condição for acima de zero então a validação falha e emite o status code 409.
	 * @param nomeCompleto
	 * @param cpf
	 * @return Status code como resultado final da validação
	 */
	protected Integer validacaoNaoPodeSerIgual(String cpf) {
		
		Integer pacienteCount = 
				readPacienteRepository.buscaDePacienteDuplicado(cpf);
		
		if(pacienteCount > 0) {
			System.out.println("Paciente já cadastrado no banco de dados");
			return 409;
		} else {
			System.out.println("Liberado da validação para cadastro");
			return 200;
		}		
	}
	
	
	
	
}
