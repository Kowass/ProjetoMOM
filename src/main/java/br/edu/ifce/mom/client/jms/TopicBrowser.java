package br.edu.ifce.mom.client.jms;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.apache.activemq.ActiveMQConnection;
import org.apache.activemq.advisory.DestinationSource;
import org.apache.activemq.command.ActiveMQTopic;

import br.edu.ifce.mom.common.Topics;

// Descobre dinamicamente, no broker, quais tópicos de sensores existem.
public class TopicBrowser {

    private final DestinationSource destinationSource;

    public TopicBrowser(ActiveMQConnection connection) throws Exception {
        this.destinationSource = connection.getDestinationSource();
    }

    // Retorna os nomes dos tópicos de sensores atualmente conhecidos.
    public List<String> listarTopicosDeSensores() {
        Set<String> nomes = new TreeSet<>();
        for (ActiveMQTopic t : destinationSource.getTopics()) {
            String nome = t.getPhysicalName();
            if (Topics.isSensorTopic(nome)) {
                nomes.add(nome);
            }
        }
        return List.copyOf(nomes);
    }
}
