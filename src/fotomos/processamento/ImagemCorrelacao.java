package fotomos.processamento;

import fotomos.dominio.ImagemRGB;
import java.awt.Point;
import java.awt.Rectangle;

/**
 * Resultado do cálculo de correlação: uma imagem em níveis de cinza do
 * tamanho da região de interseção das duas imagens, em que 255 significa
 * pixels iguais e 0 significa a maior diferença encontrada.
 *
 * <p>Guarda também as imagens e as posições usadas no cálculo, para que a
 * reconstrução e a montagem do mosaico usem exatamente a mesma geometria,
 * mesmo que as imagens sejam movidas depois.
 *
 * <p>Instâncias são criadas por {@link CalculadoraCorrelacao}.
 *
 * @author Luiz Eduardo da Silva
 */
public final class ImagemCorrelacao {

  private final ImagemRGB imagem1;
  private final ImagemRGB imagem2;
  private final Rectangle retangulo1;
  private final Rectangle retangulo2;
  private final int largura;
  private final int altura;
  private final int[] valores;
  private final RegiaoCostura regiao;

  ImagemCorrelacao(ImagemRGB imagem1, Rectangle retangulo1,
      ImagemRGB imagem2, Rectangle retangulo2,
      int largura, int altura, int[] valores, RegiaoCostura regiao) {
    this.imagem1 = imagem1;
    this.imagem2 = imagem2;
    this.retangulo1 = new Rectangle(retangulo1);
    this.retangulo2 = new Rectangle(retangulo2);
    this.largura = largura;
    this.altura = altura;
    this.valores = valores;
    this.regiao = regiao;
  }

  /**
   * Imagem 1 usada no cálculo.
   *
   * @return a imagem 1
   */
  public ImagemRGB getImagem1() {
    return imagem1;
  }

  /**
   * Imagem 2 usada no cálculo.
   *
   * @return a imagem 2
   */
  public ImagemRGB getImagem2() {
    return imagem2;
  }

  /**
   * Posição e tamanho da imagem 1 no momento do cálculo.
   *
   * @return uma cópia do retângulo da imagem 1
   */
  public Rectangle getRetangulo1() {
    return new Rectangle(retangulo1);
  }

  /**
   * Posição e tamanho da imagem 2 no momento do cálculo.
   *
   * @return uma cópia do retângulo da imagem 2
   */
  public Rectangle getRetangulo2() {
    return new Rectangle(retangulo2);
  }

  /**
   * Largura da região de interseção.
   *
   * @return a largura, em pixels
   */
  public int getLargura() {
    return largura;
  }

  /**
   * Altura da região de interseção.
   *
   * @return a altura, em pixels
   */
  public int getAltura() {
    return altura;
  }

  /**
   * Canto superior esquerdo da região de interseção, nas coordenadas da área
   * de posicionamento.
   *
   * @return a origem da interseção
   */
  public Point getOrigem() {
    return new Point(Math.max(retangulo1.x, retangulo2.x), Math.max(retangulo1.y, retangulo2.y));
  }

  /**
   * Imagem de correlação em níveis de cinza, pronta para exibir ou gravar.
   *
   * @return a imagem de correlação
   */
  public ImagemRGB comoImagem() {
    int[] pixels = new int[valores.length];
    for (int k = 0; k < valores.length; k++) {
      pixels[k] = cinza(valores[k]);
    }
    return ImagemRGB.dePixels("correlacao", largura, altura, pixels);
  }

  /** Valores da correlação (0 a 255), linha a linha. Não devem ser alterados. */
  int[] valores() {
    return valores;
  }

  /** Intervalos onde as bordas das imagens se cruzam. */
  RegiaoCostura regiao() {
    return regiao;
  }

  /**
   * Converte um nível de cinza em pixel ARGB opaco.
   *
   * @param nivel nível de cinza (0 a 255)
   * @return o pixel ARGB
   */
  static int cinza(int nivel) {
    return 0xff000000 | (nivel << 16) | (nivel << 8) | nivel;
  }
}
