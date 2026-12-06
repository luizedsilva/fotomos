package fotomos.dominio;

/**
 * Posição de um pixel em uma imagem, dada por linha e coluna.
 *
 * @param linha  índice da linha (coordenada vertical), a partir de 0
 * @param coluna índice da coluna (coordenada horizontal), a partir de 0
 * @author Luiz Eduardo da Silva
 */
public record Ponto(int linha, int coluna) {

  /**
   * Calcula o índice deste ponto em um vetor de pixels armazenado linha a linha.
   *
   * @param largura largura da imagem, em pixels
   * @return o índice {@code linha * largura + coluna}
   */
  public int indice(int largura) {
    return linha * largura + coluna;
  }
}
