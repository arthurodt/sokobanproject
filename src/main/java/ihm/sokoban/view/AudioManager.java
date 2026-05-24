package ihm.sokoban.view;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class AudioManager {

    private static final AudioManager INSTANCE = new AudioManager();

    private MediaPlayer musicPlayer;
    private String currentTrack;
    private boolean musicEnabled = true;

    private AudioManager() {}

    public static AudioManager getInstance() {
        return INSTANCE;
    }

    public void setMusicEnabled(boolean enabled) {
        musicEnabled = enabled;

        if (!enabled && musicPlayer != null) {
            musicPlayer.pause();
        } else if (enabled && musicPlayer != null) {
            musicPlayer.play();
        }
    }

    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    public void playMusic(String resourcePath) {
        if (resourcePath == null) return;

        if (resourcePath.equals(currentTrack) && musicPlayer != null) {
            if (musicEnabled) {
                musicPlayer.play();
            }
            return;
        }

        stopMusic();

        try {
            var url = getClass().getResource(resourcePath);
            if (url == null) {
                System.out.println("Musique introuvable : " + resourcePath);
                return;
            }

            Media media = new Media(url.toExternalForm());
            musicPlayer = new MediaPlayer(media);
            musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            musicPlayer.setVolume(0.4);
            currentTrack = resourcePath;

            if (musicEnabled) {
                musicPlayer.play();
            }

        } catch (Exception e) {
            System.out.println("Erreur audio : " + e.getMessage());
        }
    }

    public void stopMusic() {
        if (musicPlayer != null) {
            musicPlayer.stop();
            musicPlayer.dispose();
            musicPlayer = null;
        }
        currentTrack = null;
    }

    public String getCurrentTrack() {
        return currentTrack;
    }
}
