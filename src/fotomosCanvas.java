/**------------------------------------------------------------------------
  * FOTOMOSAICO DE IMAGENS MULTIESPECTRAIS USANDO MORFOLOGIA MATEMATICA.
  * -------------------------------------------------------------------
  * Define a funcionalidade da area de desenho principal onde sao 
  * apresentadas e posicionadas as imagens para o Fotomosaico.
  *                                                                                                                     
  * @author Luiz Eduardo da Silva                                                                       
  * @version 1.00, 15 Setembro 1997                                                             
  +------------------------------------------------------------------------*/

import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;

//--------------------------------------------------------------------------
// Area de Desenho apresenta a imagem e executa as principais funcoes morfo-
// logicas sobre ela. 
//--------------------------------------------------------------------------
class fotomosCanvas extends Canvas {
  Fotomos foto;
  Image img1,            /*-- Imagem 1 --*/
        img2,            /*-- Imagem 2 --*/
        offScrImg;       /*-- Imagem fora da tela (para evitar flicker) --*/
  boolean moveImg1,      /*-- Movendo imagem 1? --*/
          moveImg2,      /*-- Movendo imagem 2? --*/
          Ok1,           /*-- Imagem 1 Ok? --*/
          Ok2;           /*-- Imagem 2 Ok? --*/
  int[] P1,              /*-- Vetor com o valor dos pixels da imagem 1 --*/
           P2;           /*-- Vetor com o valor dos pixels da imagem 2 --*/
  int w1, h1,            /*-- Largura e altura da imagem 1 --*/
      x1, y1,            /*-- Posicao (coluna, linha) da imagem 1 na janela --*/
      w2, h2,            /*-- Largura e altura da imagem 2 --*/
      x2, y2;            /*-- Posicao (coluna, linha) da imagem 2 na janela --*/
  int nextX, nextY,      /*-- Proxima posicao (x,y) da imagem em movimento --*/
      deltaX, deltaY,    /*-- Dif. entre coord. da imagem e pos. do mouse --*/
      grid=20;           /*-- Distancia entre as linhas de posicionamento --*/
  int offScrsizeX, offScrsizeY;
  String nomeImg1, nomeImg2;

  fotomosCanvas (Fotomos foto, Dimension size) {
    setSize (size.width,size.height-20);
    this.foto = foto;
    this.addMouseListener (new CanvasMouseListener());
    this.addMouseMotionListener (new CanvasMouseMotionListener());
    this.addKeyListener (new CanvasKeyListener());
    this.requestFocus();
    moveImg1 = false;
    moveImg2 = false;
    Ok1 = false;
    Ok2 = false;
    x1 = 0;
    y1 = 0;
    x2 = 50;
    y2 = 50;
  }

  void obtemimagem (String file, int num) {
    if (num == 1) {
         nomeImg1 = file;
         foto.statC.setName1 (file);
         leimagem1 ();
         grabPixels1 ();
    }
    else {
         nomeImg2 = file;
         foto.statC.setName2 (file);
         leimagem2 ();
         grabPixels2 ();
    }
  }

  public void leimagem1 () {
    MediaTracker tracker = new MediaTracker (this);
    img1 = Toolkit.getDefaultToolkit().getImage (nomeImg1);
    try {
         tracker.addImage (img1, 0);
         tracker.waitForID (0);
    }
    catch (InterruptedException e) {
         System.err.println ("MediaTracher Interrupted - image 1");
         e.printStackTrace ();
    }
    w1 = img1.getWidth (this);
    h1 = img1.getHeight (this);
  }
   
  public void leimagem2 () {
    MediaTracker tracker = new MediaTracker (this);
    img2 = Toolkit.getDefaultToolkit().getImage (nomeImg2);
    try {
         tracker.addImage (img2, 0);
         tracker.waitForID (0);
    }
    catch (InterruptedException e) {
         System.err.println ("MediaTracker Interrupted - image 2");
         e.printStackTrace ();
    }
    w2 = img2.getWidth (this);
    h2 = img2.getHeight (this);
  }

  public void grabPixels1 () {
    boolean success = true;
    P1 = new int [w1 * h1];
    PixelGrabber pg = new PixelGrabber (img1, 0, 0, w1, h1, P1, 0, w1);
    try {
         pg.grabPixels();
    }
    catch (InterruptedException e) {
         System.err.println ("Grabbing Interrupted - image 1");
         e.printStackTrace ();
         success = false;
    }
    if (success)
         Ok1 = true;
    repaint ();
  }

  public void grabPixels2 () {
    boolean success = true;
    P2 = new int [w2 * h2];
    PixelGrabber pg = new PixelGrabber (img2, 0, 0, w2, h2, P2, 0, w2);
    try {
         pg.grabPixels();
    }
    catch (InterruptedException e) {
         System.err.println ("Grabbing Interrupted - image 2");
         e.printStackTrace ();
         success = false;
    }
    if (success)
         Ok2 = true; 
    repaint ();
  }

