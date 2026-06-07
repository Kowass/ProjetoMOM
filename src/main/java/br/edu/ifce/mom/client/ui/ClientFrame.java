package br.edu.ifce.mom.client.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.jms.JMSException;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JComboBox;
import javax.swing.SwingUtilities;

import org.apache.activemq.ActiveMQConnection;

import br.edu.ifce.mom.client.jms.TopicBrowser;
import br.edu.ifce.mom.client.jms.TopicSubscriber;
import br.edu.ifce.mom.common.JmsSupport;
import br.edu.ifce.mom.common.MeasureType;
import br.edu.ifce.mom.common.SensorReading;
import br.edu.ifce.mom.common.Topics;

/**
 * Janela principal da aplicação Cliente (subscriber).

 * Lista os topicos disponíveis no broker, permite assinar/cancelar e exibe as mensagens recebidas indicando o sensor e o valor.
 */
public class ClientFrame extends JFrame {

    private final ActiveMQConnection connection;
    private final TopicBrowser browser;

    private final DefaultListModel<String> modeloDisponiveis = new DefaultListModel<>();
    private final DefaultListModel<String> modeloAssinados = new DefaultListModel<>();
    private final JList<String> listaDisponiveis = new JList<>(modeloDisponiveis);
    private final JList<String> listaAssinados = new JList<>(modeloAssinados);
    private final JComboBox<OpcaoWildcard> cbWildcard = new JComboBox<>(OpcaoWildcard.values());
    private final JTextArea logArea = new JTextArea();

    private final Map<String, TopicSubscriber> assinaturas = new LinkedHashMap<>();

    public ClientFrame(ActiveMQConnection connection) throws Exception {
        this.connection = connection;
        this.browser = new TopicBrowser(connection);

        setTitle("Projeto MOM — Cliente");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationByPlatform(true);

        add(criarBarraTopo(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                criarPainelTopicos(), criarPainelMensagens());
        split.setDividerLocation(340);
        add(split, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                fechar();
            }
        });

