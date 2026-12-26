import java.util.Random;

public class UretilenYSA {
    // Ilk sayi giris sayisi, digerleri katmanlar
    static int[] N = {2, 2, 4, 1};
    static boolean RELU = false;
    static int SON = N.length - 1; // cikis katmani

    static double[][][] agirlik = new double[N.length][][];
    static double[][] bias = new double[N.length][];
    static double[][] cikti = new double[N.length][];
    static double[][] delta = new double[N.length][]; // hata payi
    static Random rastgele = new Random(1);

    // Agirliklara rastgele ilk degerler verir
    static void baslat() {
        double sinir = RELU ? 1 : 4;
        for (int k = 1; k <= SON; k++) {
            agirlik[k] = new double[N[k]][N[k - 1]];
            bias[k] = new double[N[k]];
            cikti[k] = new double[N[k]];
            delta[k] = new double[N[k]];
            for (int j = 0; j < N[k]; j++) {
                for (int i = 0; i < N[k - 1]; i++) {
                    agirlik[k][j][i] = sinir * (rastgele.nextDouble() * 2 - 1);
                }
            }
        }
    }

    // Ileri yayilim: tahmin yapar
    static double tahminEt(double[] giris) {
        cikti[0] = giris;
        for (int k = 1; k <= SON; k++) {
            for (int j = 0; j < N[k]; j++) {
                double toplam = bias[k][j];
                for (int i = 0; i < N[k - 1]; i++) {
                    toplam += agirlik[k][j][i] * cikti[k - 1][i];
                }
                if (RELU && k != SON) {
                    cikti[k][j] = Math.max(0, toplam);
                } else {
                    cikti[k][j] = 1 / (1 + Math.exp(-toplam)); // sigmoid
                }
            }
        }
        return cikti[SON][0];
    }

    // Geri yayilim: her dugumun hatadaki payini bulur
    static void hataBul(double hedef) {
        delta[SON][0] = hedef - cikti[SON][0];
        for (int k = SON - 1; k >= 1; k--) {
            for (int i = 0; i < N[k]; i++) {
                double toplam = 0;
                for (int j = 0; j < N[k + 1]; j++) {
                    toplam += delta[k + 1][j] * agirlik[k + 1][j][i];
                }
                double turev;
                if (RELU) {
                    turev = cikti[k][i] > 0 ? 1 : 0;
                } else {
                    turev = cikti[k][i] * (1 - cikti[k][i]);
                }
                delta[k][i] = toplam * turev;
            }
        }
    }

    // Agirliklari hatayi azaltacak yonde degistirir
    static void agirlikGuncelle() {
        double ogrenmeOrani = 0.1;
        for (int k = 1; k <= SON; k++) {
            for (int j = 0; j < N[k]; j++) {
                for (int i = 0; i < N[k - 1]; i++) {
                    agirlik[k][j][i] += ogrenmeOrani * delta[k][j] * cikti[k - 1][i];
                }
                bias[k][j] += ogrenmeOrani * delta[k][j];
            }
        }
    }

    public static void main(String[] args) {
        double[][] girisler = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        double[] hedefler = {0, 1, 1, 0};

        // Ag ogrenemezse yeni agirliklarla tekrar dener
        for (int deneme = 0; deneme < 50; deneme++) {
            baslat();

            // Egitim
            for (int epoch = 0; epoch < 20000; epoch++) {
                for (int ornek = 0; ornek < 4; ornek++) {
                    tahminEt(girisler[ornek]);
                    hataBul(hedefler[ornek]);
                    agirlikGuncelle();
                }
            }

            // Kac ornegi dogru biliyor?
            int dogru = 0;
            for (int ornek = 0; ornek < 4; ornek++) {
                double fark = hedefler[ornek] - tahminEt(girisler[ornek]);
                if (Math.abs(fark) < 0.1) dogru++;
            }
            if (dogru == 4) break;
        }

        // Test
        for (int ornek = 0; ornek < 4; ornek++) {
            double[] g = girisler[ornek];
            System.out.printf(java.util.Locale.US, "%.0f XOR %.0f -> %.3f%n", g[0], g[1], tahminEt(g));
        }
    }
}
