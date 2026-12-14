import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

public class BlackjackTest {

    @Test
    void testarIntegridadeBaralho() {
        Baralho baralho = new Baralho();
        Set<String> cartasUnicas = new HashSet<>();
        int contador = 0;

        for (Carta c : baralho) {
            assertNotNull(c, "O iterador não deve conter cartas nulas");
            contador++;
        }
        assertEquals(52, contador, "O iterador deve percorrer 52 cartas");

        contador = 0;
        while (!baralho.EstaVazio()) {
            Carta c = baralho.tirarCarta();
            assertNotNull(c, "Foi retirada uma carta nula do baralho");
            cartasUnicas.add(c.toString());
            contador++;
        }

        assertEquals(52, contador, "O baralho devia ter 52 cartas");
        assertEquals(52, cartasUnicas.size(), "Existem cartas repetidas no baralho");
        assertTrue(baralho.EstaVazio(), "O baralho devia estar vazio no final");
    }

    @Test
    void testarDinamicaDoAs() {
        Jogador jogador = new Jogador(false);

        jogador.adicionarCarta(new Carta(Valor.As, Nipes.espadas));
        jogador.adicionarCarta(new Carta(Valor.nove, Nipes.copas));
        assertEquals(20, jogador.getPontos());

        jogador.adicionarCarta(new Carta(Valor.As, Nipes.ouros));
        assertEquals(21, jogador.getPontos());
        assertFalse(jogador.excedeu());

        jogador.adicionarCarta(new Carta(Valor.rainha, Nipes.paus));
        assertEquals(21, jogador.getPontos());

        jogador.adicionarCarta(new Carta(Valor.dois, Nipes.espadas));
        assertEquals(23, jogador.getPontos());
        assertTrue(jogador.excedeu());
    }

    @Test
    void testarCartaEValores() {
        Carta asEspadas = new Carta(Valor.As, Nipes.espadas);
        assertEquals(Valor.As, asEspadas.getValor());
        assertEquals(Nipes.espadas, asEspadas.getNipe());
        assertEquals(11, asEspadas.getValorNumerico());
        assertEquals("valor: Ás  Nipe: Espadas (♠)", asEspadas.toString());

        Carta damaCopas = new Carta(Valor.rainha, Nipes.copas);
        assertEquals(10, damaCopas.getValorNumerico());
        assertEquals("valor: Dama  Nipe: Copas (♥)", damaCopas.toString());

        Carta valeteOuros = new Carta(Valor.valete, Nipes.ouros);
        assertEquals("valor: Valete  Nipe: Ouros (♦)", valeteOuros.toString());

        Carta reiPaus = new Carta(Valor.rei, Nipes.paus);
        assertEquals("valor: Rei  Nipe: Paus (♣)", reiPaus.toString());

        assertEquals(1, Valor.As1.getValorNumerico());
        asEspadas.setParaBaixo();
        asEspadas.setParaCima();
    }

    @Test
    void testarJogadorSaldoApostasELimparJogo() {
        Jogador jogador = new Jogador(false);
        assertEquals(250, jogador.getSaldo());
        assertEquals(0, jogador.getAposta());

        jogador.apostar(300);
        assertEquals(0, jogador.getAposta(), "Não deve aceitar aposta acima do saldo");

        jogador.apostar(100);
        assertEquals(100, jogador.getAposta());

        jogador.adicionarSaldo(-100);
        assertEquals(150, jogador.getSaldo());

        jogador.adicionarCarta(new Carta(Valor.dez, Nipes.copas));
        assertEquals(1, jogador.getMao().size());
        assertEquals(10, jogador.getPontos());

        jogador.limparjogo();
        assertEquals(0, jogador.getMao().size());
        assertEquals(0, jogador.getAposta());
        assertEquals(0, jogador.getPontos());
        assertEquals(150, jogador.getSaldo(), "O saldo deve ser preservado após limparjogo");
    }

    @Test
    void testarJogoIniciarERegrasDeAposta() {
        Jogo jogo = new Jogo();

        jogo.iniciarJogo(0);
        assertFalse(jogo.isVezDeJogador());
        assertEquals(250, jogo.getJogador().getSaldo());
        assertEquals(0, jogo.getJogador().getMao().size());

        jogo.iniciarJogo(-10);
        assertEquals(250, jogo.getJogador().getSaldo());
        assertEquals(0, jogo.getJogador().getMao().size());

        jogo.iniciarJogo(300);
        assertEquals(250, jogo.getJogador().getSaldo());
        assertEquals(0, jogo.getJogador().getMao().size());

        jogo.iniciarJogo(50);
        assertEquals(200, jogo.getJogador().getSaldo());
        assertEquals(50, jogo.getJogador().getAposta());
        assertEquals(2, jogo.getJogador().getMao().size());
        assertEquals(2, jogo.getDealer().getMao().size());

        int restantes = 0;
        while (!jogo.getBaralho().EstaVazio()) {
            jogo.getBaralho().tirarCarta();
            restantes++;
        }
        assertEquals(48, restantes);
    }

