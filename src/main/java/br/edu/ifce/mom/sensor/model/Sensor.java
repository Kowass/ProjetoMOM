package br.edu.ifce.mom.sensor.model;

import java.time.LocalDateTime;
import java.util.Optional;

import br.edu.ifce.mom.common.MeasureType;
import br.edu.ifce.mom.common.SensorReading;
import br.edu.ifce.mom.common.Topics;

/**
 * Estado e regra de negócio de um sensor.

 * Monitora um único parâmetro, mantém a leitura atual e os limites min/max.
 */
public class Sensor {

    private final String id;
    private final MeasureType tipo;
    private double valorAtual;
    private double limiteMin;
    private double limiteMax;

    public Sensor(String id, MeasureType tipo, double valorInicial, double limiteMin, double limiteMax) {
        this.id = id;
        this.tipo = tipo;
        this.valorAtual = valorInicial;
        this.limiteMin = limiteMin;
        this.limiteMax = limiteMax;
    }

    /**
     * Atualiza a leitura atual e retorna uma {@link SensorReading} caso o novo
     * valor viole um limite (deve ser publicada no broker). Vazio caso contrario.
     */
    public Optional<SensorReading> atualizarLeitura(double novoValor) {
        this.valorAtual = novoValor;
        return avaliar();
    }

    // Avalia o valor atual contra os limites sem altera-lo.
    public Optional<SensorReading> avaliar() {
        SensorReading.Evento evento;
        if (valorAtual < limiteMin) {
            evento = SensorReading.Evento.ABAIXO_MIN;
        } else if (valorAtual == limiteMin) {
            evento = SensorReading.Evento.NO_LIMITE_MIN;
        } else if (valorAtual == limiteMax) {
            evento = SensorReading.Evento.NO_LIMITE_MAX;
        } else if (valorAtual > limiteMax) {
            evento = SensorReading.Evento.ACIMA_MAX;
        } else {
            return Optional.empty();
        }
        return Optional.of(new SensorReading(id, tipo, valorAtual, evento, LocalDateTime.now()));
    }

    public String getId() {
        return id;
    }

    public MeasureType getTipo() {
        return tipo;
    }

    public String getTopico() {
        return Topics.of(tipo, id);
    }

    public double getValorAtual() {
        return valorAtual;
    }

    public double getLimiteMin() {
        return limiteMin;
    }

    public void setLimiteMin(double limiteMin) {
        this.limiteMin = limiteMin;
    }

    public double getLimiteMax() {
        return limiteMax;
    }

    public void setLimiteMax(double limiteMax) {
        this.limiteMax = limiteMax;
    }
}
