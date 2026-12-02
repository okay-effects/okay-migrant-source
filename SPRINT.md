# SPRINT — okay-migrant

What is being done now, each item with its check; done items move to `specs/assistant.md`.

Done 2026-11-19 (specs §1): the CUKR card's theory written by the teacher from the official lesson — 48 of 48
held out, the office's ten cases, no difference from the reference on 3000 cases.

Done 2026-11-19 (specs §3): LIVE https://okay-effects.github.io/okay-migrant/ (the page's repository
okay-effects/okay-migrant, public; the source okay-effects/okay-migrant-source, public since 2026-11-20; `sbt publishSite`); its
section on okay-effects.github.io.

Done 2026-11-19 (specs §2): the conversation — the exact side chooses what to ask; the office's ten cases told
through it; the law of quotes; a console to try (`core/runMain okay.migrant.Main ru`).

Done 2026-11-20 (specs §4): what follows the application — the second book, the teacher's model (19 of 19 held
out, the office's fourteen questions), seven situations on the page; the office's texts differ at exactly six
months, and the page says so.

Done 2026-11-20 (specs §5): beyond CUKR — permanent residence and the long-term EU resident, the teachers'
models (12/12 and 106/106 held out), the page's areas.

Done 2026-11-20 (specs §6): the single permit (stay and work) — the teacher's model 77/77 held out, a fourth
area on the page.

Done 2026-11-20 (specs §7): PESEL and PESEL UKR — the teacher's model 37/37 held out, an area of three topics.

Done 2026-11-20 (specs §8): a link to every screen — the address in the URL, Back, a button to share it.

Done 2026-11-20 (specs §10): the arrival guide — steps by case, the teacher's model 15/15 held out, "more" buttons.

2. **A person's own words** — an answer typed freely read into one of the question's options by the small reader
   (okay-study's reader by choices). Check: the options chosen right on answers written by other hands, in four
   languages; in doubt the options are shown instead.
5. **The next book** — studies, family reunion, citizenship; or another country; the same directory, the same
   judge.
6. **What the page still does not say** — the answers with no rule to check: health care (59), the count toward
   the long-term resident's permit (57, 58), the wait of up to 180 days (48), the documents and the photograph
   (27, 36), the fees (24–26). As facts with their sources, a situation "what else should I know".
7. **The first book's lesson again** — it was written to the teacher without each page's first line; study it
   again with the whole lesson and compare the model.

8. **A question in one's own words, to its area** — DONE and PUBLISHED 2026-12-02 with the owner's OK (live adapter sha256 5577db0d… = the pin): the lesson released 47 of 48 (words 33, untaught 12), the page reads 47 of 48 in Chromium on WebGPU, the first reading 12 s with the model's load, then 0.3 s. Was: (okay-teach SPRINT T27) — on "What do you want to know?", beside
   the six areas, a field: the taught reader (Qwen3-0.6B + okay-teach's adapter, okay-tax's way: in the page, WebGPU,
   the adapter pinned by sha256, never committed) reads the question into an area and opens it; no GPU, or in
   doubt: the list, as now. The domain and 48 sealed questions written by hand: okay-teach `examples/migrant.json`,
   `examples/migrant.sealed.tsv`; the reader's words must be the spec's word for word (system; a line
   "area: <shown>"). Done when: the lesson passes its gate on the 48, and the page reads them as measured.

9. **A typed address leaves the old screen** (found 2026-12-02, there before SPRINT 8): the page at `#/en`, the
   address changed by hand to `#/pl` — the English screen stays and the Polish one is drawn under it; its field and
   buttons belong to a program already cancelled. Repro: /tmp-free, `scripts/reader.scala` with one tab for all
   languages (a script that navigates `#/en` then `#/pl` and lists the `h1`s shows both). Back and links work
   (`page.scala`). Check `InThePage.onBack` / `Laminar.run`'s root on a restart.
