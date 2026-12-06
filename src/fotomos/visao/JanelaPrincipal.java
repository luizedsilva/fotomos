package fotomos.visao;

import fotomos.modelo.ModeloMosaico;
import fotomos.processamento.AvaliacaoCostura;
import fotomos.processamento.MedidaCorrelacao;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.beans.PropertyChangeEvent;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;

/**
 * Janela principal da aplicação (a <em>View</em> do padrão MVC).
 *
 * <p>Reúne num único formulário, em abas, a área de posicionamento das
 * imagens, a imagem de correlação e o mosaico, que na versão original eram
 * três janelas separadas. Embaixo fica a {@link BarraStatus}.
 *
 * @author Luiz Eduardo da Silva
 */
public final class JanelaPrincipal extends JFrame {

  private static final long serialVersionUID = 1L;

  /** Abas da janela principal. */
  public enum Aba {
    /** Área de posicionamento das imagens. */
    IMAGENS,
    /** Imagem de correlação e linhas de costura. */
    CORRELACAO,
    /** Mosaico montado. */
    MOSAICO
  }

  private final transient ModeloMosaico modelo;
  /** Abas de posicionamento, correlação e mosaico. */
  private final JTabbedPane abas = new JTabbedPane();
  /** Área de posicionamento das imagens. */
  private final PainelPosicionamento painelPosicionamento;
  /** Painel da imagem de correlação. */
  private final PainelImagem painelCorrelacao =
      new PainelImagem("Use Transformations → Correlation Image");
  /** Painel do mosaico. */
  private final PainelImagem painelMosaico =
      new PainelImagem("Use Transformations → Mosaicking");

  /**
   * Cria a janela principal, ainda sem menus e invisível.
   *
   * @param modelo modelo da aplicação
   */
  public JanelaPrincipal(ModeloMosaico modelo) {
    super("Fotomosaic");
    this.modelo = modelo;
    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

    painelPosicionamento = new PainelPosicionamento(modelo);
    abas.addTab("Images", new JScrollPane(painelPosicionamento));
    abas.addTab("Correlation Image", new JScrollPane(painelCorrelacao));
    abas.addTab("Mosaic", new JScrollPane(painelMosaico));
    abas.addChangeListener(e -> {
      if (abas.getSelectedIndex() == Aba.IMAGENS.ordinal()) {
        painelPosicionamento.requestFocusInWindow();
      }
    });

    add(abas, BorderLayout.CENTER);
    add(new BarraStatus(modelo), BorderLayout.SOUTH);

    modelo.addPropertyChangeListener(this::modeloAlterado);
    setSize(new Dimension(900, 700));
    setLocationRelativeTo(null);
  }

  /**
   * Monta a barra de menus com as ações do controlador.
   *
   * @param acoes ações oferecidas pelo controlador
   */
  public void instalarMenus(AcoesMosaico acoes) {
    JMenu imagem = new JMenu("Image");
    imagem.add(acoes.carregarImagem(1));
    imagem.add(acoes.carregarImagem(2));
    JMenu salvar = new JMenu("Save");
    salvar.add(acoes.salvarCorrelacao());
    salvar.add(acoes.salvarMosaico());
    imagem.add(salvar);
    imagem.addSeparator();
    imagem.add(acoes.sair());

    JMenu transformacoes = new JMenu("Transformations");
    JMenu correlacao = new JMenu("Correlation Image");
    for (MedidaCorrelacao m : MedidaCorrelacao.values()) {
      correlacao.add(acoes.calcularCorrelacao(m));
    }
    JMenu recursiva = new JMenu("Recursive Reconstruction");
    for (AvaliacaoCostura a : AvaliacaoCostura.values()) {
      recursiva.add(acoes.reconstruir(a));
    }
    transformacoes.add(correlacao);
    transformacoes.add(recursiva);
    transformacoes.add(acoes.montarMosaico());

    JMenu opcoes = new JMenu("Options");
    opcoes.add(new JCheckBoxMenuItem(acoes.mostrarGrade()));
    opcoes.add(new JCheckBoxMenuItem(acoes.mostrarCostura()));
    opcoes.add(acoes.definirJanela());

    JMenuBar barra = new JMenuBar();
    barra.add(imagem);
    barra.add(transformacoes);
    barra.add(opcoes);
    setJMenuBar(barra);
  }

  /**
   * Seleciona uma aba.
   *
   * @param aba aba a exibir
   */
  public void mostrarAba(Aba aba) {
    abas.setSelectedIndex(aba.ordinal());
  }

  private void modeloAlterado(PropertyChangeEvent e) {
    switch (e.getPropertyName()) {
      case ModeloMosaico.PROP_CORRELACAO ->
          painelCorrelacao.setImagem(modelo.getImagemCorrelacaoExibida());
      case ModeloMosaico.PROP_MOSAICO -> painelMosaico.setImagem(modelo.getMosaico());
      case ModeloMosaico.PROP_TAREFA -> setCursor(modelo.isOcupado()
          ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
          : Cursor.getDefaultCursor());
      default -> {
        // outras propriedades são tratadas pelos painéis
      }
    }
  }
}
