package fotomos.controle;

import fotomos.dominio.ImagemRGB;
import fotomos.io.GravadorImagem;
import fotomos.modelo.ModeloMosaico;
import fotomos.processamento.AvaliacaoCostura;
import fotomos.processamento.CalculadoraCorrelacao;
import fotomos.processamento.ImagemCorrelacao;
import fotomos.processamento.MedidaCorrelacao;
import fotomos.processamento.MontadorMosaico;
import fotomos.processamento.ReconstrucaoRecursiva;
import fotomos.visao.AcoesMosaico;
import fotomos.visao.JanelaPrincipal;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Controlador da aplicação (o <em>Controller</em> do padrão MVC).
 *
 * <p>Cria as ações dos menus (padrão <em>Command</em>), executa o
 * processamento em segundo plano com {@link SwingWorker} e grava os
 * resultados no {@link ModeloMosaico}. Também observa o modelo para habilitar
 * ou desabilitar cada ação conforme o estado: por exemplo, a reconstrução só
 * fica disponível depois que a correlação foi calculada.
 *
 * @author Luiz Eduardo da Silva
 */
public final class ControladorMosaico implements AcoesMosaico {

  private static final Logger LOG = Logger.getLogger(ControladorMosaico.class.getName());
  private static final File PASTA_IMAGENS = new File("Imagens");
  private static final int JANELA_MAXIMA = 99;

  private final ModeloMosaico modelo;
  private final JanelaPrincipal janela;
  private final GravadorImagem gravador = new GravadorImagem();

  private final Action carregarImagem1;
  private final Action carregarImagem2;
  private final Action salvarCorrelacao;
  private final Action salvarMosaico;
  private final Action sair;
  private final Map<MedidaCorrelacao, Action> correlacoes = new EnumMap<>(MedidaCorrelacao.class);
  private final Map<AvaliacaoCostura, Action> reconstrucoes = new EnumMap<>(AvaliacaoCostura.class);
  private final Action montarMosaico;
  private final Action mostrarGrade;
  private final Action mostrarCostura;
  private final Action definirJanela;

  private File ultimaPasta = PASTA_IMAGENS.isDirectory() ? PASTA_IMAGENS : new File(".");

  /**
   * Cria o controlador e suas ações.
   *
   * @param modelo modelo da aplicação
   * @param janela janela principal, usada como dona dos diálogos
   */
  public ControladorMosaico(ModeloMosaico modelo, JanelaPrincipal janela) {
    this.modelo = modelo;
    this.janela = janela;

    carregarImagem1 = acao("Load Image 1", e -> carregar(1));
    carregarImagem2 = acao("Load Image 2", e -> carregar(2));
    salvarCorrelacao = acao("Correlation Image...",
        e -> salvar(modelo.getImagemCorrelacaoExibida(), "correlacao.ppm"));
    salvarMosaico = acao("Mosaic Image...", e -> salvar(modelo.getMosaico(), "mosaic.ppm"));
    sair = acao("Exit", e -> {
      janela.dispose();
      System.exit(0);
    });
    for (MedidaCorrelacao m : MedidaCorrelacao.values()) {
      correlacoes.put(m, acao(m.getRotulo(), e -> executarCorrelacao(m)));
    }
    for (AvaliacaoCostura a : AvaliacaoCostura.values()) {
      reconstrucoes.put(a, acao(a.getRotulo(), e -> executarReconstrucao(a)));
    }
    montarMosaico = acao("Mosaicking", e -> executarMontagem());
    mostrarGrade = alternancia("Show Grid", modelo.isMostrarGrade(), modelo::setMostrarGrade);
    mostrarCostura = alternancia("Show Seam", modelo.isMostrarCostura(), modelo::setMostrarCostura);
    definirJanela = acao("Set Window Correlation...", e -> perguntarTamanhoJanela());

    modelo.addPropertyChangeListener(e -> atualizarHabilitacao());
    atualizarHabilitacao();
  }

  // ---- AcoesMosaico ----

  @Override
  public Action carregarImagem(int numero) {
    return numero == 1 ? carregarImagem1 : carregarImagem2;
  }

