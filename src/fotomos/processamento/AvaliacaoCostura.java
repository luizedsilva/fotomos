package fotomos.processamento;

import fotomos.dominio.LinhaCostura;
import fotomos.dominio.Ponto;

/**
 * Estratégias para dar um valor a uma linha de costura a partir dos valores
 * da imagem de correlação sobre os pontos da linha (padrão <em>Strategy</em>).
 * A reconstrução recursiva escolhe a linha de maior valor.
 *
 * <p>As divisões inteiras da versão original foram mantidas para preservar os
 * resultados.
 *
 * @author Luiz Eduardo da Silva
 */
public enum AvaliacaoCostura {

  /** Média dos valores: <code>1/n &Sigma; f(x<sub>i</sub>)</code>. */
  MEDIA("with 1/n Σ f(x_i)", "Σf/n") {
    @Override
    float calcular(Estatisticas e) {
      return (float) e.soma / e.quantidade;
    }
  },

  /**
   * Média dividida pela variação total:
   * <code>1/n &Sigma; f(x<sub>i</sub>) / &Sigma; |f(x<sub>i</sub>) - f(x<sub>i-1</sub>)|</code>.
   */
  MEDIA_POR_VARIACAO("with 1/n Σ f(x_i) / Σ |f(x_i)-f(x_(i-1))|", "Σf/n / Σ|Δf|") {
    @Override
    float calcular(Estatisticas e) {
      if (e.somaDiferencas == 0) {
        return (float) e.soma / e.quantidade;
      }
      return (float) (e.soma / e.somaDiferencas) / e.quantidade;
    }
  },

  /** Inverso da amplitude: <code>1 / (MAX - MIN)</code>. */
  INVERSO_AMPLITUDE("with 1 / (MAX - MIN)", "1/(MAX−MIN)") {
    @Override
    float calcular(Estatisticas e) {
      return (float) 1 / (e.maximo - e.minimo);
    }
  },

  /** Média dividida pela amplitude: <code>1/n &Sigma; f(x<sub>i</sub>) / (MAX - MIN)</code>. */
  MEDIA_POR_AMPLITUDE("with 1/n Σ f(x_i) / (MAX - MIN)", "Σf/n / (MAX−MIN)") {
    @Override
    float calcular(Estatisticas e) {
      if (e.maximo - e.minimo == 0) {
        return (float) e.soma / e.quantidade;
      }
      return (e.soma / (e.maximo - e.minimo)) / e.quantidade;
    }
  };

  private final String rotulo;
  private final String nomeCurto;

  AvaliacaoCostura(String rotulo, String nomeCurto) {
    this.rotulo = rotulo;
    this.nomeCurto = nomeCurto;
  }

  /**
   * Nome curto da avaliação, para resumos.
   *
   * @return o nome curto
   */
  public String getNomeCurto() {
    return nomeCurto;
  }

  /**
   * Texto exibido no menu para esta avaliação.
   *
   * @return o rótulo da avaliação
   */
  public String getRotulo() {
    return rotulo;
  }

  /**
   * Calcula o valor de uma linha de costura.
   *
   * @param linha   linha a avaliar
   * @param valores valores da imagem de correlação, linha a linha
   * @param largura largura da imagem de correlação
   * @return o valor da linha; 0 se a linha estiver vazia
   */
  public float avaliar(LinhaCostura linha, int[] valores, int largura) {
    if (linha.vazia()) {
      return 0;
    }
    return calcular(new Estatisticas(linha, valores, largura));
  }

  abstract float calcular(Estatisticas e);

  /** Soma, variação, máximo e mínimo dos valores sobre a linha. */
  static final class Estatisticas {
    int soma;
    int somaDiferencas;
    int quantidade;
    int maximo = 0;
    int minimo = 255;

    Estatisticas(LinhaCostura linha, int[] valores, int largura) {
      int ultimo = -1;
      for (Ponto p : linha.pontos()) {
        int valor = valores[p.indice(largura)];
        maximo = Math.max(maximo, valor);
        minimo = Math.min(minimo, valor);
        if (ultimo != -1) {
          somaDiferencas += Math.abs(ultimo - valor);
        }
        soma += valor;
        quantidade++;
        ultimo = valor;
      }
    }
  }
}
