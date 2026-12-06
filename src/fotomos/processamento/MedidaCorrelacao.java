package fotomos.processamento;

/**
 * Estratégias para medir a diferença entre dois pixels na região de
 * interseção das imagens (padrão <em>Strategy</em>). Quanto maior a
 * diferença, menor a correlação naquele ponto.
 *
 * @author Luiz Eduardo da Silva
 */
public enum MedidaCorrelacao {

  /** Maior diferença absoluta entre as três bandas (R, G, B). */
  TRIVIAL("Trivial Correlation Image", "Trivial") {
    @Override
    public int diferenca(int rgb1, int rgb2) {
      int r = Math.abs(vermelho(rgb1) - vermelho(rgb2));
      int g = Math.abs(verde(rgb1) - verde(rgb2));
      int b = Math.abs(azul(rgb1) - azul(rgb2));
      return Math.max(Math.max(r, g), b);
    }
  },

  /** Distância euclidiana no espaço RGB (diferença ponderada, Shiren). */
  PONDERADA("Weighted Correlation Image", "Weighted") {
    @Override
    public int diferenca(int rgb1, int rgb2) {
      int r = vermelho(rgb1) - vermelho(rgb2);
      int g = verde(rgb1) - verde(rgb2);
      int b = azul(rgb1) - azul(rgb2);
      return (int) Math.sqrt((double) r * r + g * g + b * b);
    }
  },

  /** Distância euclidiana no espaço de cores L*u*v*. */
  LUV("Weighted Correlation Image using L*u*v*", "L*u*v*") {
    @Override
    public int diferenca(int rgb1, int rgb2) {
      double[] c1 = paraLuv(rgb1);
      double[] c2 = paraLuv(rgb2);
      double dl = c1[0] - c2[0];
      double du = c1[1] - c2[1];
      double dv = c1[2] - c2[2];
      return (int) Math.sqrt(dl * dl + du * du + dv * dv);
    }
  };

  private static final double Y0 = 1;
  private static final double U_LINHA_0 = 0.201;
  private static final double V_LINHA_0 = 0.461;

  private final String rotulo;
  private final String nomeCurto;

  MedidaCorrelacao(String rotulo, String nomeCurto) {
    this.rotulo = rotulo;
    this.nomeCurto = nomeCurto;
  }

  /**
   * Nome curto da medida, para resumos.
   *
   * @return o nome curto
   */
  public String getNomeCurto() {
    return nomeCurto;
  }

  /**
   * Texto exibido no menu para esta medida.
   *
   * @return o rótulo da medida
   */
  public String getRotulo() {
    return rotulo;
  }

  /**
   * Mede a diferença entre dois pixels.
   *
   * @param rgb1 pixel da imagem 1, em ARGB
   * @param rgb2 pixel da imagem 2, em ARGB
   * @return a diferença, maior ou igual a zero
   */
  public abstract int diferenca(int rgb1, int rgb2);

  private static int vermelho(int argb) {
    return (argb >> 16) & 0xff;
  }

  private static int verde(int argb) {
    return (argb >> 8) & 0xff;
  }

  private static int azul(int argb) {
    return argb & 0xff;
  }

  /**
   * Converte um pixel RGB para L*u*v*, com as mesmas constantes da versão
   * original.
   *
   * <p>Atenção: o expoente {@code 1 / 3} é uma divisão inteira e vale 0, como
   * no código original. Por isso L* é sempre -15. Isso foi mantido para que os
   * resultados não mudem.
   */
  private static double[] paraLuv(int argb) {
    int r = vermelho(argb);
    int g = verde(argb);
    int b = azul(argb);
    double x = 0.62 * r + 0.17 * g + 0.18 * b;
    double y = 0.31 * r + 0.59 * g + 0.11 * b;
    double z = 0.066 * g + 1.02 * b;
    double uLinha;
    double vLinha;
    if (x == 0 && y == 0 && z == 0) {
      uLinha = 0;
      vLinha = 0;
    } else {
      uLinha = 4 * x / (x + 15 * y + 3 * z);
      vLinha = 9 * y / (x + 15 * y + 3 * z);
    }
    double l = Math.pow(25 * (100 * y / Y0), 1 / 3) - 16;
    double u = 13 * l * (uLinha - U_LINHA_0);
    double v = 13 * l * (vLinha - V_LINHA_0);
    return new double[] {l, u, v};
  }
}
