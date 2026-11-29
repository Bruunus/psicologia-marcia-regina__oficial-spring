package br.com.psicologia.marcia.DTO.paciente.contexto;

import br.com.psicologia.marcia.model.enums.Perfil;

public record PacienteContextoDTO(
        String referencia,
        Long pacienteId,
        String nomeCompleto,
        String cpf,
        Perfil perfil
) {
}
