import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/** Interface gráfica Swing para jogar Blackjack. */
public class BlackjackGUI extends JFrame {
    private final Jogo jogo = new Jogo();
    private final JLabel saldoLabel = new JLabel();
    private final JLabel dealerLabel = new JLabel("Dealer", SwingConstants.CENTER);
    private final JLabel dealerCartas = new JLabel("—", SwingConstants.CENTER);
    private final JLabel jogadorLabel = new JLabel("Jogador", SwingConstants.CENTER);
    private final JLabel jogadorCartas = new JLabel("—", SwingConstants.CENTER);
    private final JLabel estadoLabel =
            new JLabel("Escolha uma aposta para começar.", SwingConstants.CENTER);
    private final JSpinner aposta = new JSpinner(new SpinnerNumberModel(10, 1, 250, 5));
    private final JButton iniciarButton = new JButton("Começar ronda");
    private final JButton pedirButton = new JButton("Pedir carta");
    private final JButton pararButton = new JButton("Parar");
    private final JButton proximoButton = new JButton("Nova ronda");
    private boolean rondaIniciada;

    public BlackjackGUI() {
        super("Blackjack");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(16, 95, 62));

        JPanel mesa = new JPanel(new GridLayout(2, 1, 12, 12));
        mesa.setOpaque(false);
        mesa.setBorder(BorderFactory.createEmptyBorder(20, 35, 10, 35));
        configurarArea(dealerLabel, dealerCartas);
        configurarArea(jogadorLabel, jogadorCartas);
        mesa.add(area(dealerLabel, dealerCartas));
        mesa.add(area(jogadorLabel, jogadorCartas));
        add(mesa, BorderLayout.CENTER);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.setBorder(BorderFactory.createEmptyBorder(12, 20, 0, 20));
        saldoLabel.setForeground(Color.WHITE);
        saldoLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        topo.add(saldoLabel, BorderLayout.WEST);
        add(topo, BorderLayout.NORTH);

        JPanel inferior = new JPanel(new BorderLayout(8, 8));
        inferior.setOpaque(false);
        inferior.setBorder(BorderFactory.createEmptyBorder(8, 20, 18, 20));
        estadoLabel.setForeground(Color.WHITE);
        estadoLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        inferior.add(estadoLabel, BorderLayout.NORTH);
        JPanel controlos = new JPanel();
        controlos.setOpaque(false);
        controlos.add(
                new JLabel("Aposta:") {
                    {
                        setForeground(Color.WHITE);
                    }
                });
        controlos.add(aposta);
        controlos.add(iniciarButton);
        controlos.add(pedirButton);
        controlos.add(pararButton);
        controlos.add(proximoButton);
        inferior.add(controlos, BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);

