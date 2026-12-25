import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class _02240224145_SalihaEsma_Sönmezsoy {
    private static final String DOSYA_ADI = "YSA.txt";
    private static final String URETILEN_DOSYA = "UretilenYSA.java";

    public static void main(String[] args) throws Exception {
        String metin = ysaMetniniOku();
        int girisSayisi = girisSayisiniBul(metin);
        int[] katmanlar = katmanlariBul(metin);
        boolean relu = reluMu(metin);

        // Öğretmenin test varsayımına göre XOR iki girişli ve tek çıkışlıdır.
        if (girisSayisi != 2 || katmanlar[0] != 2
                || katmanlar[katmanlar.length - 1] != 1) {
            throw new IllegalArgumentException(
                    "XOR icin giris sayisi ve giris katmani 2, cikis katmani 1 olmalidir.");
        }

        Path dizin = Paths.get(".").toAbsolutePath().normalize();
        Path kaynakDosyasi = dizin.resolve(URETILEN_DOSYA);
        Path classDosyasi = dizin.resolve("UretilenYSA.class");
        Files.write(kaynakDosyasi, kaynakKoduUret(katmanlar, relu)
                .getBytes(StandardCharsets.UTF_8));

        JavaCompiler derleyici = ToolProvider.getSystemJavaCompiler();
        if (derleyici == null) {
            throw new IllegalStateException(
                    "Java derleyicisi bulunamadi. Programi JDK ile calistirin.");
        }

        int derlemeSonucu = derleyici.run(null, null, System.err,
                "-encoding", "UTF-8", "-d", dizin.toString(), kaynakDosyasi.toString());
        if (derlemeSonucu != 0) {
            throw new IllegalStateException("Uretilen YSA kodu derlenemedi.");
        }

        try (URLClassLoader classLoader = new URLClassLoader(
                new URL[]{dizin.toUri().toURL()}, null)) {
            Class<?> uretilenSinif = Class.forName("UretilenYSA", true, classLoader);
            Method mainMetodu = uretilenSinif.getMethod("main", String[].class);
            mainMetodu.invoke(null, (Object) new String[0]);
        } finally {
            Files.deleteIfExists(classDosyasi);
        }
    }

    private static String ysaMetniniOku() throws IOException {
        Path dosya = Paths.get(DOSYA_ADI);
        if (!Files.exists(dosya)) {
            throw new IOException(DOSYA_ADI + " kodla ayni dizinde bulunamadi.");
        }
        return String.join(" ", Files.readAllLines(dosya, StandardCharsets.UTF_8));
    }

    private static int girisSayisiniBul(String metin) {
        Matcher matcher = Pattern.compile(
                "(bir|iki|uc|dort|bes)\\s+tane\\s+giris")
                .matcher(normalizeEt(metin));
        if (!matcher.find()) {
            throw new IllegalArgumentException("Giris sayisi bulunamadi.");
        }
        return sayiyaCevir(matcher.group(1));
    }

    private static int[] katmanlariBul(String metin) {
        Matcher matcher = Pattern.compile(
                "(bir|iki|uc|dort|bes)\\s+tane\\s+dugum")
                .matcher(normalizeEt(metin));
        List<Integer> katmanlar = new ArrayList<Integer>();
        while (matcher.find()) {
            katmanlar.add(sayiyaCevir(matcher.group(1)));
        }
        if (katmanlar.size() < 2) {
            throw new IllegalArgumentException(
                    "Giris ve cikis katmanlari tanimlanmis olmali.");
        }

        int[] sonuc = new int[katmanlar.size()];
        for (int i = 0; i < katmanlar.size(); i++) {
            sonuc[i] = katmanlar.get(i);
        }
        return sonuc;
    }

    private static boolean reluMu(String metin) {
        String normalizeMetin = normalizeEt(metin);
        if (Pattern.compile("\\bsigmoid\\b").matcher(normalizeMetin).find()) {
            return false;
        }
        if (Pattern.compile("\\brelu\\b").matcher(normalizeMetin).find()) {
            return true;
        }
        throw new IllegalArgumentException(
                "Aktivasyon fonksiyonu Sigmoid veya Relu olmali.");
    }

    private static String normalizeEt(String metin) {
        return metin.replace('İ', 'I').replace('ı', 'i')
                .toLowerCase(Locale.ROOT)
                .replace('ş', 's').replace('ğ', 'g').replace('ü', 'u')
                .replace('ö', 'o').replace('ç', 'c');
    }

    private static int sayiyaCevir(String kelime) {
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
                throw new IllegalArgumentException("Taninmayan sayi: " + kelime);
        }
    }

    private static String kaynakKoduUret(int[] katmanlar, boolean relu) {
        StringBuilder dizi = new StringBuilder();
        for (int i = 0; i < katmanlar.length; i++) {
            if (i > 0) {
                dizi.append(", ");
            }
            dizi.append(katmanlar[i]);
        }

        return "import java.util.Locale;\n"
                + "import java.util.Random;\n\n"
                + "public class UretilenYSA {\n"
                + "    private static final int GIRIS_SAYISI = 2;\n"
                + "    private static final int[] KATMANLAR = {" + dizi + "};\n"
                + "    private static final boolean RELU = " + relu + ";\n"
                + "    private static final int EPOCH = 100000;\n"
                + "    private static final double OGRENME_ORANI = 0.1;\n"
                + "    private static final double[][] AGIRLIKLAR = new double[KATMANLAR.length][];\n"
                + "    private static final double[][] BIASLAR = new double[KATMANLAR.length][];\n"
                + "    private static final Random RASTGELE = new Random(2026);\n\n"
                + "    private static void agirliklariBaslat() {\n"
                + "        int oncekiDugum = GIRIS_SAYISI;\n"
                + "        for (int katman = 0; katman < KATMANLAR.length; katman++) {\n"
                + "            int dugumSayisi = KATMANLAR[katman];\n"
                + "            AGIRLIKLAR[katman] = new double[oncekiDugum * dugumSayisi];\n"
                + "            BIASLAR[katman] = new double[dugumSayisi];\n"
                + "            double sinir = Math.sqrt(2.0 / (oncekiDugum + dugumSayisi));\n"
                + "            for (int i = 0; i < AGIRLIKLAR[katman].length; i++) {\n"
                + "                AGIRLIKLAR[katman][i] = RASTGELE.nextGaussian() * sinir;\n"
                + "            }\n"
                + "            oncekiDugum = dugumSayisi;\n"
                + "        }\n"
                + "    }\n\n"
                + "    private static double sigmoid(double x) {\n"
                + "        if (x >= 0.0) {\n"
                + "            double e = Math.exp(-x);\n"
                + "            return 1.0 / (1.0 + e);\n"
                + "        }\n"
                + "        double e = Math.exp(x);\n"
                + "        return e / (1.0 + e);\n"
                + "    }\n\n"
                + "    private static double[][] ileriYayilim(double[] giris, double[][] netler) {\n"
                + "        double[][] ciktilar = new double[KATMANLAR.length + 1][];\n"
                + "        ciktilar[0] = giris.clone();\n"
                + "        for (int katman = 0; katman < KATMANLAR.length; katman++) {\n"
                + "            int dugumSayisi = KATMANLAR[katman];\n"
                + "            double[] yeniCiktilar = new double[dugumSayisi];\n"
                + "            netler[katman] = new double[dugumSayisi];\n"
                + "            for (int j = 0; j < dugumSayisi; j++) {\n"
                + "                double toplam = BIASLAR[katman][j];\n"
                + "                for (int i = 0; i < ciktilar[katman].length; i++) {\n"
                + "                    toplam += ciktilar[katman][i]\n"
                + "                            * AGIRLIKLAR[katman][i * dugumSayisi + j];\n"
                + "                }\n"
                + "                netler[katman][j] = toplam;\n"
                + "                if (katman == KATMANLAR.length - 1 || !RELU) {\n"
                + "                    yeniCiktilar[j] = sigmoid(toplam);\n"
                + "                } else {\n"
                + "                    yeniCiktilar[j] = Math.max(0.0, toplam);\n"
                + "                }\n"
                + "            }\n"
                + "            ciktilar[katman + 1] = yeniCiktilar;\n"
                + "        }\n"
                + "        return ciktilar;\n"
                + "    }\n\n"
                + "    private static void egit(double[][] girisler, double[][] hedefler) {\n"
                + "        for (int epoch = 0; epoch < EPOCH; epoch++) {\n"
                + "            for (int ornek = 0; ornek < girisler.length; ornek++) {\n"
                + "                double[][] netler = new double[KATMANLAR.length][];\n"
                + "                double[][] ciktilar = ileriYayilim(girisler[ornek], netler);\n"
                + "                double[][] deltalar = new double[KATMANLAR.length][];\n"
                + "                int sonKatman = KATMANLAR.length - 1;\n"
                + "                deltalar[sonKatman] = new double[KATMANLAR[sonKatman]];\n"
                + "                for (int j = 0; j < KATMANLAR[sonKatman]; j++) {\n"
                + "                    double cikti = ciktilar[sonKatman + 1][j];\n"
                + "                    deltalar[sonKatman][j] = (hedefler[ornek][j] - cikti)\n"
                + "                            * cikti * (1.0 - cikti);\n"
                + "                }\n"
                + "                for (int katman = sonKatman - 1; katman >= 0; katman--) {\n"
                + "                    deltalar[katman] = new double[KATMANLAR[katman]];\n"
                + "                    for (int i = 0; i < KATMANLAR[katman]; i++) {\n"
                + "                        double toplam = 0.0;\n"
                + "                        for (int j = 0; j < KATMANLAR[katman + 1]; j++) {\n"
                + "                            toplam += deltalar[katman + 1][j]\n"
                + "                                    * AGIRLIKLAR[katman + 1][i * KATMANLAR[katman + 1] + j];\n"
                + "                        }\n"
                + "                        double turev = RELU\n"
                + "                                ? (netler[katman][i] > 0.0 ? 1.0 : 0.0)\n"
                + "                                : ciktilar[katman + 1][i]\n"
                + "                                        * (1.0 - ciktilar[katman + 1][i]);\n"
                + "                        deltalar[katman][i] = toplam * turev;\n"
                + "                    }\n"
                + "                }\n"
                + "                for (int katman = 0; katman < KATMANLAR.length; katman++) {\n"
                + "                    int oncekiDugum = ciktilar[katman].length;\n"
                + "                    int dugumSayisi = KATMANLAR[katman];\n"
                + "                    for (int i = 0; i < oncekiDugum; i++) {\n"
                + "                        for (int j = 0; j < dugumSayisi; j++) {\n"
                + "                            int indeks = i * dugumSayisi + j;\n"
                + "                            AGIRLIKLAR[katman][indeks] += OGRENME_ORANI\n"
                + "                                    * ciktilar[katman][i] * deltalar[katman][j];\n"
                + "                        }\n"
                + "                    }\n"
                + "                    for (int j = 0; j < dugumSayisi; j++) {\n"
                + "                        BIASLAR[katman][j] += OGRENME_ORANI * deltalar[katman][j];\n"
                + "                    }\n"
                + "                }\n"
                + "            }\n"
                + "        }\n"
                + "    }\n\n"
                + "    public static void main(String[] args) {\n"
                + "        double[][] girisler = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};\n"
                + "        double[][] hedefler = {{0}, {1}, {1}, {0}};\n"
                + "        agirliklariBaslat();\n"
                + "        egit(girisler, hedefler);\n"
                + "        for (double[] giris : girisler) {\n"
                + "            double[][] netler = new double[KATMANLAR.length][];\n"
                + "            double[][] ciktilar = ileriYayilim(giris, netler);\n"
                + "            double tahmin = ciktilar[ciktilar.length - 1][0];\n"
                + "            System.out.printf(Locale.US, \"%.0f XOR %.0f -> %.3f%n\",\n"
                + "                    giris[0], giris[1], tahmin);\n"
                + "        }\n"
                + "    }\n"
                + "}\n";
    }
}
