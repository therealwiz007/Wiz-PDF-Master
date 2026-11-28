#!/usr/bin/env python3
"""Writes fastlane/metadata/android/<locale>/{title,short_description,full_description}.txt and
changelogs/14.txt for the 12 locales, plus store-assets/LISTING_COUNTS.md. Non-English texts are
machine translated and NOT native-reviewed (flagged in STATUS.md)."""
import os, io
FULL_EN = """Wiz PDF Master is a document scanner and PDF tool for your phone. Scan documents to PDF, sign a PDF, fill and sign forms, and fix pages, with no watermark, no account and no subscription. Your files stay on your phone.

SCAN DOCUMENTS TO PDF
• Auto edge detection and auto-capture, batch scanning, book mode (two pages from one photo)
• Clean looks: Magic colour, grayscale, black & white, shadow removal
• ID card scanner, QR and barcode scanner
• OCR makes PDFs searchable: Latin, Hindi (Devanagari), Chinese, Japanese and Korean text

SIGN & FILL FORMS
• Draw or photograph your signature and place it on one page or all pages
• Fill & Sign: text, dates, ticks, initials and your saved details
• Add text and notes to any PDF

PDF TOOLS
• Merge PDF files, split PDF pages, organise pages
• Compress PDF to a size you choose
• Image to PDF and PDF to JPG
• Export text (TXT, or Word text only)
• Watermark, page numbers, password protect or unlock
• Share as images or one long image

PDF READER
• Fast PDF reader with search, thumbnails, night mode and resume
• Read aloud with your phone's voices
• Folders and favourites to keep things tidy

PRIVACY
Your scans and PDFs stay on your phone. There is no account to create.

12 languages. Made by Wiz Labs."""
NOTES_EN = """• New look and a friendly helper, Paige
• Fill & Sign: text, dates, ticks, initials, saved details
• Folders, favourites and sorting
• Book mode, smart file names, Word (text only) export, read aloud
• 12 languages"""
L = {
 "en-US": ("Wiz PDF Master: Scanner & Sign", "Scan to PDF, sign & fill forms, OCR. No watermark, no account, no subscription.", FULL_EN, NOTES_EN),
 "hi-IN": ("Wiz PDF Master: स्कैनर और साइन", "दस्तावेज़ PDF में स्कैन करें, साइन करें, फ़ॉर्म भरें, OCR। न वॉटरमार्क, न खाता।",
  """PDF Master आपके फ़ोन को दस्तावेज़ स्कैनर और PDF टूलकिट बना देता है।
PDF स्कैन करें, साइन करें, भरें और ठीक करें — बिना वॉटरमार्क, बिना खाते और बिना सब्सक्रिप्शन के। आपकी फ़ाइलें आपके फ़ोन में ही रहती हैं।

स्कैन करके PDF बनाएँ
• किनारों की अपने-आप पहचान, ऑटो-कैप्चर, बैच स्कैन, बुक मोड (एक फ़ोटो में दो पेज)
• साफ़ लुक: मैजिक कलर, ग्रेस्केल, ब्लैक एंड व्हाइट, परछाई हटाना
• ID कार्ड स्कैन, QR और बारकोड स्कैन
• OCR से खोजने योग्य PDF (लैटिन, हिंदी/देवनागरी, चीनी, जापानी, कोरियाई)

साइन और भरें
• अपना हस्ताक्षर बनाएँ या फ़ोटो लें और किसी भी पेज पर लगाएँ
• भरें और साइन करें: टेक्स्ट, तारीख़, सही के निशान, आद्याक्षर और सहेजी जानकारी
• किसी भी PDF में टेक्स्ट और नोट जोड़ें

PDF टूल
• मर्ज, स्प्लिट, पेज व्यवस्थित करें, मनचाहे साइज़ में कंप्रेस करें
• इमेज से PDF, PDF से JPG, टेक्स्ट निर्यात (TXT / Word, केवल टेक्स्ट)
• वॉटरमार्क, पेज नंबर, पासवर्ड लगाएँ या हटाएँ
• प्रिंट, इमेज के रूप में शेयर करें

पढ़ें
• खोज, थंबनेल, नाइट मोड वाला तेज़ रीडर
• फ़ोन की आवाज़ में ज़ोर से पढ़ें
• फ़ोल्डर और तारांकित दस्तावेज़

12 भाषाएँ। Wiz Labs द्वारा।""", "• नया रूप और साथी Paige\n• भरें और साइन करें: टेक्स्ट, तारीख़, निशान, आद्याक्षर\n• फ़ोल्डर, तारांकित और क्रम\n• बुक मोड, स्मार्ट नाम, Word (केवल टेक्स्ट), प्रिंट, ज़ोर से पढ़ना\n• 12 भाषाएँ, शॉर्टकट, क्विक टाइल और विजेट"),
 "es-419": ("Wiz PDF Master: Escáner, firma", "Escanea a PDF, firma y rellena formularios, OCR. Sin marca de agua ni cuenta.",
  """PDF Master convierte tu teléfono en un escáner de documentos y un kit de herramientas PDF.
Escanea, firma, rellena y arregla PDF, sin marca de agua, sin cuenta y sin suscripción. Tus archivos se quedan en tu teléfono.

ESCANEAR A PDF
• Detección automática de bordes y captura automática, escaneo por lotes, modo libro (dos páginas de una foto)
• Aspecto limpio: color Mágico, escala de grises, blanco y negro, sin sombras
• Escaneo de DNI, códigos QR y de barras
• PDF con texto buscable mediante OCR (latino, hindi/devanagari, chino, japonés, coreano)

FIRMAR Y RELLENAR
• Dibuja o fotografía tu firma y colócala en cualquier página
• Rellenar y firmar: texto, fechas, marcas, iniciales y tus datos guardados
• Añade texto y notas a cualquier PDF

HERRAMIENTAS PDF
• Unir, dividir, organizar páginas, comprimir al tamaño que elijas
• Imágenes a PDF, PDF a JPG, exportar texto (TXT / Word, solo texto)
• Marca de agua, números de página, proteger o desbloquear con contraseña
• Imprimir y compartir como imágenes

LEER
• Lector rápido con búsqueda, miniaturas y modo noche
• Lectura en voz alta con las voces de tu teléfono
• Carpetas y destacados

12 idiomas. Hecho por Wiz Labs.""", "• Nuevo diseño y una ayudante, Paige\n• Rellenar y firmar: texto, fechas, marcas, iniciales\n• Carpetas, destacados y orden\n• Modo libro, nombres inteligentes, Word (solo texto), imprimir, lectura en voz alta\n• 12 idiomas, accesos directos, mosaico y widget"),
 "pt-BR": ("Wiz PDF Master: Scanner PDF", "Digitalize em PDF, assine, preencha formulários, OCR. Sem marca d'água e conta.",
  """O PDF Master transforma seu celular em um scanner de documentos e um kit de ferramentas PDF.
Digitalize, assine, preencha e ajuste PDFs, sem marca d'água, sem conta e sem assinatura. Seus arquivos ficam no seu celular.

DIGITALIZAR PARA PDF
• Detecção automática de bordas e captura automática, lote, modo livro (duas páginas em uma foto)
• Visual limpo: cor Mágica, tons de cinza, preto e branco, sem sombras
• Digitalização de RG, QR code e código de barras
• PDFs pesquisáveis com OCR (latino, hindi/devanágari, chinês, japonês, coreano)

ASSINAR E PREENCHER
• Desenhe ou fotografe sua assinatura e coloque em qualquer página
• Preencher e assinar: texto, datas, vistos, iniciais e seus dados salvos
• Adicione texto e anotações a qualquer PDF

FERRAMENTAS PDF
• Juntar, dividir, organizar páginas, comprimir para o tamanho que quiser
• Imagens para PDF, PDF para JPG, exportar texto (TXT / Word, somente texto)
• Marca d'água, números de página, proteger ou desbloquear com senha
• Imprimir e compartilhar como imagens

LER
• Leitor rápido com busca, miniaturas e modo noturno
• Leitura em voz alta com as vozes do celular
• Pastas e favoritos

12 idiomas. Feito pela Wiz Labs.""", "• Visual novo e uma ajudante, a Paige\n• Preencher e assinar: texto, datas, vistos, iniciais\n• Pastas, favoritos e ordenação\n• Modo livro, nomes inteligentes, Word (somente texto), imprimir, leitura em voz alta\n• 12 idiomas, atalhos, bloco rápido e widget"),
 "id": ("Wiz PDF Master: Pemindai PDF", "Pindai ke PDF, tanda tangan & isi formulir, OCR. Tanpa watermark dan akun.",
  """PDF Master mengubah ponsel Anda menjadi pemindai dokumen dan perangkat PDF.
Pindai, tanda tangani, isi, dan rapikan PDF, tanpa watermark, tanpa akun, tanpa langganan. File Anda tetap di ponsel.

PINDAI KE PDF
• Deteksi tepi otomatis dan tangkap otomatis, pindai massal, mode buku (dua halaman dalam satu foto)
• Tampilan bersih: warna Ajaib, abu-abu, hitam putih, hapus bayangan
• Pindai KTP, kode QR, dan barcode
• PDF yang bisa dicari dengan OCR (Latin, Hindi/Devanagari, Mandarin, Jepang, Korea)

TANDA TANGAN & ISI
• Gambar atau foto tanda tangan Anda dan tempatkan di halaman mana pun
• Isi & Tanda tangan: teks, tanggal, centang, inisial, dan data tersimpan
• Tambahkan teks dan catatan ke PDF apa pun

ALAT PDF
• Gabung, pisah, atur halaman, kompres ke ukuran pilihan
• Gambar ke PDF, PDF ke JPG, ekspor teks (TXT / Word, hanya teks)
• Watermark, nomor halaman, kunci atau buka kata sandi
• Cetak dan bagikan sebagai gambar

BACA
• Pembaca cepat dengan pencarian, thumbnail, dan mode malam
• Baca nyaring dengan suara ponsel Anda
• Folder dan bintang

12 bahasa. Dibuat oleh Wiz Labs.""", "• Tampilan baru dan pendamping, Paige\n• Isi & Tanda tangan: teks, tanggal, centang, inisial\n• Folder, bintang, dan urutan\n• Mode buku, nama pintar, Word (hanya teks), cetak, baca nyaring\n• 12 bahasa, pintasan, tile cepat, dan widget"),
 "ar": ("Wiz PDF Master: ماسح وتوقيع", "امسح المستندات إلى PDF ووقّع واملأ النماذج، OCR. بلا علامة مائية ولا حساب.",
  """يحوّل PDF Master هاتفك إلى ماسح مستندات وأدوات PDF.
امسح ووقّع واملأ وأصلح ملفات PDF، بلا علامة مائية ولا حساب ولا اشتراك. تبقى ملفاتك على هاتفك.

المسح إلى PDF
• كشف تلقائي للحواف والتقاط تلقائي ومسح دفعات ووضع الكتاب (صفحتان بصورة واحدة)
• مظهر نظيف: لون سحري ورمادي وأبيض وأسود وإزالة الظلال
• مسح بطاقة الهوية ورموز QR والباركود
• ملفات PDF قابلة للبحث بالتعرّف الضوئي (لاتيني وهندي وصيني وياباني وكوري)

التوقيع والتعبئة
• ارسم توقيعك أو صوّره وضعه على أي صفحة
• تعبئة وتوقيع: نص وتواريخ وعلامات وأحرف أولى وبياناتك المحفوظة
• أضف نصًا وملاحظات إلى أي PDF

أدوات PDF
• دمج وتقسيم وتنظيم الصفحات وضغط بالحجم الذي تختاره
• صور إلى PDF وPDF إلى JPG وتصدير النص (TXT / Word، نص فقط)
• علامة مائية وأرقام صفحات وحماية بكلمة مرور
• طباعة ومشاركة كصور

القراءة
• قارئ سريع مع بحث ومصغّرات ووضع ليلي
• قراءة بصوت عالٍ بأصوات هاتفك
• مجلدات ومفضّلة

12 لغة. من Wiz Labs.""", "• مظهر جديد ومساعدة لطيفة اسمها Paige\n• تعبئة وتوقيع: نص وتواريخ وعلامات\n• مجلدات ومفضّلة وفرز\n• وضع الكتاب وأسماء ذكية وWord (نص فقط) وطباعة وقراءة بصوت عالٍ\n• 12 لغة واختصارات وبلاطة سريعة وأداة"),
 "ru-RU": ("Wiz PDF Master: скан и подпись", "Сканируйте в PDF, подписывайте, заполняйте формы. Без водяных знаков и аккаунта.",
  """PDF Master превращает телефон в сканер документов и набор инструментов для PDF.
Сканируйте, подписывайте, заполняйте и исправляйте PDF — без водяных знаков, без аккаунта и без подписки. Ваши файлы остаются на телефоне.

СКАН В PDF
• Автоопределение краёв и автосъёмка, пакетное сканирование, режим книги (две страницы за один снимок)
• Чистый вид: цвет «Магия», оттенки серого, чёрно-белый, удаление теней
• Скан удостоверений, QR-кодов и штрихкодов
• PDF с поиском по тексту (OCR: латиница, хинди, китайский, японский, корейский)

ПОДПИСЬ И ЗАПОЛНЕНИЕ
• Нарисуйте или сфотографируйте подпись и поставьте на любую страницу
• Заполнить и подписать: текст, даты, галочки, инициалы и сохранённые данные
• Добавляйте текст и заметки в любой PDF

ИНСТРУМЕНТЫ PDF
• Объединение, разделение, порядок страниц, сжатие до нужного размера
• Изображения в PDF, PDF в JPG, экспорт текста (TXT / Word, только текст)
• Водяной знак, номера страниц, защита паролем
• Печать и отправка как изображения

ЧТЕНИЕ
• Быстрый просмотр с поиском, миниатюрами и ночным режимом
• Чтение вслух голосами телефона
• Папки и избранное

12 языков. Сделано Wiz Labs.""", "• Новый вид и помощница Paige\n• Заполнить и подписать: текст, даты, галочки, инициалы\n• Папки, избранное и сортировка\n• Режим книги, умные имена, Word (только текст), печать, чтение вслух\n• 12 языков, ярлыки, плитка и виджет"),
 "tr-TR": ("Wiz PDF Master: Tara ve İmzala", "Belgeleri PDF'ye tara, imzala ve form doldur, OCR. Filigran ve hesap yok.",
  """PDF Master telefonunuzu belge tarayıcıya ve PDF araç takımına çevirir.
PDF'leri tarayın, imzalayın, doldurun ve düzeltin — filigran, hesap ve abonelik olmadan. Dosyalarınız telefonunuzda kalır.

PDF'YE TARA
• Otomatik kenar algılama ve otomatik çekim, toplu tarama, kitap modu (tek çekimde iki sayfa)
• Temiz görünüm: Sihirli renk, gri tonlama, siyah beyaz, gölge giderme
• Kimlik kartı, QR ve barkod tarama
• OCR ile aranabilir PDF (Latin, Hintçe, Çince, Japonca, Korece)

İMZALA VE DOLDUR
• İmzanızı çizin veya fotoğraflayın, istediğiniz sayfaya koyun
• Doldur ve İmzala: metin, tarih, onay işareti, baş harfler ve kayıtlı bilgileriniz
• Her PDF'ye metin ve not ekleyin

PDF ARAÇLARI
• Birleştir, böl, sayfaları düzenle, istediğiniz boyuta sıkıştır
• Resimden PDF'ye, PDF'den JPG'ye, metin dışa aktarma (TXT / Word, yalnızca metin)
• Filigran, sayfa numarası, parola ekle veya kaldır
• Yazdır ve resim olarak paylaş

OKU
• Arama, küçük resimler ve gece modlu hızlı okuyucu
• Telefonunuzun sesleriyle sesli okuma
• Klasörler ve yıldızlılar

12 dil. Wiz Labs yapımı.""", "• Yeni görünüm ve yardımcı Paige\n• Doldur ve İmzala: metin, tarih, onay, baş harfler\n• Klasörler, yıldızlılar ve sıralama\n• Kitap modu, akıllı adlar, Word (yalnızca metin), yazdırma, sesli okuma\n• 12 dil, kısayollar, hızlı kutucuk ve widget"),
 "vi": ("Wiz PDF Master: Quét & Ký PDF", "Quét thành PDF, ký và điền biểu mẫu, OCR. Không hình mờ, không tài khoản.",
  """PDF Master biến điện thoại của bạn thành máy quét tài liệu và bộ công cụ PDF.
Quét, ký, điền và chỉnh sửa PDF — không hình mờ, không tài khoản, không đăng ký. Tệp của bạn ở lại trên điện thoại.

QUÉT SANG PDF
• Tự nhận viền và tự chụp, quét hàng loạt, chế độ sách (hai trang một lần chụp)
• Giao diện sạch: màu Kỳ diệu, thang xám, đen trắng, xóa bóng
• Quét thẻ ID, mã QR và mã vạch
• PDF tìm kiếm được bằng OCR (Latin, Hindi, Trung, Nhật, Hàn)

KÝ & ĐIỀN
• Vẽ hoặc chụp chữ ký rồi đặt lên trang bất kỳ
• Điền & Ký: văn bản, ngày, dấu tích, chữ cái đầu và thông tin đã lưu
• Thêm văn bản và ghi chú vào mọi PDF

CÔNG CỤ PDF
• Gộp, tách, sắp xếp trang, nén theo dung lượng bạn chọn
• Ảnh sang PDF, PDF sang JPG, xuất văn bản (TXT / Word, chỉ văn bản)
• Hình mờ, số trang, đặt hoặc gỡ mật khẩu
• In và chia sẻ dạng ảnh

ĐỌC
• Trình đọc nhanh có tìm kiếm, ảnh thu nhỏ, chế độ ban đêm
• Đọc to bằng giọng của điện thoại
• Thư mục và gắn sao

12 ngôn ngữ. Của Wiz Labs.""", "• Giao diện mới và trợ lý Paige\n• Điền & Ký: văn bản, ngày, dấu tích, chữ cái đầu\n• Thư mục, gắn sao và sắp xếp\n• Chế độ sách, tên thông minh, Word (chỉ văn bản), in, đọc to\n• 12 ngôn ngữ, lối tắt, ô nhanh và widget"),
 "fr-FR": ("Wiz PDF Master: Scan & Signer", "Scannez en PDF, signez, remplissez, OCR. Sans filigrane ni compte.",
  """PDF Master transforme votre téléphone en scanner de documents et en boîte à outils PDF.
Scannez, signez, remplissez et corrigez des PDF, sans filigrane, sans compte et sans abonnement. Vos fichiers restent sur votre téléphone.

SCANNER EN PDF
• Détection automatique des bords et capture automatique, scan par lots, mode livre (deux pages en une photo)
• Rendu net : couleur Magique, niveaux de gris, noir et blanc, suppression des ombres
• Scan de carte d'identité, QR codes et codes-barres
• PDF consultables grâce à l'OCR (latin, hindi, chinois, japonais, coréen)

SIGNER ET REMPLIR
• Dessinez ou photographiez votre signature et placez-la sur n'importe quelle page
• Remplir et signer : texte, dates, coches, initiales et vos infos enregistrées
• Ajoutez du texte et des notes à tout PDF

OUTILS PDF
• Fusionner, diviser, organiser les pages, compresser à la taille voulue
• Images en PDF, PDF en JPG, export du texte (TXT / Word, texte seul)
• Filigrane, numéros de page, mot de passe
• Impression et partage en images

LIRE
• Lecteur rapide avec recherche, miniatures et mode nuit
• Lecture à voix haute avec les voix de votre téléphone
• Dossiers et favoris

12 langues. Créé par Wiz Labs.""", "• Nouveau look et une assistante, Paige\n• Remplir et signer : texte, dates, coches, initiales\n• Dossiers, favoris et tri\n• Mode livre, noms intelligents, Word (texte seul), impression, lecture à voix haute\n• 12 langues, raccourcis, tuile rapide et widget"),
 "de-DE": ("Wiz PDF Master: Scan & Sign", "Als PDF scannen, signieren, Formulare füllen. Ohne Wasserzeichen, ohne Konto.",
  """PDF Master macht Ihr Handy zum Dokumentenscanner und PDF-Werkzeugkasten.
Scannen, signieren, ausfüllen und bearbeiten Sie PDFs — ohne Wasserzeichen, ohne Konto und ohne Abo. Ihre Dateien bleiben auf Ihrem Handy.

SCANNEN ZU PDF
• Automatische Kantenerkennung und Auto-Aufnahme, Stapelscan, Buchmodus (zwei Seiten in einem Foto)
• Sauberer Look: Magic-Farbe, Graustufen, Schwarz-Weiß, Schattenentfernung
• Ausweis-Scan, QR- und Barcode-Scan
• Durchsuchbare PDFs mit OCR (Latein, Hindi, Chinesisch, Japanisch, Koreanisch)

SIGNIEREN & AUSFÜLLEN
• Unterschrift zeichnen oder fotografieren und auf jeder Seite platzieren
• Ausfüllen & Signieren: Text, Datum, Haken, Initialen und gespeicherte Daten
• Text und Notizen zu jedem PDF hinzufügen

PDF-WERKZEUGE
• Zusammenfügen, teilen, Seiten ordnen, auf gewünschte Größe komprimieren
• Bilder zu PDF, PDF zu JPG, Text exportieren (TXT / Word, nur Text)
• Wasserzeichen, Seitenzahlen, Passwortschutz
• Drucken und als Bilder teilen

LESEN
• Schneller Reader mit Suche, Vorschaubildern und Nachtmodus
• Vorlesen mit den Stimmen Ihres Handys
• Ordner und Markierungen

12 Sprachen. Von Wiz Labs.""", "• Neues Design und eine Helferin, Paige\n• Ausfüllen & Signieren: Text, Datum, Haken, Initialen\n• Ordner, Markierungen und Sortierung\n• Buchmodus, smarte Namen, Word (nur Text), Drucken, Vorlesen\n• 12 Sprachen, Verknüpfungen, Schnelleinstellung und Widget"),
 "bn-BD": ("Wiz PDF Master: স্ক্যান ও সই", "PDF-এ স্ক্যান, সই ও ফর্ম পূরণ, OCR। ওয়াটারমার্ক ও অ্যাকাউন্ট নয়।",
  """PDF Master আপনার ফোনকে নথি স্ক্যানার ও PDF টুলকিট বানায়।
PDF স্ক্যান, সই, পূরণ ও ঠিক করুন — ওয়াটারমার্ক, অ্যাকাউন্ট বা সাবস্ক্রিপশন ছাড়াই। আপনার ফাইল আপনার ফোনেই থাকে।

PDF-এ স্ক্যান
• প্রান্ত স্বয়ংক্রিয়ভাবে চেনা ও অটো-ক্যাপচার, ব্যাচ স্ক্যান, বুক মোড (এক ছবিতে দুই পৃষ্ঠা)
• পরিষ্কার চেহারা: ম্যাজিক রং, গ্রেস্কেল, সাদা-কালো, ছায়া মোছা
• আইডি কার্ড, QR ও বারকোড স্ক্যান
• OCR-এ খোঁজা যায় এমন PDF (ল্যাটিন, হিন্দি, চীনা, জাপানি, কোরিয়ান)

সই ও পূরণ
• সই এঁকে বা ছবি তুলে যেকোনো পৃষ্ঠায় বসান
• পূরণ ও সই: লেখা, তারিখ, টিক, নামের আদ্যক্ষর ও সংরক্ষিত তথ্য
• যেকোনো PDF-এ লেখা ও নোট যোগ করুন

PDF টুল
• মার্জ, স্প্লিট, পৃষ্ঠা সাজানো, পছন্দের আকারে কমপ্রেস
• ছবি থেকে PDF, PDF থেকে JPG, লেখা এক্সপোর্ট (TXT / Word, শুধু লেখা)
• ওয়াটারমার্ক, পৃষ্ঠা নম্বর, পাসওয়ার্ড
• প্রিন্ট ও ছবি হিসেবে শেয়ার

পড়া
• সার্চ, থাম্বনেল ও নাইট মোডসহ দ্রুত রিডার
• ফোনের কণ্ঠে জোরে পড়া
• ফোল্ডার ও তারকা চিহ্ন

১২টি ভাষা। Wiz Labs-এর তৈরি।""", "• নতুন চেহারা ও সঙ্গী Paige\n• পূরণ ও সই: লেখা, তারিখ, টিক, আদ্যক্ষর\n• ফোল্ডার, তারকা ও সাজানো\n• বুক মোড, স্মার্ট নাম, Word (শুধু লেখা), প্রিন্ট, জোরে পড়া\n• ১২টি ভাষা, শর্টকাট, কুইক টাইল ও উইজেট"),
}
rows = ["| Locale | Title | Short | Full | Notes (<=500) |", "|---|---|---|---|---|"]
bad = False
for loc, (t, s, f, n) in L.items():
    d = f"fastlane/metadata/android/{loc}"; os.makedirs(d + "/changelogs", exist_ok=True)
    if loc != "en-US":
        n = n.rsplit("\n", 1)[0]  # drop the unverified last bullet (shortcuts, quick tile, widget)
    for name, txt in (("title.txt", t), ("short_description.txt", s), ("full_description.txt", f), ("changelogs/14.txt", n)):
        open(f"{d}/{name}", "w", encoding="utf-8").write(txt + ("\n" if name != "title.txt" else ""))
    lim = (len(t) <= 30, len(s) <= 80, len(f) <= 4000, len(n) <= 500)
    bad |= not all(lim)
    rows.append(f"| {loc} | {len(t)}/30 | {len(s)}/80 | {len(f)}/4000 | {len(n)}/500 |" + ("" if all(lim) else "  **OVER LIMIT**"))
open("store-assets/LISTING_COUNTS.md", "w", encoding="utf-8").write("# Listing character counts\n\nEnglish and Hindi are written by hand; all other locales are machine translated and not native-reviewed.\n\n" + "\n".join(rows) + "\n")
print("\n".join(rows)); print("OVER LIMIT" if bad else "all within limits")
