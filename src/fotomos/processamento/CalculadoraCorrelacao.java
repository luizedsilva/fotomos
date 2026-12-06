package fotomos.processamento;

import fotomos.dominio.ImagemRGB;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Calcula a imagem de correlação entre as duas imagens do mosaico na região
 * em que elas se sobrepõem.
 *
 * <p>Para cada pixel da interseção, a {@linkplain MedidaCorrelacao medida}
 * escolhida dá a diferença entre as imagens. As diferenças são suavizadas por
 * uma média numa janela quadrada e normalizadas para 0 a 255, invertidas
 * (255 = iguais). Por fim, a borda da imagem recebe 255 nos intervalos onde
 * as bordas das imagens se cruzam e 0 no restante.
 *
 * @author Luiz Eduardo da Silva
 */
public final class CalculadoraCorrelacao {

  private static final Logger LOG = Logger.getLogger(CalculadoraCorrelacao.class.getName());

  private final MedidaCorrelacao medida;
  private final int tamanhoJanela;

  /**
   * Cria uma calculadora.
   *
   * @param medida        medida de diferença entre pixels
   * @param tamanhoJanela lado da janela de suavização, em pixels (1 = sem
   *                      suavização; valores pares equivalem ao ímpar
   *                      imediatamente menor)
   */
  public CalculadoraCorrelacao(MedidaCorrelacao medida, int tamanhoJanela) {
    this.medida = medida;
    this.tamanhoJanela = tamanhoJanela;
  }

  /**
   * Calcula a imagem de correlação.
   *
   * @param imagem1 imagem 1
   * @param posicao1 posição da imagem 1 na área de posicionamento
   * @param imagem2 imagem 2
   * @param posicao2 posição da imagem 2 na área de posicionamento
   * @return a imagem de correlação, ou vazio se as bordas das imagens não se
   *         cruzarem
   */
  public Optional<ImagemCorrelacao> calcular(ImagemRGB imagem1, Point posicao1,
      ImagemRGB imagem2, Point posicao2) {
    Rectangle r1 = new Rectangle(posicao1.x, posicao1.y, imagem1.getLargura(), imagem1.getAltura());
    Rectangle r2 = new Rectangle(posicao2.x, posicao2.y, imagem2.getLargura(), imagem2.getAltura());

    Optional<RegiaoCostura> regiao = RegiaoCostura.calcular(r1, r2);
    if (regiao.isEmpty()) {
      return Optional.empty();
    }
    Rectangle intersecao = r1.intersection(r2);
    int w = intersecao.width;
    int h = intersecao.height;
    if (w <= 0 || h <= 0) {
      return Optional.empty();
    }
    // Início da interseção dentro de cada imagem
    int sx1 = intersecao.x - r1.x;
    int sy1 = intersecao.y - r1.y;
    int sx2 = intersecao.x - r2.x;
    int sy2 = intersecao.y - r2.y;

    int[] diferencas = new int[w * h];
    int maiorDiferenca = 0;
    for (int i = 0; i < h; i++) {
      for (int j = 0; j < w; j++) {
        int d = medida.diferenca(imagem1.pixel(i + sy1, j + sx1), imagem2.pixel(i + sy2, j + sx2));
        maiorDiferenca = Math.max(maiorDiferenca, d);
        diferencas[i * w + j] = d;
      }
    }
    LOG.info("Maior diferença na interseção (" + medida.name() + "): " + maiorDiferenca);

    int[] valores = suavizar(diferencas, w, h, maiorDiferenca);
    marcarBorda(valores, w, h, regiao.get());

    return Optional.of(new ImagemCorrelacao(imagem1, r1, imagem2, r2, w, h, valores, regiao.get()));
  }

  /** Média na janela, normalizada e invertida (aritmética inteira, como no original). */
  private int[] suavizar(int[] diferencas, int w, int h, int maior) {
    int[] valores = new int[w * h];
    int l1 = -(tamanhoJanela - 1) / 2;
    int l2 = (tamanhoJanela - 1) / 2;
    for (int i = 0; i < h; i++) {
      for (int j = 0; j < w; j++) {
        int soma = 0;
        int conta = 0;
        for (int y = l1; y <= l2; y++) {
          for (int x = l1; x <= l2; x++) {
            if (y + i >= 0 && y + i < h && x + j >= 0 && x + j < w) {
              soma += diferencas[(y + i) * w + (x + j)];
              conta++;
            }
          }
        }
        valores[i * w + j] = maior != 0
            ? 255 - (255 * soma / conta) / maior
            : 255 - 255 * soma / conta;
      }
    }
    return valores;
  }

  /** Borda: 255 onde as bordas das imagens se cruzam, 0 no restante. */
  private static void marcarBorda(int[] valores, int w, int h, RegiaoCostura regiao) {
    for (int i = 0; i < h; i++) {
      valores[i * w] = regiao.contem(0, i) ? 255 : 0;
      valores[i * w + w - 1] = regiao.contem(w - 1, i) ? 255 : 0;
    }
    for (int j = 0; j < w; j++) {
      valores[j] = regiao.contem(j, 0) ? 255 : 0;
      valores[(h - 1) * w + j] = regiao.contem(j, h - 1) ? 255 : 0;
    }
  }
}
