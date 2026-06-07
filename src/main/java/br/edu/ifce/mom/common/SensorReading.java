package br.edu.ifce.mom.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Leitura publicada por um sensor quando um limite e violado.
 *
 * @param sensorId  identificador do sensor (único dentro do tipo)
 * @param tipo      grandeza monitorada
 * @param valor     valor lido
 * @param evento    qual limite foi atingido (ABAIXO_MIN ou ACIMA_MAX)
 * @param momento   instante da leitura
 */
public record SensorReading(
        String sensorId,
        MeasureType tipo,
        double valor,
        Evento evento,
        LocalDateTime momento) {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    // Tipo de violação de limite que originou a mensagem.
    public enum Evento {
        ABAIXO_MIN("abaixo do mínimo"),
        NO_LIMITE_MIN("no limite mínimo"),
        NO_LIMITE_MAX("no limite máximo"),
        ACIMA_MAX("acima do máximo");

        private final String descricao;

        Evento(String descricao) {
            this.descricao = descricao;
        }

        public String descricao() {
            return descricao;
        }
    }

    // Nome do tópico ao qual esta leitura pertence.
    public String topico() {
        return Topics.of(tipo, sensorId);
    }

    // Formatação da mensagem.
    public String paraExibicao() {
        return "[%s] Sensor %s/%s = %.2f %s  (%s)".formatted(
                momento.format(HORA),
                tipo.chave(),
                sensorId,
                valor,
                tipo.unidade(),
                evento.descricao());
    }
}
