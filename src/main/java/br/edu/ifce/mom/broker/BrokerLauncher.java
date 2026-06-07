package br.edu.ifce.mom.broker;

import br.edu.ifce.mom.common.JmsSupport;
import org.apache.activemq.broker.BrokerService;

/**
    Inicia um broker ActiveMQ "Classic" embarcado no próprio processo.
    Assim o projeto se torna auto-contido: não é necessário instalar/baixar o servidor
    ActiveMQ separadamente para rodar a demonstração.
 */
public final class BrokerLauncher {

    private BrokerLauncher() {
    }

    public static void main(String[] args) throws Exception {
        BrokerService broker = new BrokerService();
        broker.setBrokerName("mom-broker");
        broker.addConnector(JmsSupport.BROKER_URL);
        broker.setUseJmx(false);
        broker.setPersistent(false);
        broker.start();

        System.out.println("============================================");
        System.out.println(" Broker MOM ativo em " + JmsSupport.BROKER_URL);
        System.out.println(" Pressione Ctrl+C para encerrar.");
        System.out.println("============================================");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                broker.stop();
                System.out.println("Broker encerrado.");
            } catch (Exception ignored) {
            }
        }));

        broker.waitUntilStopped();
    }
}
