package br.edu.ifce.mom.sensor.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

import javax.jms.JMSException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

import br.edu.ifce.mom.common.MeasureType;
import br.edu.ifce.mom.sensor.jms.SensorPublisher;
import br.edu.ifce.mom.sensor.model.Sensor;

/**
 * Janela principal da aplicação de Sensores.
 * Permite instanciar diversos sensores.
 */
public class SensorFrame extends javax.swing.JFrame {

    private final JPanel grade = new JPanel(new GridLayout(0, 2, 12, 12));
    private final List<SensorPanel> paineis = new ArrayList<>();
    private final JLabel rodape = new JLabel("Nenhum sensor instanciado.");

    public SensorFrame() {
        setTitle("Projeto MOM — Sensores IoT");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 640);
        setLocationByPlatform(true);

        add(criarBarraTopo(), BorderLayout.NORTH);

        grade.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JScrollPane scroll = new JScrollPane(grade);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        rodape.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        add(rodape, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                paineis.forEach(SensorPanel::encerrar);
            }
        });
    }

    private JPanel criarBarraTopo() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton addBtn = new JButton("➕  Adicionar Sensor");
        addBtn.addActionListener(e -> dialogoAdicionar());
        barra.add(addBtn);
        barra.add(new JLabel("Broker: tcp://localhost:61616"));
        return barra;
    }

    private void dialogoAdicionar() {
        JComboBox<MeasureType> cbTipo = new JComboBox<>(MeasureType.values());
        JTextField tfId = new JTextField("1", 6);
        JSpinner spValor = new JSpinner(new SpinnerNumberModel(25.0, -1_000_000.0, 1_000_000.0, 1.0));
        JSpinner spMin = new JSpinner(new SpinnerNumberModel(10.0, -1_000_000.0, 1_000_000.0, 1.0));
        JSpinner spMax = new JSpinner(new SpinnerNumberModel(40.0, -1_000_000.0, 1_000_000.0, 1.0));

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Tipo:"));
        form.add(cbTipo);
        form.add(new JLabel("ID do sensor:"));
        form.add(tfId);
        form.add(new JLabel("Leitura inicial:"));
        form.add(spValor);
        form.add(new JLabel("Limite mínimo:"));
        form.add(spMin);
        form.add(new JLabel("Limite máximo:"));
        form.add(spMax);

        int ok = JOptionPane.showConfirmDialog(this, form, "Novo Sensor",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }

        MeasureType tipo = (MeasureType) cbTipo.getSelectedItem();
        String id = tfId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe um ID para o sensor.",
                    "Dados inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String topico = br.edu.ifce.mom.common.Topics.of(tipo, id);
        boolean duplicado = paineis.stream().anyMatch(p -> p.getName() != null && p.getName().equals(topico));
        if (duplicado) {
            JOptionPane.showMessageDialog(this, "Ja existe um sensor para o tópico " + topico,
                    "Dados inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Sensor sensor = new Sensor(id, tipo,
                (double) spValor.getValue(), (double) spMin.getValue(), (double) spMax.getValue());
        adicionarSensor(sensor);
    }

    private void adicionarSensor(Sensor sensor) {
        SensorPublisher publisher;
        try {
            publisher = new SensorPublisher(sensor);
        } catch (JMSException ex) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível conectar ao broker.\nInicie o broker antes (java -jar projeto-mom.jar broker).\n\n"
                            + ex.getMessage(),
                    "Erro de conexão", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SensorPanel painel = new SensorPanel(sensor, publisher, this::removerSensor);
        painel.setName(sensor.getTopico());
        paineis.add(painel);
        grade.add(painel);
        atualizar();
    }

    private void removerSensor(SensorPanel painel) {
        painel.encerrar();
        paineis.remove(painel);
        grade.remove(painel);
        atualizar();
    }

    private void atualizar() {
        rodape.setText(paineis.size() + " sensor(es) ativo(s).");
        grade.revalidate();
        grade.repaint();
    }

    public static void abrir() {
        SwingUtilities.invokeLater(() -> new SensorFrame().setVisible(true));
    }
}
