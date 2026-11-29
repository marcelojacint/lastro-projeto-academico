package br.edu.uniesp.lastro.precificacao.infraestrutura;

import br.edu.uniesp.lastro.precificacao.dominio.MargemSugestao;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SugestaoPrecoConfiguracao {

    @Bean
    MargemSugestao margemSugestao(@Value("${lastro.sugestao.margem-percentual}") BigDecimal percentual) {
        return new MargemSugestao(percentual);
    }
}
