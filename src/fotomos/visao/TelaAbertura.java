package fotomos.visao;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JWindow;
import javax.swing.Timer;

/**
 * Tela de abertura exibida por alguns segundos antes da janela principal.
 * Um clique fecha a tela antes do tempo.
 *
 * <p>Diferente da versão original, que parava a aplicação por 10 segundos, a
 * espera usa um {@link Timer} e não trava a interface.
 *
 * @author Luiz Eduardo da Silva
 */
public final class TelaAbertura extends JWindow {

  private static final long serialVersionUID = 1L;
  private static final Logger LOG = Logger.getLogger(TelaAbertura.class.getName());

  private final transient Runnable aoFechar;
  /** Fecha a tela depois do tempo de exibição. */
  private final Timer temporizador;
  /** Se a tela já foi fechada (evita executar a ação duas vezes). */
  private boolean fechada;

  private TelaAbertura(BufferedImage imagem, int milissegundos, Runnable aoFechar) {
    this.aoFechar = aoFechar;
    add(new JLabel(new ImageIcon(imagem)));
    pack();
    setLocationRelativeTo(null);
    temporizador = new Timer(milissegundos, e -> fechar());
    temporizador.setRepeats(false);
    addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        fechar();
      }
    });
  }

  /**
   * Exibe a tela de abertura e, quando ela fechar, executa a ação dada. Se a
   * imagem não puder ser lida, a ação é executada imediatamente.
   *
   * @param arquivo       imagem da tela de abertura
   * @param milissegundos tempo de exibição
   * @param aoFechar      ação executada depois que a tela fecha
   */
  public static void exibir(File arquivo, int milissegundos, Runnable aoFechar) {
    BufferedImage imagem = null;
    try {
      imagem = ImageIO.read(arquivo);
    } catch (IOException e) {
      LOG.log(Level.WARNING, "Não foi possível ler a tela de abertura " + arquivo, e);
    }
    if (imagem == null) {
      aoFechar.run();
      return;
    }
    TelaAbertura tela = new TelaAbertura(imagem, milissegundos, aoFechar);
    tela.setVisible(true);
    tela.toFront();
    tela.temporizador.start();
  }

  private void fechar() {
    if (fechada) {
      return;
    }
    fechada = true;
    temporizador.stop();
    dispose();
    aoFechar.run();
  }
}
