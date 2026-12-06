package fotomos;

import fotomos.controle.ControladorMosaico;
import fotomos.modelo.ModeloMosaico;
import fotomos.visao.JanelaPrincipal;
import fotomos.visao.TelaAbertura;
import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Fotomosaico de imagens multiespectrais usando morfologia matemática.
 *
 * <p>Ponto de entrada da aplicação: cria o modelo, a janela e o controlador
 * (MVC), exibe a tela de abertura e depois a janela principal.
 *
 * <p>Deve ser executado a partir da raiz do projeto, onde fica a pasta
 * {@code Imagens}.
 *
 * <h2>Referência</h2>
 *
 * <p>SILVA, Luiz Eduardo da. <b>Algoritmo de fotomosaico para imagens
 * coloridas por morfologia matemática</b>. 1999. Dissertação (Mestrado em
 * Ciência da Computação) &ndash; Universidade Estadual de Campinas, Campinas,
 * 1999. Orientador: Neucimar Jerônimo Leite. Disponível em:
 * <a href="https://repositorio.unicamp.br/acervo/detalhe/175656">https://repositorio.unicamp.br/acervo/detalhe/175656</a>.
 *
 * @author Luiz Eduardo da Silva
 * @version 2.0 (versão original 1.00, 15 de setembro de 1997)
 */
public final class Fotomos {

  private static final File TELA_ABERTURA = new File("Imagens", "abertura.gif");
  private static final int TEMPO_ABERTURA_MS = 3000;

  private Fotomos() {
    // classe apenas com o método main
  }

  /**
   * Inicia a aplicação.
   *
   * @param args argumentos da linha de comando (não usados)
   */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
      } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
        Logger.getLogger(Fotomos.class.getName())
            .log(Level.WARNING, "Look and feel do sistema indisponível", e);
      }
      ModeloMosaico modelo = new ModeloMosaico();
      JanelaPrincipal janela = new JanelaPrincipal(modelo);
      janela.instalarAcoes(new ControladorMosaico(modelo, janela));
      TelaAbertura.exibir(TELA_ABERTURA, TEMPO_ABERTURA_MS, () -> janela.setVisible(true));
    });
  }
}
