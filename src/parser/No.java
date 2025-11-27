package parser;

import java.awt.Color;

/**
 *
 * @author lisboa
 */
public class No {
    public String valor;       // (ex: "+", "10")
    public String operador;
    public No esquerda;        // O filho da esquerda
    public No direita;         // O filho da direita
    public Color cor;

    public No(String valor) {
        this.valor = valor;
        this.operador = "";
        this.cor = new Color(240, 240, 240);
    }

    public No(String valor, String operador, No esquerda, No direita, Color cor) {
        this.valor = valor;
        this.operador = operador;
        this.esquerda = esquerda;
        this.direita = direita;
        this.cor = cor;
    }
}