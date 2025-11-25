import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class SoundManager {
    
    private Clip musicaActual;
    private String rutaBase = "src/Sounds/";
    
    public void reproducirMusica(String archivo) {
        detenerMusica();
        try {
            File archivoAudio = new File(rutaBase + archivo);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(archivoAudio);
            musicaActual = AudioSystem.getClip();
            musicaActual.open(audioStream);
            musicaActual.loop(Clip.LOOP_CONTINUOUSLY);
            musicaActual.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Error al cargar música: " + archivo + " - " + e.getMessage());
        }
    }
    
    public void reproducirSonido(String archivo) {
        try {
            File archivoAudio = new File(rutaBase + archivo);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(archivoAudio);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
            
            // Liberar recursos cuando termine
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Error al cargar sonido: " + archivo + " - " + e.getMessage());
        }
    }
    
    public void detenerMusica() {
        if (musicaActual != null && musicaActual.isRunning()) {
            musicaActual.stop();
            musicaActual.close();
        }
    }
    
    public void setVolumenMusica(float volumen) {
        if (musicaActual != null) {
            FloatControl control = (FloatControl) musicaActual.getControl(FloatControl.Type.MASTER_GAIN);
            float dB = (float) (Math.log(volumen) / Math.log(10.0) * 20.0);
            control.setValue(dB);
        }
    }
}