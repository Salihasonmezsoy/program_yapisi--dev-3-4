import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class _02240224145_SalihaEsma_Sönmezsoy {
    // YSA tanimi okunur.
    private static final String DOSYA_ADI = "YSA.txt";
    private static final int ITERASYON = 100000;
    private static final double OGRENME_ORANI = 0.1;

    private final int[] katmanlar;
    private final double[][] agirliklar;
    private final double[][] biaslar;
    private final String fonksiyon;
    private final Random rastgele = new Random(2026);

    public _02240224145_SalihaEsma_Sönmezsoy(int[] katmanlar, String fonksiyon) {
        this.katmanlar = katmanlar.clone();
        this.fonksiyon = fonksiyon.toLowerCase().equals("relu") ? "Relu" : "Sigmoid";
        this.agirliklar = new double[katmanlar.length - 1][];
        this.biaslar = new double[katmanlar.length - 1][];

        agirliklariBaslat();
    }

    private void agirliklariBaslat() {
        // Her katman arasindaki baglantilar rastgele baslatilir.
        for (int katman = 0; katman < agirliklar.length; katman++) {
            int girisSayisi = katmanlar[katman];
            int cikisSayisi = katmanlar[katman + 1];
            agirliklar[katman] = new double[girisSayisi * cikisSayisi];
            biaslar[katman] = new double[cikisSayisi];

            double sinir = Math.sqrt(2.0 / (girisSayisi + cikisSayisi));
            for (int i = 0; i < agirliklar[katman].length; i++) {
                agirliklar[katman][i] = rastgele.nextGaussian() * sinir;
            }
        }
    }

    private double aktivasyon(double x) {
        // Gizli katmanlarda tanimli aktivasyon fonksiyonu uygulanir.
        if (fonksiyon.equals("Relu")) {
            return Math.max(0.0, x);
        }
        if (x >= 0.0) {
            double e = Math.exp(-x);
            return 1.0 / (1.0 + e);
        }
        double e = Math.exp(x);
        return e / (1.0 + e);
    }

    private double sigmoid(double x) {
        // Cikis katmani XOR tahminini 0 ile 1 arasina getirir.
        if (x >= 0.0) {
            double e = Math.exp(-x);
            return 1.0 / (1.0 + e);
        }
        double e = Math.exp(x);
        return e / (1.0 + e);
    }

    private double aktivasyonTurevi(double x, double y, boolean cikisKatmani) {
        if (cikisKatmani) {
            return y * (1.0 - y);
        }
        if (fonksiyon.equals("Relu")) {
            return x > 0.0 ? 1.0 : 0.0;
        }
        return y * (1.0 - y);
    }

    private double[][] ileriYayilim(double[] girdi) {
        // Giristen cikisa kadar her katmandaki dugum degerlerini hesaplar.
        double[][] ciktilar = new double[katmanlar.length][];
        ciktilar[0] = girdi.clone();

        for (int katman = 0; katman < agirliklar.length; katman++) {
            double[] onceki = ciktilar[katman];
            double[] yeni = new double[katmanlar[katman + 1]];

            for (int j = 0; j < yeni.length; j++) {
                double toplam = biaslar[katman][j];
                for (int i = 0; i < onceki.length; i++) {
                    toplam += onceki[i] * agirliklar[katman][i * yeni.length + j];
                }
                if (katman == agirliklar.length - 1) {
                    yeni[j] = sigmoid(toplam);
                } else {
                    yeni[j] = aktivasyon(toplam);
                }
            }
            ciktilar[katman + 1] = yeni;
        }
        return ciktilar;
    }

    private void egit(double[][] girisler, double[][] hedefler) {
        for (int dongu = 0; dongu < ITERASYON; dongu++) {
            for (int ornek = 0; ornek < girisler.length; ornek++) {
                // Hata hesapla ve ciktidan geriye dogru yay.
                double[][] ciktilar = ileriYayilim(girisler[ornek]);
                double[][] hatalar = new double[katmanlar.length][];
                int sonKatman = katmanlar.length - 1;
                hatalar[sonKatman] = new double[katmanlar[sonKatman]];

                for (int j = 0; j < katmanlar[sonKatman]; j++) {
                    double sonuc = ciktilar[sonKatman][j];
                    double hata = hedefler[ornek][j] - sonuc;
                    hatalar[sonKatman][j] = hata
                            * aktivasyonTurevi(sonuc, sonuc, true);
                }

                for (int katman = katmanlar.length - 2; katman >= 1; katman--) {
                    hatalar[katman] = new double[katmanlar[katman]];
                    int sonrakiKatman = katman + 1;

                    for (int i = 0; i < katmanlar[katman]; i++) {
                        double toplam = 0.0;
                        for (int j = 0; j < katmanlar[sonrakiKatman]; j++) {
                            toplam += hatalar[sonrakiKatman][j]
                                    * agirliklar[katman][i * katmanlar[sonrakiKatman] + j];
                        }
                        double net = ciktilar[katman][i];
                        hatalar[katman][i] = toplam
                                * aktivasyonTurevi(net, ciktilar[katman][i], false);
                    }
                }

                for (int katman = agirliklar.length - 1; katman >= 0; katman--) {
                    // Hata turevlerine gore agirlik ve bias degerlerini guncelle.
                    int cikisSayisi = katmanlar[katman + 1];
                    for (int i = 0; i < katmanlar[katman]; i++) {
                        for (int j = 0; j < cikisSayisi; j++) {
                            int indeks = i * cikisSayisi + j;
                            agirliklar[katman][indeks] += OGRENME_ORANI
                                    * hatalar[katman + 1][j] * ciktilar[katman][i];
                        }
                    }
                    for (int j = 0; j < cikisSayisi; j++) {
                        biaslar[katman][j] += OGRENME_ORANI * hatalar[katman + 1][j];
                    }
                }
            }
        }
    }

    public void calistir() {
        // XOR'un dort olasi girisini egitimde ve testte kullanir.
        double[][] girisler = {
                {0.0, 0.0},
                {0.0, 1.0},
                {1.0, 0.0},
                {1.0, 1.0}
        };
        double[][] hedefler = {
                {0.0},
                {1.0},
                {1.0},
                {0.0}
        };

        egit(girisler, hedefler);

        for (int i = 0; i < girisler.length; i++) {
            double[][] ciktilar = ileriYayilim(girisler[i]);
            double tahmin = ciktilar[ciktilar.length - 1][0];
            if (fonksiyon.equals("Relu")) {
                tahmin = Math.max(0.0, Math.min(1.0, tahmin));
            }
            System.out.printf("%.0f XOR %.0f -> %.3f%n",
                    girisler[i][0], girisler[i][1], tahmin);
        }
    }

    private static int kelimeSayisiniBul(String metin) {
        String kucuk = metin.toLowerCase().replace('ş', 's').replace('ı', 'i')
                .replace('ğ', 'g').replace('ü', 'u').replace('ö', 'o').replace('ç', 'c');
        Matcher matcher = Pattern.compile("(bir|iki|uc|dort|bes)\\s+tane").matcher(kucuk);
        if (!matcher.find()) {
            throw new IllegalArgumentException(
                    "YSA taniminda sayi bulunamadi: " + metin);
        }
        return sayiKelimesi(matcher.group(1));
    }

    private static int sayiKelimesi(String kelime) {
        switch (kelime) {
            case "bir":
                return 1;
            case "iki":
                return 2;
            case "uc":
                return 3;
            case "dort":
                return 4;
            case "bes":
                return 5;
            default:
                throw new IllegalArgumentException("Desteklenmeyen sayi: " + kelime);
        }
    }

    private static int[] girisleriBul(String metin) {
        // Metindeki "bir tane dugum" gibi ifadelerden katman boyutlarini alir.
        Pattern dugumPattern = Pattern.compile(
                "(bir|iki|uc|dort|bes)\\s+tane\\s+dugum",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        Matcher matcher = dugumPattern.matcher(kucukTurkce(metin));
        List<Integer> katmanlar = new ArrayList<Integer>();
        while (matcher.find()) {
            katmanlar.add(sayiKelimesi(matcher.group(1)));
        }
        if (katmanlar.size() < 2) {
            throw new IllegalArgumentException(
                    "Giris katmani ve cikis katmani tanimli olmali.");
        }
        return katmanlar.stream().mapToInt(Integer::intValue).toArray();
    }

    private static String kucukTurkce(String metin) {
        return metin.toLowerCase().replace('İ', 'i').replace('I', 'i');
    }

    private static String[] ysaMetniOku() {
        // YSA tanimini YSA.txt dosyasindan satir satir okur.
        try (BufferedReader okuyucu = new BufferedReader(
                new FileReader(DOSYA_ADI, StandardCharsets.UTF_8))) {
            List<String> satirlar = new ArrayList<String>();
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satirlar.add(satir.trim());
            }
            if (satirlar.isEmpty()) {
                throw new IllegalArgumentException("YSA.txt bos.");
            }
            String birlesikMetin = String.join(" ", satirlar);
            return new String[]{birlesikMetin};
        } catch (IOException hata) {
            throw new IllegalArgumentException(
                    "YSA.txt okunamadi. Dosya kodla ayni dizinde olmali.", hata);
        }
    }

    public static void main(String[] args) {
        try {
            // Gramer metninden giris, katman ve aktivasyon bilgilerini okur.
            String metin = ysaMetniOku()[0];
            String kucukMetin = kucukTurkce(metin);

            Pattern girisPattern = Pattern.compile(
                    "(bir|iki|uc|dort|bes)\\s+tane\\s+giris",
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            Matcher girisMatcher = girisPattern.matcher(kucukMetin);
            if (!girisMatcher.find()) {
                throw new IllegalArgumentException(
                        "Giris sayisi tanimlanmamis.");
            }
            int girisSayisi = sayiKelimesi(girisMatcher.group(1));

            int[] katmanDugumleri = girisleriBul(kucukMetin);
            if (katmanDugumleri[0] != girisSayisi) {
                throw new IllegalArgumentException(
                        "Giris sayisi ile giris katmani dugum sayisi ayni olmali.");
            }

            String fonksiyon;
            if (kucukMetin.matches("(?s).*\\bsigmoid\\b.*")) {
                fonksiyon = "Sigmoid";
            } else if (kucukMetin.matches("(?s).*\\brelu\\b.*")) {
                fonksiyon = "Relu";
            } else {
                throw new IllegalArgumentException(
                        "Aktivasyon fonksiyonu Sigmoid veya Relu olmali.");
            }

            int[] tamKatmanlar = katmanDugumleri;
            _02240224145_SalihaEsma_Sönmezsoy ysa =
                    new _02240224145_SalihaEsma_Sönmezsoy(tamKatmanlar, fonksiyon);
            ysa.calistir();
        } catch (IllegalArgumentException hata) {
            System.out.println("Hata: " + hata.getMessage());
        }
    }
}