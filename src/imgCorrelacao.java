/**------------------------------------------------------------------------
  * FOTOMOSAICO DE IMAGENS MULTIESPECTRAIS USANDO MORFOLOGIA MATEMATICA.
  * -------------------------------------------------------------------
  * Define a classe imgCorrelacao que e' utilizada para medir a correlacao
  * entre as imagens na regiao de intersecao e e' tambem utilizada para
  * executar as principais operacoes como Reconstrucao Recursiva.
  *
  * @author Luiz Eduardo da Silva
  * @version 1.00, 15 Setembro 1997
  +------------------------------------------------------------------------*/

import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;

//--------------------------------------------------------------------
// Painel e Canvas onde e' apresentada a imagem de Correlacao
//--------------------------------------------------------------------
public class imgCorrelacao extends Frame {
  imgCanvas imgC;
  imgCorrelacao () {
    setTitle ("Correlation Image");
    setLayout (new BorderLayout());
    imgC = new imgCanvas(this);
    add ("Center", imgC);
    pack();

  }
}

class imgCanvas extends Canvas {
  Image img;    /*-- Imagem de correlacao que e' apresentada                   --*/
  int[] IC;    /*-- Valores numericos da imagem de correlacao            --*/
  int[] M;     /*-- Imagem que marca as bordas da img. Correlacao      --*/
  int[] W;     /*-- Imagem Watershed                           --*/
  int[] R;     /*-- Imagem Reconstruida                   --*/
  int[] T;     /*-- Todas as linhas de costura                      --*/
  int[] imgIC;  /*-- Tres bandas da imagem de correlacao            --*/
  int w, h,    /*-- Dimensoes da imagem de correlacao               --*/
      px, py,  /*-- Coordenadas da imagem de inter. na janela.   --*/
      x1, y1,  /*-- posicao da imagem 1           --*/
      h1, w1,  /*-- dimensoes da imagem 1              --*/
      x2, y2,  /*-- posicao da imagem 2           --*/
      h2, w2;  /*-- dimensoes da imagem 2              --*/
  pto[] F;
  boolean Ok;
  regiaoCostura sr;
  imgCorrelacao f;
  noArv raiz;
  float MaiorValor;    /*-- Maior valor obtido por uma linha de costura --*/
  linha melhorLinha;

  imgCanvas (imgCorrelacao f) {
    setSize (150,150);
    Ok = false;
    this.f = f;
    raiz = new noArv();
  }

  public void paint (Graphics g) {
    if (Ok) {
      if (img == null)
     img = createImage (new MemoryImageSource(w, h ,imgIC, 0,w));
      g.drawImage (img, 0, 0, this);
    }
  }

  public void salvaImagem () throws IOException {
    int r, g, b;
    //PrintStream ps=new PrintStream (new FileOutputStream ("correlacao.ppm"));
    PrintWriter ps = new PrintWriter (new FileOutputStream ("correlacao.ppm"));
    ps.println ("P3");
    ps.println ("# CREATOR: Fotomosaic using JAVA - by Luiz Eduardo NOV/1997");
    ps.println (w+" "+h);
    ps.println ("255");
    for (int i = 0, conta = 0; i < w * h; ++i) {
      r = (imgIC[i] >> 16) & 0xff;
      g = (imgIC[i] >> 8) & 0xff;
      b = (imgIC[i]) & 0xff;
      ps.print (r+" "+g+" "+b+" ");
      if (conta == 4) {
         ps.println ();
      }      
      conta = (conta == 4) ? 0 : conta + 1;
    }
    ps.close();
    System.out.println ("Terminou de Salvar <correlacao.ppm>");
  }

/*+-----------------------------------------------------------------------+
  | Metodo que PREENCHE uma regiao. Implementa uma varredura largura    |
  | primeiro para preencher uma regiao usando como limitante a linha    |
  | de costura armazenada na imagem watershed (W).                 |
  +-----------------------------------------------------------------------+*/
  public void floodfill (int marca) {
    int com = 0, fim = 0, nro_ptos = 0, tam, x, y;
    pto p, q;
    tam = w * h;
    F = new pto[w * h];

    for (x = 1; x < w-1; x++) {
      if (M[x] == marca) {
     p = new pto();
     p.i = 0;
     p.j = x;
     F[fim++] = p;
     nro_ptos++;
      }
      if (M[(h-1)*w+x] == marca) {
     p = new pto();
     p.i = h-1;
     p.j = x;
     F[fim++] = p;
     nro_ptos++;
      }
    }
    for (y = 1; y < h-1; y++) {
      if (M[y*w] == marca) {
     p = new pto();
     p.i = y;
     p.j = 0;
     F[fim++] = p;
     nro_ptos++;
      }
      if (M[y*w+w-1] == marca) {
     p = new pto();
     p.i = y;
     p.j = w-1;
     F[fim++] = p;
     nro_ptos++;
      }
    }

    while (nro_ptos != 0 && nro_ptos <= tam) {
      p = F[com];
      nro_ptos--;
      com = (com + 1) % tam;

      M[p.i*w+p.j] = marca;

      /*--- Vizinho CIMA ---*/
      y = p.i-1;
      x = p.j;
      if (y >= 0 && M[y*w+x] != marca && W[y*w+x] == 0) {
     q = new pto();
     q.i = y;
     q.j = x;
     F[fim] = q;
     fim = (fim + 1) % tam;
     nro_ptos++;
     M[y*w+x] = marca;
      }
      /*--- Vizinho ESQUERDO ---*/
      y = p.i;
      x = p.j-1;
      if (x >= 0 && M[y*w+x] != marca && W[y*w+x] == 0) {
     q = new pto();
     q.i = y;
     q.j = x;
     F[fim] = q;
     fim = (fim + 1) % tam;
     nro_ptos++;
     M[y*w+x] = marca;
      }
      /*--- Vizinho BAIXO ---*/
      y = p.i+1;
      x = p.j;
      if (y < h && M[y*w+x] != marca && W[y*w+x] == 0) {
     q = new pto();
     q.i = y;
     q.j = x;
     F[fim] = q;
     fim = (fim + 1) % tam;
     nro_ptos++;
     M[y*w+x] = marca;
      }
      /*--- Vizinho DIREITO ---*/
      y = p.i;
      x = p.j+1;
      if (x < w && M[y*w+x] != marca && W[y*w+x] == 0) {
     q = new pto();
     q.i = y;
     q.j = x;
     F[fim] = q;
     fim = (fim + 1) % tam;
     nro_ptos++;
     M[y*w+x] = marca;
      }
    }
  }

