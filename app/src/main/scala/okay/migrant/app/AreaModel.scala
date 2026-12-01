package okay.migrant.app

import okay.migrant.reader.AreaReader
import okay.scala3.*

/** how far the model's loading is: the file being read, the bytes so far of all, from the device's cache or the
 * network */
final case class Loading(file: String, done: Double, total: Double, fromDevice: Boolean):
  def fraction: Double = if total <= 0 then 0 else math.min(1.0, done / total)

object Loading:
  /** the step after the files: the model placed on the device's GPU */
  val prepare = "prepare"

/**
 * THE TAUGHT READER, as the page asks it (SPRINT 8): a question in one's own words read into an area by the small
 * model — the released Qwen3-0.6B with okay-teach's adapter, in the browser. Its reading, or why it could not run
 * here; while it loads, how far it is (`Progress`: the next step, `None` once ready or failed). `Here`: whether the
 * page has a reader at all (none published: the field is not shown). Handler: the page's (`AreaReaderInPage`);
 * `none` elsewhere.
 */
enum AreaModel[X]:
  case Here() extends AreaModel[Boolean]
  case Read(question: String, lang: String) extends AreaModel[Either[String, AreaReader.Reading]]
  case Progress(lang: String) extends AreaModel[Option[Loading]]

object AreaModel:
  def here[R[_]](using In[AreaModel, R]): Boolean ! R = perform[AreaModel](Here())
  def read[R[_]](question: String, lang: String)(using In[AreaModel, R]): Either[String, AreaReader.Reading] ! R =
    perform[AreaModel](Read(question, lang))
  def progress[R[_]](lang: String)(using In[AreaModel, R]): Option[Loading] ! R = perform[AreaModel](Progress(lang))

  /** no model here: the field is not offered, every reading says so (tests, a face with no device) */
  def none[R[_], Rest[_], A](p: A ! R)(using Split[AreaModel, R, Rest]): A ! Rest =
    handle(p, Handler.tail[AreaModel, Rest, A, A](pure)([X] => (op: AreaModel[X]) => op match
      case Here() => false
      case Read(_, _) => Left("no model here")
      case Progress(_) => None))

  /** a reader that reads every question as one area (tests: the page's way through a reading) */
  def always[R[_], Rest[_], A](area: String)(p: A ! R)(using Split[AreaModel, R, Rest]): A ! Rest =
    handle(p, Handler.tail[AreaModel, Rest, A, A](pure)([X] => (op: AreaModel[X]) => op match
      case Here() => true
      case Read(_, _) => Right(AreaReader.Reading(area, 1.0, None))
      case Progress(_) => None))
