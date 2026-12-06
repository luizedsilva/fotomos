package fotomos.visao;

import fotomos.dominio.ImagemRGB;
import fotomos.modelo.ModeloMosaico;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * Área onde as duas imagens são exibidas e posicionadas uma sobre a outra.
 *
 * <p>As imagens podem ser arrastadas com o mouse. Pelo teclado, as setas
 * movem a imagem 2 um pixel por vez, e {@code Page Up}, {@code Page Down},
 * {@code Home} e {@code End} movem a imagem 1. A imagem 1 é desenhada por
 * cima da imagem 2.
 *
 * @author Luiz Eduardo da Silva
 */
public final class PainelPosicionamento extends JPanel {

  private static final long serialVersionUID = 1L;

  /** Distância entre as linhas da grade, em pixels. */
  private static final int ESPACO_GRADE = 20;
  private static final Dimension TAMANHO_MINIMO = new Dimension(640, 480);

  private final transient ModeloMosaico modelo;
  /** Imagem sendo arrastada (1 ou 2), ou 0 se nenhuma. */
  private int imagemArrastada;
  /** Distância horizontal entre o mouse e o canto da imagem arrastada. */
  private int deltaX;
  /** Distância vertical entre o mouse e o canto da imagem arrastada. */
  private int deltaY;

  /**
   * Cria a área de posicionamento.
   *
   * @param modelo modelo da aplicação
   */
  public PainelPosicionamento(ModeloMosaico modelo) {
    this.modelo = modelo;
    setBackground(Color.WHITE);
    setFocusable(true);

    MouseAdapter mouse = new ArrastaImagem();
    addMouseListener(mouse);
    addMouseMotionListener(mouse);
    configurarTeclado();

    modelo.addPropertyChangeListener(this::modeloAlterado);
  }

  private void modeloAlterado(PropertyChangeEvent e) {
    switch (e.getPropertyName()) {
      case ModeloMosaico.PROP_IMAGENS, ModeloMosaico.PROP_POSICOES -> {
        revalidate();
        repaint();
      }
      case ModeloMosaico.PROP_OPCOES -> repaint();
      default -> {
        // outras propriedades não afetam esta área
      }
    }
  }

  @Override
  public Dimension getPreferredSize() {
    int w = TAMANHO_MINIMO.width;
    int h = TAMANHO_MINIMO.height;
    for (int n = 1; n <= 2; n++) {
      ImagemRGB img = modelo.getImagem(n);
      if (img != null) {
        Point p = modelo.getPosicao(n);
        w = Math.max(w, p.x + img.getLargura() + ESPACO_GRADE);
        h = Math.max(h, p.y + img.getAltura() + ESPACO_GRADE);
      }
    }
    return new Dimension(w, h);
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    desenharImagem(g, 2);
    desenharImagem(g, 1);
    if (modelo.isMostrarGrade()) {
      g.setColor(Color.BLACK);
      for (int y = 0; y <= getHeight(); y += ESPACO_GRADE) {
        g.drawLine(0, y, getWidth(), y);
      }
      for (int x = 0; x <= getWidth(); x += ESPACO_GRADE) {
        g.drawLine(x, 0, x, getHeight());
      }
    }
  }

  private void desenharImagem(Graphics g, int numero) {
    ImagemRGB img = modelo.getImagem(numero);
    if (img != null) {
      Point p = modelo.getPosicao(numero);
      g.drawImage(img.comoBufferedImage(), p.x, p.y, null);
    }
  }

  /** Imagem sob o ponto (a imagem 1 tem preferência), ou 0 se nenhuma. */
  private int imagemEm(int x, int y) {
    for (int n = 1; n <= 2; n++) {
      ImagemRGB img = modelo.getImagem(n);
      if (img != null) {
        Point p = modelo.getPosicao(n);
        if (x >= p.x && y >= p.y && x < p.x + img.getLargura() && y < p.y + img.getAltura()) {
          return n;
        }
      }
    }
    return 0;
  }

  private void configurarTeclado() {
    InputMap entrada = getInputMap(JComponent.WHEN_FOCUSED);
    ActionMap acoes = getActionMap();
    associarTecla(entrada, acoes, KeyEvent.VK_UP, 2, 0, -1);
    associarTecla(entrada, acoes, KeyEvent.VK_DOWN, 2, 0, 1);
    associarTecla(entrada, acoes, KeyEvent.VK_LEFT, 2, -1, 0);
    associarTecla(entrada, acoes, KeyEvent.VK_RIGHT, 2, 1, 0);
    associarTecla(entrada, acoes, KeyEvent.VK_PAGE_UP, 1, 0, -1);
    associarTecla(entrada, acoes, KeyEvent.VK_PAGE_DOWN, 1, 0, 1);
    associarTecla(entrada, acoes, KeyEvent.VK_HOME, 1, -1, 0);
    associarTecla(entrada, acoes, KeyEvent.VK_END, 1, 1, 0);
  }

  private void associarTecla(InputMap entrada, ActionMap acoes, int tecla,
      int numero, int dx, int dy) {
    String nome = "mover-" + numero + "-" + dx + "-" + dy;
    entrada.put(KeyStroke.getKeyStroke(tecla, 0), nome);
    acoes.put(nome, new AbstractAction() {
      private static final long serialVersionUID = 1L;

      @Override
      public void actionPerformed(ActionEvent e) {
        Point p = modelo.getPosicao(numero);
        modelo.setPosicao(numero, p.x + dx, p.y + dy);
      }
    });
  }

  /** Arrasta a imagem sob o mouse. */
  private final class ArrastaImagem extends MouseAdapter {

    @Override
    public void mousePressed(MouseEvent e) {
      requestFocusInWindow();
      imagemArrastada = imagemEm(e.getX(), e.getY());
      if (imagemArrastada != 0) {
        Point p = modelo.getPosicao(imagemArrastada);
        deltaX = e.getX() - p.x;
        deltaY = e.getY() - p.y;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
      }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
      if (imagemArrastada != 0) {
        modelo.setPosicao(imagemArrastada, e.getX() - deltaX, e.getY() - deltaY);
      }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
      imagemArrastada = 0;
      setCursor(Cursor.getDefaultCursor());
    }
  }
}
