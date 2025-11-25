import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Juego extends JPanel implements KeyListener, MouseListener {
    
    private Laberinto laberinto;
    private Personaje personaje;
    private SoundManager sonido;
    private long tiempoInicio;
    private boolean juegoTerminado = false;
    private boolean juegoGanado = false;
    private boolean pausado = false;
    private boolean enTitleScreen = true;
    
    // Animación del title screen
    private float alphaParpadeo = 1.0f;
    private boolean parpadeoSubiendo = false;
    
    public Juego() {
        laberinto = new Laberinto();
        personaje = new Personaje();
        sonido = new SoundManager();
        
        addKeyListener(this);
        addMouseListener(this);
        setFocusable(true);
        setBackground(new Color(30, 30, 30));
        
        // Iniciar música del title screen
        sonido.reproducirMusica("titlescreen.wav");
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (enTitleScreen) {
            pintarTitleScreen(g2d);
            return;
        }
        
        if (juegoGanado) {
            pintarPantallaVictoria(g2d);
            return;
        }
        
        if (pausado) {
            pintarPantallaPausa(g2d);
            return;
        }
        
        laberinto.paint(g);
        personaje.paint(g);
        pintarHUD(g2d);
    }
    
    private void pintarTitleScreen(Graphics2D g) {
        // Fondo con gradiente
        GradientPaint gradiente = new GradientPaint(
            0, 0, new Color(20, 20, 60),
            0, getHeight(), new Color(60, 20, 80)
        );
        g.setPaint(gradiente);
        g.fillRect(0, 0, getWidth(), getHeight());
        
        // Dibujar laberinto decorativo de fondo (semi-transparente)
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f));
        laberinto.paint(g);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        
        // Título principal con sombra
        g.setFont(new Font("Arial", Font.BOLD, 72));
        String titulo = "LABERINTO";
        int anchoTitulo = g.getFontMetrics().stringWidth(titulo);
        int xTitulo = (getWidth() - anchoTitulo) / 2;
        
        // Sombra
        g.setColor(new Color(0, 0, 0, 150));
        g.drawString(titulo, xTitulo + 4, 184);
        
        // Texto con gradiente
        GradientPaint gradienteTitulo = new GradientPaint(
            xTitulo, 150, new Color(255, 200, 50),
            xTitulo, 200, new Color(255, 100, 50)
        );
        g.setPaint(gradienteTitulo);
        g.drawString(titulo, xTitulo, 180);
        
        // Subtítulo
        g.setFont(new Font("Arial", Font.ITALIC, 24));
        g.setColor(new Color(200, 200, 255));
        String subtitulo = "El Desafío";
        int anchoSubtitulo = g.getFontMetrics().stringWidth(subtitulo);
        g.drawString(subtitulo, (getWidth() - anchoSubtitulo) / 2, 220);
        
        // Instrucciones con efecto de parpadeo
        actualizarParpadeo();
        g.setFont(new Font("Arial", Font.BOLD, 28));
        g.setColor(new Color(255, 255, 255, (int)(alphaParpadeo * 255)));
        String instruccion = "Presiona cualquier tecla o haz clic para comenzar";
        int anchoInstruccion = g.getFontMetrics().stringWidth(instruccion);
        g.drawString(instruccion, (getWidth() - anchoInstruccion) / 2, 350);
        
        // Controles
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.setColor(new Color(180, 180, 200));
        String[] controles = {
            "Controles:",
            "WASD o Flechas - Mover",
            "P - Pausar",
            "R - Reiniciar",
            "ESC - Salir"
        };
        
        int yControles = 420;
        for (String control : controles) {
            int anchoControl = g.getFontMetrics().stringWidth(control);
            g.drawString(control, (getWidth() - anchoControl) / 2, yControles);
            yControles += 22;
        }
        
        // Créditos
        g.setFont(new Font("Arial", Font.ITALIC, 14));
        g.setColor(new Color(150, 150, 170));
        g.drawString("© Apsael", 20, getHeight() - 20);
    }
    
    private void actualizarParpadeo() {
        if (parpadeoSubiendo) {
            alphaParpadeo += 0.03f;
            if (alphaParpadeo >= 1.0f) {
                alphaParpadeo = 1.0f;
                parpadeoSubiendo = false;
            }
        } else {
            alphaParpadeo -= 0.03f;
            if (alphaParpadeo <= 0.3f) {
                alphaParpadeo = 0.3f;
                parpadeoSubiendo = true;
            }
        }
    }
    
    private void iniciarJuego() {
        enTitleScreen = false;
        sonido.reproducirSonido("start_sfx.wav");
        
        // Pequeño delay antes de cambiar la música
        Timer delayMusica = new Timer(300, e -> {
            sonido.reproducirMusica("lvlmusic.wav");
            ((Timer)e.getSource()).stop();
        });
        delayMusica.setRepeats(false);
        delayMusica.start();
        
        tiempoInicio = System.currentTimeMillis();
    }
    
    private void pintarHUD(Graphics2D g) {
        // Fondo del HUD
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 480, 920, 60);
        
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.setColor(Color.WHITE);
        
        // Nivel
        g.drawString("Nivel: " + laberinto.getNivelActual() + "/" + laberinto.getTotalNiveles(), 20, 505);
        
        // Tiempo
        long tiempoTranscurrido = (System.currentTimeMillis() - tiempoInicio) / 1000;
        g.drawString("Tiempo: " + tiempoTranscurrido + "s", 200, 505);
        
        // Movimientos
        g.drawString("Movimientos: " + personaje.getMovimientos(), 380, 505);
        
        // Controles
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.setColor(Color.LIGHT_GRAY);
        g.drawString("WASD o Flechas: Mover | P: Pausa | R: Reiniciar | ESC: Salir", 550, 505);
    }
    
    private void pintarPantallaVictoria(Graphics2D g) {
        // Fondo con gradiente
        GradientPaint gradiente = new GradientPaint(
            0, 0, new Color(0, 80, 0),
            0, getHeight(), new Color(0, 40, 20)
        );
        g.setPaint(gradiente);
        g.fillRect(0, 0, getWidth(), getHeight());
        
        // Estrellas decorativas
        g.setColor(new Color(255, 255, 100));
        for (int i = 0; i < 50; i++) {
            int x = (int)(Math.random() * getWidth());
            int y = (int)(Math.random() * getHeight());
            int size = (int)(Math.random() * 3) + 1;
            g.fillOval(x, y, size, size);
        }
        
        g.setFont(new Font("Arial", Font.BOLD, 56));
        g.setColor(new Color(255, 215, 0)); // Dorado
        String texto = "¡FELICIDADES!";
        int anchoTexto = g.getFontMetrics().stringWidth(texto);
        
        // Sombra
        g.setColor(new Color(0, 0, 0, 150));
        g.drawString(texto, (getWidth() - anchoTexto) / 2 + 3, 153);
        
        g.setColor(new Color(255, 215, 0));
        g.drawString(texto, (getWidth() - anchoTexto) / 2, 150);
        
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.setColor(Color.WHITE);
        
        long tiempoTotal = (System.currentTimeMillis() - tiempoInicio) / 1000;
        String[] stats = {
            "¡Has completado todos los niveles!",
            "",
            "Tiempo total: " + tiempoTotal + " segundos",
            "Movimientos totales: " + personaje.getMovimientos(),
            "",
            "Presiona R para jugar de nuevo",
            "Presiona ESC para salir"
        };
        
        int y = 230;
        for (String linea : stats) {
            if (!linea.isEmpty()) {
                anchoTexto = g.getFontMetrics().stringWidth(linea);
                g.drawString(linea, (getWidth() - anchoTexto) / 2, y);
            }
            y += 35;
        }
    }
    
    private void pintarPantallaPausa(Graphics2D g) {
        laberinto.paint(g);
        personaje.paint(g);
        
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, getWidth(), getHeight());
        
        g.setFont(new Font("Arial", Font.BOLD, 56));
        g.setColor(Color.WHITE);
        String texto = "PAUSA";
        int anchoTexto = g.getFontMetrics().stringWidth(texto);
        g.drawString(texto, (getWidth() - anchoTexto) / 2, getHeight() / 2 - 20);
        
        g.setFont(new Font("Arial", Font.PLAIN, 22));
        texto = "Presiona P para continuar";
        anchoTexto = g.getFontMetrics().stringWidth(texto);
        g.drawString(texto, (getWidth() - anchoTexto) / 2, getHeight() / 2 + 30);
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        // Si estamos en title screen, cualquier tecla inicia el juego
        if (enTitleScreen) {
            iniciarJuego();
            return;
        }
        
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            sonido.detenerMusica();
            System.exit(0);
        }
        
        if (e.getKeyCode() == KeyEvent.VK_R) {
            reiniciarJuego();
            return;
        }
        
        if (e.getKeyCode() == KeyEvent.VK_P && !juegoGanado) {
            pausado = !pausado;
            return;
        }
        
        if (pausado || juegoGanado) return;
        
        personaje.mover(e, laberinto.obtenerLaberinto());
        
        // Verificar si llegó a la meta
        if (personaje.verificarMeta(laberinto.getMeta())) {
            if (!laberinto.siguienteNivel()) {
                // Juego completado
                juegoGanado = true;
                sonido.reproducirSonido("lvlcomplete.wav");
                
                // Delay antes de música final
                Timer delayMusica = new Timer(1500, ev -> {
                    sonido.reproducirMusica("endscreen.wav");
                    ((Timer)ev.getSource()).stop();
                });
                delayMusica.setRepeats(false);
                delayMusica.start();
            } else {
                // Siguiente nivel
                sonido.reproducirSonido("lvlcomplete.wav");
                personaje.reiniciarPosicion();
            }
        }
    }
    
    private void reiniciarJuego() {
        laberinto.reiniciar();
        personaje.reiniciarPosicion();
        personaje.reiniciarMovimientos();
        tiempoInicio = System.currentTimeMillis();
        juegoTerminado = false;
        juegoGanado = false;
        pausado = false;
        
        sonido.reproducirMusica("lvlmusic.wav");
    }
    
    // MouseListener para detectar clicks en title screen
    @Override
    public void mouseClicked(MouseEvent e) {
        if (enTitleScreen) {
            iniciarJuego();
        }
    }
    
    @Override
    public void mousePressed(MouseEvent e) {}
    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    @Override
    public void keyReleased(KeyEvent e) {}
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("Laberinto - Juego");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setResizable(false);
            
            Juego juego = new Juego();
            juego.setPreferredSize(new Dimension(920, 540));
            ventana.add(juego);
            ventana.pack();
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
            
            // Game loop ~60 FPS
            Timer timer = new Timer(16, e -> juego.repaint());
            timer.start();
        });
    }
}