package br.edu.ifce.mom.common;

import org.apache.activemq.ActiveMQConnectionFactory;

// Configurações JMS compartilhadas entre broker, sensores e clientes.
public final class JmsSupport {

    // Endereço TCP do broker embarcado.
    public static final String BROKER_URL = "tcp://localhost:61616";

    private JmsSupport() {
    }

    /**
     * Cria a fábrica de conexões apontando para o broker.
     * watchTopicAdvisories (ligado por padrão) permite a descoberta dinâmica
     * de tópicos pelo cliente via DestinationSource.
     */
    public static ActiveMQConnectionFactory connectionFactory() {
        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_URL);
        factory.setWatchTopicAdvisories(true);
        return factory;
    }
}
