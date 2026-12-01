package br.edu.ifce.eventif.service.dto;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Usuario;

import java.time.LocalDateTime;
import java.util.List;

// Record Java 21 imutável que agrupa os dados calculados para renderizar a página imprimível do certificado (RF14)
public record DadosCertificado(
        Usuario participante,
        Evento evento,
        List<Atividade> atividadesComPresenca,
        int cargaHorariaTotal,
        String codigoValidacao,
        LocalDateTime dataEmissao
) {
}