  //------ Versao antiga que montava o mosaico na propria imagem ------
  // void mosaico (int[] Im, int wi, int hi) {
  //int sx, sy,   /*-- pontos iniciais do fotomosaico     --*/
  //       sx1,sy1,  /*-- pontos iniciais na imagem 1     --*/
  //       sx2,sy2,  /*-- pontos iniciais na imagem 2     --*/
  //       i, j, i1, j1, i2, j2, a, r, g, b, maior, w, h;
  //
  //if (Ok1 && Ok2) {
  //     w = Math.min (x1+w1, x2+w2) - Math.max (x1,x2);
  //     h = Math.min (y1+h1, y2+h2) - Math.max (y1,y2);
  //     if (wi == w && hi == h) {  /*--- as imagens nao foram movidas ---*/
  //sx = Math.max (x1,x2);
  //sy = Math.max (y1,y2);
  //sx1 = sx - x1;
  //sy1 = sy - y1;
  //sx2 = sx - x2;
  //sy2 = sy - y2;
  //for (i = 0, i1 = sy1, i2 = sy2; i < h; i++, i1++, i2++)
  //     for (j = 0, j1 = sx1, j2 = sx2; j < w; j++, j1++, j2++) {
  //       if (Im[i*w+j] == 2) {
  //            P1[i1*w1+j1] = P2[i2*w2+j2];
  //       }
  //       if (Im[i*w+j] == 0 && foto.showSeam) {
  //            P1[i1*w1+j1] = 255 << 24 | 255 << 16 | 0 << 8 | 0;
  //       }
  //     }
  //
  //img1 = createImage (new MemoryImageSource (w1, h1, P1, 0, w1));
  //repaint();
  //     } 
  //}
  //}

  void mosaico (int[] Im, int wi, int hi) {
    int sx, sy,   /*-- pontos iniciais do fotomosaico     --*/
           sh, sw,   /*-- tamanho da imagem de correlacao         --*/
           sx1,sy1,  /*-- pontos iniciais na imagem 1     --*/
           sx2,sy2,  /*-- pontos iniciais na imagem 2     --*/
           i, j, i1, j1, i2, j2, w, h, xm, ym;

    if (Ok1 && Ok2) {
         w = Math.max (x1+w1, x2+w2) - Math.min (x1,x2);
         h = Math.max (y1+h1, y2+h2) - Math.min (y1,y2);
         foto.imgresult.imgRC.w = w;
         foto.imgresult.imgRC.h = h;
         foto.imgresult.imgRC.P = new int[w * h];
         foto.imgresult.setSize (w+8,h+27);
         foto.imgresult.imgRC.setSize (w, h);

         xm = Math.min (x1,x2);
         ym = Math.min (y1,y2);

         for (i = 0; i < h; i++)
        for (j = 0; j < w; j++) {
          foto.imgresult.imgRC.P[i*w+j] = 255<<24 | 255<<16 | 255<<8 | 255;
        }

         for (i = y1; i < y1+h1; i++)
        for (j = x1; j < x1+w1; j++) {
          foto.imgresult.imgRC.P[(i-ym)*w+(j-xm)] = P1[(i-y1)*w1+j-x1];
        }

         for (i = y2; i < y2+h2; i++)
        for (j = x2; j < x2+w2; j++) {
          foto.imgresult.imgRC.P[(i-ym)*w+(j-xm)] = P2[(i-y2)*w2+j-x2];
        }

         sw = Math.min (x1+w1, x2+w2) - Math.max (x1,x2);
         sh = Math.min (y1+h1, y2+h2) - Math.max (y1,y2);
         sx = Math.max (x1,x2);
         sy = Math.max (y1,y2);
         sx1 = sx - x1;
         sy1 = sy - y1;
         sx2 = sx - x2;
         sy2 = sy - y2;
         for (i = sy, i1 = sy1, i2 = sy2; i < sy+sh; i++, i1++, i2++)
        for (j = sx, j1 = sx1, j2 = sx2; j < sx+sw; j++, j1++, j2++) {
          if (Im[(i-sy)*sw+j-sx] == 0 && foto.showSeam) {
            foto.imgresult.imgRC.P[(i-ym)*w+(j-xm)] = 
                 255 << 24 | 255 << 16 | 0 << 8 | 0;
          }
          if (Im[(i-sy)*sw+j-sx] == -1) {
            foto.imgresult.imgRC.P[(i-ym)*w+(j-xm)] = 
                 255 << 24 | 0 << 16 | 0 << 8 | 255;
          }
          if (Im[(i-sy)*sw+j-sx] == 1) {
            foto.imgresult.imgRC.P[(i-ym)*w+(j-xm)] = P1[i1*w1+j1];
          }
          if (Im[(i-sy)*sw+j-sx] == 2) {
            foto.imgresult.imgRC.P[(i-ym)*w+(j-xm)] = P2[i2*w2+j2];
          }
        }
        
         foto.imgresult.imgRC.img = 
        createImage (new MemoryImageSource (w,h,foto.imgresult.imgRC.P,0,w));
         foto.imgresult.imgRC.Ok = true;
         foto.imgresult.imgRC.repaint();
    } 
  }