  @Override
  public Action salvarCorrelacao() {
    return salvarCorrelacao;
  }

  @Override
  public Action salvarMosaico() {
    return salvarMosaico;
  }

  @Override
  public Action sair() {
    return sair;
  }

  @Override
  public Action calcularCorrelacao(MedidaCorrelacao medida) {
    return correlacoes.get(medida);
  }

  @Override
  public Action reconstruir(AvaliacaoCostura avaliacao) {
    return reconstrucoes.get(avaliacao);
  }

  @Override
  public Action montarMosaico() {
    return montarMosaico;
  }

  @Override
  public Action mostrarGrade() {
    return mostrarGrade;
  }

  @Override
  public Action mostrarCostura() {
    return mostrarCostura;
  }

  @Override
  public Action definirJanela() {
    return definirJanela;
  }

  // ---- comandos ----

  private void carregar(int numero) {
    JFileChooser seletor = new JFileChooser(ultimaPasta);
    seletor.setDialogTitle("Load Image " + numero);
    seletor.setFileFilter(new FileNameExtensionFilter(
        "Images (gif, jpg, png, bmp)", "gif", "jpg", "jpeg", "png", "bmp"));
    if (seletor.showOpenDialog(janela) != JFileChooser.APPROVE_OPTION) {
      return;
    }
    File arquivo = seletor.getSelectedFile();
    ultimaPasta = arquivo.getParentFile();
    try {
      modelo.setImagem(numero, ImagemRGB.carregar(arquivo));
      janela.mostrarAba(JanelaPrincipal.Aba.IMAGENS);
    } catch (IOException ex) {
      erro("Could not load " + arquivo.getName(), ex);
    }
  }

