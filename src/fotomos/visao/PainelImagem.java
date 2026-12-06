package fotomos.visao;

import fotomos.dominio.ImagemRGB;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import javax.swing.JPanel;

/**
 * Painel que exibe uma imagem de resultado no tamanho original, ou uma
 * mensagem enquanto não houver imagem. Feito para ficar dentro de um
 * {@link javax.swing.JScrollPane}.
 *
 * @author Luiz Eduardo da Silva
 */
public final class PainelImagem extends JPanel {

  private static final long serialVersionUID = 1L;

  /** Texto exibido enquanto não houver imagem. */
  private final String mensagemVazio;
  private transient ImagemRGB imagem;

  /**
   * Cria o painel sem imagem.
   *
   * @param mensagemVazio texto exibido enquanto não houver imagem
   */
  public PainelImagem(String mensagemVazio) {
    this.mensagemVazio = mensagemVazio;
    setBackground(Color.WHITE);
  }

  /**
   * Troca a imagem exibida.
   *
   * @param imagem nova imagem, ou {@code null} para mostrar a mensagem
   */
  public void setImagem(ImagemRGB imagem) {
    this.imagem = imagem;
    revalidate();
    repaint();
  }

  @Override
  public Dimension getPreferredSize() {
    if (imagem == null) {
      return new Dimension(320, 240);
    }
    return new Dimension(imagem.getLargura(), imagem.getAltura());
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    if (imagem != null) {
      g.drawImage(imagem.comoBufferedImage(), 0, 0, null);
    } else {
      g.setColor(Color.GRAY);
      FontMetrics fm = g.getFontMetrics();
      int x = (getWidth() - fm.stringWidth(mensagemVazio)) / 2;
      int y = (getHeight() + fm.getAscent()) / 2;
      g.drawString(mensagemVazio, Math.max(x, 4), y);
    }
  }
}
