package fotomos.visao;

import fotomos.processamento.AvaliacaoCostura;
import fotomos.processamento.MedidaCorrelacao;
import javax.swing.Action;

/**
 * Ações que a janela principal oferece nos menus (padrão <em>Command</em>:
 * cada {@link Action} encapsula um comando e controla se está habilitado).
 *
 * <p>É implementada pelo controlador. Assim a visão não depende do
 * controlador, apenas deste contrato.
 *
 * @author Luiz Eduardo da Silva
 */
public interface AcoesMosaico {

  /**
   * Carrega a imagem 1 ou 2 de um arquivo.
   *
   * @param numero 1 ou 2
   * @return a ação
   */
  Action carregarImagem(int numero);

  /**
   * Grava a imagem de correlação exibida.
   *
   * @return a ação
   */
  Action salvarCorrelacao();

  /**
   * Grava o mosaico.
   *
   * @return a ação
   */
  Action salvarMosaico();

  /**
   * Encerra a aplicação.
   *
   * @return a ação
   */
  Action sair();

  /**
   * Calcula a imagem de correlação com a medida dada.
   *
   * @param medida medida de diferença entre pixels
   * @return a ação
   */
  Action calcularCorrelacao(MedidaCorrelacao medida);

  /**
   * Executa a reconstrução recursiva com a avaliação dada.
   *
   * @param avaliacao forma de avaliar as linhas de costura
   * @return a ação
   */
  Action reconstruir(AvaliacaoCostura avaliacao);

  /**
   * Monta o mosaico ao longo da melhor linha de costura.
   *
   * @return a ação
   */
  Action montarMosaico();

  /**
   * Liga ou desliga a grade de posicionamento. A ação usa
   * {@link Action#SELECTED_KEY} e serve para uma caixa de seleção.
   *
   * @return a ação
   */
  Action mostrarGrade();

  /**
   * Liga ou desliga a exibição da costura no mosaico. A ação usa
   * {@link Action#SELECTED_KEY} e serve para uma caixa de seleção.
   *
   * @return a ação
   */
  Action mostrarCostura();

  /**
   * Define o tamanho da janela de suavização da correlação.
   *
   * @return a ação
   */
  Action definirJanela();
}
