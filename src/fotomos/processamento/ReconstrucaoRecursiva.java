package fotomos.processamento;

import fotomos.dominio.ImagemRGB;
import fotomos.dominio.LinhaCostura;
import fotomos.dominio.NoArvore;
import fotomos.dominio.Ponto;
import java.awt.Rectangle;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Busca a melhor linha de costura sobre uma {@link ImagemCorrelacao} usando
 * morfologia matemática: watershed com marcadores e reconstrução, segundo os
 * algoritmos de Meyer, aplicados recursivamente.
 *
 * <p>Cada passo marca as bordas da interseção que pertencem a cada imagem,
 * calcula o watershed a partir dessas marcas e extrai a linha de costura
 * resultante. A linha divide a região em duas; cada lado é usado, já marcado,
 * para gerar um novo passo. A recursão forma uma árvore binária
 * ({@link NoArvore}) e para quando a linha piora, se repete num ancestral ou
 * a profundidade chega a {@value #NIVEL_MAXIMO}. A linha de maior valor,
 * segundo a {@link AvaliacaoCostura} escolhida, é a melhor linha.
 *
 * <p>Uma instância guarda o estado de uma correlação e não deve ser usada por
 * mais de uma thread ao mesmo tempo.
 *
 * @author Luiz Eduardo da Silva
 */
public final class ReconstrucaoRecursiva {

  private static final Logger LOG = Logger.getLogger(ReconstrucaoRecursiva.class.getName());

  /** Profundidade máxima da árvore de linhas de costura. */
  public static final int NIVEL_MAXIMO = 15;

  /** Marca da região que vem da imagem 1. */
  static final int MARCA_1 = 1;
  /** Marca da região que vem da imagem 2. */
  static final int MARCA_2 = 2;
  /** Marca da borda da interseção, quando a costura é exibida no mosaico. */
  static final int MARCA_BORDA = -1;
  private static final int NA_FILA = 3;
  private static final int DIVISOR = 4;
  private static final int PROCESSADO = 2;

  /** Vizinhança 4: direita, cima, esquerda, baixo (a ordem afeta o resultado). */
  private static final int[][] VIZINHOS_4 = {{0, 1}, {-1, 0}, {0, -1}, {1, 0}};
  /** Vizinhança 8 usada para percorrer a linha de costura, na ordem original. */
  private static final int[][] VIZINHOS_8 = {
    {0, 1}, {-1, 0}, {0, -1}, {1, 0}, {-1, 1}, {-1, -1}, {1, -1}, {1, 1}
  };

  private final ImagemCorrelacao correlacao;
  private final int w;
  private final int h;
  private final int[] ic;
  private final Rectangle r1;
  private final Rectangle r2;
  private final int px;
  private final int py;

  /** Imagem de marcação (M). */
  private final int[] marcacao;
  /** Imagem watershed (W): 1 nos divisores de águas. */
  private final int[] divisores;
  /** Imagem reconstruída (R). */
  private final int[] reconstruida;
  /** Todas as linhas de costura encontradas (T). */
  private final int[] todasCosturas;

  private float maiorValor;
  private LinhaCostura melhorLinha;
  private NoArvore raiz;

  /**
   * Prepara a busca sobre uma imagem de correlação.
   *
   * @param correlacao imagem de correlação calculada
   */
  public ReconstrucaoRecursiva(ImagemCorrelacao correlacao) {
    this.correlacao = correlacao;
    this.w = correlacao.getLargura();
    this.h = correlacao.getAltura();
    this.ic = correlacao.valores();
    this.r1 = correlacao.getRetangulo1();
    this.r2 = correlacao.getRetangulo2();
    this.px = correlacao.getOrigem().x;
    this.py = correlacao.getOrigem().y;
    this.marcacao = new int[w * h];
    this.divisores = new int[w * h];
    this.reconstruida = new int[w * h];
    this.todasCosturas = new int[w * h];
  }

  /**
   * Executa a reconstrução recursiva. Pode levar bastante tempo: não chame na
   * thread da interface gráfica.
   *
   * @param avaliacao forma de avaliar cada linha de costura
   */
  public void executar(AvaliacaoCostura avaliacao) {
    Arrays.fill(todasCosturas, 0);
    maiorValor = -1;
    melhorLinha = null;
    fazMarcacao(null, 0, false);
    reconstrucao();
    raiz = recursao(null, 0, 0, "0", null, 0, avaliacao);
    LOG.info(() -> "Reconstrução recursiva (" + avaliacao.name() + "): "
        + raiz.contarNos() + " nós, melhor valor = " + maiorValor);
    if (LOG.isLoggable(Level.FINE)) {
      LOG.fine("Árvore:\n" + raiz.descrever());
    }
  }

  /**
   * Imagem de correlação usada.
   *
   * @return a imagem de correlação
   */
  public ImagemCorrelacao getCorrelacao() {
    return correlacao;
  }

  /**
   * Melhor linha de costura encontrada pela última execução.
   *
   * @return a melhor linha, ou {@code null} se nenhuma linha melhorou o
   *         resultado inicial
   */
  public LinhaCostura getMelhorLinha() {
    return melhorLinha;
  }

  /**
   * Raiz da árvore de linhas de costura da última execução.
   *
   * @return a raiz, ou {@code null} se ainda não houve execução
   */
  public NoArvore getRaiz() {
    return raiz;
  }

  /**
   * Imagem de correlação com todas as linhas de costura encontradas, em preto,
   * e a melhor linha, em vermelho.
   *
   * @return a imagem para exibição
   */
  public ImagemRGB imagemComCosturas() {
    int[] pixels = new int[w * h];
    for (int k = 0; k < w * h; k++) {
      pixels[k] = todasCosturas[k] == 1 ? 0xff000000 : ImagemCorrelacao.cinza(ic[k]);
    }
    if (melhorLinha != null) {
      for (Ponto p : melhorLinha.pontos()) {
        pixels[p.indice(w)] = 0xffff0000;
      }
    }
    return ImagemRGB.dePixels("correlacao", w, h, pixels);
  }

  /**
   * Marcação da região de interseção para montar o mosaico: cada pixel recebe
   * {@link #MARCA_1} (vem da imagem 1), {@link #MARCA_2} (vem da imagem 2),
   * 0 (sobre a costura) ou {@link #MARCA_BORDA}.
   *
   * @param marcarBorda se a borda da interseção deve ser marcada
   * @return a marcação, linha a linha, com o tamanho da imagem de correlação
   * @throws IllegalStateException se não houver melhor linha
   */
  public int[] marcacaoParaMosaico(boolean marcarBorda) {
    if (melhorLinha == null) {
      throw new IllegalStateException("Nenhuma linha de costura foi encontrada");
    }
    fazMarcacao(melhorLinha, 3, marcarBorda);
    return marcacao.clone();
  }

  // ---------------------------------------------------------------------
  // Recursão
  // ---------------------------------------------------------------------

  /** Um passo da reconstrução recursiva, em pré-ordem. */
  private NoArvore recursao(LinhaCostura linha, int nivel, int fase, String id,
      NoArvore pai, float valorPai, AvaliacaoCostura avaliacao) {
    LOG.finer(() -> "Nível " + nivel);
    fazMarcacao(linha, fase, false);
    costura();

    LinhaCostura lc = extrairLinha();
    float valor = avaliacao.avaliar(lc, ic, w);
    NoArvore no = new NoArvore(id, pai, lc, valor, pontosRuins(lc), noCaminho(lc, pai));

    if (nivel < NIVEL_MAXIMO && !no.estaNoCaminho()
        && (valorPai < valor || no.temPontosRuins())) {
      if (maiorValor < valor) {
        maiorValor = valor;
        melhorLinha = lc;
      }
      NoArvore cima = recursao(lc, nivel + 1, 1, id + "1", no, valor, avaliacao);
      NoArvore baixo = recursao(lc, nivel + 1, 2, id + "2", no, valor, avaliacao);
      no.setFilhos(cima, baixo);
    }
    return no;
  }

  /**
   * Uma linha tem pontos ruins quando os pontos têm valor até 1 na imagem
   * reconstruída. Como no original, o percentual é uma divisão inteira, então
   * na prática a linha só é ruim se todos os pontos forem ruins.
   */
  private boolean pontosRuins(LinhaCostura linha) {
    if (linha.vazia()) {
      return false;
    }
    int conta = 0;
    for (Ponto p : linha.pontos()) {
      if (reconstruida[p.indice(w)] <= 1) {
        conta++;
      }
    }
    float percentual = conta / linha.tamanho();
    return percentual > 0.1;
  }

  /** Indica se a mesma linha já apareceu em algum ancestral. */
  private static boolean noCaminho(LinhaCostura linha, NoArvore ancestral) {
    for (NoArvore a = ancestral; a != null; a = a.getPai()) {
      if (a.getLinhaCostura().equals(linha)) {
        return true;
      }
    }
    return false;
  }

  // ---------------------------------------------------------------------
  // Marcação
  // ---------------------------------------------------------------------

  /**
   * Cria a imagem de marcação. Pixels da borda da interseção que estão dentro
   * de cada imagem e têm correlação 0 recebem a marca daquela imagem. A fase
   * diz quais lados da linha de costura são preenchidos:
   * 0 = nenhum (início); 1 = lado da marca 1; 2 = lado da marca 2;
   * 3 = os dois lados (montagem do mosaico).
   */
  private void fazMarcacao(LinhaCostura linha, int fase, boolean marcarBorda) {
    Arrays.fill(divisores, 0);
    Arrays.fill(marcacao, 0);
    if (fase != 0) {
      for (Ponto p : linha.pontos()) {
        divisores[p.indice(w)] = 1;
      }
    }
    marcarBordas(MARCA_1, MARCA_2);
    if (fase == 1 || fase == 3) {
      preencher(MARCA_1);
    }
    if (fase == 2 || fase == 3) {
      preencher(MARCA_2);
    }
    if (marcarBorda) {
      marcarBordas(MARCA_BORDA, MARCA_BORDA);
    }
  }

  private void marcarBordas(int marca1, int marca2) {
    for (int i = 0, y = py; i < h; i++, y++) {
      int esquerda = i * w;
      int direita = i * w + w - 1;
      if (dentro(r1, y, px) && ic[esquerda] == 0) {
        marcacao[esquerda] = marca1;
      }
      if (dentro(r1, y, px + w - 1) && ic[direita] == 0) {
        marcacao[direita] = marca1;
      }
      if (dentro(r2, y, px) && ic[esquerda] == 0) {
        marcacao[esquerda] = marca2;
      }
      if (dentro(r2, y, px + w - 1) && ic[direita] == 0) {
        marcacao[direita] = marca2;
      }
    }
    for (int j = 0, x = px; j < w; j++, x++) {
      int cima = j;
      int baixo = (h - 1) * w + j;
      if (dentro(r1, py, x) && ic[cima] == 0) {
        marcacao[cima] = marca1;
      }
      if (dentro(r1, py + h - 1, x) && ic[baixo] == 0) {
        marcacao[baixo] = marca1;
      }
      if (dentro(r2, py, x) && ic[cima] == 0) {
        marcacao[cima] = marca2;
      }
      if (dentro(r2, py + h - 1, x) && ic[baixo] == 0) {
        marcacao[baixo] = marca2;
      }
    }
  }

  /** Indica se o ponto está dentro do retângulo, sem contar a borda de 1 pixel. */
  private static boolean dentro(Rectangle r, int linha, int coluna) {
    return linha >= r.y + 1 && linha <= r.y + r.height - 2
        && coluna >= r.x + 1 && coluna <= r.x + r.width - 2;
  }

  /**
   * Preenche, em largura, a região alcançável a partir dos pixels da borda
   * com a marca dada, sem atravessar a linha de costura guardada na imagem
   * watershed.
   */
  private void preencher(int marca) {
    ArrayDeque<Integer> fila = new ArrayDeque<>();
    for (int x = 1; x < w - 1; x++) {
      if (marcacao[x] == marca) {
        fila.add(x);
      }
      if (marcacao[(h - 1) * w + x] == marca) {
        fila.add((h - 1) * w + x);
      }
    }
    for (int y = 1; y < h - 1; y++) {
      if (marcacao[y * w] == marca) {
        fila.add(y * w);
      }
      if (marcacao[y * w + w - 1] == marca) {
        fila.add(y * w + w - 1);
      }
    }
    while (!fila.isEmpty()) {
      int k = fila.poll();
      marcacao[k] = marca;
      int i = k / w;
      int j = k % w;
      for (int[] d : VIZINHOS_4) {
        int y = i + d[0];
        int x = j + d[1];
        if (y >= 0 && y < h && x >= 0 && x < w) {
          int n = y * w + x;
          if (marcacao[n] != marca && divisores[n] == 0) {
            marcacao[n] = marca;
            fila.add(n);
          }
        }
      }
    }
  }

  // ---------------------------------------------------------------------
  // Watershed e reconstrução (Meyer)
  // ---------------------------------------------------------------------

  /**
   * Watershed com marcadores (Meyer): as marcas 1 e 2 crescem pela imagem de
   * correlação, em ordem de nível de cinza. Onde as duas se encontram fica o
   * divisor de águas, que forma a linha de costura.
   */
  private void costura() {
    FilaPrioridade fila = new FilaPrioridade();
    for (int i = 0; i < h; i++) {
      for (int j = 0; j < w; j++) {
        int k = i * w + j;
        if (marcacao[k] == 0 && temVizinhoMarcado(i, j)) {
          marcacao[k] = NA_FILA;
          fila.inserir(ic[k], new Ponto(i, j), false);
          fila.reduzirPrioridade(ic[k]);
        }
      }
    }

    boolean continua = fila.avancar();
    while (continua) {
      Ponto p = fila.retirar();
      int marca = -1;
      boolean divisor = false;
      for (int[] d : VIZINHOS_4) {
        int y = p.linha() + d[0];
        int x = p.coluna() + d[1];
        if (y >= 0 && y < h && x >= 0 && x < w) {
          int m = marcacao[y * w + x];
          if (m == MARCA_1 || m == MARCA_2) {
            if (marca == -1) {
              marca = m;
            } else if (marca != m) {
              divisor = true;
            }
          }
        }
      }
      int k = p.indice(w);
      if (divisor) {
        marcacao[k] = DIVISOR;
        divisores[k] = 1;
      } else {
        marcacao[k] = marca;
        divisores[k] = 0;
        for (int[] d : VIZINHOS_4) {
          int y = p.linha() + d[0];
          int x = p.coluna() + d[1];
          if (y >= 0 && y < h && x >= 0 && x < w && marcacao[y * w + x] == 0) {
            marcacao[y * w + x] = NA_FILA;
            fila.inserir(ic[y * w + x], new Ponto(y, x), true);
          }
        }
      }
      continua = fila.avancar();
    }

    for (int k = 0; k < w * h; k++) {
      if (marcacao[k] == DIVISOR || marcacao[k] == 0) {
        divisores[k] = 1;
        todasCosturas[k] = 1;
      }
    }
  }

  private boolean temVizinhoMarcado(int i, int j) {
    for (int[] d : VIZINHOS_4) {
      int y = i + d[0];
      int x = j + d[1];
      if (y >= 0 && y < h && x >= 0 && x < w) {
        int m = marcacao[y * w + x];
        if (m == MARCA_1 || m == MARCA_2) {
          return true;
        }
      }
    }
    return false;
  }

  /**
   * Reconstrução (Meyer) da imagem de correlação a partir dos pixels
   * marcados: cada pixel recebe o menor nível máximo de um caminho até um
   * marcador.
   */
  private void reconstrucao() {
    int[] controle = new int[w * h];
    FilaPrioridade fila = new FilaPrioridade();
    for (int i = 0; i < h; i++) {
      for (int j = 0; j < w; j++) {
        int k = i * w + j;
        if (marcacao[k] != 0) {
          fila.inserir(0, new Ponto(i, j), false);
          fila.reduzirPrioridade(0);
          reconstruida[k] = 0;
        } else {
          reconstruida[k] = 255;
        }
      }
    }

    boolean continua = fila.avancar();
    while (continua) {
      Ponto p = fila.retirar();
      int k = p.indice(w);
      if (controle[k] != PROCESSADO) {
        controle[k] = PROCESSADO;
        for (int[] d : VIZINHOS_4) {
          int y = p.linha() + d[0];
          int x = p.coluna() + d[1];
          if (y >= 0 && y < h && x >= 0 && x < w && controle[y * w + x] == 0) {
            int n = y * w + x;
            int v = Math.max(reconstruida[k], ic[n]);
            reconstruida[n] = v;
            fila.inserir(v, new Ponto(y, x), true);
            controle[n] = 1;
          }
        }
      }
      continua = fila.avancar();
    }
  }

  // ---------------------------------------------------------------------
  // Extração da linha de costura
  // ---------------------------------------------------------------------

  /**
   * Percorre a linha de costura na imagem watershed, a partir do primeiro
   * ponto encontrado na borda (cima, direita, baixo, esquerda), até chegar a
   * outro ponto da borda. Os pontos percorridos recebem -1 na imagem
   * watershed, como no original.
   */
  private LinhaCostura extrairLinha() {
    int[] im = divisores;
    int i = 0;
    int j = 0;
    boolean achou = false;
    for (int x = 0; x < w && !achou; x++) {
      if (im[x] != 0) {
        achou = true;
        i = 0;
        j = x;
      }
    }
    for (int y = 1; y < h && !achou; y++) {
      if (im[y * w + w - 1] != 0) {
        achou = true;
        i = y;
        j = w - 1;
      }
    }
    for (int x = w - 2; x >= 0 && !achou; x--) {
      if (im[(h - 1) * w + x] != 0) {
        achou = true;
        i = h - 1;
        j = x;
      }
    }
    for (int y = h - 2; y >= 0 && !achou; y--) {
      if (im[y * w] != 0) {
        achou = true;
        i = y;
        j = 0;
      }
    }
    if (!achou) {
      LOG.fine("Não achou o começo da linha de costura");
      return new LinhaCostura(List.of());
    }

    List<Ponto> pontos = new ArrayList<>();
    pontos.add(new Ponto(i, j));
    im[i * w + j] = -1;
    boolean fim = false;
    while (!fim) {
      boolean encontrou = false;
      for (int[] d : VIZINHOS_8) {
        int y = i + d[0];
        int x = j + d[1];
        if (y >= 0 && y < h && x >= 0 && x < w && im[y * w + x] == 1) {
          encontrou = true;
          fim = naBorda(x, y);
          i = y;
          j = x;
          break;
        }
      }
      if (encontrou) {
        pontos.add(new Ponto(i, j));
        im[i * w + j] = -1;
      } else {
        fim = true;
        final int pi = i;
        final int pj = j;
        LOG.fine(() -> "Linha de costura parou no ponto (" + pi + "," + pj + ")");
      }
    }
    return new LinhaCostura(pontos);
  }

  private boolean naBorda(int x, int y) {
    return x == 0 || y == 0 || x == w - 1 || y == h - 1;
  }
}
