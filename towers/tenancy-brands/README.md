# tenancy-brands

The brands a street's shops trade under, each the design of its signage: its wording (a main line and a smaller
second line, Latin of either case or Chinese), its colours, its style (a plain board, a lit box, letters standing off
a plain or slatted fascia), a projecting disc or none, and an emblem (one emoji, drawn in one colour from an emoji font
installed on the machine) or none. `Brands` is a catalogue in code of invented look-alikes, each standing in the place
of a chain of its trade; no real brand's name or mark is in the repository.

A map may say otherwise of any sign in a file of its own outside the repository, as the elevation data is kept: the
file `-Dsigns.file=` names, else `~/.innocent-melons/signs/<map>.signs` (Everest's map is `everest`). It is plain
UTF-8 text, one sign a line, fields parted by `|`; a blank line or one beginning with `#` says nothing:

```
# by a brand's name, any case: every shop trading under it
brand | Lucky Deer coffee | main = Any Name | second = 任何名字 | back = #a8603f | disc = AN | emblem = none
# by a tenancy's address, as the map's set-up says it: that shop alone, after its brand's lines
address | the camp street's north side: tea: bay 2 of storey 1 | style = lit box | face = #1d4f9a
```

The fields are `main`, `second` (nothing for none), `style` (`plain`, `lit box`, `stand off`, `slatted`), the colours
`face`, `letters`, `second colour`, `back` (a lit box's returns, or the fascia letters stand off), each `#rrggbb`,
`disc` (a projecting disc's letters, or `none`), `disc face`, `disc letters`, `emblem` (an emoji, or `none`) and
`emblem colour`. A line that cannot be read is reported in words and the rest still apply. Nothing in the repository
writes such a file; the tests write their own to a temporary folder.
