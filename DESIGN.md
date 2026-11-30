# KoAkademy Mobile — Material 3 Expressive design

The app uses **Material 3 Expressive**, announced by Google in May 2025 as an evolution of Material 3
rather than a replacement. It keeps Material's components, colour roles and accessibility model, and
adds the tactics the update is built around: a wider shape vocabulary, richer colour, emphasized
typography, spring physics, component flexibility and deliberate hero moments.

The brief behind it is academic rather than playful-for-its-own-sake: a school portal that feels
current, confident and personal, while staying readable for grades, money and schedules.

## References

- [Start building with Material 3 Expressive](https://m3.material.io/blog/building-with-m3-expressive) —
  the seven expressive tactics used below, and the research behind them (46 studies, 18,000+
  participants; expressive designs scored higher on playfulness, energy and friendliness, and key UI
  was spotted up to four times faster).
- [Motion](https://m3.material.io/styles/motion/overview) — the physics-based spring system, with
  spatial and effects springs.
- [Shape](https://m3.material.io/styles/shape/overview) — the expanded shape library and shape morph.
- [Typography](https://m3.material.io/styles/typography/overview) — emphasized styles and variable-font
  axes for editorial hierarchy.
- [Colour system](https://m3.material.io/styles/color/system/overview) — richer schemes built from the
  same tonal roles.
- [Expressive design research](https://design.google/library/expressive-material-design-google-research) —
  why expressive interfaces test better with users.

## Direction

> One calm place for a busy term, with one loud moment per screen.

Portal work is dense and repetitive: timetables, ratings, balances. The design keeps the reading
surfaces quiet and puts the single most important thing on each screen into a saturated hero. That
gives every tab a clear "what matters here" without turning the whole app into decoration.

## Typography

Two Open Font License families are bundled (see [FONT-LICENSES.md](./FONT-LICENSES.md)):

- **Bricolage Grotesque** — display, headline, title and figures. Its slightly condensed, characterful
  forms give the app a voice and make large numbers (1.51, ₱12,450.00, 3 sessions) feel editorial.
- **Plus Jakarta Sans** — body, labels and controls. Geometric, highly legible at 11–16sp, and neutral
  enough to carry long lists and dialogs.

| Role | Face | Size / line height | Weight | Tracking |
| --- | --- | --- | --- | --- |
| displayLarge | Bricolage | 64 / 66 | ExtraBold | -2.2 |
| displayMedium | Bricolage | 52 / 56 | ExtraBold | -1.6 |
| displaySmall | Bricolage | 42 / 46 | Bold | -1.1 |
| headlineLarge | Bricolage | 34 / 38 | Bold | -0.9 |
| headlineMedium | Bricolage | 28 / 33 | Bold | -0.6 |
| headlineSmall | Bricolage | 24 / 29 | SemiBold | -0.4 |
| titleLarge | Bricolage | 20 / 26 | SemiBold | -0.2 |
| titleMedium | Jakarta | 16 / 22 | SemiBold | 0 |
| titleSmall | Jakarta | 14 / 20 | SemiBold | 0.1 |
| bodyLarge | Jakarta | 16 / 24 | Regular | 0.1 |
| bodyMedium | Jakarta | 14 / 21 | Regular | 0.1 |
| bodySmall | Jakarta | 12 / 17 | Regular | 0.1 |
| labelLarge | Jakarta | 14 / 18 | SemiBold | 0.2 |
| labelMedium | Jakarta | 12 / 16 | SemiBold | 0.4 |
| labelSmall | Jakarta | 11 / 14 | Medium | 0.5 |

Eyebrows are `labelMedium` in the primary colour with wider tracking; figures in value rows request
tabular numerals (`tnum`) so columns line up.

## Shape

Shape is used to distinguish *kinds* of surface, not to decorate every box:

| Shape | Geometry | Used for |
| --- | --- | --- |
| Squircle | continuous corners at 26% of the short side | brand mark, avatars, icon wells |
| Arch | fully round top, 24dp base | onboarding panels |
| Notch | 12dp top-start, 32dp elsewhere | the grading hero |
| extraLarge | 36dp | hero cards, settings groups, appearance panel |
| large | 28dp | content cards, list rows, theme cards |
| medium | 20dp | badges, time chips |
| small | 14dp | compact containers |
| extraSmall | 10dp | inline details |

Selected chips morph between a rounded rectangle and a pill (32% → 50%), and the navigation dock's
selected destination is a filled pill inside a floating capsule.

## Colour

Five seed palettes ship in the app; **KoAkademy** is the default. Each seed is rendered as tonal ramps
into the complete Material colour-role set, in light and dark, so every component follows the scheme.

| Theme | Character | Primary hue |
| --- | --- | --- |
| KoAkademy | warm terracotta brand | 16° |
| Material | Google's baseline violet | 262° |
| Ocean | cool institutional blue | 208° |
| Forest | calm academic green | 152° |
| Sunset | warm amber and rose | 22° |

Hero cards use a primary→tertiary wash and draw translucent orbits in their own `onPrimary` colour, so
the decoration works on every palette and in both modes. Everything else uses container roles in
tiers: `surfaceContainerLow` for cards, `surfaceContainerHigh` for chips and icon wells, and
`surfaceContainerHighest` for tracks.

## Motion

Motion uses Material's spring physics rather than hand-tuned easing curves:

| Token | Spring | Used for |
| --- | --- | --- |
| `KoMotion.spatial` | damping 0.72, stiffness 380 | dock icon emphasis, shape emphasis |
| `KoMotion.gentle` | damping 0.86, stiffness 240 | rings, meters, selection colour |
| `KoMotion.fast` | damping 0.9, stiffness 900 | press feedback |
| `KoMotion.color` | damping 0.9, stiffness 500 | animated colour |
| `KoMotion.offset` | no bounce, stiffness 260 | section transition |

Sections cross-fade and rise 1/24 of their height when the dock changes selection. Tappable rows scale
to 0.97 under the finger and spring back.

## Hero moments

One per screen, always the thing that screen exists to answer:

- **Student home** — the teaching day: number of classes, hours on campus, next room and time.
- **Student grades** — the general average, set in 64sp, with units inside a progress ring.
- **Student finance** — the balance due, with a paid ring.
- **Faculty home** — the teaching day and student load.
- **Faculty classes** — each section's grading ring.
- **Faculty grading** — the featured submission on the notched tertiary card.
- **Settings** — the account identity card.
- **Onboarding / login** — the brand panel with the term promise.

## Component map

| Purpose | Built from | Where |
| --- | --- | --- |
| App shell | `Scaffold`, `TopAppBar`, custom `FloatingDock` | [PortalScreen.kt](./sharedUI/src/commonMain/kotlin/com/example/myapplication/ui/portal/PortalScreen.kt) |
| Hero panel | Material `Surface` + gradient + Canvas orbits | `HeroCard` in [PortalComponents.kt](./sharedUI/src/commonMain/kotlin/com/example/myapplication/ui/portal/PortalComponents.kt) |
| Figures | `StatTile`, `ProgressRing`, `BarMeter` | same file |
| Rows | `ListRow`, `IconBadge`, `AppAvatar`, `TimeBadge` | same file |
| Status | `StatusPill` on container roles | same file |
| Choices | morphing `FilterChip`, day pills, `SegmentedButton` | student/faculty screens, profile |
| Forms | `OutlinedTextField`, pill `Button`, `TextButton`, `AlertDialog` | login, profile |
| Theme picker | palette cards with `BorderStroke` selection | [ProfileScreen.kt](./sharedUI/src/commonMain/kotlin/com/example/myapplication/ui/profile/ProfileScreen.kt) |

## Rules

- **Stay inside Material.** Every surface is a Material component or a thin composition of Material
  surfaces and colour roles; nothing paints its own chrome or hard-codes hex values.
- **One hero per screen.** If everything is loud, nothing is.
- **Shape carries meaning.** Squircle = identity, arch = welcome, notch = the one submission that needs
  attention, 36dp = hero, 28dp = content.
- **Motion is physics.** Springs only; no bouncing logos or looping decoration.
- **Figures are typographic.** Big numbers use the display face and tabular alignment; labels stay calm.
- **Keep tap targets.** Chips and day pills are at least 44dp tall even when the visual shape is smaller.
- **Content over ornament.** Onboarding and sign-in stay nearly empty of detail; the portal is where
  density belongs.

## Limits and next steps

- Palettes are generated in HSL rather than Material Theme Builder's HCT tonal palettes, and dynamic
  colour (Material You) is not implemented.
- Layouts are phone-first; window size classes for tablets and foldables are still to do.
- Verification was structural: the app builds, launches on an emulator, every tab and the sign-in flow
  were exercised, and the accessibility tree was checked for text and bounds. The rendered appearance
  was not reviewed as screenshots, and contrast ratios were not measured.
