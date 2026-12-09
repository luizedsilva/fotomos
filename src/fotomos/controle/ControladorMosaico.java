package fotomos.controle;

import fotomos.dominio.ImagemRGB;
import fotomos.io.GravadorImagem;
import fotomos.io.GravadorImagem.Formato;
import fotomos.modelo.ModeloMosaico;
import fotomos.processamento.AvaliacaoCostura;
import fotomos.processamento.ImagemCorrelacao;
import fotomos.processamento.MedidaCorrelacao;
import fotomos.processamento.ProcessoFotomosaico;
import fotomos.processamento.ProcessoFotomosaico.Resultado;
import fotomos.processamento.ReconstrucaoRecursiva;
import fotomos.visao.AcoesMosaico;
import fotomos.visao.JanelaPrincipal;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Controlador da aplicação (o <em>Controller</em> do padrão MVC).
 *
 * <p>Cria as ações dos menus e da barra de ferramentas (padrão
 * <em>Command</em>), executa o fotomosaico em segundo plano com
 * {@link SwingWorker} e grava os resultados no {@link ModeloMosaico}. Também
 * observa o modelo para habilitar ou desabilitar cada ação conforme o estado.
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
  private final Action executarFotomosaico;
  private final Map<MedidaCorrelacao, Action> medidas = new EnumMap<>(MedidaCorrelacao.class);
  private final Map<AvaliacaoCostura, Action> avaliacoes = new EnumMap<>(AvaliacaoCostura.class);
  private final Action definirJanela;
  private final Action mostrarCostura;
  private final Action mostrarGrade;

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

    carregarImagem1 = acao("Load Image 1...", e -> carregar(1));
    carregarImagem2 = acao("Load Image 2...", e -> carregar(2));
    salvarCorrelacao = acao("Correlation Image...",
        e -> salvar(modelo.getImagemCorrelacaoExibida(), "correlacao"));
    salvarMosaico = acao("Mosaic Image...", e -> salvar(modelo.getMosaico(), "mosaic"));
    sair = acao("Exit", e -> {
      janela.dispose();
      System.exit(0);
    });
    executarFotomosaico = acao("Fotomosaic", e -> iniciarFotomosaico());
    executarFotomosaico.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0));
    executarFotomosaico.putValue(Action.SHORT_DESCRIPTION,
        "Correlation, recursive reconstruction and mosaicking with the selected settings (F5)");

    for (MedidaCorrelacao m : MedidaCorrelacao.values()) {
      Action a = acao(m.getRotulo(), e -> modelo.setMedidaCorrelacao(m));
      a.putValue(Action.SELECTED_KEY, m == modelo.getMedidaCorrelacao());
      medidas.put(m, a);
    }
    for (AvaliacaoCostura av : AvaliacaoCostura.values()) {
      Action a = acao(av.getRotulo(), e -> modelo.setAvaliacaoCostura(av));
      a.putValue(Action.SELECTED_KEY, av == modelo.getAvaliacaoCostura());
      avaliacoes.put(av, a);
    }
    definirJanela = acao("Correlation Window Size...", e -> perguntarTamanhoJanela());
    mostrarCostura = alternancia("Show Seam", modelo.isMostrarCostura(), mostrar -> {
      modelo.setMostrarCostura(mostrar);
      remontarMosaico();
    });
    mostrarGrade = alternancia("Show Grid", modelo.isMostrarGrade(), modelo::setMostrarGrade);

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
  public Action executarFotomosaico() {
    return executarFotomosaico;
  }

  @Override
  public Action selecionarMedida(MedidaCorrelacao medida) {
    return medidas.get(medida);
  }

  @Override
  public Action selecionarAvaliacao(AvaliacaoCostura avaliacao) {
    return avaliacoes.get(avaliacao);
  }

  @Override
  public Action definirJanela() {
    return definirJanela;
  }

  @Override
  public Action mostrarCostura() {
    return mostrarCostura;
  }

  @Override
  public Action mostrarGrade() {
    return mostrarGrade;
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

  /**
   * Pergunta o nome e o formato (PNG ou PPM) e grava a imagem. O formato vem
   * da extensão digitada; sem extensão reconhecida, vem do filtro escolhido no
   * diálogo, e a extensão é acrescentada ao nome.
   */
  private void salvar(ImagemRGB imagem, String nomeBase) {
    if (imagem == null) {
      return;
    }
    JFileChooser seletor = new JFileChooser(new File("."));
    seletor.setAcceptAllFileFilterUsed(false);
    Map<FileFilter, Formato> filtros = new java.util.LinkedHashMap<>();
    for (Formato f : Formato.values()) {
      FileFilter filtro = new FileNameExtensionFilter(
          f.getDescricao() + " (*." + f.getExtensao() + ")", f.getExtensao());
      filtros.put(filtro, f);
      seletor.addChoosableFileFilter(filtro);
    }
    seletor.setFileFilter(filtros.keySet().iterator().next());
    seletor.setSelectedFile(new File(nomeBase + "." + Formato.PNG.getExtensao()));
    // Ao trocar o filtro, troca também a extensão do nome sugerido.
    seletor.addPropertyChangeListener(JFileChooser.FILE_FILTER_CHANGED_PROPERTY, e -> {
      Formato f = filtros.get(seletor.getFileFilter());
      if (f != null) {
        SwingUtilities.invokeLater(() ->
            seletor.setSelectedFile(new File(nomeBase + "." + f.getExtensao())));
      }
    });
    if (seletor.showSaveDialog(janela) != JFileChooser.APPROVE_OPTION) {
      return;
    }

    File escolhido = seletor.getSelectedFile();
    Formato formato = Formato.pelaExtensao(escolhido).orElse(null);
    if (formato == null) {
      formato = filtros.getOrDefault(seletor.getFileFilter(), Formato.PNG);
      escolhido = new File(escolhido.getPath() + "." + formato.getExtensao());
    }
    File arquivo = escolhido;
    if (arquivo.exists() && JOptionPane.showConfirmDialog(janela,
        arquivo.getName() + " already exists. Overwrite?", "Save",
        JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
      return;
    }
    try {
      gravador.gravar(imagem, arquivo, formato);
      LOG.info(() -> "Imagem gravada em " + arquivo.getAbsolutePath());
    } catch (IOException ex) {
      erro("Could not save " + arquivo.getName(), ex);
    }
  }

  /**
   * Executa o fotomosaico completo em segundo plano. Cada resultado aparece
   * na aba correspondente assim que fica pronto; no fim, a aba do mosaico é
   * selecionada.
   */
  private void iniciarFotomosaico() {
    ImagemRGB img1 = modelo.getImagem(1);
    ImagemRGB img2 = modelo.getImagem(2);
    Point pos1 = modelo.getPosicao(1);
    Point pos2 = modelo.getPosicao(2);
    ProcessoFotomosaico processo = new ProcessoFotomosaico(modelo.getConfiguracao());

    modelo.setCorrelacao(null);
    modelo.setMosaico(null);
    modelo.setTarefaEmAndamento("Starting...");

    // Os avisos do processo chegam na thread de trabalho e são repassados à
    // thread de eventos com invokeLater, na ordem em que acontecem.
    ProcessoFotomosaico.Observador observador = new ProcessoFotomosaico.Observador() {
      @Override
      public void etapaIniciada(String etapa) {
        SwingUtilities.invokeLater(() -> modelo.setTarefaEmAndamento(etapa));
      }

      @Override
      public void correlacaoCalculada(ImagemCorrelacao correlacao) {
        SwingUtilities.invokeLater(() -> {
          modelo.setCorrelacao(correlacao);
          janela.mostrarAba(JanelaPrincipal.Aba.CORRELACAO);
        });
      }

      @Override
      public void reconstrucaoConcluida(ReconstrucaoRecursiva reconstrucao) {
        SwingUtilities.invokeLater(() -> modelo.setReconstrucao(reconstrucao));
      }
    };

    new SwingWorker<Resultado, Void>() {
      @Override
      protected Resultado doInBackground() {
        return processo.executar(img1, pos1, img2, pos2, observador);
      }

      @Override
      protected void done() {
        modelo.setTarefaEmAndamento(null);
        try {
          concluirFotomosaico(get());
        } catch (ExecutionException ex) {
          erro("Fotomosaic failed", ex.getCause());
        } catch (InterruptedException ex) {
          Thread.currentThread().interrupt();
        }
      }
    }.execute();
  }

  private void concluirFotomosaico(Resultado resultado) {
    switch (resultado.situacao()) {
      case SEM_INTERSECAO -> {
        janela.mostrarAba(JanelaPrincipal.Aba.IMAGENS);
        JOptionPane.showMessageDialog(janela,
            "The image borders do not cross. Move the images so that they overlap.",
            "No intersection", JOptionPane.WARNING_MESSAGE);
      }
      case SEM_COSTURA -> {
        janela.mostrarAba(JanelaPrincipal.Aba.CORRELACAO);
        JOptionPane.showMessageDialog(janela,
            "No seam line was found. Try another evaluation or move the images.",
            "Fotomosaic", JOptionPane.WARNING_MESSAGE);
      }
      case CONCLUIDO -> {
        modelo.setMosaico(resultado.mosaico());
        janela.mostrarAba(JanelaPrincipal.Aba.MOSAICO);
      }
      default -> throw new IllegalStateException("Situação desconhecida: " + resultado.situacao());
    }
  }

  /**
   * Remonta o mosaico exibido com a opção atual de mostrar a costura. Usa a
   * correlação e a reconstrução já calculadas, então é rápido e roda na
   * própria thread de eventos.
   */
  private void remontarMosaico() {
    if (modelo.getMosaico() == null || !modelo.temLinhaCostura()) {
      return;
    }
    modelo.setMosaico(ProcessoFotomosaico.montarMosaico(modelo.getCorrelacao(),
        modelo.getReconstrucao(), modelo.isMostrarCostura()));
  }

  private void perguntarTamanhoJanela() {
    JSpinner campo = new JSpinner(
        new SpinnerNumberModel(modelo.getTamanhoJanela(), 1, JANELA_MAXIMA, 1));
    int resposta = JOptionPane.showConfirmDialog(janela,
        new Object[] {"Window Size:", campo}, "Correlation Window",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (resposta == JOptionPane.OK_OPTION) {
      modelo.setTamanhoJanela((Integer) campo.getValue());
      LOG.info(() -> "Tamanho da janela de correlação: " + modelo.getTamanhoJanela());
    }
  }

  // ---- infraestrutura ----

  private void atualizarHabilitacao() {
    boolean livre = !modelo.isOcupado();
    carregarImagem1.setEnabled(livre);
    carregarImagem2.setEnabled(livre);
    executarFotomosaico.setEnabled(livre && modelo.temAsDuasImagens());
    salvarCorrelacao.setEnabled(livre && modelo.getImagemCorrelacaoExibida() != null);
    salvarMosaico.setEnabled(livre && modelo.getMosaico() != null);
    medidas.values().forEach(a -> a.setEnabled(livre));
    avaliacoes.values().forEach(a -> a.setEnabled(livre));
    definirJanela.setEnabled(livre);
    mostrarCostura.setEnabled(livre);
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
