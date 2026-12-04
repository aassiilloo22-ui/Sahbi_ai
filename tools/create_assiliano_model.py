import os
import numpy as np
import trimesh

scene = trimesh.Scene()
skin = [224, 164, 132, 255]
hair = [91, 48, 35, 255]
hair_hi = [122, 67, 45, 255]
red = [190, 25, 48, 255]
black = [24, 22, 29, 255]
gold = [220, 174, 72, 255]
white = [245, 225, 205, 255]
lips = [145, 54, 66, 255]

def material(color):
    return trimesh.visual.material.PBRMaterial(
        baseColorFactor=color, metallicFactor=0.0, roughnessFactor=0.68
    )

def add(mesh, name, color):
    mesh.visual = trimesh.visual.TextureVisuals(material=material(color))
    scene.add_geometry(mesh, geom_name=name, node_name=name)

def sphere(name, position, scale, color, subdivisions=2):
    mesh = trimesh.creation.icosphere(subdivisions=subdivisions, radius=1)
    mesh.apply_scale(scale)
    mesh.apply_translation(position)
    add(mesh, name, color)

def capsule(name, start, end, radius, color):
    start, end = np.array(start, float), np.array(end, float)
    vector = end - start
    mesh = trimesh.creation.capsule(
        height=max(0.01, np.linalg.norm(vector) - 2 * radius),
        radius=radius, count=[12, 16]
    )
    mesh.apply_transform(trimesh.geometry.align_vectors([0, 0, 1], vector))
    mesh.apply_translation((start + end) / 2)
    add(mesh, name, color)

def box(name, position, extents, color):
    mesh = trimesh.creation.box(extents=extents)
    mesh.apply_translation(position)
    add(mesh, name, color)

# Full-length pose, authoring coordinates are Z-up.
for side, label in [(-1, "L"), (1, "R")]:
    x = side * 0.115
    box("shoe_" + label, (x, -0.035, 0.075), (0.105, 0.24, 0.07), black)
    capsule("heel_" + label, (x, 0.025, 0.025), (x, 0.025, 0.13), 0.025, black)
    capsule("lower_leg_" + label, (x, 0, 0.16), (x * 0.98, 0, 0.58), 0.062, skin)
    sphere("knee_" + label, (x * 0.98, 0, 0.58), (0.064, 0.067, 0.07), skin)
    capsule("thigh_" + label, (x * 0.98, 0, 0.60), (x * 0.78, 0, 0.91), 0.09, skin)

skirt = trimesh.creation.cone(radius=0.29, height=0.39, sections=32)
skirt.apply_translation((0, 0, 0.91))
add(skirt, "black_skirt", black)
sphere("waist", (0, 0, 1.12), (0.17, 0.105, 0.11), skin)
sphere("red_blouse", (0, 0, 1.34), (0.205, 0.115, 0.25), red)
capsule("neck", (0, 0, 1.49), (0, 0, 1.58), 0.055, skin)
sphere("face", (0, -0.005, 1.70), (0.145, 0.125, 0.19), skin, 3)

for side in [-1, 1]:
    sphere("ear" + str(side), (side * 0.148, -0.003, 1.70), (0.035, 0.04, 0.06), skin)
    sphere("earring" + str(side), (side * 0.16, -0.015, 1.64), (0.018, 0.018, 0.025), gold)
    sphere("eye_white" + str(side), (side * 0.052, -0.119, 1.735), (0.026, 0.012, 0.018), white)
    sphere("iris" + str(side), (side * 0.052, -0.132, 1.735), (0.011, 0.008, 0.014), [76, 48, 35, 255])
    sphere("brow" + str(side), (side * 0.052, -0.12, 1.765), (0.032, 0.009, 0.009), hair)
    capsule("front_hair" + str(side), (side * 0.12, -0.02, 1.83), (side * 0.14, -0.005, 1.48), 0.045, hair_hi)
    capsule("long_hair" + str(side), (side * 0.15, 0.045, 1.68), (side * 0.17, 0.045, 1.20), 0.052, hair)

    if side == 1:
        shoulder, elbow, wrist, hand = (side * 0.19, 0, 1.46), (side * 0.30, -0.01, 1.57), (side * 0.31, -0.015, 1.75), (side * 0.31, -0.02, 1.80)
    else:
        shoulder, elbow, wrist, hand = (side * 0.19, 0, 1.46), (side * 0.34, -0.015, 1.39), (side * 0.48, -0.025, 1.43), (side * 0.52, -0.025, 1.44)
    capsule("upper_arm" + str(side), shoulder, elbow, 0.052, skin)
    sphere("elbow" + str(side), elbow, (0.053, 0.054, 0.053), skin)
    capsule("forearm" + str(side), elbow, wrist, 0.043, skin)
    sphere("palm" + str(side), hand, (0.055, 0.035, 0.055), skin)
    for finger in range(4):
        finger_x = hand[0] + side * (finger - 1.5) * 0.021
        capsule("finger" + str(side) + "_" + str(finger),
                (finger_x, hand[1] - 0.005, hand[2] - 0.015),
                (finger_x + side * 0.006, hand[1] - 0.01, hand[2] - 0.07),
                0.009, skin)

sphere("nose", (0, -0.135, 1.695), (0.018, 0.022, 0.032), skin)
sphere("smile", (0, -0.126, 1.652), (0.036, 0.009, 0.009), lips)
sphere("hair_back", (0, 0.045, 1.66), (0.17, 0.12, 0.30), hair, 3)
sphere("hair_crown", (0, 0.005, 1.835), (0.16, 0.13, 0.09), hair, 3)
sphere("necklace", (0, -0.111, 1.48), (0.06, 0.012, 0.012), gold)
box("belt", (0, -0.004, 1.105), (0.34, 0.22, 0.035), black)

# glTF and Filament use Y-up. Rotate the complete character before export.
scene.apply_transform(trimesh.transformations.rotation_matrix(-np.pi / 2, [1, 0, 0]))
output = "app/src/main/assets/models/assiliano.glb"
os.makedirs(os.path.dirname(output), exist_ok=True)
scene.export(output)
print(f"Generated {output} ({os.path.getsize(output)} bytes, {len(scene.geometry)} parts)")