        iniciarButton.addActionListener(e -> iniciarRonda());
        pedirButton.addActionListener(e -> pedirCarta());
        pararButton.addActionListener(e -> parar());
        proximoButton.addActionListener(e -> novaRonda());
        atualizar();
    }

    private JPanel area(JLabel titulo, JLabel cartas) {
        JPanel painel = new JPanel(new BorderLayout(5, 8));
        painel.setBackground(new Color(22, 115, 76));
        painel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(210, 190, 130), 2),
                        BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        cartas.setForeground(Color.WHITE);
        cartas.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        painel.add(titulo, BorderLayout.NORTH);
        painel.add(cartas, BorderLayout.CENTER);
        return painel;
    }

    private void configurarArea(JLabel titulo, JLabel cartas) {
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        cartas.setHorizontalAlignment(SwingConstants.CENTER);
    }

    private void iniciarRonda() {
        int valor = (Integer) aposta.getValue();
        if (valor > jogo.getJogador().getSaldo()) {
            estadoLabel.setText("A aposta não pode ser superior ao saldo disponível.");
            return;
        }
        jogo.iniciarJogo(valor);
        rondaIniciada = !jogo.getJogador().getMao().isEmpty();
        if (!rondaIniciada) {
            estadoLabel.setText("Não foi possível iniciar a ronda.");
            return;
        }
        if (jogo.isJogoTreminado()) mostrarResultado();
        else estadoLabel.setText("A tua vez: pede uma carta ou pára.");
        atualizar();
    }

    private void pedirCarta() {
        if (!rondaIniciada || jogo.isJogoTreminado()) return;
        jogo.turnoJogadorPedir();
        if (jogo.isJogoTreminado()) mostrarResultado();
        atualizar();
    }

    private void parar() {
        if (!rondaIniciada || jogo.isJogoTreminado()) return;
        jogo.turnoJogadorNaopedir();
        mostrarResultado();
        atualizar();
    }

    private void novaRonda() {
        jogo.proximoJogo();
        rondaIniciada = false;
        estadoLabel.setText("Escolha uma aposta para começar.");
        atualizar();
    }

    private void mostrarResultado() {
        int pontosJogador = jogo.getJogador().getPontos();
        int pontosDealer = jogo.getDealer().getPontos();
        if (jogo.getJogador().excedeu()) estadoLabel.setText("Passaste os 21. Perdeste a ronda.");
        else if (pontosDealer > 21 || pontosJogador > pontosDealer)
            estadoLabel.setText("Ganhaste a ronda!");
        else if (pontosJogador == pontosDealer)
            estadoLabel.setText("Empate. A aposta foi devolvida.");
        else estadoLabel.setText("O dealer ganhou a ronda.");
    }

    private void atualizar() {
        saldoLabel.setText("Saldo: " + jogo.getJogador().getSaldo() + " €");
        List<Carta> maoDealer = jogo.getDealer().getMao();
        boolean esconderPrimeira =
                rondaIniciada && jogo.isVezDeJogador() && !jogo.isJogoTreminado();
        dealerCartas.setText(formatarMao(maoDealer, esconderPrimeira));
        jogadorCartas.setText(formatarMao(jogo.getJogador().getMao(), false));
        dealerLabel.setText(
                "Dealer"
                        + (esconderPrimeira
                                ? ""
                                : " — " + jogo.getDealer().getPontos() + " pontos"));
        jogadorLabel.setText(
                "Jogador"
                        + (rondaIniciada ? " — " + jogo.getJogador().getPontos() + " pontos" : ""));
        boolean emJogo = rondaIniciada && !jogo.isJogoTreminado();
        iniciarButton.setEnabled(!rondaIniciada && jogo.getJogador().getSaldo() > 0);
        aposta.setEnabled(!rondaIniciada && jogo.getJogador().getSaldo() > 0);
        pedirButton.setEnabled(emJogo && jogo.isVezDeJogador());
        pararButton.setEnabled(emJogo && jogo.isVezDeJogador());
        proximoButton.setEnabled(rondaIniciada && jogo.isJogoTreminado());
        if (jogo.getJogador().getSaldo() == 0 && !rondaIniciada)
            estadoLabel.setText("Ficaste sem saldo. Fecha a janela para sair.");
    }

    private String formatarMao(List<Carta> mao, boolean esconderPrimeira) {
        if (mao.isEmpty()) return "—";
        StringBuilder texto = new StringBuilder("  ");
        for (int i = 0; i < mao.size(); i++) {
            if (i > 0) texto.append("     ");
            if (i == 0 && esconderPrimeira) {
                texto.append("🂠");
            } else {
                Carta carta = mao.get(i);
                texto.append(nomeValor(carta.getValor()))
                        .append(" ")
                        .append(simbolo(carta.getNipe()));
            }
        }
        return texto.toString();
    }

    private String nomeValor(Valor valor) {
        return switch (valor) {
            case As, As1 -> "Ás";
            case dois -> "2";
            case tres -> "3";
            case quatro -> "4";
            case cinco -> "5";
            case seis -> "6";
            case sete -> "7";
            case oito -> "8";
            case nove -> "9";
            case dez -> "10";
            case valete -> "Valete";
            case rainha -> "Dama";
            case rei -> "Rei";
        };
    }

    private String simbolo(Nipes nipe) {
        return switch (nipe) {
            case espadas -> "♠";
            case paus -> "♣";
            case copas -> "♥";
            case ouros -> "♦";
        };
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BlackjackGUI().setVisible(true));
    }
}
