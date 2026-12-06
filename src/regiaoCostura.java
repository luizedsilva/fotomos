/**------------------------------------------------------------------------
  * FOTOMOSAICO DE IMAGENS MULTIESPECTRAIS USANDO MORFOLOGIA MATEMATICA.
  * -------------------------------------------------------------------
  * Este modulo implementa metodos e classes para verificar qual e' a
  * regiao de intersecao entre as duas imagens do MOSAICO. O resultado
  * do principal metodo <CalcIntersec> sao os segmentos comuns nas
  * imagens do MOSAICO.
  *                                                                        
  * @author Luiz Eduardo da Silva                                          
  * @version 1.00, 15 Setembro 1997                                        
  +------------------------------------------------------------------------*/

//-----------------------------------------------------------------------
// class segmento (usada para calcular a regiao de intersecao)
//-----------------------------------------------------------------------
class segmento
{
  int x1, y1, x2, y2;

  public void InitSeg (int x1, int y1, int x2, int y2) {
    this.x1 = x1;
    this.y1 = y1;
    this.x2 = x2;
    this.y2 = y2;
  }

  public void InitSeg () {
    x1 = -1;
    y1 = -1;
    x2 = -1;
    y2 = -1;
  }

  public void mostra () {
    System.out.println ("x1="+x1+" y1="+y1+" x2="+x2+" y2="+y2);
  }
  
}

//-----------------------------------------------------------------------
// Class regiao de costura, que define os quatro intervalos de intersecao 
// utilizados para definir os pontos de inicio e termino da costura.     
//-----------------------------------------------------------------------
class regiaoCostura
{
  segmento s1, s2, s3, s4;

  regiaoCostura () {
    s1 = new segmento();
    s2 = new segmento();
    s3 = new segmento();
    s4 = new segmento();
  }


  /* Verifica se um segmento esta' vazio */
  public boolean IsSegEmpty(segmento s) {
    return s.x1 == -1 && s.y1 == -1 && s.x2 == -1 && s.y2 == -1;
  }

  /* Verifica se um segmento e' vertical */
  public boolean IsVert(segmento s) {
    return s.x1 == s.x2;
  }

  /* Verifica se um segmento e' horizontal */
  public boolean IsHorz(segmento s) {
    return s.y1 == s.y2;
  }

  /* Verifica se os segmentos s1 e s2 sao do mesmo tipo */
  public boolean IsSameSegType(segmento s1, segmento s2) {
    return (IsVert(s1) && IsVert(s2)) || (IsHorz(s1) && IsHorz(s2));
  }

  /* Verifica se uma valor esta entre min e max (incluindo os extremos) */
  public boolean IsBetween(int minimum, int value, int maximum) {
    return minimum <= value && value <= maximum;
  }

  /* Verifica se existe alguma intersecao entre s1 e s2*/
  public boolean AreIntersec(segmento s1, segmento s2) {
    boolean VV = IsVert(s1) && IsVert(s2) && 
                 (IsBetween(s1.y1, s2.y1, s1.y2) || 
                  IsBetween(s2.y1, s1.y1, s2.y2)) && s1.x1 == s2.x1;
    boolean HH = IsHorz(s1) && IsHorz(s2) && 
                 (IsBetween(s1.x1, s2.x1, s1.x2) || 
                  IsBetween(s2.x1, s1.x1, s2.x2)) && s1.y1 == s2.y1;
    boolean VH = IsVert(s1) && IsHorz(s2) &&  
                 IsBetween(s1.y1, s2.y1, s1.y2) && 
                 IsBetween(s2.x1, s1.x1, s2.x2);
    boolean HV = IsHorz(s1) && IsVert(s2) &&  
                 IsBetween(s1.x1, s2.x1, s1.x2) && 
                 IsBetween(s2.y1, s1.y1, s2.y2);
    return VV || HH || VH || HV;
  }
  
  /* Verifica se o ponto (x,y) esta no segmento s */
  public boolean PtInSeg(segmento s, int x, int y) {
    if ( IsVert(s) )
      return (s.x1 == x) && IsBetween(s.y1, y, s.y2);
    
    else if ( IsHorz(s) )
      return (s.y1 == y) && IsBetween(s.x1, x, s.x2);
    
    else
      return false;
  }

