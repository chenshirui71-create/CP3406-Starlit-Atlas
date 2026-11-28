# Visual and audio origins

## Decorative hero

File: `app/src/main/res/drawable-nodpi/atlas_cosmic_hero.webp`.
Generated with OpenAI's built-in image generation on 27 November 2026, then resized/compressed for bundling. It is an imagined decorative scene, not an astronomical photograph, visibility forecast or scientific sky map. No third-party photograph was supplied as an input.

Prompt: “Use case: stylized-concept. Asset type: bundled landscape hero illustration for Starlit Atlas, a secondary-school astronomy learning app. Create a wide 16:9 illustration with a quiet, mysterious retro celestial-atlas meets dreamlike stardust and subtle future technology aesthetic, sophisticated rather than cartoon. Near-black navy space (#05060F, #0B1026), a sweeping luminous river of tiny white and subtly rainbow-tinted particles, faint antique engraved orbital arcs, delicate four-point stars, an immense softly lit planetary crescent towards the right, and one tiny solitary human silhouette on a dark ridge near the bottom to convey cosmic scale. Restrained lavender, mint/aurora cyan, amber highlights. Rich atmospheric illustration, exquisite fine grain, convincing depth, mostly dark negative space towards the upper left. This is decorative imagined space art, not a scientific sky map. No text, letters, numbers, logos, watermarks, UI, panels or borders.”

## Teaching schematics

`SkyArtwork.kt` draws project-specific schematics with Compose Canvas and AI-assisted code. They use no external image assets. Star connections and region outlines are illustrative, not named constellations or official IAU borders. Planet appearances, orbit layouts and sizes are schematic, not to scale; guide text links to the relevant IAU/NASA explanations. The station is a simplified drawing, not a spacecraft engineering diagram. Decorative crescent art is not tied to the actual forecast phase.

## Audio

`app/src/main/res/raw/atlas_ambient.ogg`, `atlas_tap.wav`, `atlas_correct.wav`, `atlas_reflect.wav`, `atlas_complete.wav` are original procedural synthesis from `tools/synthesise_audio.py` (AI-assisted project code). No third-party music, recorded samples, voices or recordings are used. The generator uses sine tones, harmonic partials, envelopes and slow modulation; ffmpeg encodes the ambience as Ogg Vorbis. Generation dependencies: numpy and ffmpeg; the Android app does not need either and never streams these files.

## Existing credits

Bundled Cormorant Garamond and Space Mono fonts retain their SIL OFL files in `docs/licenses`. Weather/ISS sources and weather-data attribution remain in README and in-app notes. No NASA/APOD image has been downloaded or represented as implemented in this phase.

## Scheme B observatory components (Phase 8)

Original AI-assisted project code draws engraved frames, decorative glyphs and scales in `Observatory.kt` and the labelled dock in `ObservatoryScaffold.kt`. These are native Compose drawings with no third-party icon assets. Decorative instrument/planet glyphs do not represent a measured orbit, location, learning score or physical instrument reading. Gauges/bars bind only to the actual summary passed to the UI. The A–D concept image used illustrative sample data for design discussion and is not bundled as a dashboard or used as live data.

## Phase 9 additions

The four named constellation-pattern drawings, low-resolution world outlines, orbit overlays, synthetic trajectory plots and badge instruments are original Compose teaching schematics. They are not copied map tiles, official constellation boundaries or accurate observing charts. Pattern names and concepts are grounded in NASA StarChild / IAU; the finite trajectory activity illustrates a limited analogy to de Montjoye et al. (2013), not that paper's dataset or a universal identification rate.

NASA APOD media are fetched only after an explicit action and retain each entry's date and creator credit. They are external copyrighted media, not bundled artwork authored by the student or covered by the original hero's provenance. The current API separates the article URL from the `hdurl` image resource; embedded/video entries open their NASA media page rather than autoplaying. NASA documentation: https://api.nasa.gov/assets/files/apod/APOD-APIs-and-RSS-info.pdf
