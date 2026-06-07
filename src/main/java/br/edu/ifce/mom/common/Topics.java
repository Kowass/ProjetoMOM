package br.edu.ifce.mom.common;

/**
 * Centraliza a nomenclatura hierárquica dos tópicos.

 * Estratégia adotada: UM TÓPICO POR SENSOR

 * A hierarquia permite que o cliente use os wildcards do ActiveMQ:
 *   - sensor.temperatura.1   -> um sensor específico
 *   - sensor.temperatura.>   -> todas as temperaturas (visão por medida)
 *   - sensor.>               -> todos os sensores
 */
public final class Topics {

    // Prefixo raiz de todos os tópicos de sensores.
    public static final String ROOT = "sensor";

    // Coringa do ActiveMQ que casa com vários níveis.
    public static final String WILDCARD = ">";

    private Topics() {
    }

    // Nome completo do tópico de um sensor. Ex.: sensor.temperatura.1
    public static String of(MeasureType tipo, String sensorId) {
        return ROOT + "." + tipo.chave() + "." + sensorId;
    }

    // Wildcard que agrega todos os sensores de um tipo. Ex.: sensor.temperatura.>
    public static String allOfType(MeasureType tipo) {
        return ROOT + "." + tipo.chave() + "." + WILDCARD;
    }

    // Wildcard que agrega todos os sensores. Ex.: sensor.>
    public static String all() {
        return ROOT + "." + WILDCARD;
    }

    // True se o nome do tópico pertence ao domínio de sensores deste projeto.
    public static boolean isSensorTopic(String topicName) {
        return topicName != null && topicName.startsWith(ROOT + ".");
    }
}
