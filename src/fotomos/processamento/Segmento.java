package fotomos.processamento;

/**
 * Segmento de reta horizontal ou vertical, usado para calcular onde as bordas
 * das duas imagens se cruzam.
 *
 * @param x1 coluna inicial
 * @param y1 linha inicial
 * @param x2 coluna final
 * @param y2 linha final
 * @author Luiz Eduardo da Silva
 */
record Segmento(int x1, int y1, int x2, int y2) {

  /**
   * Indica se o segmento é vertical.
   *
   * @return {@code true} se {@code x1 == x2}
   */
  boolean vertical() {
    return x1 == x2;
  }

  /**
   * Indica se o segmento é horizontal.
   *
   * @return {@code true} se {@code y1 == y2}
   */
  boolean horizontal() {
    return y1 == y2;
  }

  /**
   * Indica se os dois segmentos são do mesmo tipo (ambos verticais ou ambos
   * horizontais).
   *
   * @param outro o outro segmento
   * @return {@code true} se forem do mesmo tipo
   */
  boolean mesmoTipo(Segmento outro) {
    return (vertical() && outro.vertical()) || (horizontal() && outro.horizontal());
  }

  /**
   * Indica se os dois segmentos têm algum ponto em comum.
   *
   * @param s2 o outro segmento
   * @return {@code true} se houver interseção
   */
  boolean intercepta(Segmento s2) {
    Segmento s1 = this;
    boolean vv = s1.vertical() && s2.vertical()
        && (entre(s1.y1, s2.y1, s1.y2) || entre(s2.y1, s1.y1, s2.y2))
        && s1.x1 == s2.x1;
    boolean hh = s1.horizontal() && s2.horizontal()
        && (entre(s1.x1, s2.x1, s1.x2) || entre(s2.x1, s1.x1, s2.x2))
        && s1.y1 == s2.y1;
    boolean vh = s1.vertical() && s2.horizontal()
        && entre(s1.y1, s2.y1, s1.y2)
        && entre(s2.x1, s1.x1, s2.x2);
    boolean hv = s1.horizontal() && s2.vertical()
        && entre(s1.x1, s2.x1, s1.x2)
        && entre(s2.y1, s1.y1, s2.y2);
    return vv || hh || vh || hv;
  }

  /**
   * Indica se o ponto {@code (x, y)} pertence ao segmento.
   *
   * @param x coluna do ponto
   * @param y linha do ponto
   * @return {@code true} se o ponto estiver no segmento
   */
  boolean contem(int x, int y) {
    if (vertical()) {
      return x1 == x && entre(y1, y, y2);
    }
    if (horizontal()) {
      return y1 == y && entre(x1, x, x2);
    }
    return false;
  }

  /**
   * Segmento deslocado para coordenadas relativas a uma nova origem.
   *
   * @param origemX coluna da nova origem
   * @param origemY linha da nova origem
   * @return o segmento deslocado
   */
  Segmento relativoA(int origemX, int origemY) {
    return new Segmento(x1 - origemX, y1 - origemY, x2 - origemX, y2 - origemY);
  }

  private static boolean entre(int minimo, int valor, int maximo) {
    return minimo <= valor && valor <= maximo;
  }
}
