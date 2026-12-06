package fotomos.processamento;

import fotomos.dominio.Ponto;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Fila hierárquica de prioridades usada pelos algoritmos de watershed e de
 * reconstrução, seguindo o processo de inundação descrito por Meyer.
 *
 * <p>Há uma fila FIFO para cada nível de cinza (0 a 255). A fila atendida é a
 * de menor prioridade ainda não esgotada ({@link #getPrioridadeAtual()}).
 * Durante a propagação, um ponto com prioridade menor que a atual entra na
 * fila atual, para que a inundação nunca volte a um nível já esgotado.
 *
 * <p>Na versão original os campos eram estáticos e compartilhados por todas
 * as instâncias; aqui cada instância tem o próprio estado.
 *
 * @author Luiz Eduardo da Silva
 */
final class FilaPrioridade {

  /** Número de níveis de prioridade (níveis de cinza). */
  static final int TAMANHO = 256;

  private final List<ArrayDeque<Ponto>> filas = new ArrayList<>(TAMANHO);
  private int prioridadeAtual = TAMANHO;

  /** Cria uma fila vazia, com a prioridade atual além do último nível. */
  FilaPrioridade() {
    for (int i = 0; i < TAMANHO; i++) {
      filas.add(new ArrayDeque<>());
    }
  }

  /**
   * Insere um ponto.
   *
   * @param prioridade nível de prioridade do ponto (0 a 255)
   * @param p          ponto a inserir
   * @param propagacao {@code true} durante a propagação: uma prioridade menor
   *                   que a atual é elevada até a atual
   */
  void inserir(int prioridade, Ponto p, boolean propagacao) {
    if (propagacao && prioridade < prioridadeAtual) {
      prioridade = prioridadeAtual;
    }
    filas.get(prioridade).addLast(p);
  }

  /**
   * Reduz a prioridade atual, se a informada for menor. Usado na
   * inicialização, depois de inserir os pontos de partida.
   *
   * @param prioridade prioridade candidata
   */
  void reduzirPrioridade(int prioridade) {
    if (prioridade < prioridadeAtual) {
      prioridadeAtual = prioridade;
    }
  }

  /**
   * Retira o primeiro ponto da fila atual.
   *
   * @return o ponto retirado
   */
  Ponto retirar() {
    return filas.get(prioridadeAtual).pollFirst();
  }

  /**
   * Avança a prioridade atual até a próxima fila não vazia.
   *
   * @return {@code true} se ainda houver pontos em alguma fila
   */
  boolean avancar() {
    while (prioridadeAtual < TAMANHO && filas.get(prioridadeAtual).isEmpty()) {
      prioridadeAtual++;
    }
    return prioridadeAtual < TAMANHO;
  }

  /**
   * Prioridade da fila atendida no momento.
   *
   * @return a prioridade atual, ou {@link #TAMANHO} se todas estiverem vazias
   */
  int getPrioridadeAtual() {
    return prioridadeAtual;
  }
}
