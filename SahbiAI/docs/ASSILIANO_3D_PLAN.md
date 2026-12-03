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
