package fotomos.processamento;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Intervalos onde as bordas das duas imagens se cruzam. São esses intervalos
 * que definem os pontos de início e de fim possíveis para a linha de costura.
 *
 * <p>As coordenadas dos intervalos são relativas ao canto superior esquerdo da
 * região de interseção das duas imagens.
 *
 * @author Luiz Eduardo da Silva
 */
final class RegiaoCostura {

  /** Número máximo de intervalos de interseção considerados. */
  private static final int MAXIMO_INTERVALOS = 4;

  private final List<Segmento> intervalos;

  private RegiaoCostura(List<Segmento> intervalos) {
    this.intervalos = List.copyOf(intervalos);
  }

  /**
   * Calcula os intervalos onde as bordas dos dois retângulos se cruzam. Os
   * cantos de cada retângulo não fazem parte das bordas.
   *
   * @param r1 posição e tamanho da imagem 1
   * @param r2 posição e tamanho da imagem 2
   * @return a região de costura, ou vazio se as bordas não se cruzarem
   */
  static Optional<RegiaoCostura> calcular(Rectangle r1, Rectangle r2) {
    Segmento[] bordas1 = bordas(r1);
    Segmento[] bordas2 = bordas(r2);
    List<Segmento> encontrados = new ArrayList<>();

    for (Segmento a : bordas1) {
      for (Segmento b : bordas2) {
        if (!a.intercepta(b)) {
          continue;
        }
        Segmento intervalo;
        if (a.mesmoTipo(b)) {
          if (a.vertical()) {
            intervalo = new Segmento(a.x1(), Math.max(a.y1(), b.y1()),
                a.x1(), Math.min(a.y2(), b.y2()));
          } else {
            intervalo = new Segmento(Math.max(a.x1(), b.x1()), a.y1(),
                Math.min(a.x2(), b.x2()), a.y1());
          }
        } else if (a.vertical() && b.horizontal()) {
          intervalo = new Segmento(a.x1(), b.y1(), a.x2(), b.y2());
        } else {
          intervalo = new Segmento(b.x1(), a.y1(), b.x2(), a.y2());
        }
        // O original guardava no máximo 4 intervalos (e falhava se houvesse mais).
        if (encontrados.size() < MAXIMO_INTERVALOS) {
          encontrados.add(intervalo);
        }
      }
    }
    if (encontrados.isEmpty()) {
      return Optional.empty();
    }

    int origemX = Math.max(r1.x, r2.x);
    int origemY = Math.max(r1.y, r2.y);
    List<Segmento> relativos = new ArrayList<>();
    for (Segmento s : encontrados) {
      relativos.add(s.relativoA(origemX, origemY));
    }
    return Optional.of(new RegiaoCostura(relativos));
  }

  /**
   * Indica se o ponto {@code (x, y)}, relativo à região de interseção,
   * pertence a algum dos intervalos.
   *
   * @param x coluna do ponto
   * @param y linha do ponto
   * @return {@code true} se o ponto estiver em algum intervalo
   */
  boolean contem(int x, int y) {
    for (Segmento s : intervalos) {
      if (s.contem(x, y)) {
        return true;
      }
    }
    return false;
  }

  /** Bordas de um retângulo, sem os cantos: cima, esquerda, baixo, direita. */
  private static Segmento[] bordas(Rectangle r) {
    int x = r.x;
    int y = r.y;
    int w = r.width;
    int h = r.height;
    return new Segmento[] {
      new Segmento(x + 1, y, x + w - 2, y),
      new Segmento(x, y + 1, x, y + h - 2),
      new Segmento(x + 1, y + h - 1, x + w - 2, y + h - 1),
      new Segmento(x + w - 1, y + 1, x + w - 1, y + h - 2),
    };
  }
}
