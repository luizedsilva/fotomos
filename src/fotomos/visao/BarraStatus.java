package fotomos.visao;

import fotomos.dominio.ImagemRGB;
import fotomos.modelo.ModeloMosaico;
import java.awt.BorderLayout;
import java.awt.Point;
import java.beans.PropertyChangeEvent;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;

/**
 * Barra de status: nome e posição de cada imagem, resumo das configurações
 * (medida de correlação, avaliação da costura e janela) e, durante o
 * processamento, a tarefa em andamento com uma barra de progresso
 * indeterminada.
 *
 * @author Luiz Eduardo da Silva
 */
public final class BarraStatus extends JPanel {

  private static final long serialVersionUID = 1L;

  private final transient ModeloMosaico modelo;
  /** Nome e posição das imagens. */
  private final JLabel imagens = new JLabel();
  /** Medida de correlação, avaliação da costura e tamanho da janela. */
  private final JLabel configuracao = new JLabel();
  /** Descrição da tarefa em andamento. */
  private final JLabel tarefa = new JLabel();
  /** Progresso indeterminado, visível durante uma tarefa. */
  private final JProgressBar progresso = new JProgressBar();

  /**
   * Cria a barra de status.
   *
   * @param modelo modelo da aplicação
   */
  public BarraStatus(ModeloMosaico modelo) {
    super(new BorderLayout(8, 0));
    this.modelo = modelo;
    setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

    JPanel direita = new JPanel(new BorderLayout(6, 0));
    direita.setOpaque(false);
    direita.add(tarefa, BorderLayout.CENTER);
    direita.add(progresso, BorderLayout.EAST);
    progresso.setIndeterminate(true);
    progresso.setVisible(false);

    configuracao.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(0, 1, 0, 1, getForeground().brighter()),
        BorderFactory.createEmptyBorder(0, 8, 0, 8)));

    add(imagens, BorderLayout.WEST);
    add(configuracao, BorderLayout.CENTER);
    add(direita, BorderLayout.EAST);

    modelo.addPropertyChangeListener(this::modeloAlterado);
    atualizarImagens();
    atualizarConfiguracao();
  }

  private void modeloAlterado(PropertyChangeEvent e) {
    switch (e.getPropertyName()) {
      case ModeloMosaico.PROP_IMAGENS, ModeloMosaico.PROP_POSICOES -> atualizarImagens();
      case ModeloMosaico.PROP_OPCOES -> atualizarConfiguracao();
      case ModeloMosaico.PROP_TAREFA -> {
        String descricao = modelo.getTarefaEmAndamento();
        tarefa.setText(descricao == null ? "" : descricao);
        progresso.setVisible(descricao != null);
      }
      default -> {
        // outras propriedades não aparecem na barra
      }
    }
  }

  private void atualizarImagens() {
    imagens.setText(descrever(1) + "      " + descrever(2));
  }

  private void atualizarConfiguracao() {
    configuracao.setText("<html>Measure: <b>" + modelo.getMedidaCorrelacao().getNomeCurto()
        + "</b> &nbsp; Evaluation: <b>" + modelo.getAvaliacaoCostura().getNomeCurto()
        + "</b> &nbsp; Window: <b>" + modelo.getTamanhoJanela() + "</b></html>");
    configuracao.setToolTipText("<html>" + modelo.getMedidaCorrelacao().getRotulo()
        + "<br>" + modelo.getAvaliacaoCostura().getRotulo()
        + "<br>Change in the Settings menu</html>");
  }

  private String descrever(int numero) {
    ImagemRGB img = modelo.getImagem(numero);
    Point p = modelo.getPosicao(numero);
    String nome = img == null ? "no image" : img.getNome();
    return "Image " + numero + ": " + nome + " (" + p.x + "," + p.y + ")";
  }
}
