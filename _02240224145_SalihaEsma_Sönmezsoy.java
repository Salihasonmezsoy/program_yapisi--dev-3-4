import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class YSA {

    // Dosya yolu kod icinde sabit, kullanicidan alinmiyor
    static String path = "YSA.txt";

    // Ag parametreleri (hepsi YSA.txt'den okunacak)
    static int girisSayisi;
    static List<Integer> katmanlar = new ArrayList<>(); // giris katmani, gizli katman(lar), cikis katmani
    static String fonksiyon;

    // Agirliklar ve biaslar
    static double[][][] w; // w[katman][onceki dugum][sonraki dugum]
    static double[][] b;   // b[katman][dugum]

    // Egitim ayarlari
    static double ogrenmeOrani;
    static int epoch = 20000;

    // XOR verisi
    static double[][] girdiler = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
    static double[] hedefler = {0, 1, 1, 0};

    // Sayi kelimesini sayiya cevirir
    static int sayiCevir(String kelime) {
        switch (kelime.toLowerCase()) {
            case "bir":
                return 1;
            case "iki":
                return 2;
            case "uc":
            case "üc":
            case "üç":
                return 3;
            case "dort":
            case "dört":
                return 4;
            case "bes":
            case "beş":
                return 5;
            default:
                throw new IllegalArgumentException("Gecersiz sayi: " + kelime);
        }
    }

    // YSA.txt dosyasini okuyup gramere gore analiz eder
    static void dosyaOku() throws IOException {
        List<String> satirlar = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(path));
        String s;
        while ((s = br.readLine()) != null) {
            s = s.trim();
            if (!s.isEmpty()) {
                satirlar.add(s);
            }
        }
        br.close();

        // en az: giris, girisKatman, cikisKatman, fonksiyon
        if (satirlar.size() < 4) {
            throw new IllegalArgumentException("Girdi metni eksik!");
        }

        // 1. satir: <sayi> tane giris
        String[] parca = satirlar.get(0).split("\\s+");
        if (parca.length != 3 || !parca[1].equals("tane") || !parca[2].equals("giris")) {
            throw new IllegalArgumentException("Giris satiri hatali: " + satirlar.get(0));
        }
        girisSayisi = sayiCevir(parca[0]);

        // ara satirlar: <sayi> tane dugum
        for (int i = 1; i < satirlar.size() - 1; i++) {
            parca = satirlar.get(i).split("\\s+");
            if (parca.length != 3 || !parca[1].equals("tane") || !parca[2].equals("dugum")) {
                throw new IllegalArgumentException("Katman satiri hatali: " + satirlar.get(i));
            }
            katmanlar.add(sayiCevir(parca[0]));
        }

        // son satir: Sigmoid | Relu
        String f = satirlar.get(satirlar.size() - 1);
        if (f.equalsIgnoreCase("Sigmoid")) {
            fonksiyon = "Sigmoid";
        } else if (f.equalsIgnoreCase("Relu")) {
            fonksiyon = "Relu";
        } else {
            throw new IllegalArgumentException("Gecersiz aktivasyon fonksiyonu: " + f);
        }

        // en az giris katmani ve cikis katmani olmali
        if (katmanlar.size() < 2) {
            throw new IllegalArgumentException("En az bir giris ve bir cikis katmani olmali!");
        }
    }

    // Agirliklarin baslatilmasi
    static void agirlikBaslat() {
        Random rnd = new Random();
        int katmanSayisi = katmanlar.size();
        w = new double[katmanSayisi - 1][][];
        b = new double[katmanSayisi - 1][];

        for (int k = 0; k < katmanSayisi - 1; k++) {
            int onceki = katmanlar.get(k);
            int sonraki = katmanlar.get(k + 1);
            w[k] = new double[onceki][sonraki];
            b[k] = new double[sonraki];
            for (int i = 0; i < onceki; i++) {
                for (int j = 0; j < sonraki; j++) {
                    w[k][i][j] = rnd.nextDouble() * 2 - 1; // -1 ile 1 arasi
                }
            }
            for (int j = 0; j < sonraki; j++) {
                b[k][j] = rnd.nextDouble() * 0.2;
            }
        }
    }

    // Aktivasyon fonksiyonlari
    static double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }

    static double relu(double x) {
        return x > 0 ? x : 0;
    }

    // Gizli katmanlarda secilen fonksiyon kullanilir
    // Cikis katmaninda sigmoid kullandim ki cikis 0-1 arasinda kalsin
    static double aktivasyon(double x, boolean cikisKatmani) {
        if (cikisKatmani || fonksiyon.equals("Sigmoid")) {
            return sigmoid(x);
        }
        return relu(x);
    }

    // Turevi, a = aktivasyon cikisi uzerinden hesaplanir
    static double turev(double a, boolean cikisKatmani) {
        if (cikisKatmani || fonksiyon.equals("Sigmoid")) {
            return a * (1 - a);
        }
        return a > 0 ? 1 : 0;
    }

    // Ileri yayilim: her katmanin cikisini dondurur
    static double[][] ileriYayilim(double[] girdi) {
        int katmanSayisi = katmanlar.size();
        double[][] a = new double[katmanSayisi][];
        a[0] = girdi;

        for (int k = 0; k < katmanSayisi - 1; k++) {
            int sonraki = katmanlar.get(k + 1);
            a[k + 1] = new double[sonraki];
            boolean cikis = (k == katmanSayisi - 2);
            for (int j = 0; j < sonraki; j++) {
                double toplam = b[k][j];
                for (int i = 0; i < a[k].length; i++) {
                    toplam += a[k][i] * w[k][i][j];
                }
                a[k + 1][j] = aktivasyon(toplam, cikis);
            }
        }
        return a;
    }

    // Egitim: hata hesaplama, hataya gore turev, agirlik guncelleme
    static double egit() {
        int katmanSayisi = katmanlar.size();
        double sonHata = 0;

        for (int e = 0; e < epoch; e++) {
            double toplamHata = 0;

            for (int n = 0; n < girdiler.length; n++) {
                // ileri yayilim
                double[][] a = ileriYayilim(girdiler[n]);

                // hata hesaplama (MSE)
                double cikis = a[katmanSayisi - 1][0];
                double hata = hedefler[n] - cikis;
                toplamHata += 0.5 * hata * hata;

                // hataya gore turev hesaplama (delta)
                double[][] delta = new double[katmanSayisi][];
                delta[katmanSayisi - 1] = new double[1];
                delta[katmanSayisi - 1][0] = hata * turev(cikis, true);

                for (int k = katmanSayisi - 2; k >= 1; k--) {
                    delta[k] = new double[katmanlar.get(k)];
                    for (int i = 0; i < katmanlar.get(k); i++) {
                        double toplam = 0;
                        for (int j = 0; j < katmanlar.get(k + 1); j++) {
                            toplam += delta[k + 1][j] * w[k][i][j];
                        }
                        delta[k][i] = toplam * turev(a[k][i], false);
                    }
                }

                // agirlik guncelleme
                for (int k = 0; k < katmanSayisi - 1; k++) {
                    for (int i = 0; i < katmanlar.get(k); i++) {
                        for (int j = 0; j < katmanlar.get(k + 1); j++) {
                            w[k][i][j] += ogrenmeOrani * delta[k + 1][j] * a[k][i];
                        }
                    }
                    for (int j = 0; j < katmanlar.get(k + 1); j++) {
                        b[k][j] += ogrenmeOrani * delta[k + 1][j];
                    }
                }
            }

            sonHata = toplamHata;
            if (e % 5000 == 0) {
                System.out.println("Epoch " + e + " hata: " + toplamHata);
            }
        }
        return sonHata;
    }

    // Test: tahminleri hesapla ve goster
    static void test() {
        System.out.println();
        System.out.println("Test sonuclari:");
        int katmanSayisi = katmanlar.size();
        for (int n = 0; n < girdiler.length; n++) {
            double[][] a = ileriYayilim(girdiler[n]);
            double tahmin = a[katmanSayisi - 1][0];
            System.out.printf("%d XOR %d -> %.3f%n", (int) girdiler[n][0], (int) girdiler[n][1], tahmin);
        }
    }

    public static void main(String[] args) {
        try {
            dosyaOku();
        } catch (IOException e) {
            System.out.println("YSA.txt okunamadi: " + e.getMessage());
            return;
        } catch (IllegalArgumentException e) {
            System.out.println("Girdi hatasi: " + e.getMessage());
            return;
        }

        // XOR problemi 2 girisli ve 1 cikisli olmali
        if (girisSayisi != 2 || katmanlar.get(0) != 2 || katmanlar.get(katmanlar.size() - 1) != 1) {
            System.out.println("XOR icin 2 giris, 2 giris dugumu ve 1 cikis dugumu gerekir!");
            return;
        }

        // Ag bilgisini yazdir
        System.out.println("Giris sayisi: " + girisSayisi);
        System.out.println("Katmanlar (dugum sayilari): " + katmanlar);
        System.out.println("Aktivasyon fonksiyonu: " + fonksiyon);
        System.out.println();

        ogrenmeOrani = fonksiyon.equals("Sigmoid") ? 0.5 : 0.1;

        agirlikBaslat();
        egit();
        test();
    }
}
