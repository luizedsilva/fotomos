package fotomos.visao;

import fotomos.modelo.ModeloMosaico;
import fotomos.processamento.AvaliacaoCostura;
import fotomos.processamento.MedidaCorrelacao;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

/**
 * Janela principal da aplicação (a <em>View</em> do padrão MVC).
 *
 * <p>Reúne num único formulário, em abas, a área de posicionamento das
 * imagens, a imagem de correlação e o mosaico, que na versão original eram
 * três janelas separadas. Em cima fica a barra de ferramentas, com o botão
 * <em>Fotomosaic</em>, que executa todo o processo, e as caixas que mostram
 * ou escondem a linha de costura e a grade. Embaixo fica a
 * {@link BarraStatus}, com o resumo das configurações do menu
 * <em>Settings</em>.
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
      new PainelImagem("Click Fotomosaic to compute the correlation image");
  /** Painel do mosaico. */
  private final PainelImagem painelMosaico =
      new PainelImagem("Click Fotomosaic to build the mosaic");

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
   * Monta a barra de menus e a barra de ferramentas com as ações do
   * controlador.
   *
   * @param acoes ações oferecidas pelo controlador
   */
  public void instalarAcoes(AcoesMosaico acoes) {
    setJMenuBar(criarMenus(acoes));
    add(criarBarraFerramentas(acoes), BorderLayout.NORTH);
  }

  private JMenuBar criarMenus(AcoesMosaico acoes) {
    JMenu imagem = new JMenu("Image");
    imagem.add(acoes.carregarImagem(1));
    imagem.add(acoes.carregarImagem(2));
    imagem.addSeparator();
    imagem.add(acoes.executarFotomosaico());
    imagem.addSeparator();
    JMenu salvar = new JMenu("Save");
    salvar.add(acoes.salvarCorrelacao());
    salvar.add(acoes.salvarMosaico());
    imagem.add(salvar);
    imagem.addSeparator();
    imagem.add(acoes.sair());

    JMenu configuracoes = new JMenu("Settings");
    JMenu medidas = new JMenu("Correlation Measure");
    ButtonGroup grupoMedidas = new ButtonGroup();
    for (MedidaCorrelacao m : MedidaCorrelacao.values()) {
      medidas.add(opcao(acoes.selecionarMedida(m), grupoMedidas));
    }
    JMenu avaliacoes = new JMenu("Recursive Reconstruction Evaluation");
    ButtonGroup grupoAvaliacoes = new ButtonGroup();
    for (AvaliacaoCostura a : AvaliacaoCostura.values()) {
      avaliacoes.add(opcao(acoes.selecionarAvaliacao(a), grupoAvaliacoes));
    }
    configuracoes.add(medidas);
    configuracoes.add(avaliacoes);
    configuracoes.add(acoes.definirJanela());

    JMenuBar barra = new JMenuBar();
    barra.add(imagem);
    barra.add(configuracoes);
    return barra;
  }

  private static JRadioButtonMenuItem opcao(Action acao, ButtonGroup grupo) {
    JRadioButtonMenuItem item = new JRadioButtonMenuItem(acao);
    grupo.add(item);
    return item;
  }

  private JToolBar criarBarraFerramentas(AcoesMosaico acoes) {
    JToolBar barra = new JToolBar();
    barra.setFloatable(false);
    barra.add(acoes.carregarImagem(1));
    barra.add(acoes.carregarImagem(2));
    barra.addSeparator();
    JButton fotomosaico = barra.add(acoes.executarFotomosaico());
    fotomosaico.setFont(fotomosaico.getFont().deriveFont(Font.BOLD));
    fotomosaico.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createRaisedBevelBorder(),
        BorderFactory.createEmptyBorder(4, 16, 4, 16)));
    barra.addSeparator();
    barra.add(caixaSelecao(acoes.mostrarCostura()));
    barra.add(caixaSelecao(acoes.mostrarGrade()));
    return barra;
  }

  private static JCheckBox caixaSelecao(Action acao) {
    JCheckBox caixa = new JCheckBox(acao);
    caixa.setFocusable(false);
    return caixa;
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