  public boolean estaEm (int i, int j, int y, int x, int h, int w) {
    if (i >= y+1 && i <= y + h - 2 && j >= x + 1 && j <= x + w - 2)
      return true;
    return false;
  }

/*+------------------------------------------------------------------------+
  | Cria uma imagem de MARCACAO onde um dos lados do mosaico (acima ou     |
  | abaixo) e' considerado ja' marcado ou nao. O parametro fase determina  |
  | isto:                                                                  |
  | FASE = 0 nenhum dos lados estao marcados (INICIO)                      |
  | FASE = 1 o lado correspondente a marca 1 ate' a costura sera' marcada. |
  | FASE = 2 o lado correspondente a marca 2 ate' a costura sera' marcada. |
  | FASE = 3 os dois lados sao marcados para montagem do mosaico.          |
  +------------------------------------------------------------------------+*/
  public void fazMarcacao (linha linhaCostura, int fase, boolean marcaborda) {
    int i, j, y, x, i1, j1, i2, j2, marca;
    boolean muda, achou;
    no aux;
    for (i = 0; i < h; i++)
      for (j = 0; j < w; j++) {
        W[i*w+j] = 0;
        M[i*w+j] = 0;
      }
    
    if (fase != 0) {
      aux = linhaCostura.com;
      while (aux != null) {
        i = aux.p.i;
        j = aux.p.j;
        W[i*w+j] = 1;
        aux = aux.prox;
      }
    }
    
    for (i=0, y=py; i < h; i++, y++) {
      if (estaEm (y,px,    y1,x1,h1,w1) && IC[i*w]==0) M[i*w]=1;
      if (estaEm (y,px+w-1,y1,x1,h1,w1) && IC[i*w+w-1]==0) M[i*w+w-1]=1;
      if (estaEm (y,px,    y2,x2,h2,w2) && IC[i*w]==0) M[i*w] = 2;
      if (estaEm (y,px+w-1,y2,x2,h2,w2) && IC[i*w+w-1]==0) M[i*w+w-1]=2;
    }
    
    for (j=0, x=px; j < w; j++, x++) {
      if (estaEm (py,    x,y1,x1,h1,w1) && IC[j]==0)           M[j]=1;
      if (estaEm (py+h-1,x,y1,x1,h1,w1) && IC[(h-1)*w+j]==0) M[(h-1)*w+j]=1;
      if (estaEm (py,    x,y2,x2,h2,w2) && IC[j]==0)        M[j] = 2;
      if (estaEm (py+h-1,x,y2,x2,h2,w2) && IC[(h-1)*w+j]==0) M[(h-1)*w+j]=2;
    }

    if (fase == 1 || fase == 3)
      floodfill (1);
    if (fase == 2 || fase == 3)
      floodfill (2);

    if (marcaborda) {
      for (i=0, y=py; i < h; i++, y++) {
     if (estaEm (y,px,     y1,x1,h1,w1) && IC[i*w]==0) M[i*w]=-1;
     if (estaEm (y,px+w-1,y1,x1,h1,w1) && IC[i*w+w-1]==0) M[i*w+w-1]=-1;
     if (estaEm (y,px,     y2,x2,h2,w2) && IC[i*w]==0) M[i*w] = -1;
     if (estaEm (y,px+w-1,y2,x2,h2,w2) && IC[i*w+w-1]==0) M[i*w+w-1]=-1;
      }
      
      for (j=0, x=px; j < w; j++, x++) {
     if (estaEm (py,    x,y1,x1,h1,w1) && IC[j]==0)            M[j]=-1;
     if (estaEm (py+h-1,x,y1,x1,h1,w1) && IC[(h-1)*w+j]==0) M[(h-1)*w+j]=-1;
     if (estaEm (py,    x,y2,x2,h2,w2) && IC[j]==0)         M[j] = -1;
     if (estaEm (py+h-1,x,y2,x2,h2,w2) && IC[(h-1)*w+j]==0) M[(h-1)*w+j]=-1;
      }
    }

  }

/*+-----------------------------------------------------------------------+
  | Metodo que calcula a imagem de correlacao entre as duas imagens do    |
  | mosaico. Usamos aqui a maxima diferenca absoluta pontual das tres ban-|
  | das da imagem (R,G,B).                                                |
  | TIPO = 1 maxima diferenca nas tres bandas.                            |
  | TIPO = 2 diferenca ponderada (SHIREN).                                |
  | TIPO = 3 maxima diferenca no modelo Luv.                              |
  +-----------------------------------------------------------------------+*/
  public void medeCorrelacao ( fotomosCanvas fotoC, int tipo, int tamJanela ) {
    int sx, sy,   /*-- pontos iniciais do fotomosaico    --*/
      sx1, sy1, /*-- pontos iniciais na imagem 1    --*/
      sx2, sy2, /*-- pontos iniciais na imagem 2    --*/
      i, j, i1, j1, i2, j2, a, r, g, b, 
      r1, g1, b1, r2, g2, b2, maior, l1, l2, x, y, t, c, 
      maiorvalor, r1aux, g1aux, b1aux, r2aux, g2aux, b2aux;
    double L, u, v, Laux, uaux, vaux, X, Y, Z, Xaux, Yaux, Zaux; 
    boolean interOk;
    int[] ICaux;

    if (fotoC.Ok1 && fotoC.Ok2) {
      MaiorValor = -1; /*--- Inicializa o indicador da melhor costura ---*/
      melhorLinha = null;
      x1 = fotoC.x1;
      y1 = fotoC.y1;
      w1 = fotoC.w1;
      h1 = fotoC.h1;
      x2 = fotoC.x2;
      y2 = fotoC.y2;
      w2 = fotoC.w2;
      h2 = fotoC.h2;
      sr = new regiaoCostura();
      interOk = sr.CalcIntersect (x1,y1,w1,h1,x2,y2,w2,h2);
      if (interOk) {
     w = Math.min (x1+w1, x2+w2) - Math.max (x1,x2);
     h = Math.min (y1+h1, y2+h2) - Math.max (y1,y2);
     sx = Math.max (x1,x2);
     px = sx;
     sy = Math.max (y1,y2);
     py = sy;
     sx1 = sx - x1;
     sy1 = sy - y1;
     sx2 = sx - x2;
     sy2 = sy - y2;
     //System.out.println ("Dim. Img. Correlacao = "+w+","+h);
     //System.out.println ("Pontos iniciais na Imagem 1 ("+sx1+","+sy1+")");
     //System.out.println ("Pontos iniciais na Imagem 2 ("+sx2+","+sy2+")");
     
     //f.setSize (w+50, h+50);
     f.setSize (w+8, h+27);
     setSize (w, h); 
     Ok = false;
     img = null;
     
     IC    = new int[w * h];
     ICaux    = new int[w * h];
     imgIC    = new int[w * h];
     M     = new int[w * h];
     T     = new int[w * h];
     W     = new int[w * h];
     
     //System.out.println ("E X T R E M O S");
     //System.out.println ("---------------");

     maiorvalor = 0;
     L = u = v = Laux = vaux = uaux = X = Y = Z = Xaux = Yaux = Zaux = 0;
     r1aux = g1aux = b1aux = r2aux = g2aux = b2aux = 0;

     for (i = 0, i1 = sy1, i2 = sy2; i < h; i++, i1++, i2++)
       for (j = 0, j1 = sx1, j2 = sx2; j < w; j++, j1++, j2++) {

         r1 = (fotoC.P1[i1*w1+j1] >> 16) & 0xff;
         g1 = (fotoC.P1[i1*w1+j1] >> 8) & 0xff;
         b1 = (fotoC.P1[i1*w1+j1]) & 0xff;
         
         r2 = (fotoC.P2[i2*w2+j2] >> 16) & 0xff;
         g2 = (fotoC.P2[i2*w2+j2] >> 8) & 0xff;
         b2 = (fotoC.P2[i2*w2+j2]) & 0xff;
         
         maior = 255;
         if (tipo == 1) {
           r = Math.abs (r1 - r2);
           g = Math.abs (g1 - g2);
           b = Math.abs (b1 - b2);
           maior = Math.max (r, g);
           maior = Math.max (maior, b);
         }
         if (tipo == 2) {
           // r = Math.abs (r1*r1 - r2*r2);
           // g = Math.abs (g1*g1 - g2*g2);
           // b = Math.abs (b1*b1 - b2*b2);
           // maior = (int)((r + g + b) / 2)*255 / 97538;
           //System.out.print (maior+ "   ");
           r = (r1-r2)*(r1-r2);
           g = (g1-g2)*(g1-g2);
           b = (b1-b2)*(b1-b2);
           maior = (int) Math.sqrt ((double)r+g+b);
         }
         
         if (tipo == 3) {
           double Yo, ulinhao, vlinhao, ulinha, vlinha, 
          L1, u1, v1, L2, u2, v2;
           Yo = 1;
           ulinhao = 0.201;
           vlinhao = 0.461;
           
           X = 0.62*(r1) + 0.17*(g1) + 0.18*(b1);
           Y = 0.31*(r1) + 0.59*(g1) + 0.11*(b1);
           Z = 0.066*(g1) + 1.02*(b1);
           
           if (X == 0 && Y == 0 && Z == 0) {
          ulinha = 0;
          vlinha = 0;
           }
           else {
          ulinha = 4*X / (X + 15*Y + 3*Z);
          vlinha = 9*Y / (X + 15*Y + 3*Z);
           }
           
           L1 = Math.pow (25*(100*Y/Yo), 1/3) - 16;
           u1 = 13*L1*(ulinha-ulinhao);
           v1 = 13*L1*(vlinha-vlinhao);
           
           X = 0.62*(r2) + 0.17*(g2) + 0.18*(b2);
           Y = 0.31*(r2) + 0.59*(g2) + 0.11*(b2);
           Z = 0.066*(g2) + 1.02*(b2);

           if (X == 0 && Y == 0 && Z == 0) {
          ulinha = 0;
          vlinha = 0;
           }
           else {
          ulinha = 4*X / (X + 15*Y + 3*Z);
          vlinha = 9*Y / (X + 15*Y + 3*Z);
           }
           
           L2 = Math.pow (25*(100*Y/Yo), 1/3) - 16;
           u2 = 13*L2*(ulinha-ulinhao);
           v2 = 13*L2*(vlinha-vlinhao);
           
           L = (L1-L2)*(L1-L2);
           u = (u1-u2)*(u1-u2);
           v = (v1-v2)*(v1-v2);
           maior = (int) (Math.sqrt ((double)L+u+v));        
           
         }
         if (maior > maiorvalor) {
           maiorvalor = maior;
           Xaux = X;
           Yaux = Y;
           Zaux = Z;
           Laux = L;
           uaux = u;
           vaux = v;
           r1aux = r1;
           g1aux = g1;
           b1aux = b1;
           r2aux = r2;
           g2aux = g2;
           b2aux = b2;
         }
         ICaux[i*w+j]= maior;               ;
         T[i*w+j] = 0;                 
       }
     
     System.out.println ("\n MAIOR VALOR: " + maiorvalor);
     System.out.println ("L1 = "+Laux+"  u1 = "+uaux+"  v1 = "+vaux);
     System.out.println ("X = "+Xaux+"  Y = "+Yaux+"  Z = "+Zaux);
     System.out.println ("r1 = "+r1aux+"  g1 = "+g1aux+"  b1 = "+b1aux);
     System.out.println ("r2 = "+r2aux+"  g2 = "+g2aux+"  b2 = "+b2aux);

     l1 = -(int)(tamJanela-1)/2;
     l2 = (int)(tamJanela-1)/2;
     for (i = 0; i < h; i++)
       for (j = 0; j < w; j++) {
         t = c = 0;
         for (y = l1; y <= l2; y++)
           for (x = l1; x <= l2; x++) {
          if (y+i >= 0 && y+i < h && x+j >= 0 && x+j < w) {
            t += ICaux[(y+i)*w+(x+j)];
            c++;
          }
           }
         if (maiorvalor !=  0)
           IC[i*w+j] = 255 - (int)((255*t/c)/maiorvalor);
         else
           IC[i*w+j] = 255 - (int)(255*t/c);
         a = 255;
         r = g = b = IC[i*w+j];
         imgIC[i*w+j] = (a<<24) | (r<<16) | (g<<8) | b;
       }
     
     for (i = 0; i < h; i++) { 
       if ( sr.PtInSeg(sr.s1,0,i) ||
            sr.PtInSeg(sr.s2,0,i) ||
            sr.PtInSeg(sr.s3,0,i) ||
            sr.PtInSeg(sr.s4,0,i) ) {
         imgIC[i*w] = (255<<24) | (255<<16) | (255<<8) | 255;
         IC[i*w] = 255;
       }
       else {
         imgIC[i*w] = (255<<24) | (0<<16) | (0<<8) | 0;         
         IC[i*w] = 0;
       }
       if ( sr.PtInSeg(sr.s1,w-1,i) ||
            sr.PtInSeg(sr.s2,w-1,i) ||
            sr.PtInSeg(sr.s3,w-1,i) ||
            sr.PtInSeg(sr.s4,w-1,i) ) { 
         imgIC[i*w+w-1] = (255<<24) | (255<<16) | (255<<8) | 255;
         IC[i*w+w-1]=255;
       }
       else { 
         imgIC[i*w+w-1] = (255<<24) | (0<<16) | (0<<8) | 0;    
         IC[i*w+w-1]=0;
       }
     }
     for (j = 0; j < w; j++) {
       if ( sr.PtInSeg(sr.s1,j,0) ||
            sr.PtInSeg(sr.s2,j,0) ||
            sr.PtInSeg(sr.s3,j,0) ||
            sr.PtInSeg(sr.s4,j,0) ) {
         imgIC[j] = (255<<24) | (255<<16) | (255<<8) | 255;
         IC[j] = 255;
       }
       else {
         imgIC[j] = (255<<24) | (0<<16) | (0<<8) | 0;         
         IC[j] = 0;
       }
       if ( sr.PtInSeg(sr.s1,j,h-1) ||
            sr.PtInSeg(sr.s2,j,h-1) ||
            sr.PtInSeg(sr.s3,j,h-1) ||
            sr.PtInSeg(sr.s4,j,h-1) ) {
         imgIC[(h-1)*w+j] = (255<<24) | (255<<16) | (255<<8) | 255; 
         IC[(h-1)*w+j]=255;
       }
       else {
         imgIC[(h-1)*w+j] = (255<<24) | (0<<16) | (0<<8) | 0;
         IC[(h-1)*w+j]=0;
       }
     }
       
      
     //System.out.println ("Terminou de calcular a imagem de correlacao");
     Ok = true;
     repaint ();
      }
      else {
     System.out.println ("Nenhuma intersecao");
      }
    }
  }
  
/*+-----------------------------------------------------------------------+
  | Metodo que implementa o algoritmo de WATERSHED sugerido por Meyer.    |
  +-----------------------------------------------------------------------+*/
  public /*synchronized*/ void costura () {
    if (Ok) {
       int x, y, MARCA;
       boolean FIM, EH_LDA, ACHOU;
       int MARCA_1      = 1;
       int MARCA_2      = 2;
       int ESTA_NA_FILA = 3;
       int WSHED        = 4;

/*---------------------------- Inicializacao -------------------------------*/
       filaPrior f = new filaPrior();
       for (int i = 0; i < h; i++)
          for (int j = 0; j < w; j++) {
         if (M[i*w+j] == 0) {
           ACHOU = false;
           /*--- DIREITA ---*/
           y = i;
           x = j+1;
           if (x < w) {
          if (M[y*w+x] == MARCA_1 || M[y*w+x] == MARCA_2) {
            ACHOU = true;
          }
           }
           /*--- CIMA ---*/
           y = i-1;
           x = j;
           if (y >= 0) {
          if (M[y*w+x] == MARCA_1 || M[y*w+x] == MARCA_2) {
            ACHOU = true;
          }
           }
           /*--- ESQUERDA ---*/
           y = i;
           x = j-1;
           if (x >= 0) {
          if (M[y*w+x] == MARCA_1 || M[y*w+x] == MARCA_2) {
            ACHOU = true;
          }
           }
           /*--- BAIXO ---*/
           y = i+1;
           x = j;
           if (y < h) {
          if (M[y*w+x] == MARCA_1 || M[y*w+x] == MARCA_2) {
            ACHOU = true;
          }
           }
           if (ACHOU) {
          pto p = new pto();
          p.i = i;
          p.j = j;
          // System.out.print ("("+i+","+j+")  ");
          M[i*w+j] = ESTA_NA_FILA;
          f.insere (IC[i*w+j], p, 0);
          if (IC[i*w+j] < f.Max_Prior)
                  f.Max_Prior = IC[i*w+j];
           }
         }
          }
   
/*------------------------ Crescimento dos marcadores ----------------------*/
       FIM = false;
       while (!FIM) {
          pto p = new pto();
          p = f.retira();

          EH_LDA = false;
          MARCA = -1;
          /*--- DIREITA ---*/
          y = p.i;
          x = p.j+1;
          if (x < w) {
             if (M[y*w+x] == MARCA_1 || M[y*w+x] == MARCA_2) {
                if (MARCA == -1)
                   MARCA = M[y*w+x];
                else if (MARCA != M[y*w+x])
                        EH_LDA = true;
             }
          }
          /*--- CIMA ---*/
          y = p.i-1;
          x = p.j;
          if (y >= 0) {
             if (M[y*w+x] == MARCA_1 || M[y*w+x] == MARCA_2) {
                if (MARCA == -1)
                   MARCA = M[y*w+x];
                else if (MARCA != M[y*w+x])
                        EH_LDA = true;
             }
          }
          /*--- ESQUERDA ---*/
          y = p.i;
          x = p.j-1;
          if (x >= 0) {
             if (M[y*w+x] == MARCA_1 || M[y*w+x] == MARCA_2) {
                if (MARCA == -1)
                   MARCA = M[y*w+x];
                else if (MARCA != M[y*w+x])
                        EH_LDA = true;
             }
          }
          /*--- BAIXO ---*/
          y = p.i+1;
          x = p.j;
          if (y < h) {
             if (M[y*w+x] == MARCA_1 || M[y*w+x] == MARCA_2) {
                if (MARCA == -1)
                   MARCA = M[y*w+x];
                else if (MARCA != M[y*w+x])
                        EH_LDA = true;
             }
          }
          y = p.i;
          x = p.j;
          if (EH_LDA) {
             M[y*w+x] = WSHED;
          W[y*w+x] = 1;
       }
          else {
         M[y*w+x] = MARCA;
         W[y*w+x] = 0;
         /*--- DIREITA ---*/
         y = p.i;
         x = p.j+1;
         if (x < w) {
           if (M[y*w+x] == 0) {
                pto q = new pto();
                M[y*w+x] = ESTA_NA_FILA;
                q.i = y;
                q.j = x;
                f.insere (IC[y*w+x], q, 1);
           }
         }
         /*--- CIMA ---*/
         y = p.i-1;
         x = p.j;
         if (y >= 0) {
           if (M[y*w+x] == 0) {
                pto q = new pto();
                M[y*w+x] = ESTA_NA_FILA;
                q.i = y;
                q.j = x;
                f.insere (IC[y*w+x], q, 1);
           }
         }
         /*--- ESQUERDA ---*/
         y = p.i;
         x = p.j-1;
         if (x >= 0) {
           if (M[y*w+x] == 0) {
                pto q = new pto();
                M[y*w+x] = ESTA_NA_FILA;
                q.i = y;
                q.j = x;
                f.insere (IC[y*w+x], q, 1);
           }
         }
         /*--- BAIXO ---*/
         y = p.i+1;
         x = p.j;
         if (y < h) {
           if (M[y*w+x] == 0) {
                pto q = new pto();
                M[y*w+x] = ESTA_NA_FILA;
                q.i = y;
                q.j = x;
                f.insere (IC[y*w+x], q, 1);
           }
         }
       }
          while (f.Max_Prior < f.TAM_FILA  && f.fila_vazia())
              f.Max_Prior++;
          if (f.Max_Prior == f.TAM_FILA)
              FIM = true;
       }
       for (int i = 0; i < h; i++)
         for (int j = 0; j < w; j++) 
           if (M[i*w+j] == WSHED || M[i*w+j] == 0) {
          W[i*w+j] = 1;
          T[i*w+j] = 1;
        }  
    }
  }

/*+-----------------------------------------------------------------------+
  | Metodo que implementa o algoritmo de RECONSTRUCAO sugerido por Meyer. |
  +-----------------------------------------------------------------------+*/
  public /*synchronized*/ void reconstrucao () {
     if (Ok) {
       int x, y, v;
       boolean FIM;
       int ESTA_NA_FILA = 2;
       int[] C = new int[w * h];  /*-- Imagem de Controle -- */
       R = new int[w * h];

/*---------------------------- Inicializacao -------------------------------*/
       filaPrior f = new filaPrior();
       for (int i = 0; i < h; i++)
          for (int j = 0; j < w; j++) {
            C[i*w+j] = 0;
         if (M[i*w+j] != 0) {
           pto p = new pto();
           p.i = i;
           p.j = j;
           f.insere (0, p, 0);
           if (0 < f.Max_Prior)
          f.Max_Prior = 0;
           R[i*w+j] = 0;
         }
         else 
           R[i*w+j] = 255;
          }
   
/*------------------------ Crescimento dos marcadores ----------------------*/
       FIM = false;
       while (!FIM) {
          pto p = new pto();
          p = f.retira();

          y = p.i;
          x = p.j;
          if (C[y*w+x] != ESTA_NA_FILA) {
             C[y*w+x] = ESTA_NA_FILA;
             /*--- DIREITA ---*/
             y = p.i;
             x = p.j+1;
             if (x < w && C[y*w+x] == 0) {
                pto q = new pto();
                v = Math.max (R[p.i*w+p.j], IC[y*w+x]);
                R[y*w+x] = v;
                q.i = y;
                q.j = x;
                f.insere (v, q, 1);
                C[y*w+x] = 1;
             }
             /*--- CIMA ---*/
             y = p.i-1;
             x = p.j;
             if (y >= 0 && C[y*w+x] == 0) {
                pto q = new pto();
                v = Math.max (R[p.i*w+p.j], IC[y*w+x]);
          R[y*w+x] = v;
                q.i = y;
                q.j = x;
                f.insere (v, q, 1);
                C[y*w+x] = 1;
             }
             /*--- ESQUERDA ---*/
             y = p.i;
             x = p.j-1;
             if (x >= 0 && C[y*w+x] == 0) {
                pto q = new pto();
                v = Math.max (R[p.i*w+p.j], IC[y*w+x]);
                R[y*w+x] = v;
                q.i = y;
                q.j = x;
                f.insere (v, q, 1);
                C[y*w+x] = 1;
             }
             /*--- BAIXO ---*/
             y = p.i+1;
             x = p.j;
             if (y < h && C[y*w+x] == 0) {
                pto q = new pto();
                v = Math.max (R[p.i*w+p.j], IC[y*w+x]);
                R[y*w+x] = v;
                q.i = y;
                q.j = x;
                f.insere (v, q, 1);
                C[y*w+x] = 1;
             }
          }
          while (f.Max_Prior < f.TAM_FILA  && f.fila_vazia())
              f.Max_Prior++;
          if (f.Max_Prior == f.TAM_FILA)
              FIM = true;
       }
    }
  }

/*+-------------------------------------------------------------------------+
  | Metodo que monta a imagem com todas as linhas de costura encontradas.   |
  +-------------------------------------------------------------------------+*/
  public /*synchronized*/ void montaImagem () {
    no aux;
    int i, j;
    if (Ok) {
      for (i = 0; i < h; i++)
     for (j = 0; j < w; j++) {
       int alpha, red, green, blue;
       if (T[i*w+j] == 1) {
         red = 0; 
         green = 0;
         blue = 0;
       } else {
         red = IC[i*w+j];
         green = red;
         blue = red;
       }
       alpha = 255;
       imgIC[i*w+j] = (alpha << 24) | (red << 16) | (green << 8) | blue;
     }
      aux = melhorLinha.com;
      while (aux != null) {
        i = aux.p.i;
        j = aux.p.j;
        imgIC[i*w+j] = (255 << 24) | (255 << 16) | (0 << 8) | 0;
        aux = aux.prox;
      }
      img = createImage (new MemoryImageSource (w, h, imgIC, 0, w));
    }
    repaint();
  }

/*+-------------------------------------------------------------------------+
  | Metodo que mostra os valores dos nos da arvore de linhas de costura ge- |
  | rada pelo metodo de reconstrucao recursiva.                             |
  +-------------------------------------------------------------------------+*/
  public void mostraArvore (noArv a, int nivel) {
    int i;
    String ruim, esta;
    if (a != null) {
      mostraArvore (a.cima, nivel+1);
      for (i=0; i<nivel; i++) System.out.print ("   ");
      esta = (a.estaNoCaminho)?"  E<sim>":"  E<nao>";
      ruim = (a.ptosRuins)?    "  R<sim>":"  R<nao>";
      System.out.println (a.id+"   V<" +a.valor+">"+esta+ruim);
      /*
      System.out.println ("<"+a.valor+">");
      */
      mostraArvore (a.baixo, nivel+1);
    }
  }
  
  
/*+-------------------------------------------------------------------------+
  | Metodo de depuracao que mostra a arvore do no atual ate' o no' raiz     |
  +-------------------------------------------------------------------------+*/
  public void mostraAteRaiz (noArv a) {
    linha lc;
    while (a != null) {
      lc = a.linhaCostura;
      System.out.println ("["+a.id+" - "+a.valor+" - "+lc.com+"]");
      a = a.pai;
    }
  }

/*+-----------------------------------------------------------------------+
  | Metodo que calcula um valor para uma linha de costura.                |
  | A estatistica simples que e' utilizada aqui e':                       |
  | TIPO = 1                                                              |
  |      valor = somatorio dos valores da linha / nro. valores            |
  |                                                                       |
  | TIPO = 2                                                              |
  |                     somatorio dos valores da linha                    |
  |      valor = ---------------------------------------------            |
  |              somatorio da diferenca de um valor para outro            |
  |                                                                       |
  | TIPO = 3                                                              |
  |      valor = 1 / (maximo na linha - minimo na linha)                  |
  |                                                                       |
  | TIPO = 4                                                              |
  |                     somatorio dos valores da linha                    |
  |      valor = ---------------------------------------------            |
  |                    maximo na linha - minimo na linha                  |
  +-----------------------------------------------------------------------+*/
  public float calculaValor (linha linhaCostura, int tipo) {
   int i, j, valor, diferenca, soma_valor, soma_diferenca, ultimo, max, min, nro_total_ptos;
   no aux;
   aux = linhaCostura.com;
   soma_valor     = 0;
   soma_diferenca = 0;
   nro_total_ptos = 0;
   ultimo = -1;
   max = 0;
   min = 255;
   while (aux != null) {
     i = aux.p.i;
     j = aux.p.j;
     valor = IC[i*w+j];
     if (valor > max) max = valor;
     if (valor < min) min = valor;
     if (ultimo != -1) 
       diferenca = ultimo - valor;
     else
       diferenca = 0;
     soma_valor     = soma_valor + valor;
     soma_diferenca = soma_diferenca + Math.abs (diferenca);
     nro_total_ptos++;                           
     ultimo = valor;
     aux = aux.prox;
   }
   if (tipo == 1)
     return (float)soma_valor / nro_total_ptos;
   if (tipo == 2) {
     /*
     System.out.println ("Nro Ptos: " + nro_total_ptos);
     System.out.println ("Soma Dif: " + soma_diferenca);
     */
     if (soma_diferenca == 0)
       return (float)soma_valor / nro_total_ptos;
     else
       return (float)(soma_valor/soma_diferenca) / nro_total_ptos;
   }
   if (tipo == 3)
     return (float)1/ (max - min);
   if (tipo == 4) {
     if (max - min == 0)
       return (float)soma_valor / nro_total_ptos;
     else
       return (soma_valor / (max-min)) / nro_total_ptos;
   }
   return 0;
  }

/*+-----------------------------------------------------------------------+
  | Metodo que verifica se os pontos que formam a linha de costura sao    |
  | bons ou ruins. O ponto \'e bom se o seu valor na imagem reconstruida  |
  | e' menor ou igual a 0 (zero).                                             |
  +-----------------------------------------------------------------------+*/
  public boolean pontosRuins (linha linhaCostura) {
    no aux;
    int i, j, conta = 0, tamanho = 0;
    float percentual;
    aux = linhaCostura.com;
    while (aux != null) {
      i = aux.p.i;
      j = aux.p.j;
      if (R[i*w+j] <= 1)
         conta++;
      tamanho++;
      aux = aux.prox;
    }
    percentual = conta / tamanho;
    if (percentual > 0.1)
      return true;
    return false;
  }

/*+-----------------------------------------------------------------------+
  | Metodo que verifica se uma linha de costura ja' aconteceu no mesmo ca-|
  | minho da arvore binaria.                                              |
  +-----------------------------------------------------------------------+*/
  public boolean noCaminho (linha lc, noArv ar) {
    no aux1, aux2;
    int i1, j1, i2, j2;
    boolean esta, fim;
    fim = false;
    esta = false;
    while (ar != null && !fim) {
      aux1 = lc.com;
      aux2 = ar.linhaCostura.com;
      esta = true;
      while (aux1 != null && aux2 != null && esta) {
        i1 = aux1.p.i;
        j1 = aux1.p.j;
        i2 = aux2.p.i;
        j2 = aux2.p.j;
        aux1 = aux1.prox;
        aux2 = aux2.prox;
        //System.out.println ("("+i1+","+j1+") - ("+i2+","+j2+")");
        if (i1 != i2 || j1 != j2)
           esta = false;
      }
      if (aux1 != null || aux2 != null) esta = false;
      ar = ar.pai;
      if (esta) fim = true;
    }
    return esta;
  }
  
  

/*+-------------------------------------------------------------------------+
  | Metodo de RECONSTRUCAO RECURSIVA.                                       |
  | Baseada na rotina de caminhamento PRE_ORDEM em arvore binaria.          |
  +-------------------------------------------------------------------------+*/
  public noArv reconstrucaoRec (linha linhaCostura, int nivel, int fase, 
                    String id, noArv aponta_pai, float valor, int tipo) {
    int i;
    boolean achou, completo; 
    noArv aux;
    String idAux;
    linha lc;
    float val;
  
    System.out.println ("\nN I V E L = "+nivel);
    
    fazMarcacao (linhaCostura, fase, false);
    costura ();
    
    aux = new noArv();
    aux.cima = null;
    aux.baixo= null;
    aux.pai  = aponta_pai;
    lc = new linha ();
    lc.constroi (W, w, h);
    aux.linhaCostura = lc;
    
    //montaImagem();
    
    val = calculaValor (lc, tipo);
    aux.valor = val;
    aux.ptosRuins = pontosRuins (lc);
    aux.estaNoCaminho = noCaminho (lc, aponta_pai);
    aux.id = id;
    
    //mostraAteRaiz (aux);    
    
    if (nivel < 15 && !aux.estaNoCaminho && 
       (valor < aux.valor || aux.ptosRuins )) {
      
      if (MaiorValor < aux.valor) {
        MaiorValor = aux.valor;
        melhorLinha = aux.linhaCostura;
      }
      
      /*------ Chama a rotina recursivamente ------*/
      idAux = id + "1";
      aux.cima = reconstrucaoRec (lc,nivel+1,1,idAux,aux,val,tipo);
      idAux = id + "2";
      aux.baixo = reconstrucaoRec (lc,nivel+1,2,idAux,aux,val,tipo);
    }
    return aux;
  }
  
}