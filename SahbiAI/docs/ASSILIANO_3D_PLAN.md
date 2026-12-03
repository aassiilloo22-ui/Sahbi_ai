# Assiliano 3D interaction plan

## Product goal
Turn the approved “Sahbi AI Virtual Assistant Interface” artwork into a real-time,
rigged 3D companion. The PNG remains the visual reference; it is not itself a 3D model.

## Required 3D asset
- A humanoid GLB/GLTF model with a named skeleton and animation rig.
- Facial blendshapes (at minimum visemes for lip sync, blink, smile, laugh).
- Separate, swappable clothing meshes/materials so outfit commands change the model.
- A consistent face, hairstyle, proportions, and palette matching the approved reference.
- Mobile-optimized polygon count, textures, and lighting.


## Concrete mobile asset contract (for the approved character)
Place the final asset at `app/src/main/assets/models/assiliano.glb`.
Use glTF 2.0 binary GLB with embedded textures and a single humanoid skeleton:
- Character stands upright with both feet at ground origin; target height about 1.7 m.
- Keep the whole body in frame in portrait orientation; do not crop the head, hands, legs, or shoes.
- Use a mobile-friendly mesh (preferably 30k–70k triangles), 1K/2K PBR textures, and compressed textures where supported.
- Include named animation clips: `Idle`, `Talk`, `Smile`, `Laugh`, `Wave`, `Sit`, `Stand`, `Walk`, `Dance`, `TurnLeft`, `TurnRight`.
- Include facial morph targets for blink and visemes (at least AA, EE, OO, FV, MBP) for later lip sync.
- Keep outfit pieces as separate skinned meshes or material variants, not baked into one inseparable mesh.
- Preserve the approved reference's face, long wavy brown hair, proportions, accessories, red top, black skirt, and shoes. Do not replace it with a stock avatar.

## Implemented renderer baseline
- Android uses `io.github.sceneview:sceneview:4.18.0` (Filament), selected because the project remains on
  AGP 8 / Kotlin 2.2 / compileSdk 36. Newer SceneView releases require a newer Android toolchain.
- `Assiliano3DStage.kt` opens a full-screen scene and attempts to load only
  `models/assiliano.glb`; it does not substitute the home-screen PNG or a generic character.
- The viewport can display a GLB and its embedded animation clips once the approved asset is supplied.
- Build verification is tracked by the GitHub Actions APK workflow; a successful compile does not prove
  the final avatar asset, facial lip sync, outfit swapping, or device performance.

## Runtime architecture
1. Android avatar renderer: render the rigged GLB model in the app (SceneView/Filament or
   another maintained Android-compatible renderer, after dependency/API verification).
2. Avatar command layer: convert Tunisian Arabic instructions into typed actions.
3. Animation controller: map typed actions to rig animation clips and blendshapes.
4. Speech: use explicit microphone activation; drive mouth visemes from TTS/audio timing.
5. Gemini: handle open-ended conversation and return structured action requests when the
   user asks the avatar to move or change clothes.
6. Permissions and safety: ask before sending messages, placing calls, purchases, deleting
   files, or other consequential actions. Voice recording starts only when the user taps
   the microphone or explicitly activates listening.

## Initial command vocabulary
- “بدّلي دبشك” / “البسي فستان أحمر” -> CHANGE_OUTFIT
- “اقعدي” -> SIT
- “قومي” -> STAND
- “اضحكي” -> LAUGH
- “ابتسمي” -> SMILE
- “دوري” -> TURN_AROUND
- “ارقصي” -> DANCE
- “لوّحيلي” -> WAVE

## Delivery stages
- Stage 1: typed command model and Tunisian-Arabic parser (added first).
- Stage 2: add and validate a real rigged GLB avatar asset.
- Stage 3: integrate the renderer and map actions to real animations/outfit variants.
- Stage 4: synchronize voice, visemes, facial expressions, and conversational state.
- Stage 5: connect Gemini structured actions and phone capabilities with explicit permissions.

A command parser alone does not mean the avatar is already 3D. Stage 2 requires a real
rigged model asset; the approved PNG cannot supply a skeleton, mesh, or clothing variants.
