package parser;

/**
 *
 * @author lisboa
 */
public class PassoCalculo {
    public TextoColorido esquerda;
    public String operador;
    public TextoColorido direita;
    public TextoColorido resultado;

    public PassoCalculo(TextoColorido esquerda, String operador, TextoColorido direita, TextoColorido resultado) {
        this.esquerda = esquerda;
        this.operador = operador;
        this.direita = direita;
        this.resultado = resultado;
    }
}