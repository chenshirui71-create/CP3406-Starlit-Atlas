# Final visual and audio acceptance brief

This brief records the functional prototype through Phase 6. Phase 7 implements the visual/audio changes; the checks below still require actual screen review and listening. The student originally reported:
1. Requested audio is not present (through Phase 6, preferences did not play sounds).
2. Backgrounds and buttons do not yet match the reference style.
3. Text-heavy pages and a lack of imagery do not engage secondary school students.

## Retained direction

Quiet, mysterious and spacious: retro celestial atlas × dreamlike particles × future technology.
Avoid a cartoon treatment. Use deep-space layers, fine orbital/star-chart line work, restrained
spectral accents, luminous dust, four-point stars and parchment knowledge panels. Preserve a small
human silhouette in suitable empty/transition scenes to suggest scale.

Palette: #05060F, #0B1026, #1A1F4B, #E8ECFF, #AEBBFF, #7CF5D0, #FFB86B, #EFE6D0.
Bundled serif display headings, monospaced data labels and clear sans-serif body text.

## Required visual work

- Replace text-first feature introductions with image-led activity cards and clear actions.
- Add astronomy illustrations and constellation/planet diagrams to the guide and suitable quiz
  questions. Label schematic or generated decorative imagery appropriately; scientific diagrams
  must reflect checked data. Do not use decoration as evidence of actual sky visibility.
- Improve the interactive ISS view's visual hierarchy, marker shapes/labels and planet/space context.
  Colour must not be the only way to distinguish markers. Keep coordinate entry accessible.
- Put extended explanations into optional detail panels. Preserve their learning content without
  presenting everything at once. Summary → activity → feedback → optional explanation.
- Apply consistent button styling and pressed/selected/error/success feedback across the app.
- Verify large-font layouts, contrast, touch targets, tablet layouts and calm-mode behaviour.

## Required audio work

- Produce original ambient audio plus restrained interface/answer feedback sounds.
- Wire effects, music and volume preferences to actual playback. Music remains off by default.
- Respect settings changes immediately, Android audio focus and lifecycle; stop/pause background
  playback appropriately. Do not overlap players on navigation or rotation.
- Never require sound to understand a task or result. Every audio cue needs a visual equivalent.
- Document the origin/licence of each bundled asset. APOD and third-party astronomy images need
  per-image rights checks and attribution; do not assume every astronomy image is public domain.

## Completion gate

Final styling is complete only after actual screenshots and playback checks on the running app,
not because theme colours or preference switches exist. The prototype is not the final submission.

## Phase 7 verification checkpoint

On 27 November 2026, 78 JVM and 25 Android 35 device tests passed with no failures/errors/skips. Home and expanded guide screenshots from a real Activity were reviewed. Bundled media was prepared and the actual player start/pause/resume/mute/release path passed. This is implementation/device verification; audible quality, sustained performance and large-font/tablet layouts on student hardware remain manual acceptance checks.
