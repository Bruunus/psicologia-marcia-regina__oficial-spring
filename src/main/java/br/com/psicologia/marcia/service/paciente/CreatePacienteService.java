package br.com.psicologia.marcia.service.paciente;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.psicologia.marcia.DTO.paciente.PacienteRecord;
import br.com.psicologia.marcia.model.Atendimento;
import br.com.psicologia.marcia.model.Endereco;
import br.com.psicologia.marcia.model.Paciente;
import br.com.psicologia.marcia.model.Queixa;
import br.com.psicologia.marcia.model.enums.StatusPaciente;
import br.com.psicologia.marcia.repository.atendimento.AtendimentoRepository;
import br.com.psicologia.marcia.repository.paciente.CreatePacienteRepository;
import br.com.psicologia.marcia.repository.paciente.cadastro.EnderecoRepository;
import br.com.psicologia.marcia.repository.paciente.cadastro.QueixaRepository;
import java.time.LocalDate;

@Service
public class CreatePacienteService {
		 
	
	@Autowired
	private PacienteValidationService pacienteValidationService;

    @Autowired
    private CadastroPacienteValidationService cadastroPacienteValidationService;

	
	@Autowired
	private CreatePacienteRepository createPacienteRepository;
	
	@Autowired
	private AtendimentoRepository atendimentoRepository;
	
	@Autowired
	private EnderecoRepository enderecoRepository;
	
	@Autowired
	private QueixaRepository queixaRepository;

	
	
	@Transactional
	public Integer cadastrarPaciente(PacienteRecord pacienteRecord) {

        cadastroPacienteValidationService.validarEstrutura(pacienteRecord);
        cadastroPacienteValidationService.validarLimites(pacienteRecord);
        cadastroPacienteValidationService.validarFormatos(pacienteRecord);
        cadastroPacienteValidationService.validarDatasENumeros(pacienteRecord);
        cadastroPacienteValidationService.validarObrigatoriedadeCondicional(pacienteRecord);
        cadastroPacienteValidationService.validarCamposObrigatorios(pacienteRecord);

		
		
		String cpfNormalizado =
                PacienteValidationService.normalizarCpf(pacienteRecord.cpf());

        Integer response = 
				pacienteValidationService.validacaoNaoPodeSerIgual(cpfNormalizado);
		
//		pacienteValidationService = new PacienteValidationService();		 
		if(response != 200) {
			return response; /* Mudado para teste */
		} else {
			 
			Paciente paciente = new Paciente();				
			
			paciente.setNomeCompleto(normalizarTexto(pacienteRecord.nomeCompleto()));
			paciente.setResponsavel(normalizarTexto(pacienteRecord.responsavel()));
			paciente.setCpf(cpfNormalizado);
			paciente.setRg(normalizarTexto(pacienteRecord.rg()));
			paciente.setOrgaoSsp(normalizarTexto(pacienteRecord.orgaoSsp()));
			paciente.setEmail(normalizarTexto(pacienteRecord.email()));
			paciente.setTelefone(normalizarTexto(pacienteRecord.telefone()));
			paciente.setTelefoneContato(normalizarTexto(pacienteRecord.telefoneContato()));
			paciente.setNomeDoContato(normalizarTexto(pacienteRecord.nomeDoContato()));
			paciente.setIdade(pacienteRecord.idade());
			paciente.setDataNascimento(pacienteRecord.dataNascimento());
			paciente.setEstadoCivil(normalizarTexto(pacienteRecord.estadoCivil()));
			paciente.setFilhos(pacienteRecord.filhos());
			paciente.setQtdFilhos(pacienteRecord.qtdFilhos());
			paciente.setGrauEscolaridade(normalizarTexto(pacienteRecord.grauEscolaridade()));
			paciente.setProfissao(normalizarTexto(pacienteRecord.profissao()));
			paciente.setStatusPaciente(StatusPaciente.ATIVADO);
			paciente.setDataCadastro(LocalDate.now());
			paciente.setPerfil(pacienteRecord.perfil());
			
			
			
			Atendimento pre_atendimento = new Atendimento();
			
			pre_atendimento.setDataUltimoAtendimento(null);
			pre_atendimento.setPaciente(paciente);	 
			
			
//					if (pacienteRecord.endereco() != null) {
			Endereco endereco = new Endereco();
			
            endereco.setLogradouro(normalizarTexto(pacienteRecord.endereco().logradouro()));
            endereco.setNumero(normalizarTexto(pacienteRecord.endereco().numero()));
            endereco.setComplemento(normalizarTexto(pacienteRecord.endereco().complemento()));
            endereco.setBairro(normalizarTexto(pacienteRecord.endereco().bairro()));
            endereco.setCidade(normalizarTexto(pacienteRecord.endereco().cidade()));
            endereco.setUf(normalizarTexto(pacienteRecord.endereco().uf()));
            endereco.setCep(normalizarTexto(pacienteRecord.endereco().cep()));
//		                endereco.setPaciente(pacienteRecord.endereco().pacienteRecord());
 
			Queixa queixa = new Queixa();
            queixa.setQueixa(pacienteRecord.queixa().queixa());  

               
							
			// salvamento em cascata, necessário primeiro salvar os relacionamentos filhos depois o pai
            
            
            
			endereco = enderecoRepository.save(endereco);
			paciente.setEndereco(endereco);
			
			queixa = queixaRepository.save(queixa);
			paciente.setQueixa(queixa);				
			
			createPacienteRepository.save(paciente);
			
			pre_atendimento = atendimentoRepository.save(pre_atendimento);
			
			
			return 200;
			
					
			
		}
			
		
	}
		
		

		
		
		 
 


    private String normalizarTexto(String valor) {
        return valor == null ? null : valor.strip();
    }
}
