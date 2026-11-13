package widget;

import java.awt.Color;
import java.awt.Insets;

public class Button extends usu.widget.ButtonGlass {
    private static final long serialVersionUID = 1L;

    public Button() {
        super();
        setFont(new java.awt.Font("Tahoma", 1, 11));
        setForeground(PaletTema.TEKS_AKSEN);
        setGlassColor(PaletTema.AKSEN_RINGAN);
        setMargin(new Insets(2, 7, 2, 7));
        setIconTextGap(4);
        setRoundRect(true);
    }
}