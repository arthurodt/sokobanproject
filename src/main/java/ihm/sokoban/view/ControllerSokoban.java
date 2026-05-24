package ihm.sokoban.view;



import java.util.Optional;

import ihm.sokoban.model.Direction;
import ihm.sokoban.model.JeuSokoban;
import ihm.sokoban.model.TypeCase;
import ihm.sokoban.util.NiveauxSokoban;
import ihm.sokoban.util.NiveauxTutoriel;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.media.AudioClip;
import javafx.stage.Stage;
import javafx.stage.StageStyle;








public class ControllerSokoban {


    int nbLignes;
    int nbColonnes;




    @FXML private GridPane grille;
    @FXML private Label labelNiveau;
    @FXML private Label labelStats;
    @FXML private Label labelMessage;
    @FXML private Button buttonUndo;
    @FXML private Button buttonReset;
    @FXML private Button buttonQuit;
    @FXML private ImageView imageView;
    @FXML private MenuBar menuBar;
    @FXML private Menu levelsMenu;
    @FXML private Menu navigationMenu;
    @FXML private Menu settingsMenu;
    @FXML private MenuItem tutorialItem;
    @FXML private MenuItem standardItem;
    @FXML private MenuItem nextItem;
    @FXML private MenuItem previousItem;
    @FXML private CheckMenuItem musicToggle;


    @FXML private CheckMenuItem musicToggleItem;

    private static final String MUSIC_TUTORIEL = "/ihm/sokoban/assets/Session - Linkin Park (Meteora).mp3";
    private static final String MUSIC_STANDARD = "/ihm/sokoban/assets/Breaking the Habit (Instrumental) - Linkin Park.mp3";
    private final AudioClip boxInPlace = new AudioClip(getClass().getResource("/ihm/sokoban/assets/boxinplace.mp3").toExternalForm());



    Image image = new Image(getClass().getResource("/ihm/sokoban/assets/logo2.png").toExternalForm());

    

    private JeuSokoban jeu;
    private Pane[][] cases;


    @FXML
    private void undo() {
        if (jeu.peutAnnuler()) {
            jeu.annuler();
            labelMessage.setText("");
            rafraichirGrille();
        }
    }

    @FXML
    private void reset() {
        jeu.reset();
        labelMessage.setText("Niveau reset");
        rafraichirGrille();
    }

    @FXML
    private void quit(){
        Platform.exit();
    }

    @FXML
    private void niveauSuivant() {
        if (jeu.niveauSuivant()) {
            reconstruireEtRafraichirGrille();
            labelMessage.setText("");
        } else {
            labelMessage.setText("Dernier niveau atteint.");
        }
    }
    @FXML
    private void niveauPrecedent() {
        if (jeu.niveauPrecedent()) {
            reconstruireEtRafraichirGrille();
            labelMessage.setText("");
        } else {
            labelMessage.setText("Premier niveau atteint.");
        }
    }
    @FXML
    private void recommencerNiveau() {
        jeu.chargerNiveauParIndex(jeu.getNiveauCourant());
        reconstruireEtRafraichirGrille();
    }
    @FXML
    private void chargerTutoriel() {
        jeu.setBanqueNiveaux(
            NiveauxTutoriel.getNiveaux(),
            NiveauxTutoriel.getNoms()
        );
        creerGrilleVide();
        rafraichirGrille();
        mettreAJourLabels();
        labelMessage.setText("Mode tutoriel chargé.");
        AudioManager.getInstance().playMusic(MUSIC_TUTORIEL);
    }      

    @FXML
    private void chargerStandard() {
        jeu.setBanqueNiveaux(
            NiveauxSokoban.getNiveaux(),
            NiveauxSokoban.getNoms()
        );
        creerGrilleVide();
        rafraichirGrille();
        mettreAJourLabels();
        labelMessage.setText("Mode standard chargé.");
        AudioManager.getInstance().playMusic(MUSIC_STANDARD);
    }

