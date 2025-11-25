import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;

public class Personaje {
    
    private int x = 40;
    private int y = 40;
    private final int ancho = 36;
    private final int alto = 36;
    private final int movimiento = 40;
    private int movimientos = 0;
    private int puntos = 0;
    
    public void paint(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int drawX = x + 2;
        int drawY = y + 2;
        
        // Sombra
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.fillOval(drawX + 3, drawY + 3, ancho, alto);
        
        // Cuerpo principal
        g2d.setColor(new Color(220, 50, 50));
        g2d.fillOval(drawX, drawY, ancho, alto);
        
        // Brillo
        g2d.setColor(new Color(255, 100, 100));
        g2d.fillOval(drawX + 5, drawY + 5, ancho / 3, alto / 3);
        
        // Borde
        g2d.setColor(new Color(150, 30, 30));
        g2d.drawOval(drawX, drawY, ancho, alto);
        
        // Ojos
        g2d.setColor(Color.WHITE);
        g2d.fillOval(drawX + 8, drawY + 10, 8, 8);
        g2d.fillOval(drawX + 20, drawY + 10, 8, 8);
        g2d.setColor(Color.BLACK);
        g2d.fillOval(drawX + 10, drawY + 12, 4, 4);
        g2d.fillOval(drawX + 22, drawY + 12, 4, 4);
    }
    
    public void mover(KeyEvent evento, int[][] laberinto) {
        int nuevaX = x;
        int nuevaY = y;
        
        switch (evento.getKeyCode()) {
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                nuevaX = x - movimiento;
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                nuevaX = x + movimiento;
                break;
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                nuevaY = y - movimiento;
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                nuevaY = y + movimiento;
                break;
        }
        
        // Verificar colisiones
        int filaDestino = nuevaY / 40;
        int columnaDestino = nuevaX / 40;
        
        if (filaDestino >= 0 && filaDestino < laberinto.length &&
            columnaDestino >= 0 && columnaDestino < laberinto[0].length &&
            laberinto[filaDestino][columnaDestino] != 1) {
            x = nuevaX;
            y = nuevaY;
            movimientos++;
        }
    }
    
    public boolean verificarMeta(int[] meta) {
        return (y / 40 == meta[0] && x / 40 == meta[1]);
    }
    
    public void reiniciarPosicion() {
        x = 40;
        y = 40;
    }
    
    public int getMovimientos() {
        return movimientos;
    }
    
    public void reiniciarMovimientos() {
        movimientos = 0;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
}