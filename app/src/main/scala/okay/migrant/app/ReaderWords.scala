package okay.migrant.app

/** the words of the taught reader in the page (SPRINT 8), in the page's language */
final class ReaderWords(lang: String):
  private def t(uk: String, ru: String, pl: String, en: String): String = lang match
    case "uk" => uk
    case "ru" => ru
    case "pl" => pl
    case _ => en

  val field = t("Або запитайте своїми словами", "Или спросите своими словами", "Albo zapytaj własnymi słowami",
    "Or ask in your own words")
  val ask = t("Запитати", "Спросить", "Zapytaj", "Ask")
  val loadingModel = t("Ваше питання читає маленька модель на цій сторінці. Уперше вона завантажується (близько " +
    "320 МБ), потім читається з пристрою. Нічого з написаного не залишає сторінку.",
    "Ваш вопрос читает маленькая модель на этой странице. В первый раз она скачивается (около 320 МБ), потом " +
      "читается с устройства. Ничего из написанного не покидает страницу.",
    "Twoje pytanie czyta mały model na tej stronie. Za pierwszym razem jest pobierany (ok. 320 MB), potem czytany " +
      "z urządzenia. Nic, co napiszesz, nie opuszcza strony.",
    "A small model reads your question in this page. The first time it is downloaded (about 320 MB), then it is " +
      "read from this device. Nothing you write leaves the page.")
  def loadingStep(l: Loading): String =
    val (d, a) = (f"${l.done / 1048576}%.0f", f"${l.total / 1048576}%.0f")
    val pct = f"${l.fraction * 100}%.0f%% · "
    if l.file == Loading.prepare then t("Розміщую модель у GPU пристрою…", "Размещаю модель в GPU устройства…",
      "Umieszczam model w GPU urządzenia…", "Placing the model on this device's GPU…")
    else pct + (if l.fromDevice then t(s"${l.file}: з цього пристрою — $d з $a МБ",
      s"${l.file}: с этого устройства — $d из $a МБ", s"${l.file}: z tego urządzenia — $d z $a MB",
      s"${l.file}: from this device — $d of $a MB")
    else t(s"${l.file}: завантаження — $d з $a МБ", s"${l.file}: загрузка — $d из $a МБ",
      s"${l.file}: pobieranie — $d z $a MB", s"${l.file}: downloading — $d of $a MB"))
  val readingNow = t("Модель читає ваше питання…", "Модель читает ваш вопрос…", "Model czyta twoje pytanie…",
    "The model is reading your question…")
  val found = t("Ваше питання, схоже, про це", "Ваш вопрос, похоже, об этом", "Twoje pytanie dotyczy chyba tego",
    "Your question seems to be about this")
  val check = t("Так прочитала маленька модель; вона може помилятися. Оберіть розділ — перший найімовірніший — або " +
    "поверніться до всього списку.",
    "Так прочитала маленькая модель; она может ошибаться. Выберите раздел — первый самый вероятный — или вернитесь " +
      "ко всему списку.",
    "Tak odczytał to mały model; może się mylić. Wybierz dział — pierwszy jest najbardziej prawdopodobny — albo " +
      "wróć do całej listy.",
    "This is how a small model read it, and it can be wrong. Choose a part — the first is the likeliest — or go " +
      "back to the whole list.")
  val all = t("Увесь список", "Весь список", "Cała lista", "The whole list")
  def failed(why: String) = t(s"Модель не змогла тут працювати ($why). Оберіть розділ зі списку.",
    s"Модель не смогла здесь работать ($why). Выберите раздел из списка.",
    s"Model nie mógł tu zadziałać ($why). Wybierz dział z listy.",
    s"The model could not run here ($why). Choose a part from the list.")
