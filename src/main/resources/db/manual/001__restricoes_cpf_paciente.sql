-- Projeto: Psicologia Marcia Regina
-- Data: 01/12/2026
-- Finalidade: Garantir a integridade do CPF do paciente.
--
-- Execucao exclusivamente manual.
-- Aplicar uma unica vez, com a tabela paciente existente.
-- Realizar backup e verificar previamente a existencia
-- de CPFs duplicados, nulos ou fora do formato.
-- Normalizar os registros existentes antes da execucao.
-- Nao executar caso as restricoes ja estejam instaladas.

ALTER TABLE paciente
    MODIFY COLUMN cpf VARCHAR(255) NOT NULL,
    ADD CONSTRAINT uk_paciente_cpf UNIQUE (cpf),
    ADD CONSTRAINT ck_paciente_cpf_formato
        CHECK (
            CHAR_LENGTH(cpf) = 11
            AND cpf REGEXP '^[0-9]{11}$'
        );