    @Test
    void testarJogoResolverResultado() {
        // 1. Vitória normal: recebe 2x a aposta
        Jogo jogoVitoria = new Jogo();
        jogoVitoria.getJogador().apostar(100);
        jogoVitoria.getJogador().adicionarSaldo(-100);
        jogoVitoria.getJogador().adicionarCarta(new Carta(Valor.dez, Nipes.copas));
        jogoVitoria.getJogador().adicionarCarta(new Carta(Valor.nove, Nipes.espadas));
        jogoVitoria.getDealer().adicionarCarta(new Carta(Valor.dez, Nipes.ouros));
        jogoVitoria.getDealer().adicionarCarta(new Carta(Valor.sete, Nipes.paus));
        jogoVitoria.resolverResultado();
        assertEquals(350, jogoVitoria.getJogador().getSaldo());

        // 2. Blackjack natural (21 com 2 cartas): recebe aposta + 1.5x aposta
        Jogo jogoBlackjack = new Jogo();
        jogoBlackjack.getJogador().apostar(100);
        jogoBlackjack.getJogador().adicionarSaldo(-100);
        jogoBlackjack.getJogador().adicionarCarta(new Carta(Valor.As, Nipes.copas));
        jogoBlackjack.getJogador().adicionarCarta(new Carta(Valor.rei, Nipes.espadas));
        jogoBlackjack.getDealer().adicionarCarta(new Carta(Valor.dez, Nipes.ouros));
        jogoBlackjack.getDealer().adicionarCarta(new Carta(Valor.nove, Nipes.paus));
        jogoBlackjack.resolverResultado();
        assertEquals(400, jogoBlackjack.getJogador().getSaldo());

        // 3. Empate: devolve a aposta
        Jogo jogoEmpate = new Jogo();
        jogoEmpate.getJogador().apostar(100);
        jogoEmpate.getJogador().adicionarSaldo(-100);
        jogoEmpate.getJogador().adicionarCarta(new Carta(Valor.dez, Nipes.copas));
        jogoEmpate.getJogador().adicionarCarta(new Carta(Valor.oito, Nipes.espadas));
        jogoEmpate.getDealer().adicionarCarta(new Carta(Valor.dez, Nipes.ouros));
        jogoEmpate.getDealer().adicionarCarta(new Carta(Valor.oito, Nipes.paus));
        jogoEmpate.resolverResultado();
        assertEquals(250, jogoEmpate.getJogador().getSaldo());

        // 4. Jogador estourou: não recebe nada mesmo que o dealer também estoure
        Jogo jogoEstouro = new Jogo();
        jogoEstouro.getJogador().apostar(100);
        jogoEstouro.getJogador().adicionarSaldo(-100);
        jogoEstouro.getJogador().adicionarCarta(new Carta(Valor.dez, Nipes.copas));
        jogoEstouro.getJogador().adicionarCarta(new Carta(Valor.oito, Nipes.espadas));
        jogoEstouro.getJogador().adicionarCarta(new Carta(Valor.cinco, Nipes.ouros));
        jogoEstouro.getDealer().adicionarCarta(new Carta(Valor.dez, Nipes.paus));
        jogoEstouro.getDealer().adicionarCarta(new Carta(Valor.sete, Nipes.copas));
        jogoEstouro.getDealer().adicionarCarta(new Carta(Valor.seis, Nipes.espadas));
        jogoEstouro.resolverResultado();
        assertEquals(150, jogoEstouro.getJogador().getSaldo());
    }

    @Test
    void testarJogoTurnosEProximoJogo() {
        Jogo jogo = new Jogo();
        jogo.iniciarJogo(50);

        if (!jogo.isJogoTreminado()) {
            int cartasAntes = jogo.getJogador().getMao().size();
            jogo.turnoJogadorPedir();
            assertEquals(cartasAntes + 1, jogo.getJogador().getMao().size());

            if (!jogo.isJogoTreminado()) {
                jogo.turnoJogadorNaopedir();
                assertTrue(jogo.isJogoTreminado());
                assertFalse(jogo.isVezDeJogador());
            }
        }

        int saldoAposRonda = jogo.getJogador().getSaldo();
        jogo.proximoJogo();
        assertFalse(jogo.isJogoTreminado());
        assertFalse(jogo.isVezDeJogador());
        assertEquals(0, jogo.getJogador().getMao().size());
        assertEquals(0, jogo.getDealer().getMao().size());
        assertEquals(saldoAposRonda, jogo.getJogador().getSaldo());
    }
}
