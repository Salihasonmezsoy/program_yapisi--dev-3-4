import java.util.Locale;
import java.util.Random;

public class UretilenYSA {
    private static final int GIRIS_SAYISI = 2;
    private static final int[] KATMANLAR = {2, 4, 1};
    private static final boolean RELU = false;
    private static final int EPOCH = 100000;
    private static final double OGRENME_ORANI = 0.1;
    private static final double[][] AGIRLIKLAR = new double[KATMANLAR.length][];
    private static final double[][] BIASLAR = new double[KATMANLAR.length][];
    private static final Random RASTGELE = new Random(2026);

    private static void agirliklariBaslat() {
        int oncekiDugum = GIRIS_SAYISI;
        for (int katman = 0; katman < KATMANLAR.length; katman++) {
            int dugumSayisi = KATMANLAR[katman];
            AGIRLIKLAR[katman] = new double[oncekiDugum * dugumSayisi];
            BIASLAR[katman] = new double[dugumSayisi];
            double sinir = Math.sqrt(2.0 / (oncekiDugum + dugumSayisi));
            for (int i = 0; i < AGIRLIKLAR[katman].length; i++) {
                AGIRLIKLAR[katman][i] = RASTGELE.nextGaussian() * sinir;
            }
            oncekiDugum = dugumSayisi;
        }
    }

    private static double sigmoid(double x) {
        if (x >= 0.0) {
            double e = Math.exp(-x);
            return 1.0 / (1.0 + e);
        }
        double e = Math.exp(x);
        return e / (1.0 + e);
    }

    private static double[][] ileriYayilim(double[] giris, double[][] netler) {
        double[][] ciktilar = new double[KATMANLAR.length + 1][];
        ciktilar[0] = giris.clone();
        for (int katman = 0; katman < KATMANLAR.length; katman++) {
            int dugumSayisi = KATMANLAR[katman];
            double[] yeniCiktilar = new double[dugumSayisi];
            netler[katman] = new double[dugumSayisi];
            for (int j = 0; j < dugumSayisi; j++) {
                double toplam = BIASLAR[katman][j];
                for (int i = 0; i < ciktilar[katman].length; i++) {
                    toplam += ciktilar[katman][i]
                            * AGIRLIKLAR[katman][i * dugumSayisi + j];
                }
                netler[katman][j] = toplam;
                if (katman == KATMANLAR.length - 1 || !RELU) {
                    yeniCiktilar[j] = sigmoid(toplam);
                } else {
                    yeniCiktilar[j] = Math.max(0.0, toplam);
                }
            }
            ciktilar[katman + 1] = yeniCiktilar;
        }
        return ciktilar;
    }

    private static void egit(double[][] girisler, double[][] hedefler) {
        for (int epoch = 0; epoch < EPOCH; epoch++) {
            for (int ornek = 0; ornek < girisler.length; ornek++) {
                double[][] netler = new double[KATMANLAR.length][];
                double[][] ciktilar = ileriYayilim(girisler[ornek], netler);
                double[][] deltalar = new double[KATMANLAR.length][];
                int sonKatman = KATMANLAR.length - 1;
                deltalar[sonKatman] = new double[KATMANLAR[sonKatman]];
                for (int j = 0; j < KATMANLAR[sonKatman]; j++) {
                    double cikti = ciktilar[sonKatman + 1][j];
                    deltalar[sonKatman][j] = (hedefler[ornek][j] - cikti)
                            * cikti * (1.0 - cikti);
                }
                for (int katman = sonKatman - 1; katman >= 0; katman--) {
                    deltalar[katman] = new double[KATMANLAR[katman]];
                    for (int i = 0; i < KATMANLAR[katman]; i++) {
                        double toplam = 0.0;
                        for (int j = 0; j < KATMANLAR[katman + 1]; j++) {
                            toplam += deltalar[katman + 1][j]
                                    * AGIRLIKLAR[katman + 1][i * KATMANLAR[katman + 1] + j];
                        }
                        double turev = RELU
                                ? (netler[katman][i] > 0.0 ? 1.0 : 0.0)
                                : ciktilar[katman + 1][i]
                                        * (1.0 - ciktilar[katman + 1][i]);
                        deltalar[katman][i] = toplam * turev;
                    }
                }
                for (int katman = 0; katman < KATMANLAR.length; katman++) {
                    int oncekiDugum = ciktilar[katman].length;
                    int dugumSayisi = KATMANLAR[katman];
                    for (int i = 0; i < oncekiDugum; i++) {
                        for (int j = 0; j < dugumSayisi; j++) {
                            int indeks = i * dugumSayisi + j;
                            AGIRLIKLAR[katman][indeks] += OGRENME_ORANI
                                    * ciktilar[katman][i] * deltalar[katman][j];
                        }
                    }
                    for (int j = 0; j < dugumSayisi; j++) {
                        BIASLAR[katman][j] += OGRENME_ORANI * deltalar[katman][j];
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        double[][] girisler = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        double[][] hedefler = {{0}, {1}, {1}, {0}};
        agirliklariBaslat();
        egit(girisler, hedefler);
        for (double[] giris : girisler) {
            double[][] netler = new double[KATMANLAR.length][];
            double[][] ciktilar = ileriYayilim(giris, netler);
            double tahmin = ciktilar[ciktilar.length - 1][0];
            System.out.printf(Locale.US, "%.0f XOR %.0f -> %.3f%n",
                    giris[0], giris[1], tahmin);
        }
    }
}
