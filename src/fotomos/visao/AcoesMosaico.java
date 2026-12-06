package fotomos.visao;

import fotomos.processamento.AvaliacaoCostura;
import fotomos.processamento.MedidaCorrelacao;
import javax.swing.Action;

/**
 * Ações que a janela principal oferece nos menus e na barra de ferramentas
 * (padrão <em>Command</em>: cada {@link Action} encapsula um comando e
 * controla se está habilitado).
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
   * Grava a imagem de correlação exibida, em PNG ou PPM.
   *
   * @return a ação
   */
  Action salvarCorrelacao();

  /**
   * Grava o mosaico, em PNG ou PPM.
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
   * Executa o fotomosaico completo (correlação, reconstrução recursiva e
   * montagem) com as configurações selecionadas.
   *
   * @return a ação
   */
  Action executarFotomosaico();

  /**
   * Seleciona a medida de correlação. A ação usa {@link Action#SELECTED_KEY}
   * e serve para um botão de opção (as medidas são mutuamente exclusivas).
   *
   * @param medida medida que a ação seleciona
   * @return a ação
   */
  Action selecionarMedida(MedidaCorrelacao medida);

  /**
   * Seleciona a avaliação das linhas de costura. A ação usa
   * {@link Action#SELECTED_KEY} e serve para um botão de opção.
   *
   * @param avaliacao avaliação que a ação seleciona
   * @return a ação
   */
  Action selecionarAvaliacao(AvaliacaoCostura avaliacao);

  /**
   * Define o tamanho da janela de suavização da correlação.
   *
   * @return a ação
   */
  Action definirJanela();

  /**
   * Liga ou desliga a exibição da costura no mosaico. A ação usa
   * {@link Action#SELECTED_KEY} e serve para uma caixa de seleção.
   *
   * @return a ação
   */
  Action mostrarCostura();

  /**
   * Liga ou desliga a grade de posicionamento. A ação usa
   * {@link Action#SELECTED_KEY} e serve para uma caixa de seleção.
   *
   * @return a ação
   */
  Action mostrarGrade();
}
