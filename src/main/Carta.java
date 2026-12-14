public class Carta {
    private final Valor valor;
    private final Nipes nipe;
    private boolean viradaCima;

    public Carta(Valor valor, Nipes nipe) {
        this.valor = valor;
        this.nipe = nipe;
        this.viradaCima = true;
    }

    public Nipes getNipe() {
        return nipe;
    }

    public Valor getValor() {
        return valor;
    }

    public int getValorNumerico() {
        return valor.getValorNumerico();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("valor: ");
        switch (this.valor) {
            case As :
            case As1 :
                sb.append("Ás");
                break;
            case dois :
                sb.append("2");
                break;
            case tres :
                sb.append("3");
                break;
            case quatro :
                sb.append("4");
                break;
            case cinco :
                sb.append("5");
                break;
            case seis :
                sb.append("6");
                break;
            case sete :
                sb.append("7");
                break;
            case oito :
                sb.append("8");
                break;
            case nove :
                sb.append("9");
                break;
            case dez :
                sb.append("10");
                break;
            case valete :
                sb.append("Valete");
                break;
            case rainha :
                sb.append("Dama");
                break;
            case rei :
                sb.append("Rei");
                break;
        }
        sb.append("  Nipe: ");
        switch (this.nipe) {
            case espadas :
                sb.append("Espadas (♠)");
                break;
            case paus :
                sb.append("Paus (♣)");
                break;
            case copas :
                sb.append("Copas (♥)");
                break;
            case ouros :
                sb.append("Ouros (♦)");
                break;
        }
        return sb.toString();
    }

    public void setParaBaixo() {
        this.viradaCima = false;
    }

    public void setParaCima() {
        this.viradaCima = true;
    }
}
