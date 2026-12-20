PROGRAM YAPISI VE ANLAMI

ÖDEV-3 ve 4: HATA , TÜRAV VE AĞIRLIK GÜNCELLEME

YSA kodunun yazılması için bir gramer tanımlanacaktır ve bu gramerin test edilmesi için YSA’yı tanıtan bir
paragraf yazılması isteniyor.
Gramer:
&lt;paragraf&gt;&lt;giris&gt;&lt;girisKatman&gt;{&lt;gizliKatman&gt;}&lt;cikisKatman&gt;&lt;Fonksiyon&gt;
&lt;giriş&gt;&lt;sayi&gt;”tane giris”
&lt;sayi&gt; bir | iki | uc | dort | bes
&lt;girisKatman&gt;  &lt;sayi&gt;&lt;sabit&gt;
&lt;sabit&gt; ”tane dugum”
&lt;gizliKatman&gt; &lt;sayi&gt;&lt;sabit&gt;
&lt;cikisKatman&gt; &lt;sayi&gt;&lt;sabit&gt;
&lt;Fonksiyon&gt;  Sigmoid | Relu
Bu ödev çalışmasında Yapay Sinir Ağlarından XOR problemini çözmek amacıyla bu ağın tanıtılması ile ilgili bir
paragraflık bilgi verilecektir. Bu bilgiler ışığında XOR işlemini gerçekleştiren YSA’nın eğitim ve test işlemini
gerçekleştiren kodları yazan program yazılacaktır. Programın ana hatları
Program
Eğitim için:
Döngü
HataHesaplama
HatayaGöreTürev
AğırlıkGüncelleme
Test
Şeklinde olacaktır. Ödev 3 ve Ödev 4 bu yapıdan oluşacaktır. Son ödev olarak bu çalışma yapılıp Ödev 3 ve
Ödev 4 olarak değerlendirilecektir. Değerlendirme her iki ödev için tek seferde yapılacaktır ve puanlama 70
üzerinden yapılacaktır.
Not: ödevde uygulanacak kurallar.
1) Ödevler Arş.Gör.Hüseyin Enes Okutan’ın size tarif etmiş olduğu yöntem ile ödev teslimi
yapılacaktır.
2) Ödevler 27 Aralık 2026 Pazar günü saat 23:59’a kadar teslim edilecektir.
3) Yazmış olduğunuz kodlarda indentation kuralına uyulacaktır.
4) Ödevlerin sınavı teslim tarihinden sonraki hafta yapılacaktır. Sınav tarihi ayrıca duyurulacaktır.
5) Ödevlerde kullanılacak dil Java olarak belirlenmiştir.
6) Çalışmayan veya verilen test dosyasındaki miktarı önemli olmaksızın belli başlı değişiklikler
(boşluk koyma, kodu değiştirme vb.) ile çalışan kodlar dikkate alınmayacaktır.
7) Ödevler sadece .java uzantılı bir dosya olarak yüklenmelidir. Bunun dışındaki yüklemeler
dikkate alınmayacaktır.
8) Dosya adı “numara_ad_soyad” şeklinde olmalıdır.
9) Kod içerisinde okunacak txt dosyası “YSA.txt” şeklinde olmalıdır. Aynı dizinde olacağından tam
bir path belirtilmesine gerek yoktur. (path = “YSA.txt”)
10) Path kullanıcıdan girdi olarak alınmayıp kod içerisinde bir değişken olarak tanımlanacaktır. Bu
değişken ödev gönderilirken sadece “YSA.txt” olarak ayarlanacaktır.
11) Yukarıdaki kurallardan herhangi birine uymayan ödevler kesinlikle değerlendirmeye
alınmayacaktır.


Ödev kapsamında, verilen gramer kurallarına uygun olarak metinsel biçimde tanımlanan bir Yapay Sinir Ağı (YSA) mimarisinin analiz edilmesi ve ilgili ağın eğitim ve test işlemlerini gerçekleştirecek kaynak kodun otomatik olarak üretilmesi beklenmektedir.
Girdi olarak verilen metinden giriş sayısı, katman sayıları, katmanlardaki düğüm sayıları ve aktivasyon fonksiyonu belirlenmelidir.
Program, yalnızca belirli bir YSA mimarisine özgü çalışmamalı, verilen gramer kapsamında farklı ağ mimarilerini desteklemelidir.
Gramerde belirtilen Sigmoid ve ReLU aktivasyon fonksiyonları desteklenmelidir.
Üretilen kaynak kod, XOR probleminin çözümüne yönelik eğitim ve test işlemlerini gerçekleştirebilmelidir.
Eğitim sürecinde ileri yayılım, hata hesaplama, hataya göre türev hesaplama ve ağırlık güncelleme işlemleri gerçekleştirilmelidir.
Eğitim tamamlandıktan sonra XOR probleminin tüm girdi kombinasyonları için test işlemleri gerçekleştirilmeli ve sonuçlar gösterilmelidir.
Örnek girdi:

iki tane giris 
iki tane dugum 
dort tane dugum 
bir tane dugum 
Sigmoid


Yukarıdaki örnek girdi; iki girişli, giriş katmanında iki, gizli katmanında dört ve çıkış katmanında bir düğüm bulunan, Sigmoid aktivasyon fonksiyonuna sahip bir Yapay Sinir Ağını ifade etmektedir.


Ağ Parametrelerinin Tanımlanması
Ağırlıkların Başlatılması

Eğitim
      Döngü
           Hata Hesaplama
           Hataya Göre Türev Hesaplama
           Ağırlık Güncelleme

Test
      Tahminlerin Hesaplanması
       Sonuçların Gösterilmesi



Örnek test çıktısı:

0 XOR 0 -> 0.012 
0 XOR 1 -> 0.987 
1 XOR 0 -> 0.981 
1 XOR 1 -> 0.019

Test çıktısındaki sayısal değerler örnek niteliğindedir.

YSA tanım metni (Girdi) -> Metni oku -> Gramer kurallarına göre analiz et -> YSA mimarisini belirle -> Eğitim ve test işlemlerini gerçekleştirecek kaynak kodu üret -> Üretilen kaynak kodu çalıştır -> XOR test sonuçlarını görüntüle
Ödevin amacı doğrudan XOR problemini çözen bir YSA kodu yazmak değil, verilen metinsel tanıma göre YSA kodunu otomatik olarak üreten bir program geliştirmektir.
YSA mimarisine ilişkin parametreler kod içerisinde sabit olarak tanımlanmamalı, verilen girdiden elde edilmelidir.
Ödev 3 ve Ödev 4 birlikte teslim edilecek ve tek seferde 70 puan üzerinden değerlendirilecektir.
Ödevinizi geliştirirken yukarıdaki kurallara ve paylaşılan ödev dokümanındaki gramer tanımlarına uyduğunuzdan emin olunuz.






