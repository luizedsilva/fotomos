package fotomos.processamento;

import fotomos.dominio.ImagemRGB;
import java.awt.Rectangle;

/**
 * Monta a imagem do mosaico juntando as duas imagens segundo a marcação
 * produzida pela {@link ReconstrucaoRecursiva}.
 *
 * <p>O fundo é branco. Fora da interseção vale cada imagem; dentro dela, cada
 * pixel vem da imagem indicada pela marcação. Quando a costura é exibida, os
 * pixels sobre a linha de costura ficam vermelhos e a borda marcada fica azul.
 *
 * @author Luiz Eduardo da Silva
 */
public final class MontadorMosaico {

  private static final int BRANCO = 0xffffffff;
  private static final int VERMELHO = 0xffff0000;
  private static final int AZUL = 0xff0000ff;

  /** Cria um montador. */
  public MontadorMosaico() {
    // sem estado
  }

  /**
   * Monta o mosaico.
   *
   * @param correlacao     imagem de correlação, com as imagens e posições
   * @param marcacao       marcação da interseção, como devolvida por
   *                       {@link ReconstrucaoRecursiva#marcacaoParaMosaico(boolean)}
   * @param mostrarCostura se a linha de costura deve aparecer em vermelho
   * @return a imagem do mosaico
   */
  public ImagemRGB montar(ImagemCorrelacao correlacao, int[] marcacao, boolean mostrarCostura) {
    ImagemRGB img1 = correlacao.getImagem1();
    ImagemRGB img2 = correlacao.getImagem2();
    Rectangle r1 = correlacao.getRetangulo1();
    Rectangle r2 = correlacao.getRetangulo2();
    Rectangle total = r1.union(r2);
    int w = total.width;
    int h = total.height;
    int xm = total.x;
    int ym = total.y;

    int[] p = new int[w * h];
    java.util.Arrays.fill(p, BRANCO);
    copiar(img1, r1, p, w, xm, ym);
    copiar(img2, r2, p, w, xm, ym);

    int sw = correlacao.getLargura();
    int sh = correlacao.getAltura();
    int sx = correlacao.getOrigem().x;
    int sy = correlacao.getOrigem().y;
    for (int i = 0; i < sh; i++) {
      for (int j = 0; j < sw; j++) {
        int destino = (sy + i - ym) * w + (sx + j - xm);
        int marca = marcacao[i * sw + j];
        if (marca == 0 && mostrarCostura) {
          p[destino] = VERMELHO;
        } else if (marca == ReconstrucaoRecursiva.MARCA_BORDA) {
          p[destino] = AZUL;
        } else if (marca == ReconstrucaoRecursiva.MARCA_1) {
          p[destino] = img1.pixel(sy + i - r1.y, sx + j - r1.x);
        } else if (marca == ReconstrucaoRecursiva.MARCA_2) {
          p[destino] = img2.pixel(sy + i - r2.y, sx + j - r2.x);
        }
      }
    }
    return ImagemRGB.dePixels("mosaico", w, h, p);
  }

  private static void copiar(ImagemRGB img, Rectangle r, int[] destino, int w, int xm, int ym) {
    for (int i = 0; i < r.height; i++) {
      for (int j = 0; j < r.width; j++) {
        destino[(r.y + i - ym) * w + (r.x + j - xm)] = img.pixel(i, j);
      }
    }
  }
}
