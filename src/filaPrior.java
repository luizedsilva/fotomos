/**------------------------------------------------------------------------
  * FOTOMOSAICO DE IMAGENS MULTIESPECTRAIS USANDO MORFOLOGIA MATEMATICA.
  * -------------------------------------------------------------------
  * Implementa a classe fila de prioridade que possibilita o calculo da
  * imagem watershed baseada no processo de inundacao sugerido num paper
  * de MEYER. 
  * 
  * @author Luiz Eduardo da Silva                                          
  * @version 1.00, 15 Setembro 1997                                        
  +------------------------------------------------------------------------*/
class fila {
  no com;
  no fim;
}

class filaPrior {
  static fila[] Filas;
  static int Max_Prior;
  static final int TAM_FILA = 256;
  static no aux;
  static pto p;
  
  filaPrior () {
    Max_Prior = TAM_FILA;
    Filas = new fila[TAM_FILA];
    for (int i=0; i < TAM_FILA; i++) {
      Filas[i] = new fila();
      Filas[i].com = null;
      Filas[i].fim = null;
    }
  }

  public void mostra_filas () {
     System.out.println ("\n\nFilas: ");
     System.out.println ("Max Prior= "+ Max_Prior);
     for (int i=0; i < TAM_FILA; i++) {
        System.out.print ("\n"+i+"==> ");
        aux = Filas[i].com;
        while (aux != null) {
           System.out.print ("("+aux.p.i+","+aux.p.j+")  ");
           aux = aux.prox;
        }
        System.out.println (" ");
     }
  }
  
  public void insere (int nro_fila, pto p, int inicio) {
    aux = new no();
    aux.p = p;
    aux.prox = null;
    if ((nro_fila < Max_Prior) && inicio == 1)
	     nro_fila = Max_Prior;
    if (Filas[nro_fila].fim != null)
	     Filas[nro_fila].fim.prox = aux;
    Filas[nro_fila].fim = aux;
    if (Filas[nro_fila].com == null)
	     Filas[nro_fila].com = aux;
  }

  public pto retira () {
    p   = Filas[Max_Prior].com.p;
//    System.out.println ("["+p.i+","+p.j+"]"  );
    aux = Filas[Max_Prior].com;
    Filas[Max_Prior].com = aux.prox;
    aux = null;
    if (Filas[Max_Prior].com == null) {
      Filas[Max_Prior].fim = null;
    }
    return p;
  }

  public boolean fila_vazia () {
    return Filas[Max_Prior].com == null;
  }
}

