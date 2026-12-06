/**------------------------------------------------------------------------
  * FOTOMOSAICO DE IMAGENS MULTIESPECTRAIS USANDO MORFOLOGIA MATEMATICA.
  * -------------------------------------------------------------------
  * Define a classe imgResult que e' o frame onde e' apresentada a imagem
  * resultante do processo de fotomosaico.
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
class imgResult extends Frame {
  imgResultCanvas imgRC;
  imgResult () {
    setTitle ("Mosaic");
    setLayout (new BorderLayout());
    imgRC = new imgResultCanvas();
    add ("Center", imgRC);
    pack();

  }
}

class imgResultCanvas extends Canvas {
  Image img;   /*-- Imagem Resultante que e' apresentada.         --*/
  int[] P;     /*-- Valores dos pixeis da imagem resultante.      --*/
  int w, h;    /*-- Dimensoes da imagem resultante.               --*/
  boolean Ok;

  imgResultCanvas () {
    setSize (150,150);
    Ok = false;
    img = null;
  }

  public void salvaImagem () throws IOException {
    int r, g, b;
    //PrintStream ps = new PrintStream (new FileOutputStream ("mosaic.ppm"));
    PrintWriter ps = new PrintWriter (new FileOutputStream ("mosaic.ppm"));
    ps.println ("P3");
    ps.println ("# CREATOR: Fotomosaic using JAVA - by Luiz Eduardo NOV/1997");
    ps.println (w+" "+h);
    ps.println ("255");

    for (int i = 0, conta = 0; i < w * h; ++i) {
      r = (P[i] >> 16) & 0xff;
      g = (P[i] >> 8) & 0xff;
      b = (P[i]) & 0xff;
      ps.print (r+" "+g+" "+b+" ");
      if (conta == 4) {
   ps.println ();
      }      
      conta = (conta == 4) ? 0 : conta + 1;
    }
    ps.close();
    System.out.println ("Terminou de salvar <mosaic.ppm>");
  }

  public void paint (Graphics g) {
    if (Ok) {
      g.drawImage (img, 0, 0, this);
    }
  }
}
