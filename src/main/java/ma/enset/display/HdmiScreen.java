package ma.enset.display;

/**
 *
 * @author Yousef ELHAID
 */
public class HdmiScreen implements HDMI {

    @Override
    public void display(String content) {
        for (String ligne : content.split("\n")) {
            System.out.println("[HDMI] " + ligne);
        }
    }
}
