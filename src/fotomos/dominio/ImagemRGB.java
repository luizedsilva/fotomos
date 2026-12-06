package fotomos.dominio;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * Imagem colorida imutável, com os pixels guardados linha a linha no formato
 * ARGB (8 bits por canal: alfa, vermelho, verde e azul).
 *
 * @author Luiz Eduardo da Silva
 */
public final class ImagemRGB {

  private final String nome;
  private final int largura;
  private final int altura;
  private final int[] pixels;
  private final BufferedImage imagem;

  private ImagemRGB(String nome, int largura, int altura, int[] pixels) {
    this.nome = nome;
    this.largura = largura;
    this.altura = altura;
    this.pixels = pixels;
    this.imagem = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
    imagem.setRGB(0, 0, largura, altura, pixels, 0, largura);
  }

  /**
   * Lê uma imagem de um arquivo em qualquer formato que o {@link ImageIO}
   * reconheça (GIF, JPEG, PNG, BMP...).
   *
   * @param arquivo arquivo da imagem
   * @return a imagem lida
   * @throws IOException se o arquivo não puder ser lido ou o formato não for
   *                     reconhecido
   */
  public static ImagemRGB carregar(File arquivo) throws IOException {
    BufferedImage lida = ImageIO.read(arquivo);
    if (lida == null) {
      throw new IOException("Formato de imagem não reconhecido: " + arquivo.getName());
    }
    return deBufferedImage(arquivo.getName(), lida);
  }

  /**
   * Cria uma imagem a partir de uma {@link BufferedImage} de qualquer tipo.
   *
   * @param nome   nome da imagem
   * @param origem imagem de origem
   * @return a imagem convertida para ARGB
   */
  public static ImagemRGB deBufferedImage(String nome, BufferedImage origem) {
    int w = origem.getWidth();
    int h = origem.getHeight();
    BufferedImage argb = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = argb.createGraphics();
    g.drawImage(origem, 0, 0, null);
    g.dispose();
    return new ImagemRGB(nome, w, h, argb.getRGB(0, 0, w, h, null, 0, w));
  }

  /**
   * Cria uma imagem a partir de um vetor de pixels ARGB.
   *
   * @param nome    nome da imagem
   * @param largura largura, em pixels
   * @param altura  altura, em pixels
   * @param pixels  pixels ARGB linha a linha; o vetor é copiado
   * @return a nova imagem
   * @throws IllegalArgumentException se o tamanho do vetor não for
   *                                  {@code largura * altura}
   */
  public static ImagemRGB dePixels(String nome, int largura, int altura, int[] pixels) {
    if (pixels.length != largura * altura) {
      throw new IllegalArgumentException("Vetor de pixels com tamanho incorreto");
    }
    return new ImagemRGB(nome, largura, altura, pixels.clone());
  }

  /**
   * Nome da imagem (normalmente, o nome do arquivo de origem).
   *
   * @return o nome
   */
  public String getNome() {
    return nome;
  }

  /**
   * Largura da imagem.
   *
   * @return a largura, em pixels
   */
  public int getLargura() {
    return largura;
  }

  /**
   * Altura da imagem.
   *
   * @return a altura, em pixels
   */
  public int getAltura() {
    return altura;
  }

  /**
   * Valor ARGB de um pixel.
   *
   * @param linha  linha do pixel
   * @param coluna coluna do pixel
   * @return o valor ARGB do pixel
   */
  public int pixel(int linha, int coluna) {
    return pixels[linha * largura + coluna];
  }

  /**
   * Cópia de todos os pixels, linha a linha.
   *
   * @return um novo vetor com os pixels ARGB
   */
  public int[] copiarPixels() {
    return pixels.clone();
  }

  /**
   * Imagem pronta para ser desenhada na tela. Não deve ser alterada.
   *
   * @return a imagem como {@link BufferedImage}
   */
  public BufferedImage comoBufferedImage() {
    return imagem;
  }
}
