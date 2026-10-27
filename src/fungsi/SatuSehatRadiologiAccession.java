package fungsi;

public final class SatuSehatRadiologiAccession {
    private SatuSehatRadiologiAccession() {
    }

    public static String build(String noOrder, String kodeTindakan) {
        return noOrder.replaceAll("PR", "") + kodeTindakan;
    }
}
