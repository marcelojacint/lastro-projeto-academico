package br.edu.uniesp.lastro.compartilhado.log;

import java.util.UUID;
import org.slf4j.MDC;

public final class RastroImportacao {

    public static final String CHAVE_MDC = "importacaoId";

    private RastroImportacao() {}

    public static MDC.MDCCloseable abrir(UUID importacaoId) {
        return MDC.putCloseable(CHAVE_MDC, String.valueOf(importacaoId));
    }
}
