//> using scala 3.3.8
//> using dep com.microsoft.playwright:playwright:1.62.0
import com.microsoft.playwright.{Browser, BrowserType, Playwright}
import com.sun.net.httpserver.{HttpExchange, HttpServer}

import java.net.InetSocketAddress
import java.nio.file.{Files, Path}
import scala.jdk.CollectionConverters.*

/** THE TAUGHT READER MEASURED IN THE PAGE (SPRINT 8): the built page (with its pinned adapter) served from its
 * directory, in Chromium with WebGPU; each sealed question (okay-teach's examples/migrant.sealed.tsv) typed in its
 * language's field, the area the page offers first compared with the meant. The model comes from okay-desk's site.
 * `scala-cli run scripts/reader.scala -- app/.js/target/web ../okay-teach/examples/migrant.sealed.tsv` */
@main def reader(dir: String, sealedFile: String): Unit =
  val order = Vector("cukr", "arrival", "pesel", "work", "permanent", "eu-resident") // Assistant.areas' order
  val questions = Files.readAllLines(Path.of(sealedFile)).asScala.toVector.filterNot(l => l.startsWith("#") ||
    l.isBlank).map(_.split('\t')).map(a => (a(0).stripPrefix("area: "), a(1), a(2)))
  val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
  server.createContext("/", (x: HttpExchange) =>
    val name = x.getRequestURI.getPath.stripPrefix("/") match { case "" => "index.html"; case n => n }
    val file = Path.of(dir, name)
    if Files.isRegularFile(file) then
      val bytes = Files.readAllBytes(file)
      x.getResponseHeaders.add("Content-Type", if name.endsWith(".js") then "text/javascript"
        else if name.endsWith(".html") then "text/html; charset=utf-8" else "application/octet-stream")
      x.sendResponseHeaders(200, bytes.length); x.getResponseBody.write(bytes)
    else x.sendResponseHeaders(404, -1)
    x.close())
  server.start()
  val url = s"http://127.0.0.1:${server.getAddress.getPort}/"
  val exe = sys.env.getOrElse("CHROME", sys.props("user.home") +
    "/Library/Caches/ms-playwright/chromium-1234/chrome-mac-arm64/" +
    "Google Chrome for Testing.app/Contents/MacOS/Google Chrome for Testing")
  val pw = Playwright.create(Playwright.CreateOptions().setEnv(Map("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD" -> "1").asJava))
  val browser = pw.chromium().launch(BrowserType.LaunchOptions().setExecutablePath(Path.of(exe)).setHeadless(true)
    .setArgs(java.util.List.of("--enable-unsafe-webgpu", "--enable-features=WebGPU")))
  try
    val ctx = browser.newContext(Browser.NewContextOptions().setViewportSize(390, 844))
    ctx.route("**/beacon.min.js", r => r.fulfill(com.microsoft.playwright.Route.FulfillOptions().setStatus(200)
      .setContentType("text/javascript").setBody("")))
    var p = ctx.newPage()
    var right = 0
    var times = Vector.empty[Double]
    for lang <- Vector("en", "pl", "ru", "uk") do
      // a tab a language: the model kept by the browser's cache between them
      p.close(); p = ctx.newPage(); p.setDefaultTimeout(600000)
      p.navigate(s"$url#/$lang")
      p.waitForSelector("input")
      val names = p.locator("#app button").allTextContents().asScala.toVector.map(_.trim).take(order.size)
      val ask = p.locator("#app button").allTextContents().asScala.toVector.map(_.trim).last
      for (meant, l, text) <- questions if l == lang do
        p.waitForSelector("input")
        p.fill("input", text)
        val t0 = System.nanoTime()
        p.click(s"button:text-is(\"$ask\")")
        p.waitForSelector("text=" + Map("en" -> "Your question seems to be about this",
          "pl" -> "Twoje pytanie dotyczy chyba tego", "ru" -> "Ваш вопрос, похоже, об этом",
          "uk" -> "Ваше питання, схоже, про це")(lang))
        times :+= (System.nanoTime() - t0) / 1e9
        val first = p.locator("#app button").first().textContent().trim
        val read = names.indexOf(first) match { case -1 => first; case i => order(i) }
        if read == meant then right += 1 else println(s"  [$lang] $text → $read ($meant)")
        println(f"  $lang ${times.size}%2d: ${times.last}%.1f s")
        p.locator("#app button").last().click() // the whole list again
    println(f"the page read $right of ${questions.size} right; the first reading ${times.head}%.1f s, then a median " +
      f"${times.drop(1).sorted.apply(times.size / 2)}%.2f s")
  finally
    browser.close(); pw.close(); server.stop(0)
