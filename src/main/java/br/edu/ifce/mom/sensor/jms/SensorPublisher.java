package br.edu.ifce.mom.sensor.jms;

import javax.jms.Connection;
import javax.jms.DeliveryMode;
import javax.jms.JMSException;
import javax.jms.MessageProducer;
import javax.jms.Session;
import javax.jms.Topic;

import br.edu.ifce.mom.common.JmsSupport;
import br.edu.ifce.mom.common.ReadingCodec;
import br.edu.ifce.mom.common.SensorReading;
import br.edu.ifce.mom.sensor.model.Sensor;

/**
 * Conexão JMS de um sensor com o broker. Cada sensor possui o seu próprio tópico.

 * O produtor/topico é criado na startup para que o
 * tópico já seja descoberto pelos clientes via DestinationSource antes do
 * primeiro evento.
 */
public class SensorPublisher implements AutoCloseable {

    private final Sensor sensor;
    private final Connection connection;
    private final Session session;
    private final MessageProducer producer;

    public SensorPublisher(Sensor sensor) throws JMSException {
        this.sensor = sensor;
        this.connection = JmsSupport.connectionFactory().createConnection();
        this.connection.start();
        this.session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);

        Topic topic = session.createTopic(sensor.getTopico());
        this.producer = session.createProducer(topic);
        this.producer.setDeliveryMode(DeliveryMode.NON_PERSISTENT);
    }

    // Publica uma leitura (gerada por uma violação de limite) no tópico do sensor.
    public void publicar(SensorReading leitura) throws JMSException {
        producer.send(ReadingCodec.encode(session, leitura));
    }

    public String getTopico() {
        return sensor.getTopico();
    }

    @Override
    public void close() {
        try {
            producer.close();
        } catch (JMSException ignored) {
        }
        try {
            session.close();
        } catch (JMSException ignored) {
        }
        try {
            connection.close();
        } catch (JMSException ignored) {
        }
    }
}
