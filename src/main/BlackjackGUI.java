import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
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
    private static final Color MARFIM = new Color(250, 246, 232);
    private static final Color DOURADO = new Color(230, 190, 92);

    private final Jogo jogo = new Jogo();
    private final JLabel saldoLabel = new JLabel();
    private final JLabel dealerLabel = new JLabel("DEALER", SwingConstants.CENTER);
    private final JLabel jogadorLabel = new JLabel("A TUA MÃO", SwingConstants.CENTER);
    private final JLabel estadoLabel = new JLabel("Escolhe a aposta e começa a jogar",
            SwingConstants.CENTER);
    private final JPanel dealerCartas = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
    private final JPanel jogadorCartas = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
    private final JSpinner aposta = new JSpinner(
            new SpinnerNumberModel(10, 5, Integer.MAX_VALUE, 5));
    private final JButton iniciarButton = new JButton("COMEÇAR RONDA");
    private final JButton pedirButton = new JButton("PEDIR CARTA");
    private final JButton pararButton = new JButton("FICAR");
    private final JButton proximoButton = new JButton("PRÓXIMA RONDA");
    private boolean rondaIniciada;

    public BlackjackGUI() {
        super("Blackjack · Mesa Royale");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(790, 650));
        setSize(980, 740);
        setLocationRelativeTo(null);

        FeltPanel mesa = new FeltPanel();
        mesa.setLayout(new BorderLayout(0, 14));
        mesa.setBorder(BorderFactory.createEmptyBorder(18, 30, 20, 30));
        setContentPane(mesa);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        JLabel marca = new JLabel("♠  MESA ROYALE  ♠");
        marca.setForeground(DOURADO);
        marca.setFont(new Font("Serif", Font.BOLD, 24));
        saldoLabel.setForeground(MARFIM);
        saldoLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        topo.add(marca, BorderLayout.WEST);
        topo.add(saldoLabel, BorderLayout.EAST);
        mesa.add(topo, BorderLayout.NORTH);

        JPanel jogoPainel = new JPanel(new java.awt.GridLayout(2, 1, 0, 4));
        jogoPainel.setOpaque(false);
        jogoPainel.setBorder(BorderFactory.createEmptyBorder(5, 12, 0, 12));
        jogoPainel.add(area(dealerLabel, dealerCartas));
        jogoPainel.add(area(jogadorLabel, jogadorCartas));
        mesa.add(jogoPainel, BorderLayout.CENTER);

        JPanel inferior = new JPanel(new BorderLayout(0, 14));
        inferior.setOpaque(false);
        estadoLabel.setForeground(new Color(255, 239, 190));
        estadoLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        inferior.add(estadoLabel, BorderLayout.NORTH);

        JPanel controlos = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        controlos.setOpaque(false);
        JLabel apostaLabel = new JLabel("APOSTA  €");
        apostaLabel.setForeground(MARFIM);
        apostaLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        aposta.setPreferredSize(new Dimension(76, 38));
        aposta.setFont(new Font("SansSerif", Font.BOLD, 15));
        controlos.add(apostaLabel);
        controlos.add(aposta);
        estilizar(iniciarButton, true);
        estilizar(pedirButton, true);
        estilizar(pararButton, false);
        estilizar(proximoButton, true);
        controlos.add(iniciarButton);
        controlos.add(pedirButton);
        controlos.add(pararButton);
        controlos.add(proximoButton);
        inferior.add(controlos, BorderLayout.CENTER);
        mesa.add(inferior, BorderLayout.SOUTH);

        iniciarButton.addActionListener(e -> iniciarRonda());
        pedirButton.addActionListener(e -> pedirCarta());
        pararButton.addActionListener(e -> parar());
        proximoButton.addActionListener(e -> novaRonda());
        atualizar();
    }

    private JPanel area(JLabel titulo, JPanel cartas) {
        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.setOpaque(false);
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        titulo.setForeground(new Color(255, 235, 174));
        titulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        cartas.setOpaque(false);
        painel.add(titulo, BorderLayout.NORTH);
        painel.add(cartas, BorderLayout.CENTER);
        return painel;
    }

    private void estilizar(JButton button, boolean destaque) {
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(destaque ? new Color(26, 48, 39) : MARFIM);
        button.setBackground(destaque ? DOURADO : new Color(35, 91, 67));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        destaque ? new Color(245, 215, 145) : new Color(105, 154, 119)),
                BorderFactory.createEmptyBorder(11, 15, 11, 15)));
    }

    private void iniciarRonda() {
        int valor = (Integer) aposta.getValue();
        if (valor > jogo.getJogador().getSaldo()) {
            estadoLabel.setText("A aposta é superior ao saldo disponível.");
            return;
        }
        jogo.iniciarJogo(valor);
        rondaIniciada = !jogo.getJogador().getMao().isEmpty();
        if (!rondaIniciada) {
            estadoLabel.setText("Não foi possível iniciar a ronda.");
            return;
        }
        if (jogo.isJogoTreminado())
            mostrarResultado();
        else
            estadoLabel.setText("A tua vez — pede uma carta ou fica com esta mão.");
        atualizar();
    }

    private void pedirCarta() {
        if (!rondaIniciada || jogo.isJogoTreminado())
            return;
        jogo.turnoJogadorPedir();
        if (jogo.isJogoTreminado())
            mostrarResultado();
        atualizar();
    }

    private void parar() {
        if (!rondaIniciada || jogo.isJogoTreminado())
            return;
        jogo.turnoJogadorNaopedir();
        mostrarResultado();
        atualizar();
    }

    private void novaRonda() {
        jogo.proximoJogo();
        rondaIniciada = false;
        estadoLabel.setText("Escolhe a aposta e começa a jogar");
        atualizar();
    }

    private void mostrarResultado() {
        int pontosJogador = jogo.getJogador().getPontos();
        int pontosDealer = jogo.getDealer().getPontos();
        if (jogo.getJogador().excedeu())
            estadoLabel.setText("Passaste os 21. Esta ronda é do dealer.");
        else if (pontosDealer > 21 || pontosJogador > pontosDealer)
            estadoLabel.setText("BLACKJACK! Ganhaste a ronda.");
        else if (pontosJogador == pontosDealer)
            estadoLabel.setText("Empate — a aposta foi devolvida.");
        else
            estadoLabel.setText("O dealer ganhou esta ronda. Tenta outra vez!");
    }

    private void atualizar() {
        saldoLabel.setText("SALDO   € " + jogo.getJogador().getSaldo());
        List<Carta> maoDealer = jogo.getDealer().getMao();
        boolean esconderPrimeira = rondaIniciada && jogo.isVezDeJogador()
                && !jogo.isJogoTreminado();
        mostrarCartas(dealerCartas, maoDealer, esconderPrimeira);
        mostrarCartas(jogadorCartas, jogo.getJogador().getMao(), false);
        dealerLabel.setText("DEALER" + (esconderPrimeira
                ? "   ·   ? pontos"
                : "   ·   " + jogo.getDealer().getPontos() + " pontos"));
        jogadorLabel.setText("A TUA MÃO"
                + (rondaIniciada ? "   ·   " + jogo.getJogador().getPontos() + " pontos" : ""));
        boolean emJogo = rondaIniciada && !jogo.isJogoTreminado();
        iniciarButton.setEnabled(!rondaIniciada && jogo.getJogador().getSaldo() > 0);
        aposta.setEnabled(!rondaIniciada && jogo.getJogador().getSaldo() > 0);
        pedirButton.setEnabled(emJogo && jogo.isVezDeJogador());
        pararButton.setEnabled(emJogo && jogo.isVezDeJogador());
        proximoButton.setEnabled(rondaIniciada && jogo.isJogoTreminado());
        if (jogo.getJogador().getSaldo() == 0 && !rondaIniciada)
            estadoLabel.setText("Ficaste sem saldo. Fecha a janela para sair.");
    }

    private void mostrarCartas(JPanel painel, List<Carta> mao, boolean esconderPrimeira) {
        painel.removeAll();
        for (int i = 0; i < mao.size(); i++) {
            Carta carta = mao.get(i);
            String nome = esconderPrimeira && i == 0 ? "/cards/verso.png" : caminhoCarta(carta);
            java.net.URL recurso = BlackjackGUI.class.getResource(nome);
            if (recurso == null) {
                JLabel fallback = new JLabel(esconderPrimeira && i == 0 ? "🂠" : carta.toString());
                fallback.setForeground(MARFIM);
                painel.add(fallback);
                continue;
            }
            Image imagem = new ImageIcon(recurso).getImage()
                    .getScaledInstance(112, 157, Image.SCALE_SMOOTH);
            JLabel imagemCarta = new JLabel(new ImageIcon(imagem));
            imagemCarta
                    .setToolTipText(esconderPrimeira && i == 0 ? "Carta virada" : carta.toString());
            painel.add(imagemCarta);
        }
        painel.revalidate();
        painel.repaint();
    }

    private String caminhoCarta(Carta carta) {
        String valor = carta.getValor() == Valor.As1 ? "As" : carta.getValor().name();
        return "/cards/" + valor + "_" + carta.getNipe().name() + ".png";
    }

    private static class FeltPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(12, 75, 53), 0, getHeight(),
                    new Color(5, 42, 34)));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(new Color(218, 183, 104, 85));
            g.setStroke(new java.awt.BasicStroke(2f));
            g.drawRoundRect(13, 13, getWidth() - 26, getHeight() - 26, 38, 38);
            g.setColor(new Color(255, 255, 255, 12));
            for (int x = 25; x < getWidth(); x += 38)
                g.drawLine(x, 0, x, getHeight());
            g.dispose();
            super.paintComponent(graphics);
        }

        private FeltPanel() {
            setOpaque(false);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BlackjackGUI().setVisible(true));
    }
}
