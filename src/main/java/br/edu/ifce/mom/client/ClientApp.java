package br.edu.ifce.mom.client;

import com.formdev.flatlaf.FlatDarculaLaf;

import br.edu.ifce.mom.client.ui.ClientFrame;

// Ponto de entrada da aplicação Cliente (subscriber).
public final class ClientApp {

    private ClientApp() {
    }

    public static void main(String[] args) {
        FlatDarculaLaf.setup();
        ClientFrame.abrir();
    }
}
