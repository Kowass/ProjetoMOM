package br.edu.ifce.mom.sensor;

import com.formdev.flatlaf.FlatDarculaLaf;

import br.edu.ifce.mom.sensor.ui.SensorFrame;

// Ponto de entrada da aplicação de Sensores (publishers).
public final class SensorApp {

    private SensorApp() {
    }

    public static void main(String[] args) {
        FlatDarculaLaf.setup();
        SensorFrame.abrir();
    }
}
