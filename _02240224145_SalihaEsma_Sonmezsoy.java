import java.nio.file.Files;
import java.nio.file.Paths;

class _02240224145_SalihaEsma_Sonmezsoy {

    static String kod = "";
    static String path = "YSA.txt";

    public static void main(String[] args) throws Exception {
        // 1) YSA.txt dosyasini oku ve kelimelere ayir
        String metin = new String(Files.readAllBytes(Paths.get(path)), "UTF-8");
        String[] kelimeler = metin.replace("\uFEFF", "").trim().split("\\s+");

        // 2) "tane" kelimesinden onceki sayilari topla
        //    Ilki giris sayisi, digerleri katmanlardaki dugum sayilari
        String katmanlar = "";
        for (int i = 1; i < kelimeler.length; i++) {
            if (kelimeler[i].equalsIgnoreCase("tane")) {
                if (!katmanlar.equals("")) {
                    katmanlar = katmanlar + ", ";
                }
                katmanlar = katmanlar + sayiyaCevir(kelimeler[i - 1]);
            }
        }

        // Son kelime aktivasyon fonksiyonu
        boolean relu = kelimeler[kelimeler.length - 1].toLowerCase(java.util.Locale.ROOT).startsWith("relu");

        // 3) Yeni YSA kodunu yaz ve dosyaya kaydet
        kodUret(katmanlar, relu);
        Files.write(Paths.get("UretilenYSA.java"), kod.getBytes("UTF-8"));

        // 4) Yeni dosyayi calistir
        new ProcessBuilder("java", "UretilenYSA.java").inheritIO().start().waitFor();
    }

    static int sayiyaCevir(String kelime) {
        kelime = kelime.toLowerCase(java.util.Locale.ROOT);
        if (kelime.equals("bir")) return 1;
        if (kelime.equals("iki")) return 2;
        if (kelime.equals("uc") || kelime.equals("\u00fc\u00e7")) return 3;
        if (kelime.equals("dort") || kelime.equals("d\u00f6rt")) return 4;
        return 5; // bes
    }

    // Uretilecek dosyaya bir satir ekler
    static void yaz(String satir) {
        kod = kod + satir + "\n";
    }

