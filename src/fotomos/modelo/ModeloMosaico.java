package fotomos.modelo;

import fotomos.dominio.ImagemRGB;
import fotomos.processamento.AvaliacaoCostura;
import fotomos.processamento.ImagemCorrelacao;
import fotomos.processamento.MedidaCorrelacao;
import fotomos.processamento.ProcessoFotomosaico;
import fotomos.processamento.ReconstrucaoRecursiva;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Estado da aplicação: as duas imagens e suas posições, as opções e os
 * resultados de cada etapa do processamento.
 *
 * <p>É o <em>Model</em> do padrão MVC e o sujeito do padrão <em>Observer</em>:
 * cada alteração dispara um {@link java.beans.PropertyChangeEvent} com uma
 * das constantes {@code PROP_*} como nome. A visão e o controlador se
 * registram com {@link #addPropertyChangeListener(PropertyChangeListener)}.
 *
 * <p>Deve ser usado apenas na thread de eventos do Swing.
 *
 * @author Luiz Eduardo da Silva
 */
public final class ModeloMosaico {

  /** Uma das imagens foi carregada. */
  public static final String PROP_IMAGENS = "imagens";
  /** Uma das imagens mudou de posição. */
  public static final String PROP_POSICOES = "posicoes";
  /** Uma das configurações ou opções de exibição mudou. */
  public static final String PROP_OPCOES = "opcoes";
  /** A imagem de correlação exibida mudou. */
  public static final String PROP_CORRELACAO = "correlacao";
  /** O resultado da reconstrução recursiva mudou. */
  public static final String PROP_RECONSTRUCAO = "reconstrucao";
  /** O mosaico mudou. */
  public static final String PROP_MOSAICO = "mosaico";
  /** Uma tarefa em segundo plano começou ou terminou. */
  public static final String PROP_TAREFA = "tarefa";

  private final PropertyChangeSupport suporte = new PropertyChangeSupport(this);

  private final ImagemRGB[] imagens = new ImagemRGB[2];
  private final Point[] posicoes = {new Point(0, 0), new Point(50, 50)};
  private boolean mostrarGrade;
  private boolean mostrarCostura;
  private int tamanhoJanela = 1;
  private MedidaCorrelacao medidaCorrelacao = MedidaCorrelacao.TRIVIAL;
  private AvaliacaoCostura avaliacaoCostura = AvaliacaoCostura.MEDIA;
  private ImagemCorrelacao correlacao;
  private ReconstrucaoRecursiva reconstrucao;
  private ImagemRGB imagemCorrelacaoExibida;
  private ImagemRGB mosaico;
  private String tarefaEmAndamento;

  /** Cria um modelo sem imagens. */
  public ModeloMosaico() {
    // estado inicial definido nos campos
  }

  /**
   * Registra um observador das alterações do modelo.
   *
   * @param ouvinte observador a registrar
   */
  public void addPropertyChangeListener(PropertyChangeListener ouvinte) {
    suporte.addPropertyChangeListener(ouvinte);
  }

  /**
   * Remove um observador.
   *
   * @param ouvinte observador a remover
   */
  public void removePropertyChangeListener(PropertyChangeListener ouvinte) {
    suporte.removePropertyChangeListener(ouvinte);
  }

  // ---- imagens e posições ----

  /**
   * Imagem 1 ou 2.
   *
   * @param numero 1 ou 2
   * @return a imagem, ou {@code null} se ainda não foi carregada
   */
  public ImagemRGB getImagem(int numero) {
    return imagens[indice(numero)];
  }

  /**
   * Define a imagem 1 ou 2. Descarta a correlação e a reconstrução, que
   * dependiam da imagem anterior.
   *
   * @param numero 1 ou 2
   * @param imagem nova imagem
   */
  public void setImagem(int numero, ImagemRGB imagem) {
    imagens[indice(numero)] = imagem;
    suporte.firePropertyChange(PROP_IMAGENS, null, numero);
    setCorrelacao(null);
  }

  /**
   * Indica se as duas imagens foram carregadas.
   *
   * @return {@code true} se houver imagem 1 e imagem 2
   */
  public boolean temAsDuasImagens() {
    return imagens[0] != null && imagens[1] != null;
  }

  /**
   * Posição da imagem 1 ou 2 na área de posicionamento.
   *
   * @param numero 1 ou 2
   * @return uma cópia da posição (canto superior esquerdo)
   */
  public Point getPosicao(int numero) {
    return new Point(posicoes[indice(numero)]);
  }

  /**
   * Move a imagem 1 ou 2.
   *
   * @param numero 1 ou 2
   * @param x      nova coluna do canto superior esquerdo
   * @param y      nova linha do canto superior esquerdo
   */
  public void setPosicao(int numero, int x, int y) {
    Point p = posicoes[indice(numero)];
    if (p.x != x || p.y != y) {
      p.setLocation(x, y);
      suporte.firePropertyChange(PROP_POSICOES, null, numero);
    }
  }

  // ---- opções ----

  /**
   * Indica se a grade de posicionamento está visível.
   *
   * @return {@code true} se a grade estiver visível
   */
  public boolean isMostrarGrade() {
    return mostrarGrade;
  }

  /**
   * Mostra ou esconde a grade de posicionamento.
   *
   * @param mostrar {@code true} para mostrar
   */
  public void setMostrarGrade(boolean mostrar) {
    mostrarGrade = mostrar;
    suporte.firePropertyChange(PROP_OPCOES, null, null);
  }

  /**
   * Indica se a linha de costura deve aparecer no mosaico.
   *
   * @return {@code true} se a costura deve aparecer
   */
  public boolean isMostrarCostura() {
    return mostrarCostura;
  }

  /**
   * Define se a linha de costura deve aparecer no próximo mosaico.
   *
   * @param mostrar {@code true} para mostrar
   */
  public void setMostrarCostura(boolean mostrar) {
    mostrarCostura = mostrar;
    suporte.firePropertyChange(PROP_OPCOES, null, null);
  }

  /**
   * Lado da janela de suavização da correlação.
   *
   * @return o tamanho da janela, em pixels
   */
  public int getTamanhoJanela() {
    return tamanhoJanela;
  }

  /**
   * Define o lado da janela de suavização da correlação.
   *
   * @param tamanho tamanho da janela, em pixels (pelo menos 1)
   * @throws IllegalArgumentException se o tamanho for menor que 1
   */
  public void setTamanhoJanela(int tamanho) {
    if (tamanho < 1) {
      throw new IllegalArgumentException("Tamanho da janela deve ser pelo menos 1");
    }
    tamanhoJanela = tamanho;
    suporte.firePropertyChange(PROP_OPCOES, null, null);
  }

  /**
   * Medida de diferença usada no cálculo da correlação.
   *
   * @return a medida selecionada
   */
  public MedidaCorrelacao getMedidaCorrelacao() {
    return medidaCorrelacao;
  }

  /**
   * Seleciona a medida de diferença usada no cálculo da correlação.
   *
   * @param medida a nova medida
   */
  public void setMedidaCorrelacao(MedidaCorrelacao medida) {
    medidaCorrelacao = medida;
    suporte.firePropertyChange(PROP_OPCOES, null, null);
  }

  /**
   * Avaliação das linhas de costura usada na reconstrução recursiva.
   *
   * @return a avaliação selecionada
   */
  public AvaliacaoCostura getAvaliacaoCostura() {
    return avaliacaoCostura;
  }

  /**
   * Seleciona a avaliação das linhas de costura usada na reconstrução
   * recursiva.
   *
   * @param avaliacao a nova avaliação
   */
  public void setAvaliacaoCostura(AvaliacaoCostura avaliacao) {
    avaliacaoCostura = avaliacao;
    suporte.firePropertyChange(PROP_OPCOES, null, null);
  }

  /**
   * Reúne as configurações atuais para executar o fotomosaico.
   *
   * @return as configurações selecionadas
   */
  public ProcessoFotomosaico.Configuracao getConfiguracao() {
    return new ProcessoFotomosaico.Configuracao(medidaCorrelacao, avaliacaoCostura,
        tamanhoJanela, mostrarCostura);
  }

  // ---- resultados ----

  /**
   * Última imagem de correlação calculada.
   *
   * @return a correlação, ou {@code null}
   */
  public ImagemCorrelacao getCorrelacao() {
    return correlacao;
  }

  /**
   * Define a imagem de correlação e descarta a reconstrução anterior.
   *
   * @param correlacao nova correlação, ou {@code null} para descartar
   */
  public void setCorrelacao(ImagemCorrelacao correlacao) {
    this.correlacao = correlacao;
    this.reconstrucao = null;
    this.imagemCorrelacaoExibida = correlacao == null ? null : correlacao.comoImagem();
    suporte.firePropertyChange(PROP_RECONSTRUCAO, null, null);
    suporte.firePropertyChange(PROP_CORRELACAO, null, null);
  }

  /**
   * Última reconstrução recursiva executada.
   *
   * @return a reconstrução, ou {@code null}
   */
  public ReconstrucaoRecursiva getReconstrucao() {
    return reconstrucao;
  }

  /**
   * Define o resultado da reconstrução recursiva. A imagem de correlação
   * exibida passa a mostrar as linhas de costura.
   *
   * @param reconstrucao reconstrução já executada
   */
  public void setReconstrucao(ReconstrucaoRecursiva reconstrucao) {
    this.reconstrucao = reconstrucao;
    this.imagemCorrelacaoExibida = reconstrucao.imagemComCosturas();
    suporte.firePropertyChange(PROP_RECONSTRUCAO, null, null);
    suporte.firePropertyChange(PROP_CORRELACAO, null, null);
  }

  /**
   * Indica se já existe uma linha de costura para montar o mosaico.
   *
   * @return {@code true} se houver reconstrução com melhor linha
   */
  public boolean temLinhaCostura() {
    return reconstrucao != null && reconstrucao.getMelhorLinha() != null;
  }

  /**
   * Imagem exibida na aba de correlação: a correlação em cinza ou, depois da
   * reconstrução, com as linhas de costura.
   *
   * @return a imagem exibida, ou {@code null}
   */
  public ImagemRGB getImagemCorrelacaoExibida() {
    return imagemCorrelacaoExibida;
  }

  /**
   * Último mosaico montado.
   *
   * @return o mosaico, ou {@code null}
   */
  public ImagemRGB getMosaico() {
    return mosaico;
  }

  /**
   * Define o mosaico montado.
   *
   * @param mosaico a imagem do mosaico
   */
  public void setMosaico(ImagemRGB mosaico) {
    this.mosaico = mosaico;
    suporte.firePropertyChange(PROP_MOSAICO, null, null);
  }

  // ---- tarefa em segundo plano ----

  /**
   * Descrição da tarefa em segundo plano.
   *
   * @return a descrição, ou {@code null} se não houver tarefa
   */
  public String getTarefaEmAndamento() {
    return tarefaEmAndamento;
  }

  /**
   * Indica se há uma tarefa em segundo plano.
   *
   * @return {@code true} se houver tarefa em andamento
   */
  public boolean isOcupado() {
    return tarefaEmAndamento != null;
  }

  /**
   * Registra o início ou o fim de uma tarefa em segundo plano.
   *
   * @param descricao descrição da tarefa, ou {@code null} quando terminar
   */
  public void setTarefaEmAndamento(String descricao) {
    tarefaEmAndamento = descricao;
    suporte.firePropertyChange(PROP_TAREFA, null, descricao);
  }

  private static int indice(int numero) {
    if (numero != 1 && numero != 2) {
      throw new IllegalArgumentException("Imagem deve ser 1 ou 2: " + numero);
    }
    return numero - 1;
  }
}
