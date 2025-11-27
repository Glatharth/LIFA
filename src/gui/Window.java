package gui;

import br.com.davidbuzatto.jsge.core.engine.EngineFrame;
import br.com.davidbuzatto.jsge.imgui.GuiComponent;
import br.com.davidbuzatto.jsge.imgui.GuiLabel;
import br.com.davidbuzatto.jsge.imgui.GuiTextField;
import br.com.davidbuzatto.jsge.imgui.GuiTheme;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import parser.ParserValor;
import parser.No;
import parser.PassoCalculo;
import parser.TextoColorido;

public class Window extends EngineFrame {

    private List<GuiComponent> components;
    private GuiTextField textField;
    private GuiLabel lblResultado;
    
    private ParserValor parser;
    private String textoAnterior = "";

    public Window() {
        super(1200, 700, "LIFA", 60, true);
    }

    @Override
    public void create() {
        useAsDependencyForIMGUI();
        GuiTheme.buildLightTheme().install();

        components = new ArrayList<>();
        setDefaultFontSize(20);
        setDefaultStrokeLineWidth(1);

        textField = new GuiTextField(20, 40, 600, 35, "2 * ( 1 + 2 ) + ( 2.5 + 5 ) + 10 / 2");
        lblResultado = new GuiLabel(20, 90, 600, 30, "Resultado: ...");
        
        components.add(textField);
        components.add(lblResultado);
    }

    @Override
    public void update(double delta) {
        for (GuiComponent c : components) {
            c.update(delta);
        }
        String textoAtual = textField.getValue();
        if (!textoAtual.equals(textoAnterior)) {
            textoAnterior = textoAtual;
            processarTexto(textoAtual);
        }
    }

    private void processarTexto(String expressao) {
        if (expressao.trim().isEmpty()) {
            parser = null;
            lblResultado.setText("Digite uma expressão...");
            return;
        }
        try {
            parser = ParserValor.parse(expressao);
            if (parser.getErro() != null) {
                lblResultado.setText("Erro Léxico: " + parser.getErro().toString());
                parser = null;
            } else if (parser.getRaizArvore() == null && !expressao.isEmpty()) {
                lblResultado.setText("Erro de Sintaxe...");
            } else {
                lblResultado.setText("Resultado: " + parser.getResultado());
            }
        } catch (Exception e) {
            lblResultado.setText("Erro: " + e.getMessage());
            parser = null;
        }
    }

    @Override
    public void draw() {
        clearBackground(WHITE);
        for (GuiComponent c : components) {
            c.draw();
        }

        if (parser != null) {
            int startX = 20; int startY = 150; int lineHeight = 20;
            drawRectangle(startX - 5, 130, 255, 450, new Color(240, 240, 240));

            List<PassoCalculo> passos = parser.getLogPassos();
            int maxPassos = Math.min(passos.size(), 14); 
            
            for (int i = 0; i < maxPassos; i++) {
                PassoCalculo p = passos.get(i);
                int y = startY + (i * lineHeight);
                int x = startX;
                
                x = desenharParte(p.esquerda, x, y);
                x = desenharTextoPuro(" " + p.operador + " ", x, y);
                x = desenharParte(p.direita, x, y);
                x = desenharTextoPuro(" = ", x, y);
                x = desenharParte(p.resultado, x, y);
            }
            if (passos.size() > 14) {
                 drawText("... (+ " + (passos.size()-14) + " passos)", startX, startY + (14 * lineHeight), 16, GRAY);
            }

            if (parser.getRaizArvore() != null) {
		double escala = 1;
		int altura = alturaArvore(parser.getRaizArvore());
		if ( altura > 4 ) escala = .75; 
		if ( altura > 6 ) escala = .5; 
		if ( altura > 8 ) escala = .25; 
		if ( altura > 10 ) escala = .2; 

                drawText("Árvore:", 650, 100, 20, GRAY);
                desenharArvore(parser.getRaizArvore(), 800, 140, 140, escala);
            }
        }
    }
    
    private int desenharParte(TextoColorido tc, int x, int y) {
        drawText(tc.texto, x, y, 20, tc.cor);
        return x + measureText(tc.texto, 20);
    }
    private int desenharTextoPuro(String txt, int x, int y) {
        drawText(txt, x, y, 20, GRAY);
        return x + measureText(txt, 20);
    }

    private void desenharArvore(No no, double x, double y, double offset, double escala) {
        if (no == null) return;
	
	offset *= escala;
        double raio = 16 * escala;
        double distY = 45;
        double fatorReducao = 2;

        if (no.esquerda != null) {
            drawLine(x, y, x - offset, y + distY, GRAY);
            desenharArvore(no.esquerda, x - offset, y + distY, offset / fatorReducao, escala);
        }
        if (no.direita != null) {
            drawLine(x, y, x + offset, y + distY, GRAY);
            desenharArvore(no.direita, x + offset, y + distY, offset / fatorReducao, escala);
        }

        fillCircle(x, y, raio, no.cor);
        drawCircle(x, y, raio, GRAY);

        if (no.operador.isEmpty()) {
            int textW = measureText(no.valor, (int) (14 * escala));
            drawText(no.valor, x - textW / 2, y - 5, (int)(escala * 14), GRAY);
        } else {
            int opW = measureText(no.operador, (int) (10* escala));
            drawText(no.operador, x - opW / 2, y - 12, (int)(escala * 12), BLACK);

            int resW = measureText(no.valor, (int) (12 * escala));
            drawText(no.valor, x - resW / 2, y + 2, (int)(escala * 12), BLACK);
        }
    }

    private int alturaArvore(No no) {
	if ( no == null ) return -1;
	int esquerda = alturaArvore(no.esquerda);
	int direita = alturaArvore(no.direita);

	if ( esquerda > direita) {
		return esquerda + 1;
	} else {
		return direita + 1;
	}
    }
    
    public static void main(String[] args) {
        new Window();
    }
}