    static void kodUret(String katmanlar, boolean relu) {
        yaz("import java.util.Random;");
        yaz("");
        yaz("public class UretilenYSA {");
        yaz("    // Ilk sayi giris sayisi, digerleri katmanlar");
        yaz("    static int[] N = {" + katmanlar + "};");
        yaz("    static boolean RELU = " + relu + ";");
        yaz("    static int SON = N.length - 1; // cikis katmani");
        yaz("");
        yaz("    static double[][][] agirlik = new double[N.length][][];");
        yaz("    static double[][] bias = new double[N.length][];");
        yaz("    static double[][] cikti = new double[N.length][];");
        yaz("    static double[][] delta = new double[N.length][]; // hata payi");
        yaz("    static Random rastgele = new Random(1);");
        yaz("");
        yaz("    // Agirliklara rastgele ilk degerler verir");
        yaz("    static void baslat() {");
        yaz("        double sinir = RELU ? 1 : 4;");
        yaz("        for (int k = 1; k <= SON; k++) {");
        yaz("            agirlik[k] = new double[N[k]][N[k - 1]];");
        yaz("            bias[k] = new double[N[k]];");
        yaz("            cikti[k] = new double[N[k]];");
        yaz("            delta[k] = new double[N[k]];");
        yaz("            for (int j = 0; j < N[k]; j++) {");
        yaz("                for (int i = 0; i < N[k - 1]; i++) {");
        yaz("                    agirlik[k][j][i] = sinir * (rastgele.nextDouble() * 2 - 1);");
        yaz("                }");
        yaz("            }");
        yaz("        }");
        yaz("    }");
        yaz("");
        yaz("    // Ileri yayilim: tahmin yapar");
        yaz("    static double tahminEt(double[] giris) {");
        yaz("        cikti[0] = giris;");
        yaz("        for (int k = 1; k <= SON; k++) {");
        yaz("            for (int j = 0; j < N[k]; j++) {");
        yaz("                double toplam = bias[k][j];");
        yaz("                for (int i = 0; i < N[k - 1]; i++) {");
        yaz("                    toplam += agirlik[k][j][i] * cikti[k - 1][i];");
        yaz("                }");
        yaz("                if (RELU && k != SON) {");
        yaz("                    cikti[k][j] = Math.max(0, toplam);");
        yaz("                } else {");
        yaz("                    cikti[k][j] = 1 / (1 + Math.exp(-toplam)); // sigmoid");
        yaz("                }");
        yaz("            }");
        yaz("        }");
        yaz("        return cikti[SON][0];");
        yaz("    }");
        yaz("");
        yaz("    // Geri yayilim: her dugumun hatadaki payini bulur");
        yaz("    static void hataBul(double hedef) {");
        yaz("        delta[SON][0] = hedef - cikti[SON][0];");
        yaz("        for (int k = SON - 1; k >= 1; k--) {");
        yaz("            for (int i = 0; i < N[k]; i++) {");
        yaz("                double toplam = 0;");
        yaz("                for (int j = 0; j < N[k + 1]; j++) {");
        yaz("                    toplam += delta[k + 1][j] * agirlik[k + 1][j][i];");
        yaz("                }");
        yaz("                double turev;");
        yaz("                if (RELU) {");
        yaz("                    turev = cikti[k][i] > 0 ? 1 : 0;");
        yaz("                } else {");
        yaz("                    turev = cikti[k][i] * (1 - cikti[k][i]);");
        yaz("                }");
        yaz("                delta[k][i] = toplam * turev;");
        yaz("            }");
        yaz("        }");
        yaz("    }");
        yaz("");
        yaz("    // Agirliklari hatayi azaltacak yonde degistirir");
        yaz("    static void agirlikGuncelle() {");
        yaz("        double ogrenmeOrani = 0.1;");
        yaz("        for (int k = 1; k <= SON; k++) {");
        yaz("            for (int j = 0; j < N[k]; j++) {");
        yaz("                for (int i = 0; i < N[k - 1]; i++) {");
        yaz("                    agirlik[k][j][i] += ogrenmeOrani * delta[k][j] * cikti[k - 1][i];");
        yaz("                }");
        yaz("                bias[k][j] += ogrenmeOrani * delta[k][j];");
        yaz("            }");
        yaz("        }");
        yaz("    }");
        yaz("");
        yaz("    public static void main(String[] args) {");
        yaz("        double[][] girisler = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};");
        yaz("        double[] hedefler = {0, 1, 1, 0};");
        yaz("");
        yaz("        // Ag ogrenemezse yeni agirliklarla tekrar dener");
        yaz("        for (int deneme = 0; deneme < 50; deneme++) {");
        yaz("            baslat();");
        yaz("");
        yaz("            // Egitim");
        yaz("            for (int epoch = 0; epoch < 20000; epoch++) {");
        yaz("                for (int ornek = 0; ornek < 4; ornek++) {");
        yaz("                    tahminEt(girisler[ornek]);");
        yaz("                    hataBul(hedefler[ornek]);");
        yaz("                    agirlikGuncelle();");
        yaz("                }");
        yaz("            }");
        yaz("");
        yaz("            // Kac ornegi dogru biliyor?");
        yaz("            int dogru = 0;");
        yaz("            for (int ornek = 0; ornek < 4; ornek++) {");
        yaz("                double fark = hedefler[ornek] - tahminEt(girisler[ornek]);");
        yaz("                if (Math.abs(fark) < 0.1) dogru++;");
        yaz("            }");
        yaz("            if (dogru == 4) break;");
        yaz("        }");
        yaz("");
        yaz("        // Test");
        yaz("        for (int ornek = 0; ornek < 4; ornek++) {");
        yaz("            double[] g = girisler[ornek];");
        yaz("            System.out.printf(java.util.Locale.US, \"%.0f XOR %.0f -> %.3f%n\", g[0], g[1], tahminEt(g));");
        yaz("        }");
        yaz("    }");
        yaz("}");
    }
}