  void defineAreaAfetada (Graphics g, int oldx, int oldy,
                          int newx, int newy, int width, int height) {
    int x = Math.min (oldx, newx);
    int y = Math.min (oldy, newy);
    int w = (Math.max (oldx, newx) + width) - x;
    int h = (Math.max (oldy, newy) + height) - y;
    g.clipRect (x, y, w, h);
  }

  public void update (Graphics g) {
    int lastX, lastY;
    if ( offScrImg == null ||
         getSize().width != offScrsizeX ||
         getSize().height != offScrsizeY ) {
        offScrsizeX = getSize().width;
        offScrsizeY = getSize().height;
        offScrImg = createImage( offScrsizeX, offScrsizeY );
    }
    Graphics og = offScrImg.getGraphics();

    if (moveImg1) {
         lastX = x1;
         lastY = y1;
         x1 = nextX;
         y1 = nextY;
         defineAreaAfetada (og, lastX, lastY, x1, y1, w1, h1);
         defineAreaAfetada (g, lastX, lastY, x1, y1, w1, h1);
    }
    if (moveImg2) {
         lastX = x2;
         lastY = y2;
         x2 = nextX;
         y2 = nextY;
         defineAreaAfetada (og, lastX, lastY, x2, y2, w2, h2);
         defineAreaAfetada (g, lastX, lastY, x2, y2, w2, h2);
    }

    paint( og );
    g.drawImage(offScrImg, 0, 0, this);
    og.dispose();
  }

  public void paint (Graphics g) {
    g.setColor (Color.white);
    g.fillRect (0,0,getSize().width,getSize().height);
    if (Ok2) {
         g.drawImage (img2, x2, y2, this);
         foto.statC.setPosition (x1,y1,x2,y2);
    }
    if (Ok1) {
         g.drawImage (img1, x1, y1, this);
         foto.statC.setPosition (x1,y1,x2,y2);
    }
    if (foto.showGrid) {
         g.setColor (Color.black);
         for (int y = 0; y <= getSize().height; y+=grid)
        g.drawLine (0, y, getSize().width, y);
         for (int x = 0; x <= getSize().width; x+=grid)
        g.drawLine (x, 0, x, getSize().height);
    }
  }

  class CanvasMouseListener implements MouseListener {
    public void mouseEntered (MouseEvent event) {
    }
    public void mouseExited (MouseEvent event) {
    }
    public void mousePressed (MouseEvent event) {
      int x = event.getX();
      int y = event.getY();
      if (x >= x1 && y >= y1 && x < x1+w1 && y < y1+h1) {
        nextX = x1;
        nextY = y1;
        deltaX = x - x1;
        deltaY = y - y1;
        moveImg1 = true;
      } else {
        if (x >= x2 && y >= y2 && x < x2+w2 && y < y2+h2) {
            nextX = x2;
            nextY = y2;
            deltaX = x - x2;
            deltaY = y - y2;
            moveImg2 = true;
          }
         }
         repaint();
      setCursor (Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
    public void mouseClicked (MouseEvent event) {
    }
    public void mouseReleased (MouseEvent event) {
         if (moveImg1) moveImg1 = false;
         if (moveImg2) moveImg2 = false;
         repaint (); 
         setCursor (Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
    }
  }

  class CanvasMouseMotionListener implements MouseMotionListener {
    public void mouseDragged (MouseEvent event) {
         int x = event.getX();
         int y = event.getY();
         if (moveImg1) {
        nextX = x - deltaX;
        nextY = y - deltaY;
         }
         if (moveImg2) {
        nextX = x - deltaX;
        nextY = y - deltaY;
         }
         repaint ();
    }
    public void mouseMoved (MouseEvent event) {
    }
  }

  class CanvasKeyListener implements KeyListener {
    public void keyTyped (KeyEvent event) {
    }
    public void keyPressed (KeyEvent event) {
       switch (event.getKeyCode()) {
         case KeyEvent.VK_UP:       y2--; break;
         case KeyEvent.VK_DOWN:     y2++; break;
         case KeyEvent.VK_LEFT:     x2--; break;
         case KeyEvent.VK_RIGHT:    x2++; break;
         case KeyEvent.VK_PAGE_UP:  y1--; break;
         case KeyEvent.VK_PAGE_DOWN:y1++; break;
         case KeyEvent.VK_HOME:     x1--; break;
         case KeyEvent.VK_END:      x1++; break;
       }
       repaint ();
    }
    public void keyReleased (KeyEvent event) {
    }
  }
}