        atualizarTopicos();
    }

    private JPanel criarBarraTopo() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        barra.add(new JLabel("Cliente conectado ao broker tcp://localhost:61616"));
        return barra;
    }

    private JPanel criarPainelTopicos() {
        JPanel painel = new JPanel(new BorderLayout(6, 6));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ---- Topicos disponiveis ----
        JPanel topo = new JPanel(new BorderLayout(4, 4));
        topo.add(new JLabel("Topicos disponiveis no broker:"), BorderLayout.NORTH);
        topo.add(new JScrollPane(listaDisponiveis), BorderLayout.CENTER);

        JPanel acoesDisp = new JPanel(new GridLayout(1, 2, 6, 6));
        JButton btnAtualizar = new JButton("Atualizar");
        btnAtualizar.addActionListener(e -> atualizarTopicos());
        JButton btnAssinar = new JButton("Assinar selecionado");
        btnAssinar.addActionListener(e -> assinarSelecionado());
        acoesDisp.add(btnAtualizar);
        acoesDisp.add(btnAssinar);
        topo.add(acoesDisp, BorderLayout.SOUTH);

        // ---- Assinatura por wildcard ----
        JPanel wildcard = new JPanel(new BorderLayout(4, 4));
        wildcard.setBorder(BorderFactory.createTitledBorder("Assinar por padrao (wildcard)"));
        JButton btnAssinarWild = new JButton("Assinar");
        btnAssinarWild.addActionListener(e -> {
            OpcaoWildcard opcao = (OpcaoWildcard) cbWildcard.getSelectedItem();
            if (opcao != null) assinar(opcao.topico());
        });
        wildcard.add(cbWildcard, BorderLayout.CENTER);
        wildcard.add(btnAssinarWild, BorderLayout.EAST);

        // ---- Assinaturas ativas ----
        JPanel ativas = new JPanel(new BorderLayout(4, 4));
        ativas.add(new JLabel("Assinaturas ativas:"), BorderLayout.NORTH);
        ativas.add(new JScrollPane(listaAssinados), BorderLayout.CENTER);
        JButton btnCancelar = new JButton("Cancelar assinatura");
        btnCancelar.addActionListener(e -> cancelarSelecionada());
        ativas.add(btnCancelar, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout(6, 6));
        centro.add(wildcard, BorderLayout.NORTH);
        centro.add(ativas, BorderLayout.CENTER);

        painel.add(topo, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);
        painel.setPreferredSize(new Dimension(330, 0));
        return painel;
    }

    private JPanel criarPainelMensagens() {
        JPanel painel = new JPanel(new BorderLayout(6, 6));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painel.add(new JLabel("Mensagens recebidas:"), BorderLayout.NORTH);

        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        painel.add(new JScrollPane(logArea), BorderLayout.CENTER);

        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.addActionListener(e -> logArea.setText(""));
        JPanel sul = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sul.add(btnLimpar);
        painel.add(sul, BorderLayout.SOUTH);
        return painel;
    }

    private void atualizarTopicos() {
        List<String> topicos = browser.listarTopicosDeSensores();
        modeloDisponiveis.clear();
        topicos.forEach(modeloDisponiveis::addElement);
        if (topicos.isEmpty()) {
            modeloDisponiveis.addElement("(nenhum sensor publicou/registrou ainda)");
        }
    }

    private void assinarSelecionado() {
        String topico = listaDisponiveis.getSelectedValue();
        if (topico == null || !Topics.isSensorTopic(topico)) {
            JOptionPane.showMessageDialog(this, "Selecione um topico valido na lista.");
            return;
        }
        assinar(topico);
    }

    private void assinar(String topico) {
        if (topico == null || topico.isEmpty()) {
            return;
        }
        if (assinaturas.containsKey(topico)) {
            JOptionPane.showMessageDialog(this, "Voce ja assina " + topico);
            return;
        }
        try {
            TopicSubscriber sub = new TopicSubscriber(connection, topico, this::aoReceber);
            assinaturas.put(topico, sub);
            modeloAssinados.addElement(topico);
            registrar(">> assinado: " + topico);
        } catch (JMSException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao assinar: " + ex.getMessage());
        }
    }

    private void cancelarSelecionada() {
        String topico = listaAssinados.getSelectedValue();
        if (topico == null) {
            return;
        }
        TopicSubscriber sub = assinaturas.remove(topico);
        if (sub != null) {
            sub.close();
        }
        modeloAssinados.removeElement(topico);
        registrar("<< cancelado: " + topico);
    }

    // Callback de mensagem recebida (vem de thread JMS -> volta para a EDT).
    private void aoReceber(SensorReading leitura) {
        SwingUtilities.invokeLater(() -> registrar(leitura.paraExibicao()));
    }

    private void registrar(String texto) {
        logArea.append(texto + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void fechar() {
        assinaturas.values().forEach(TopicSubscriber::close);
        try {
            connection.close();
        } catch (JMSException ignored) {
        }
    }

    // Opções pre-definidas de assinatura por wildcard
    private enum OpcaoWildcard {
        TODOS_TEMPERATURA("Todas as Temperaturas", Topics.allOfType(MeasureType.TEMPERATURA)),
        TODOS_UMIDADE("Todas as Umidades",         Topics.allOfType(MeasureType.UMIDADE)),
        TODOS_VELOCIDADE("Todas as Velocidades",   Topics.allOfType(MeasureType.VELOCIDADE)),
        TODOS_SENSORES("Todos os Sensores",        Topics.all());

        private final String rotulo;
        private final String topico;

        OpcaoWildcard(String rotulo, String topico) {
            this.rotulo = rotulo;
            this.topico = topico;
        }

        public String topico() { return topico; }

        @Override
        public String toString() { return rotulo + "  (" + topico + ")"; }
    }

    // Abre uma nova janela de cliente.
    public static void abrir() {
        try {
            ActiveMQConnection connection =
                    (ActiveMQConnection) JmsSupport.connectionFactory().createConnection();
            connection.start();
            SwingUtilities.invokeLater(() -> {
                try {
                    new ClientFrame(connection).setVisible(true);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, "Falha ao abrir o cliente: " + e.getMessage());
                }
            });
        } catch (JMSException e) {
            JOptionPane.showMessageDialog(null,
                    "Nao foi possivel conectar ao broker.\n"
                            + "Inicie o broker antes (java -jar projeto-mom.jar broker).\n\n" + e.getMessage(),
                    "Erro de conexao", JOptionPane.ERROR_MESSAGE);
        }
    }
}
