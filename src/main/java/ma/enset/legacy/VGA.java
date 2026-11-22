package ma.enset.legacy;

/**
 *
 * @author Yousef ELHAID
 */
// Ancien afficheur : n'implémente pas HDMI
public class VGA {

    public void print(String text) {
        for (String ligne : text.split("\n")) {
            System.out.println("[VGA] " + ligne);
        }
    }
}