    public void chargerDepuisMenu(String[] niveaux, String[] noms, boolean tutoriel) {
        jeu = new JeuSokoban(niveaux, noms, 0);
        creerGrilleVide();
        rafraichirGrille();

        if (tutoriel) {
            labelMessage.setText("Mode tutoriel chargé.");
        } else {
            labelMessage.setText("Mode standard chargé.");
        }
    }
    @FXML
    private void retourMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ihm/sokoban/view/Menu.fxml")
            );
            Parent root = loader.load();

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                getClass().getResource("/ihm/sokoban/view/style.css").toExternalForm()
            );

            Stage stage = (Stage) grille.getScene().getWindow();
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    @FXML
    public void initialize() {
        if (jeu == null) {
            jeu = new JeuSokoban(
                NiveauxTutoriel.getNiveaux(),
                NiveauxTutoriel.getNoms(),
                0
            );
        }

        creerGrilleVide();
        rafraichirGrille();
        if (musicToggleItem != null) {
            musicToggleItem.setSelected(AudioManager.getInstance().isMusicEnabled());
    }

        Platform.runLater(() -> grille.requestFocus());
    }

    private void afficherPopupPerdu() {
        ButtonType buttonRecommencer = new ButtonType("Reset");
        ButtonType buttonAnnuler = new ButtonType("Annuler");

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.getDialogPane().getStylesheets().add(
        getClass().getResource("/ihm/sokoban/view/style.css").toExternalForm()
);
        alert.setTitle("Perdu");
        alert.setHeaderText("Le niveau est dans une configuration perdante !");
        alert.setContentText("Vous pouvez annuler votre dernier coup ou recommencer le niveau.");
        alert.getButtonTypes().setAll(buttonAnnuler,buttonRecommencer);
        alert.initStyle(StageStyle.DECORATED);

        Optional<ButtonType> resultat = alert.showAndWait();

        if (resultat.isPresent()) {
            if (resultat.get() == buttonRecommencer) {
                jeu.reset();
            } else if (resultat.get() == buttonAnnuler && jeu.peutAnnuler()) {
                jeu.annuler();
            }
        rafraichirGrille();
        }
    }

    private void afficherPopupFini(){
        ButtonType buttonRecommencer = new ButtonType("Reset");
        ButtonType buttonQuitter = new ButtonType("OK");

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.getDialogPane().getStylesheets().add(
        getClass().getResource("/ihm/sokoban/view/style.css").toExternalForm()
);
        alert.setTitle("Catégorie finie !");
        alert.setHeaderText("Impressionnant.");
        alert.setContentText("Vous pouvez choisir d'autres niveaux ou recommencer le tutoriel.");
        alert.getButtonTypes().setAll(buttonRecommencer, buttonQuitter);
        alert.initStyle(StageStyle.DECORATED);

        Optional<ButtonType> resultat = alert.showAndWait();

        if (resultat.isPresent()) {
            if (resultat.get() == buttonRecommencer) {
                jeu.reset();
                creerGrilleVide();
                rafraichirGrille();
            } else if (resultat.get() == buttonQuitter) {
                alert.close();
            }
        rafraichirGrille();
        }
    }
    public void afficherConfirmation(){
        ButtonType buttonQuitter = new ButtonType("Quitter");
        ButtonType buttonAnnuler = new ButtonType("Retour");

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.getDialogPane().getStylesheets().add(
        getClass().getResource("/ihm/sokoban/view/style.css").toExternalForm());


        alert.setTitle("Confirmation");
        alert.setHeaderText("Êtes-vous sûr de vouloir quitter");
        alert.setContentText("Votre progression ne sera pas sauvegardée.");
        alert.getButtonTypes().setAll(buttonQuitter, buttonAnnuler);
        alert.initStyle(StageStyle.DECORATED);

        Optional<ButtonType> resultat = alert.showAndWait();

        if (resultat.isPresent()) {
            if (resultat.get() == buttonAnnuler) {
                alert.close();
            } else if (resultat.get() == buttonQuitter) {
                Platform.exit();
            }
        }

    }


    private void creerGrilleVide() {
        grille.getChildren().clear();

        int lignes = jeu.getNbLignes();
        int colonnes = jeu.getNbColonnes();

        cases = new Pane[lignes][colonnes];

        for (int i = 0; i < lignes; i++) {
            for (int j = 0; j < colonnes; j++) {
                Pane cell = new Pane();
                cell.setPrefSize(50, 50);
                cell.setStyle("-fx-border-color: black; -fx-background-color: white;");

                cases[i][j] = cell;
                grille.add(cell, j, i);
            }
        }
    }
    private void rafraichirGrille() {
        for (int i = 0; i < jeu.getNbLignes(); i++) {
            for (int j = 0; j < jeu.getNbColonnes(); j++) {
                TypeCase type = jeu.getCase(i, j);
                Pane cell = cases[i][j];

                switch (type) {
                    case MUR -> cell.setStyle("-fx-background-color: #4a4d4f; -fx-border-color: #1a1a1a;");
                    case SOL -> cell.setStyle("-fx-background-color: #807863; -fx-border-color: #2a2a2a;");
                    case CIBLE -> cell.setStyle("-fx-background-color: #b8b15a; -fx-border-color: #2a2a2a;");
                    case CAISSE -> cell.setStyle("-fx-background-color: #6b4c32; -fx-border-color: #1f1f1f;");
                    case CAISSE_SUR_CIBLE -> cell.setStyle("-fx-background-color: #7b8a3e; -fx-border-color: #1f1f1f;");
                    case JOUEUR -> cell.setStyle("-fx-background-color: #5f7484; -fx-border-color: #1f1f1f;");
                    case JOUEUR_SUR_CIBLE -> cell.setStyle("-fx-background-color: #8c7a5c; -fx-border-color: #1f1f1f;");
                    default -> cell.setStyle("-fx-background-color: #2d2d2d; -fx-border-color: #1a1a1a;");
                }
            }
        }

        labelNiveau.setText("Niveau " + (jeu.getNiveauCourant() + 1) + " - " + jeu.getNomNiveauCourant());
        labelStats.setText("Mouvements : " + jeu.getNbMouvements() + " | Poussées : " + jeu.getNbPoussees());
    }

    private void reconstruireEtRafraichirGrille() {
        creerGrilleVide();
        rafraichirGrille();
        mettreAJourLabels();
    }

    private void mettreAJourLabels() {
        labelNiveau.setText(
            "Niveau " + (jeu.getNiveauCourant() + 1)
            + "/" + jeu.getNbNiveaux()
            + " - " + jeu.getNomNiveauCourant()
        );
    }

    private void verifierEtat() {
        if (jeu.isNiveauTermine()) {
            if (jeu.estDernierNiveau()) {
                labelMessage.setText("Bravo, tutoriel terminé !");
                afficherPopupFini();
            } else {
                jeu.niveauSuivant();
                reconstruireEtRafraichirGrille();
                boxInPlace.play();
                labelMessage.setText("Niveau suivant !");
            }
        } else if (jeu.isPerdu()) {
            labelMessage.setText("Perdu ! Undo ou Reset.");
            afficherPopupPerdu();
        } else {
            labelMessage.setText("");
        }
}
    public void gererTouche(KeyEvent event) {
        switch (event.getCode()) {
            case UP -> jeu.deplacer(Direction.HAUT);
            case DOWN -> jeu.deplacer(Direction.BAS);
            case RIGHT -> jeu.deplacer(Direction.DROITE);
            case LEFT -> jeu.deplacer(Direction.GAUCHE);
            default -> {
                return;
            }
        }
        rafraichirGrille();
        verifierEtat();
        event.consume();
        
    }
    public void setModeDepuisMenu(boolean tutoriel) {
        if (tutoriel) {
            jeu = new JeuSokoban(
                NiveauxTutoriel.getNiveaux(),
                NiveauxTutoriel.getNoms(),
                0
            );
            labelMessage.setText("Mode tutoriel chargé.");
            AudioManager.getInstance().playMusic(MUSIC_TUTORIEL);
        } else {
            jeu = new JeuSokoban(
                NiveauxSokoban.getNiveaux(),
                NiveauxSokoban.getNoms(),
                0
            );
            labelMessage.setText("Mode standard chargé.");
            AudioManager.getInstance().playMusic(MUSIC_STANDARD);
        }

        creerGrilleVide();
        rafraichirGrille();
    }

    
    @FXML
    private void toggleMusic() {
        AudioManager.getInstance().setMusicEnabled(musicToggleItem.isSelected());
}



    //--- Getters ---//

    public int getNbLignes() {
        return nbLignes;
    }

    public int getNbColonnes(){
        return nbColonnes;
    }
}
