package ihm.sokoban.view;


import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class ControllerMenu {

    @FXML
    public void initialize() {
        AudioManager.getInstance().playMusic("/ihm/sokoban/assets/Limp Bizkit - My Way (Instrumental).mp3");
    }

    @FXML
    private void lancerTutoriel(ActionEvent event) throws Exception {
        ouvrirJeu(event, true);
    }

    @FXML
    private void lancerStandard(ActionEvent event) throws Exception {
        ouvrirJeu(event, false);
    }

    @FXML
    private void quitter() {
        Platform.exit();
    }

    private void ouvrirJeu(ActionEvent event, boolean tutoriel) throws Exception {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/ihm/sokoban/view/Interface.fxml")
        );
        Parent root = loader.load();

        ControllerSokoban controller = loader.getController();
        controller.setModeDepuisMenu(tutoriel);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(
            getClass().getResource("/ihm/sokoban/view/style.css").toExternalForm()
        );
        scene.addEventFilter(KeyEvent.KEY_PRESSED, controller::gererTouche);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(scene);
        stage.show();
    }
}