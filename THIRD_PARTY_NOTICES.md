# Third-party data notices

## Arabic and English frequency dictionaries

MOZERA packages the top 50,000 entries from the Arabic and English frequency lists distributed by
[wasi-master/wmkeyboard-data](https://github.com/wasi-master/wmkeyboard-data), using the files
`data/ar/ar_full.txt.gz` and `data/en/en_full.txt.gz`.

The wmkeyboard-data project identifies most frequency lists as **Creative Commons
Attribution-ShareAlike 4.0 International (CC BY-SA 4.0)**. Its source table identifies
[hermitdave/FrequencyWords](https://github.com/hermitdave/FrequencyWords), based on OpenSubtitles
2018, as the source for these language lists. The packaged word/frequency data is therefore
redistributed under CC BY-SA 4.0, with attribution to the upstream projects and contributors.

- Data collection and packaging: https://github.com/wasi-master/wmkeyboard-data
- Original frequency-list source: https://github.com/hermitdave/FrequencyWords
- License: https://creativecommons.org/licenses/by-sa/4.0/

The lists are used as frequency-ranked completion candidates. They are not a complete
morphological spell-checker and do not by themselves provide grammar correction. The app keeps
the downloaded/packaged dictionary lookup on-device; typed text is not uploaded to obtain these
suggestions.

## Arabic spell-checking dictionary research

AyaSpell is a separate Arabic Hunspell spelling dictionary project. Its upstream repository
states that its dictionary is distributed under a GPL/LGPL/MPL tri-license. It is documented
here as a potential future spelling-correction source; its dictionary files are not included in
the current MOZERA build.

- Project: https://github.com/linuxscout/ayaspell
- License information: https://github.com/linuxscout/ayaspell/blob/master/COPYING