  private void salvar(ImagemRGB imagem, String nomeSugerido) {
    if (imagem == null) {
      return;
    }
    JFileChooser seletor = new JFileChooser(new File("."));
    seletor.setSelectedFile(new File(nomeSugerido));
    seletor.addChoosableFileFilter(new FileNameExtensionFilter("PPM (P3)", "ppm"));
    seletor.addChoosableFileFilter(new FileNameExtensionFilter("PNG", "png"));
    if (seletor.showSaveDialog(janela) != JFileChooser.APPROVE_OPTION) {
      return;
    }
    File arquivo = seletor.getSelectedFile();
    if (arquivo.exists() && JOptionPane.showConfirmDialog(janela,
        arquivo.getName() + " already exists. Overwrite?", "Save",
        JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
      return;
    }
    try {
      gravador.gravar(imagem, arquivo);
      LOG.info(() -> "Imagem gravada em " + arquivo.getAbsolutePath());
    } catch (IOException ex) {
      erro("Could not save " + arquivo.getName(), ex);
    }
  }

  private void executarCorrelacao(MedidaCorrelacao medida) {
    ImagemRGB img1 = modelo.getImagem(1);
    ImagemRGB img2 = modelo.getImagem(2);
    Point pos1 = modelo.getPosicao(1);
    Point pos2 = modelo.getPosicao(2);
    CalculadoraCorrelacao calculadora =
        new CalculadoraCorrelacao(medida, modelo.getTamanhoJanela());

    executarEmSegundoPlano("Computing correlation image...",
        () -> calculadora.calcular(img1, pos1, img2, pos2),
        (Optional<ImagemCorrelacao> resultado) -> {
          if (resultado.isEmpty()) {
            JOptionPane.showMessageDialog(janela,
                "The image borders do not cross. Move the images so that they overlap.",
                "No intersection", JOptionPane.WARNING_MESSAGE);
            return;
          }
          modelo.setCorrelacao(resultado.get());
          janela.mostrarAba(JanelaPrincipal.Aba.CORRELACAO);
        });
  }

  private void executarReconstrucao(AvaliacaoCostura avaliacao) {
    ImagemCorrelacao correlacao = modelo.getCorrelacao();
    executarEmSegundoPlano("Recursive reconstruction...",
        () -> {
          ReconstrucaoRecursiva r = new ReconstrucaoRecursiva(correlacao);
          r.executar(avaliacao);
          return r;
        },
        r -> {
          modelo.setReconstrucao(r);
          janela.mostrarAba(JanelaPrincipal.Aba.CORRELACAO);
          if (r.getMelhorLinha() == null) {
            JOptionPane.showMessageDialog(janela,
                "No seam line was found.", "Recursive Reconstruction",
                JOptionPane.WARNING_MESSAGE);
          }
        });
  }

  private void executarMontagem() {
    ReconstrucaoRecursiva reconstrucao = modelo.getReconstrucao();
    boolean costura = modelo.isMostrarCostura();
    executarEmSegundoPlano("Mosaicking...",
        () -> new MontadorMosaico().montar(reconstrucao.getCorrelacao(),
            reconstrucao.marcacaoParaMosaico(costura), costura),
        mosaico -> {
          modelo.setMosaico(mosaico);
          janela.mostrarAba(JanelaPrincipal.Aba.MOSAICO);
        });
  }

  private void perguntarTamanhoJanela() {
    JSpinner campo = new JSpinner(
        new SpinnerNumberModel(modelo.getTamanhoJanela(), 1, JANELA_MAXIMA, 1));
    int resposta = JOptionPane.showConfirmDialog(janela,
        new Object[] {"Window Size:", campo}, "Set Window",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (resposta == JOptionPane.OK_OPTION) {
      modelo.setTamanhoJanela((Integer) campo.getValue());
      LOG.info(() -> "Tamanho da janela de correlação: " + modelo.getTamanhoJanela());
    }
  }

  // ---- infraestrutura ----

  /**
   * Executa uma tarefa fora da thread de eventos e entrega o resultado nela.
   * Enquanto a tarefa roda, o modelo fica ocupado e as ações de processamento
   * ficam desabilitadas.
   */
  private <T> void executarEmSegundoPlano(String descricao, Callable<T> tarefa,
      Consumer<T> aoConcluir) {
    modelo.setTarefaEmAndamento(descricao);
    new SwingWorker<T, Void>() {
      @Override
      protected T doInBackground() throws Exception {
        return tarefa.call();
      }

      @Override
      protected void done() {
        modelo.setTarefaEmAndamento(null);
        try {
          aoConcluir.accept(get());
        } catch (ExecutionException ex) {
          erro(descricao + " failed", ex.getCause());
        } catch (InterruptedException ex) {
          Thread.currentThread().interrupt();
        }
      }
    }.execute();
  }

  private void atualizarHabilitacao() {
    boolean livre = !modelo.isOcupado();
    carregarImagem1.setEnabled(livre);
    carregarImagem2.setEnabled(livre);
    salvarCorrelacao.setEnabled(modelo.getImagemCorrelacaoExibida() != null);
    salvarMosaico.setEnabled(modelo.getMosaico() != null);
    boolean podeCorrelacionar = livre && modelo.temAsDuasImagens();
    correlacoes.values().forEach(a -> a.setEnabled(podeCorrelacionar));
    boolean podeReconstruir = livre && modelo.getCorrelacao() != null;
    reconstrucoes.values().forEach(a -> a.setEnabled(podeReconstruir));
    montarMosaico.setEnabled(livre && modelo.temLinhaCostura());
    definirJanela.setEnabled(livre);
  }

  private void erro(String mensagem, Throwable causa) {
    LOG.log(Level.SEVERE, mensagem, causa);
    JOptionPane.showMessageDialog(janela, mensagem + ":\n" + causa.getMessage(),
        "Error", JOptionPane.ERROR_MESSAGE);
  }

  private static Action acao(String nome, Consumer<ActionEvent> comando) {
    return new AbstractAction(nome) {
      private static final long serialVersionUID = 1L;

      @Override
      public void actionPerformed(ActionEvent e) {
        comando.accept(e);
      }
    };
  }

  private static Action alternancia(String nome, boolean inicial, Consumer<Boolean> aoMudar) {
    Action a = new AbstractAction(nome) {
      private static final long serialVersionUID = 1L;

      @Override
      public void actionPerformed(ActionEvent e) {
        aoMudar.accept(Boolean.TRUE.equals(getValue(Action.SELECTED_KEY)));
      }
    };
    a.putValue(Action.SELECTED_KEY, inicial);
    return a;
  }
}
