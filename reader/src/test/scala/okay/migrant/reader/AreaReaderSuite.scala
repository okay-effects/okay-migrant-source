package okay.migrant.reader

/** the reader's words are okay-teach's examples/migrant.json's, word for word: taught with them, read with them */
class AreaReaderSuite extends munit.FunSuite:
  test("the system as the spec says it"):
    assertEquals(AreaReader.system.linesIterator.next(), "You read a foreigner's question about living in Poland " +
      "into the one part of the assistant that answers it, a line: area: TITLE.")
    assertEquals(AreaReader.system.linesIterator.size, 7)

  test("a line: 'area: ' and the area's words"):
    assertEquals(AreaReader.line("pesel"), "area: PESEL and the PESEL UKR status")

  test("the whole system, copied from okay-teach's examples/migrant.json (a change there is a change here)"):
    val spec = "You read a foreigner's question about living in Poland " +
      "into the one part of the assistant that answers it, a line: area: TITLE.\n" +
      "area: The CUKR card for Ukrainians with the UKR status: applying for it, and what follows the application\n" +
      "area: I have come to Poland: entry, visas, visa-free stay, the first steps\n" +
      "area: PESEL and the PESEL UKR status\n" +
      "area: The single permit: temporary residence and work\n" +
      "area: Permanent residence (pobyt stały)\n" +
      "area: The EU long-term resident card"
    assertEquals(AreaReader.system, spec)
