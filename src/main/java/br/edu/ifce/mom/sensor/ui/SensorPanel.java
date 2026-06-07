package br.edu.ifce.mom.sensor.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.function.Consumer;

import javax.jms.JMSException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;

import br.edu.ifce.mom.common.SensorReading;
import br.edu.ifce.mom.sensor.jms.SensorPublisher;
import br.edu.ifce.mom.sensor.model.Sensor;

/**
 * Painel de um único sensor: permite alterar a leitura atual e os limites
 * min/max, mostra o estado e registra as mensagens publicadas no broker.
 */
public class SensorPanel extends JPanel {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Color VERDE = new Color(0x4CAF50);
    private static final Color AMBAR = new Color(0xFB8C00);
    private static final Color VERMELHO = new Color(0xE53935);

    private final Sensor sensor;
    private final SensorPublisher publisher;

    private final JSpinner spValor;
    private final JSpinner spMin;
    private final JSpinner spMax;
    private final JLabel lblStatus = new JLabel("OK", SwingConstants.CENTER);
    private final JTextArea logArea = new JTextArea(5, 20);

    private SensorReading.Evento ultimoEvento = null;

    /**
     * @param sensor      modelo do sensor
     * @param publisher   conexão JMS já aberta para o tópico do sensor
     * @param onRemover   callback acionado quando o usuário remove este sensor
     */
    public SensorPanel(Sensor sensor, SensorPublisher publisher, Consumer<SensorPanel> onRemover) {
        this.sensor = sensor;
        this.publisher = publisher;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x555555)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        spValor = novoSpinner(sensor.getValorAtual());
        spMin = novoSpinner(sensor.getLimiteMin());
        spMax = novoSpinner(sensor.getLimiteMax());

        add(criarCabecalho(onRemover), BorderLayout.NORTH);
        add(criarControles(), BorderLayout.CENTER);
        add(criarLog(), BorderLayout.SOUTH);

        spValor.addChangeListener(e -> aoAlterar(true));
        spMin.addChangeListener(e -> aoAlterar(false));
        spMax.addChangeListener(e -> aoAlterar(false));

        atualizarStatus(sensor.avaliar());
    }

    private JSpinner novoSpinner(double valor) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(valor, -1_000_000.0, 1_000_000.0, 1.0));
        s.setPreferredSize(new Dimension(90, 28));
        return s;
    }

    private JPanel criarCabecalho(Consumer<SensorPanel> onRemover) {
        JPanel header = new JPanel(new BorderLayout());
        JPanel titulos = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;

        JLabel titulo = new JLabel("📡  " + sensor.getTipo().chave() + " / " + sensor.getId());
        titulo.putClientProperty("FlatLaf.styleClass", "h3");

        JLabel topico = new JLabel(sensor.getTopico());
        topico.setForeground(new Color(0x9E9E9E));

        g.gridy = 0;
        titulos.add(titulo, g);
        g.gridy = 1;
        titulos.add(topico, g);

        JButton btnRemover = new JButton("Remover");
        btnRemover.addActionListener(e -> onRemover.accept(this));

        header.add(titulos, BorderLayout.WEST);
        header.add(btnRemover, BorderLayout.EAST);
        return header;
    }

    private JPanel criarControles() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;

        String unidade = sensor.getTipo().unidade();

        addLinha(p, g, 0, "Leitura atual:", spValor, unidade);
        addLinha(p, g, 1, "Limite mínimo:", spMin, unidade);
        addLinha(p, g, 2, "Limite máximo:", spMax, unidade);

        lblStatus.setOpaque(true);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 3;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(10, 4, 4, 4);
        p.add(lblStatus, g);
        return p;
    }

    private void addLinha(JPanel p, GridBagConstraints g, int linha, String rotulo, JSpinner campo, String unidade) {
        g.gridwidth = 1;
        g.fill = GridBagConstraints.NONE;
        g.gridy = linha;
        g.gridx = 0;
        p.add(new JLabel(rotulo), g);
        g.gridx = 1;
        p.add(campo, g);
        g.gridx = 2;
        p.add(new JLabel(unidade), g);
    }

    private JScrollPane criarLog() {
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(logArea);
        sp.setBorder(BorderFactory.createTitledBorder("Mensagens publicadas"));
        sp.setPreferredSize(new Dimension(320, 110));
        return sp;
    }

    // Le os spinners, aplica ao modelo e publica se houver evento.
    private void aoAlterar(boolean mudouValor) {
        double valor = (double) spValor.getValue();
        sensor.setLimiteMin((double) spMin.getValue());
        sensor.setLimiteMax((double) spMax.getValue());

        Optional<SensorReading> leitura = sensor.atualizarLeitura(valor);
        atualizarStatus(leitura);

        if (leitura.isPresent()) {
            SensorReading.Evento eventoAtual = leitura.get().evento();
            // Publica quando o valor mudou OU quando o tipo de evento mudou
            // (ex.: transição OK -> limite, limite -> ultrapassado).
            boolean devePublicar = mudouValor || eventoAtual != ultimoEvento;
            if (devePublicar) {
                publicar(leitura.get());
            }
            ultimoEvento = eventoAtual;
        } else {
            ultimoEvento = null;
        }
    }

    private void publicar(SensorReading leitura) {
        try {
            publisher.publicar(leitura);
            registrar("Publicado -> " + leitura.evento().descricao()
                    + " (" + leitura.valor() + " " + sensor.getTipo().unidade() + ")");
        } catch (JMSException ex) {
            registrar("ERRO ao publicar: " + ex.getMessage());
        }
    }

    private void atualizarStatus(Optional<SensorReading> leitura) {
        if (leitura.isEmpty()) {
            lblStatus.setText("OK — dentro dos limites");
            lblStatus.setBackground(VERDE);
            lblStatus.setForeground(Color.WHITE);
            return;
        }
        SensorReading.Evento ev = leitura.get().evento();
        lblStatus.setText("ALERTA — " + ev.descricao());
        lblStatus.setForeground(Color.WHITE);
        switch (ev) {
            case NO_LIMITE_MIN, NO_LIMITE_MAX -> lblStatus.setBackground(AMBAR);
            default -> lblStatus.setBackground(VERMELHO);
        }
    }

    private void registrar(String texto) {
        logArea.append("[" + LocalTime.now().format(HORA) + "] " + texto + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    // Encerra a conexão JMS deste sensor.
    public void encerrar() {
        publisher.close();
    }
}
