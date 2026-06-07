package br.edu.ifce.mom.common;

import java.time.LocalDateTime;

import javax.jms.JMSException;
import javax.jms.Session;
import javax.jms.TextMessage;

/**
 * Converte {@link SensorReading} de/para {@link TextMessage} JMS.

 * O payload usa propriedades JMS estruturadas (fáceis de filtrar/ler) e
 * mantém um corpo de texto legível. Isso evita parsing frágil no cliente.
 */
public final class ReadingCodec {

    public static final String PROP_SENSOR_ID = "sensorId";
    public static final String PROP_TIPO = "tipo";
    public static final String PROP_VALOR = "valor";
    public static final String PROP_EVENTO = "evento";
    public static final String PROP_MOMENTO = "momento";

    private ReadingCodec() {
    }

    // Serializa uma leitura em uma TextMessage pronta para envio.
    public static TextMessage encode(Session session, SensorReading r) throws JMSException {
        TextMessage msg = session.createTextMessage(r.paraExibicao());
        msg.setStringProperty(PROP_SENSOR_ID, r.sensorId());
        msg.setStringProperty(PROP_TIPO, r.tipo().chave());
        msg.setDoubleProperty(PROP_VALOR, r.valor());
        msg.setStringProperty(PROP_EVENTO, r.evento().name());
        msg.setStringProperty(PROP_MOMENTO, r.momento().toString());
        return msg;
    }

    // Reconstrói a leitura a partir de uma TextMessage recebida.
    public static SensorReading decode(TextMessage msg) throws JMSException {
        return new SensorReading(
                msg.getStringProperty(PROP_SENSOR_ID),
                MeasureType.fromChave(msg.getStringProperty(PROP_TIPO)),
                msg.getDoubleProperty(PROP_VALOR),
                SensorReading.Evento.valueOf(msg.getStringProperty(PROP_EVENTO)),
                LocalDateTime.parse(msg.getStringProperty(PROP_MOMENTO)));
    }
}