  /* Calcula a regiao de costura sr, parametro para o fotomosaico */
  public boolean CalcIntersect(int x1,   /* X coordinate first rectangle */
			       int y1,   /* Y coordinate first rectangle */
			       int w1,   /* Width of the first rectangle */
			       int h1,   /* Height of the first rectangle */
			       int x2,   /* X coordinate of the rectangle 2 */
			       int y2,   /* Y coordinate of the rectangle 2 */
			       int w2,   /* Width of the second rectangle */
			       int h2) { /* Height of the second rectangle */
    segmento[] s = new segmento[8];
    segmento[] i = new segmento[4];
    for (int ii = 0; ii < 8; ii++) {
      s[ii] = new segmento();
      if (ii < 4)
	i[ii] = new segmento();
    }
    
    s[0].InitSeg (      x1 + 1,          y1, x1 + w1 - 2,          y1);
    s[1].InitSeg (          x1,      y1 + 1,          x1, y1 + h1 - 2);
    s[2].InitSeg (      x1 + 1, y1 + h1 - 1, x1 + w1 - 2, y1 + h1 - 1);
    s[3].InitSeg (x1 + w1 - 1,      y1 + 1, x1 + w1 - 1, y1 + h1 - 2);
    
    s[4].InitSeg (      x2 + 1,          y2, x2 + w2 - 2,          y2);
    s[5].InitSeg (          x2,      y2 + 1,          x2, y2 + h2 - 2);
    s[6].InitSeg (      x2 + 1, y2 + h2 - 1, x2 + w2 - 2, y2 + h2 - 1);
    s[7].InitSeg ( x2 + w2 - 1,      y2 + 1, x2 + w2 - 1, y2 + h2 - 2);
    
    i[0].InitSeg ();
    i[1].InitSeg ();
    i[2].InitSeg ();
    i[3].InitSeg ();
    
    /* Search the four intersection range regions */
    int ii = 0;
    for (int r1 = 0; r1 < 4; r1++) {
      for (int r2 = 4; r2 < 8; r2++) {
	if ( AreIntersec(s[r1], s[r2]) ) {
	  if ( IsSameSegType(s[r1], s[r2]) ) {/* Same Type (VV or HH) */
	    if ( IsVert(s[r1]) ) { /* Vertical */
	      i[ii].InitSeg (s[r1].x1, Math.max(s[r1].y1, s[r2].y1), 
		      s[r1].x1, Math.min(s[r1].y2, s[r2].y2));
	      ii++;
	    }
	    else {                  /* Horizontal */
	      i[ii].InitSeg (Math.max(s[r1].x1, s[r2].x1), 
		      s[r1].y1, Math.min(s[r1].x2, s[r2].x2), s[r1].y1);
	      ii++;
	    }
	  }
	  else  {/* Different types (HV or VH) */
	    if ( IsVert(s[r1]) && IsHorz(s[r2]) ) 
	      /*VH (V.x1, H.y1, V.x2, H.y2) */
	      {
		i[ii].InitSeg (s[r1].x1, s[r2].y1, 
			s[r1].x2, s[r2].y2);
		ii++;
	      }
	    else {
	      /* HV (V.x1, H.y1, V.x2, H.y2) */
	      i[ii].InitSeg (s[r2].x1, s[r1].y1, s[r2].x2, s[r1].y2);
	      ii++;
	    }
	  }
	}
      }
    }
    /* Put the intersection be relative the intersection region */
    
    int x = Math.max (x1, x2);     /* X of start point (absolute) */
    int y = Math.max (y1, y2);     /* Y of start point (absolute) */

    if ( ii > 0 )
	s1.InitSeg (i[0].x1 - x, i[0].y1 - y, i[0].x2 - x, i[0].y2 - y);
    else
      s1.InitSeg ();
    
    if ( ii > 1 )
	s2.InitSeg (i[1].x1 - x, i[1].y1 - y, i[1].x2 - x, i[1].y2 - y);
    else
	s2.InitSeg ();
    
    if ( ii > 2 )
	s3.InitSeg (i[2].x1 - x, i[2].y1 - y, i[2].x2 - x, i[2].y2 - y);
    else
	s3.InitSeg ();
    
    if ( ii > 3 )
	s4.InitSeg (i[3].x1 - x, i[3].y1 - y, i[3].x2 - x, i[3].y2 - y);
    else
	s4.InitSeg ();

    //s1.mostra ();
    //s2.mostra ();
    //s3.mostra ();
    //s4.mostra ();
    
    if ( ii != 0 )
	return true;
    else
	return false;
  }
}
