package okay.migrant.reader

import okay.llm.read.Read
import okay.scala3.*

/**
 * A QUESTION READ INTO AN AREA (SPRINT 8), a program over okay-llm's `Read`: the model told `system`, the question as
 * the user's words, each area's line ("area: " and its words, then a newline) weighed after them, the best chosen. It
 * is okay-teach's `Reader.read` for its examples/migrant.json, word for word — the reader was taught with these
 * lines, so the page reads with them (`AreaReaderSuite` keeps them that spec's). The margin (the best's score over
 * the runner-up's) is its doubt. The same program on the JVM and in the page.
 */
object AreaReader:
  /** the areas, as the page's `Assistant.areas` names them by id, and the words the reader was taught for each */
  val areas: Vector[(String, String)] = Vector(
    "cukr" -> "The CUKR card for Ukrainians with the UKR status: applying for it, and what follows the application",
    "arrival" -> "I have come to Poland: entry, visas, visa-free stay, the first steps",
    "pesel" -> "PESEL and the PESEL UKR status",
    "work" -> "The single permit: temporary residence and work",
    "permanent" -> "Permanent residence (pobyt stały)",
    "eu-resident" -> "The EU long-term resident card")

  val system: String = "You read a foreigner's question about living in Poland into the one part of the assistant " +
    "that answers it, a line: area: TITLE.\n" + areas.map((_, w) => s"area: $w").mkString("\n")

  def line(id: String): String = s"area: ${areas.find(_._1 == id).fold(id)(_._2)}"

  /** what the reading gave: the area chosen, its margin over the runner-up, the runner-up */
  final case class Reading(area: String, margin: Double, second: Option[String])

  def read[R[_]](text: String)(using In[Read, R]): Reading ! R =
    val ids = areas.map(_._1)
    for
      prompt <- Read.prompt[R](system, text)
      newline <- Read.encode[R]("\n").map(_.head)
      tokens <- Read.each[String, Array[Int], R](ids)(id => Read.encode[R](line(id)))
      scores <- Read.score[R](prompt, tokens.map(_ :+ newline))
    yield
      val best = scores.indices.foldLeft(0)((b, i) => if scores(i) > scores(b) then i else b)
      val second = scores.indices.filter(_ != best).maxByOption(scores(_))
      Reading(ids(best), second.fold(Double.PositiveInfinity)(s => scores(best) - scores(s)), second.map(ids(_)))
