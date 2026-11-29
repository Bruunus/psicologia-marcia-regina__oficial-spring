package br.com.psicologia.marcia.security;

/**
 * Coordena operações de sessão por usuário.
 *
 * Usuários diferentes podem compartilhar uma faixa de bloqueio,
 * mas operações do mesmo login sempre utilizam o mesmo objeto.
 *
 * A quantidade fixa evita crescimento indefinido de memória.
 */
public final class BloqueioSessaoPorUsuario {

    private static final int TOTAL_BLOQUEIOS = 128;

    private static final Object[] BLOQUEIOS =
            new Object[TOTAL_BLOQUEIOS];

    static {
        for (int i = 0; i < TOTAL_BLOQUEIOS; i++) {
            BLOQUEIOS[i] = new Object();
        }
    }

    private BloqueioSessaoPorUsuario() {
    }

    public static Object obter(String login) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException(
                    "Login obrigatório para bloqueio da sessão."
            );
        }

        int indice = Math.floorMod(
                login.hashCode(),
                TOTAL_BLOQUEIOS
        );

        return BLOQUEIOS[indice];
    }
}
