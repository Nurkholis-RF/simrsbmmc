package layanan;

import inventory.DlgCariObat;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;

public final class DlgPemberianVaksin {

    private DlgPemberianVaksin() {
    }

    public static void buka(String noRawat, String noRm, String namaPasien, String tanggal, String jam,
            String kodeDokter, String namaDokter, Dimension ukuran, Component posisi) {
        DlgCariObat dialog=new DlgCariObat((Frame)null,false);
        dialog.setHanyaVaksin(true);
        dialog.setNoRm(noRawat,noRm,namaPasien,tanggal,jam);
        dialog.isCek();
        dialog.setDokter(kodeDokter,namaDokter);
        dialog.tampilobat();
        dialog.setSize(ukuran);
        dialog.setLocationRelativeTo(posisi);
        dialog.setVisible(true);
    }
}
