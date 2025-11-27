package parser;

import java.awt.Color;
import java.util.Stack;
import java.util.List;
import java.util.ArrayList;

public class ParserValor {

    private Lexer lexer;
    private double resultado;
    private ErroLexico erroLexico;
    
    private Stack<TextoColorido> pilhaVisual = new Stack<>();
    private Stack<No> pilhaNos = new Stack<>();
    private List<PassoCalculo> logPassos = new ArrayList<>();

    private int indiceCor = 0;
    private final Color[] paletaCores = {
        new Color(220, 50, 50),   // Vermelho
        new Color(230, 120, 0),   // Laranja
        new Color(50, 180, 50),   // Verde
        new Color(0, 180, 180),    // Ciano
        new Color(70, 100, 220),  // Azul
        new Color(200, 50, 200)  // Magenta
    };

    public static ParserValor parse( String expressao ) {
        return new ParserValor( expressao );
    }

    public double getResultado() { return resultado; }
    
    public No getRaizArvore() {
        if (pilhaNos.isEmpty()) return null;
        return pilhaNos.peek();
    }

    public List<PassoCalculo> getLogPassos() { return logPassos; }
    public ErroLexico getErro() { return erroLexico; }

    private Color getProximaCor() {
        Color c = paletaCores[indiceCor % paletaCores.length];
        indiceCor++;
        return c;
    }

    private ParserValor( String expressao ) {
        lexer = new Lexer( expressao );
        if (lexer.err != null) { this.erroLexico = lexer.err; return; }
        try {
            resultado = parseExpressao();
            if (lexer.err != null) {
                this.erroLexico = lexer.err;
                this.pilhaNos.clear(); 
                this.logPassos.clear();
            }
        } catch (Exception e) {}
    }

    private String fmt(double d) {
        if (d == (long) d) return String.format("%d", (long) d);
        else return String.format("%s", d);
    }

    private void registrarPasso(String operador, double resultadoDaConta) {
        TextoColorido direita = pilhaVisual.pop();
        TextoColorido esquerda = pilhaVisual.pop();
        
        String resTexto = fmt(resultadoDaConta);
        Color resCor = getProximaCor();
        TextoColorido resultadoObj = new TextoColorido(resTexto, resCor);
        
        logPassos.add(new PassoCalculo(esquerda, operador, direita, resultadoObj));
        pilhaVisual.push(resultadoObj);

        No noDireita = pilhaNos.pop();
        No noEsquerda = pilhaNos.pop();

        pilhaNos.push(new No(resTexto, operador, noEsquerda, noDireita, resCor)); 
    }

    // --- MÉTODOS DE PARSE (parseExpressao, parseTermo) ---
    private double parseExpressao() {
        double termoE = parseTermo();
        while ( lexer.getToken().tipo() != TipoToken.EOF &&
                ( lexer.getToken().tipo() == TipoToken.ADICAO ||
                  lexer.getToken().tipo() == TipoToken.SUBTRACAO ) ) {
            Token operador = lexer.getToken();
            lexer.proximo();
            double termoD = parseTermo();
            if (lexer.err != null) return 0;
            double res = (operador.tipo() == TipoToken.ADICAO) ? termoE + termoD : termoE - termoD;
            registrarPasso(operador.valor(), res);
            termoE = res;
        }
        return termoE;
    }

    private double parseTermo() {
        double fatorE = parseFator();
        while ( lexer.getToken().tipo() != TipoToken.EOF &&
                ( lexer.getToken().tipo() == TipoToken.MULTIPLICACAO ||
                  lexer.getToken().tipo() == TipoToken.DIVISAO ||
                  lexer.getToken().tipo() == TipoToken.MODULO ) ) {
            Token operador = lexer.getToken();
            lexer.proximo();
            double fatorD = parseFator();
            if (lexer.err != null) return 0;
            double res = 0;
            switch (operador.tipo()) {
                case MULTIPLICACAO: res = fatorE * fatorD; break;
                case DIVISAO: res = fatorE / fatorD; break;
                case MODULO: res = fatorE % fatorD; break;
            }
            registrarPasso(operador.valor(), res);
            fatorE = res;
        }
        return fatorE;
    }

    private double parseFator() {
        double expressao = 0;
        if ( lexer.getToken().tipo() == TipoToken.NUMERO ) {
            Token numero = lexer.getToken();
            lexer.proximo();
            expressao = Double.parseDouble( numero.valor() );

            pilhaVisual.push(new TextoColorido(numero.valor(), Color.GRAY));
            pilhaNos.push(new No(numero.valor()));

        } else if ( lexer.getToken().tipo() == TipoToken.PARENTESES_ESQUERDO ){
            lexer.proximo();
            expressao = parseExpressao();
            lexer.proximo(); 
            if (!pilhaVisual.isEmpty()) {
                TextoColorido topo = pilhaVisual.pop();
                pilhaVisual.push(new TextoColorido("( " + topo.texto + " )", topo.cor));
            }
        }
        return expressao;
    }
}