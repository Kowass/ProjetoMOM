package br.edu.ifce.mom;

import br.edu.ifce.mom.broker.BrokerLauncher;
import br.edu.ifce.mom.client.ClientApp;
import br.edu.ifce.mom.sensor.SensorApp;

/**
 * Dispatcher único do fat-jar. Permite escolher qual papel iniciar:

 *   java -jar projeto-mom.jar broker   -> inicia o broker MOM embarcado
 *   java -jar projeto-mom.jar sensor   -> abre a UI de Sensores (publishers)
 *   java -jar projeto-mom.jar client   -> abre a UI de Cliente (subscriber)
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        String modo = (args.length > 0) ? args[0].toLowerCase() : "";
        switch (modo) {
            case "broker" -> BrokerLauncher.main(args);
            case "sensor" -> SensorApp.main(args);
            case "client", "cliente" -> ClientApp.main(args);
            default -> {
                System.out.println("Projeto MOM — Middleware Orientado a Mensagens (Pub/Sub IoT)");
                System.out.println();
                System.out.println("Uso: java -jar projeto-mom.jar <modo>");
                System.out.println("  broker   inicia o broker ActiveMQ embarcado (tcp://localhost:61616)");
                System.out.println("  sensor   abre a aplicação de Sensores");
                System.out.println("  client   abre a aplicação Cliente");
            }
        }
    }
}
