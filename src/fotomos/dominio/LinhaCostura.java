package fotomos.dominio;

import java.util.List;

/**
 * Linha de costura: sequência de pontos da imagem de correlação que separa a
 * região que vem da imagem 1 da região que vem da imagem 2 no mosaico.
 *
 * <p>Duas linhas são iguais quando têm os mesmos pontos na mesma ordem.
 *
 * @param pontos pontos da linha, na ordem em que foram percorridos
 * @author Luiz Eduardo da Silva
 */
public record LinhaCostura(List<Ponto> pontos) {

  /**
   * Cria uma linha de costura com uma cópia imutável dos pontos.
   *
   * @param pontos pontos da linha, na ordem em que foram percorridos
   */
  public LinhaCostura {
    pontos = List.copyOf(pontos);
  }

  /**
   * Indica se a linha não tem nenhum ponto.
   *
   * @return {@code true} se a linha estiver vazia
   */
  public boolean vazia() {
    return pontos.isEmpty();
  }

  /**
   * Número de pontos da linha.
   *
   * @return a quantidade de pontos
   */
  public int tamanho() {
    return pontos.size();
  }
}
