/**------------------------------------------------------------------------
  * FOTOMOSAICO DE IMAGENS MULTIESPECTRAIS USANDO MORFOLOGIA MATEMATICA.
  * -------------------------------------------------------------------
  * Monta um encadeamento que descreve os pontos que pertercem a linha
  * de costura em cada passo de recursao.
  * 
  * @author Luiz Eduardo da Silva									
  * @version 1.00, 15 Setembro 1997								
  +------------------------------------------------------------------------*/

class linha {
  no com;

  linha () {
    com = null;
  }

  private void insere (pto p) {
    no aux = new no();
    aux.p = p;
    aux.prox = com;
    com = aux;
  }

  public boolean borda (int x, int y, int w, int h) {
    if (x == 0 || y == 0 || x == w-1 || y == h-1)
	 return true;
    return false;
  }

  public void constroi (int[] Im, int w, int h) {
    int i, j, y, x;
    boolean fim, achou, erro;
    no aux;
    pto p;
    achou = false;
    i = 0;
    j = 0;

    for (x = 0; x < w && !achou; x++)
	 if (Im[x] != 0) {
	achou = true;
	i = 0;
	j = x;
	 }
    if (!achou)
	 for (y = 1; y < h && !achou; y++)
	if (Im[y*w+w-1] != 0) {
	  achou = true;
	  i = y;
	  j = w-1;
	}
    if (!achou)
	 for (x = w-2; x >= 0 && !achou; x--)
	if (Im[(h-1)*w+x] != 0) {
	  achou = true;
	  i = h-1;
	  j = x;
	}
    if (!achou)
	 for (y = h-2; y >= 0 && !achou; y--)
	if (Im[y*w] != 0) {
	  achou = true;
	  i = y;
	  j = 0;
	}
    if (achou) {
	 p = new pto();
	 p.i = i;
	 p.j = j;
	 /*
	 System.out.println ("Primeiro Ponto = ("+i+","+j+")");
	 */
	 insere (p);
	 Im[i*w+j] = -1;
	 fim = false;
	 erro = false;
	 while (!fim) {
	achou = false;
	/*--- DIREITA ---*/
	y = i;
	x = j+1;
	if (x < w) {
	  if (Im[y*w+x] == 1) {
	    achou = true;
	    if (borda (x, y, w, h)) fim = true;
	  }
	}
	/*--- CIMA ---*/
	if (!achou && !fim) {
	  y = i-1;
	  x = j;
	  if (y >= 0) {
	    if (Im[y*w+x] == 1) {
		 achou = true;
		 if (borda (x, y, w, h)) fim = true;
	    }
	  }
	}
	/*--- ESQUERDA ---*/
	if (!achou && !fim) {
	  y = i;
	  x = j-1;
	  if (x >= 0) {
	    if (Im[y*w+x] == 1) {
		 achou = true;
		 if (borda (x, y, w, h)) fim = true;
	    }
	  }
	}
	/*--- BAIXO ---*/
	if (!achou && !fim) {
	  y = i+1;
	  x = j;
	  if (y < h) {
	    if (Im[y*w+x] == 1) {
		 achou = true;
		 if (borda (x, y, w, h)) fim = true;
	    }
	  }
	}
	/*--- DIAGONAL SUPERIOR DIREITA ---*/
	if (!achou && !fim) {
	  y = i-1;
	  x = j+1;
	  if (x < w && y >= 0) {
	    if (Im[y*w+x] == 1) {
		 achou = true;
		 if (borda (x, y, w, h)) fim = true;
	    }
	  }
	}
	/*--- DIAGONAL SUPERIOR ESQUERDA ---*/
	if (!achou && !fim) {
	  y = i-1;
	  x = j-1;
	  if (y >= 0 && x >= 0) {
	    if (Im[y*w+x] == 1) {
		 achou = true;
		 if (borda (x, y, w, h)) fim = true;
	    }
	  }
	}
	/*--- DIAGONAL INFERIOR ESQUERDA ---*/
	if (!achou && !fim) {
	  y = i+1;
	  x = j-1;
	  if (x >= 0 && y < h) {
	    if (Im[y*w+x] == 1) {
		 achou = true;
		 if (borda (x, y, w, h)) fim = true;
	    }
	  }
	}
	/*--- DIAGONAL INFERIOR DIREITA ---*/
	if (!achou && !fim) {
	  y = i+1;
	  x = j+1;
	  if (y < h && x < w) {
	    if (Im[y*w+x] == 1) {
		 achou = true;
		 if (borda (x, y, w, h)) fim = true;
	    }
	  }	  
	}
	if (achou) {
	  i = y;
	  j = x;
	  p = new pto();
	  p.i = i;
	  p.j = j;
	  insere (p);
	  Im[i*w+j] = -1;
	} else {
	  fim = true;
	  erro = true;
	  System.out.println ("Parou no ponto ("+i+","+j+")");
	}
	 } /*--- while (!fim) ---*/
	 /*
	 aux = com;
	 while (aux != null) {
	System.out.print (" ("+aux.p.i+","+aux.p.j+")");
	aux = aux.prox;
	 }
	 */
    } else {
	 System.out.println ("Nao achou o comeco!!");
    }
  }
}
