package fotomos.processamento;

import fotomos.dominio.ImagemRGB;
import java.awt.Point;
import java.util.Optional;

/**
 * Executa o fotomosaico completo numa só chamada: correlação, reconstrução
 * recursiva e montagem do mosaico (padrão <em>Facade</em> sobre
 * {@link CalculadoraCorrelacao}, {@link ReconstrucaoRecursiva} e
 * {@link MontadorMosaico}).
 *
 * <p>O andamento é informado a um {@link Observador}, para que a interface
 * mostre cada resultado assim que ele fica pronto. O processamento pode levar
 * bastante tempo: não chame {@link #executar} na thread da interface gráfica.
 *
 * @author Luiz Eduardo da Silva
 */
public final class ProcessoFotomosaico {

  /**
   * Configurações do fotomosaico.
   *
   * @param medida         medida de diferença usada na correlação
   * @param avaliacao      avaliação das linhas de costura na reconstrução
   * @param tamanhoJanela  lado da janela de suavização da correlação
   * @param mostrarCostura se a costura deve aparecer no mosaico
   */
  public record Configuracao(MedidaCorrelacao medida, AvaliacaoCostura avaliacao,
      int tamanhoJanela, boolean mostrarCostura) {
  }

  /** Como o processo terminou. */
  public enum Situacao {
    /** As bordas das imagens não se cruzam; nada foi calculado. */
    SEM_INTERSECAO,
    /** A correlação foi calculada, mas nenhuma linha de costura foi encontrada. */
    SEM_COSTURA,
    /** O mosaico foi montado. */
    CONCLUIDO
  }

  /**
   * Resultado do processo.
   *
   * @param situacao     como o processo terminou
   * @param correlacao   imagem de correlação, ou {@code null} se não houve
   *                     interseção
   * @param reconstrucao reconstrução executada, ou {@code null} se não houve
   *                     interseção
   * @param mosaico      mosaico montado, ou {@code null} se o processo não
   *                     chegou ao fim
   */
  public record Resultado(Situacao situacao, ImagemCorrelacao correlacao,
      ReconstrucaoRecursiva reconstrucao, ImagemRGB mosaico) {
  }

  /**
   * Recebe o andamento do processo. Os métodos são chamados na thread que
   * executa o processo, não na thread da interface gráfica.
   */
  public interface Observador {

    /**
     * Uma etapa começou.
     *
     * @param etapa descrição da etapa
     */
    void etapaIniciada(String etapa);

    /**
     * A imagem de correlação ficou pronta.
     *
     * @param correlacao a imagem de correlação
     */
    void correlacaoCalculada(ImagemCorrelacao correlacao);

    /**
     * A reconstrução recursiva terminou.
     *
     * @param reconstrucao a reconstrução executada
     */
    void reconstrucaoConcluida(ReconstrucaoRecursiva reconstrucao);
  }

  private final Configuracao configuracao;

  /**
   * Cria o processo com as configurações dadas.
   *
   * @param configuracao configurações do fotomosaico
   */
  public ProcessoFotomosaico(Configuracao configuracao) {
    this.configuracao = configuracao;
  }

  /**
   * Executa o fotomosaico completo.
   *
   * @param imagem1    imagem 1
   * @param posicao1   posição da imagem 1 na área de posicionamento
   * @param imagem2    imagem 2
   * @param posicao2   posição da imagem 2 na área de posicionamento
   * @param observador recebe o andamento do processo
   * @return o resultado, com a situação final e o que foi produzido
   */
  public Resultado executar(ImagemRGB imagem1, Point posicao1,
      ImagemRGB imagem2, Point posicao2, Observador observador) {
    observador.etapaIniciada("Computing correlation image ("
        + configuracao.medida().getRotulo() + ")...");
    Optional<ImagemCorrelacao> calculada =
        new CalculadoraCorrelacao(configuracao.medida(), configuracao.tamanhoJanela())
            .calcular(imagem1, posicao1, imagem2, posicao2);
    if (calculada.isEmpty()) {
      return new Resultado(Situacao.SEM_INTERSECAO, null, null, null);
    }
    ImagemCorrelacao correlacao = calculada.get();
    observador.correlacaoCalculada(correlacao);

    observador.etapaIniciada("Recursive reconstruction ("
        + configuracao.avaliacao().getRotulo() + ")...");
    ReconstrucaoRecursiva reconstrucao = new ReconstrucaoRecursiva(correlacao);
    reconstrucao.executar(configuracao.avaliacao());
    observador.reconstrucaoConcluida(reconstrucao);
    if (reconstrucao.getMelhorLinha() == null) {
      return new Resultado(Situacao.SEM_COSTURA, correlacao, reconstrucao, null);
    }

    observador.etapaIniciada("Mosaicking...");
    ImagemRGB mosaico = montarMosaico(correlacao, reconstrucao, configuracao.mostrarCostura());
    return new Resultado(Situacao.CONCLUIDO, correlacao, reconstrucao, mosaico);
  }

  /**
   * Monta o mosaico ao longo da melhor linha de costura de uma reconstrução
   * já executada. Serve também para remontar o mosaico quando só a exibição
   * da costura muda, sem refazer a correlação nem a reconstrução.
   *
   * @param correlacao     imagem de correlação usada na reconstrução
   * @param reconstrucao   reconstrução com a melhor linha de costura
   * @param mostrarCostura se a costura deve aparecer no mosaico
   * @return a imagem do mosaico
   * @throws IllegalStateException se a reconstrução não tiver linha de costura
   */
  public static ImagemRGB montarMosaico(ImagemCorrelacao correlacao,
      ReconstrucaoRecursiva reconstrucao, boolean mostrarCostura) {
    return new MontadorMosaico().montar(correlacao,
        reconstrucao.marcacaoParaMosaico(mostrarCostura), mostrarCostura);
  }
}
