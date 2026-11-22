package ma.enset.adapter;

import ma.enset.display.HDMI;
import ma.enset.legacy.VGA;

/**
 *
 * @author Yousef ELHAID
 */
// Adapter objet (composition) : présente un VGA comme un HDMI
public class VgaAdapter implements HDMI {

    private final VGA vga;

    public VgaAdapter(VGA vga) {
        this.vga = vga;
    }

    @Override
    public void display(String content) {
        vga.print(content);
    }
}
