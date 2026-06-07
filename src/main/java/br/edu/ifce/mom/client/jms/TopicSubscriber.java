package br.edu.ifce.mom.client.jms;

import java.util.function.Consumer;

import javax.jms.Connection;
import javax.jms.JMSException;
import javax.jms.MessageConsumer;
import javax.jms.Session;
import javax.jms.TextMessage;
import javax.jms.Topic;

import br.edu.ifce.mom.common.ReadingCodec;
import br.edu.ifce.mom.common.SensorReading;

/**
 * Assinatura de um cliente em um topico.
 * Cada mensagem recebida e decodificada e entregue ao callback informado.
 */
public class TopicSubscriber implements AutoCloseable {

    private final String topico;
    private final Session session;
    private final MessageConsumer consumer;

    public TopicSubscriber(Connection connection, String topico, Consumer<SensorReading> onLeitura)
            throws JMSException {
        this.topico = topico;
        this.session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        Topic dest = session.createTopic(topico);
        this.consumer = session.createConsumer(dest);
        this.consumer.setMessageListener(message -> {
            if (message instanceof TextMessage textMessage) {
                try {
                    onLeitura.accept(ReadingCodec.decode(textMessage));
                } catch (JMSException ignored) {
                    // mensagem fora do formato esperado: ignora
                }
            }
        });
    }

    public String getTopico() {
        return topico;
    }

    @Override
    public void close() {
        try {
            consumer.close();
        } catch (JMSException ignored) {
        }
        try {
            session.close();
        } catch (JMSException ignored) {
        }
    }
}
