import sys
import os
import math
import bpy
from mathutils import Vector, Matrix, Quaternion, Euler

GLB_PATH = "/home/antigravity/blender_work/athlete.glb"
OUT_ROOT = "/home/antigravity/blender_work/frames"
os.makedirs(OUT_ROOT, exist_ok=True)

# Heavy & Brief obsidian studio palette
BG_HEX = "#11151B"
FLOOR_HEX = "#151A22"
WALL_HEX = "#1A2029"
SKIN_HEX = "#7E8999"
SHORTS_HEX = "#232934"
BENCH_PAD_HEX = "#1C222B"
STEEL_HEX = "#4B5565"
CHROME_HEX = "#D2D9E3"
PLATE_HEX = "#1A1F27"
VOLT_HEX = "#C6FF3D"
AMBER_HEX = "#FFB020"

def hex_to_rgba(hex_str, alpha=1.0):
    hex_str = hex_str.lstrip("#")
    r, g, b = [int(hex_str[i:i+2], 16) / 255.0 for i in (0, 2, 4)]
    def to_lin(c):
        return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4
    return (to_lin(r), to_lin(g), to_lin(b), alpha)

MUSCLE_MAP = {
    "chest": ["M_Muscle_chest"],
    "lats": ["M_Muscle_lats"],
    "upperBack": ["M_Muscle_upperBack"],
    "lowerBack": ["M_Muscle_lowerBack"],
    "frontDelts": ["M_Muscle_frontDelts"],
    "sideDelts": ["M_Muscle_sideDelts"],
    "rearDelts": ["M_Muscle_rearDelts"],
    "biceps": ["M_Muscle_biceps"],
    "triceps": ["M_Muscle_triceps"],
    "forearms": ["M_Muscle_forearms"],
    "abs": ["M_Muscle_abs"],
    "obliques": ["M_Muscle_obliques"],
    "glutes": ["M_Muscle_glutes", "M_Shorts_glutes"],
    "quads": ["M_Muscle_quads", "M_Shorts_quads"],
    "hams": ["M_Muscle_hamstrings", "M_Shorts_hams"],
    "abductors": ["M_Muscle_gluteMedius", "M_Shorts_abductors"],
    "adductors": ["M_Muscle_adductors", "M_Shorts_adductors"],
    "calves": ["M_Muscle_calves"],
}

def make_mat(name, hex_color, roughness=0.5, metallic=0.0, emit_hex=None, emit_strength=0.0):
    mat = bpy.data.materials.get(name) or bpy.data.materials.new(name)
    mat.use_nodes = True
    nt = mat.node_tree
    nt.nodes.clear()
    out = nt.nodes.new("ShaderNodeOutputMaterial")
    bsdf = nt.nodes.new("ShaderNodeBsdfPrincipled")
    bsdf.inputs["Base Color"].default_value = hex_to_rgba(hex_color)
    bsdf.inputs["Roughness"].default_value = roughness
    bsdf.inputs["Metallic"].default_value = metallic
    if emit_hex and emit_strength > 0:
        bsdf.inputs["Emission Color"].default_value = hex_to_rgba(emit_hex)
        bsdf.inputs["Emission Strength"].default_value = emit_strength
    nt.links.new(bsdf.outputs["BSDF"], out.inputs["Surface"])
    return mat

def blend_hex(h1, h2, t):
    h1, h2 = h1.lstrip("#"), h2.lstrip("#")
    c1 = [int(h1[i:i+2], 16) for i in (0, 2, 4)]
    c2 = [int(h2[i:i+2], 16) for i in (0, 2, 4)]
    c = [int(a + (b - a) * t) for a, b in zip(c1, c2)]
    return f"#{c[0]:02x}{c[1]:02x}{c[2]:02x}"

def style_athlete_materials(primary_muscles, secondary_muscles, accent_hex):
    active_p = {m for k in primary_muscles for m in MUSCLE_MAP.get(k, [])}
    active_s = {m for k in secondary_muscles for m in MUSCLE_MAP.get(k, [])}

    for mat in bpy.data.materials:
        name = mat.name
        if not (name.startswith("M_Muscle_") or name.startswith("M_Shorts") or name == "M_Skin"):
            continue
        is_shorts = name.startswith("M_Shorts")
        if name in active_p:
            # Satin shaded muscle highlight — preserves full 3D anatomical sculpting!
            base = blend_hex(SHORTS_HEX if is_shorts else SKIN_HEX, accent_hex, 0.85)
            make_mat(name, base, roughness=0.42, metallic=0.05, emit_hex=accent_hex, emit_strength=0.18)
        elif name in active_s:
            base = blend_hex(SHORTS_HEX if is_shorts else SKIN_HEX, accent_hex, 0.48)
            make_mat(name, base, roughness=0.48, metallic=0.04, emit_hex=accent_hex, emit_strength=0.06)
        elif is_shorts:
            make_mat(name, SHORTS_HEX, roughness=0.72, metallic=0.0)
        else:
            make_mat(name, SKIN_HEX, roughness=0.46, metallic=0.10)

def init_scene(width=448, height=300, samples=10):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=GLB_PATH)
    for obj in list(bpy.data.objects):
        if obj.name.startswith("Icosphere"):
            bpy.data.objects.remove(obj, do_unlink=True)

    arm = next(o for o in bpy.data.objects if o.type == 'ARMATURE')
    arm.hide_render = True
    for o in bpy.data.objects:
        if o.type == 'MESH':
            for p in o.data.polygons:
                p.use_smooth = True

    scene = bpy.context.scene
    scene.render.engine = 'BLENDER_EEVEE'
    scene.render.resolution_x = width
    scene.render.resolution_y = height
    scene.render.resolution_percentage = 100
    scene.render.image_settings.file_format = 'PNG'
    scene.view_settings.view_transform = 'Standard'
    scene.view_settings.look = 'None'
    scene.view_settings.exposure = 0.28
    scene.eevee.taa_render_samples = samples
    scene.eevee.use_gtao = True
    scene.eevee.gtao_distance = 0.35
    scene.eevee.use_bloom = False

    world = bpy.data.worlds.new("Studio")
    scene.world = world
    world.use_nodes = True
    bg = world.node_tree.nodes.get("Background")
    bg.inputs["Color"].default_value = hex_to_rgba(BG_HEX)
    bg.inputs["Strength"].default_value = 1.0

    # Wide subtle studio floor seamlessly blending into dark background
    bpy.ops.mesh.primitive_plane_add(size=14.0, location=(0, 0, 0))
    floor = bpy.context.active_object
    floor.name = "StudioFloor"
    floor.data.materials.append(make_mat("M_Floor", FLOOR_HEX, roughness=0.90, metallic=0.0))

    # Subtle glowing floor marker ring under athlete
    bpy.ops.mesh.primitive_torus_add(
        major_radius=0.62, minor_radius=0.006, major_segments=64, minor_segments=8, location=(0, 0, 0.004)
    )
    ring = bpy.context.active_object
    ring.name = "FloorRing"
    ring.data.materials.append(make_mat("M_FloorRing", "#2C3440", roughness=0.6, metallic=0.2))

    return arm, scene

def add_area_light(name, loc, target, energy, color=(1, 1, 1), size=2.4):
    ld = bpy.data.lights.new(name=name, type='AREA')
    ld.energy = energy
    ld.color = color
    ld.size = size
    obj = bpy.data.objects.new(name=name, object_data=ld)
    bpy.context.collection.objects.link(obj)
    obj.location = Vector(loc)
    obj.rotation_euler = (Vector(target) - obj.location).to_track_quat('-Z', 'Y').to_euler()
    return obj

def set_camera_and_lights(loc, target, lens=44.0):
    for o in list(bpy.data.objects):
        if o.type == 'LIGHT':
            bpy.data.objects.remove(o, do_unlink=True)
    cam = bpy.data.objects.get("Camera")
    if cam is None:
        cd = bpy.data.cameras.new("Camera")
        cam = bpy.data.objects.new("Camera", cd)
        bpy.context.collection.objects.link(cam)
        bpy.context.scene.camera = cam
    cam.data.lens = lens
    cam.location = Vector(loc)
    tgt = Vector(target)
    cam.rotation_euler = (tgt - cam.location).to_track_quat('-Z', 'Y').to_euler()

    horiz = Vector((loc[0] - target[0], loc[1] - target[1], 0)).normalized()
    right = Vector((-horiz.y, horiz.x, 0)).normalized()
    up = Vector((0, 0, 1))
    add_area_light("Key", tgt + horiz * 2.8 + right * 2.0 + up * 2.6, tgt, 165, (1.0, 0.98, 0.95), 2.5)
    add_area_light("Fill", tgt + horiz * 2.4 - right * 2.5 + up * 1.6, tgt, 70, (0.78, 0.86, 1.0), 3.0)
    add_area_light("Rim", tgt - horiz * 2.8 - right * 1.0 + up * 2.6, tgt, 200, (0.94, 0.98, 1.0), 2.0)

# --- Clean Props ---
def create_dumbbell(name, accent_hex):
    parent = bpy.data.objects.new(name, None)
    bpy.context.collection.objects.link(parent)
    chrome_mat = make_mat("M_Chrome", CHROME_HEX, roughness=0.22, metallic=0.92)
    plate_mat = make_mat("M_Plate", PLATE_HEX, roughness=0.42, metallic=0.50)
    stripe_mat = make_mat(f"M_Stripe_{accent_hex}", accent_hex, roughness=0.35, metallic=0.1, emit_hex=accent_hex, emit_strength=0.22)

    bpy.ops.mesh.primitive_cylinder_add(vertices=16, radius=0.017, depth=0.30, rotation=(0, math.pi/2, 0))
    bar = bpy.context.active_object
    bar.data.materials.append(chrome_mat)
    bar.parent = parent

    for side in (-1, 1):
        bpy.ops.mesh.primitive_cylinder_add(vertices=6, radius=0.072, depth=0.068, location=(side * 0.125, 0, 0), rotation=(0, math.pi/2, 0))
        pl = bpy.context.active_object
        pl.data.materials.append(plate_mat)
        pl.parent = parent
        # Thin sleek accent band on inner plate edge
        bpy.ops.mesh.primitive_cylinder_add(vertices=6, radius=0.074, depth=0.011, location=(side * 0.105, 0, 0), rotation=(0, math.pi/2, 0))
        st = bpy.context.active_object
        st.data.materials.append(stripe_mat)
        st.parent = parent
    return parent

def create_bench(name="Bench", seat_z=0.44, seat_len=0.38, back_len=0.80, back_angle_deg=0.0, width=0.29):
    """Adjustable gym bench centered near origin; back extends along +Y (behind athlete facing -Y)."""
    parent = bpy.data.objects.new(name, None)
    bpy.context.collection.objects.link(parent)
    pad_mat = make_mat("M_BenchPad", BENCH_PAD_HEX, roughness=0.58, metallic=0.05)
    steel_mat = make_mat("M_Steel", STEEL_HEX, roughness=0.38, metallic=0.72)

    def add_box(sx, sy, sz, loc, rot=(0, 0, 0), mat=pad_mat):
        bpy.ops.mesh.primitive_cube_add(size=1.0, location=loc, rotation=rot)
        o = bpy.context.active_object
        o.scale = (sx, sy, sz)
        o.data.materials.append(mat)
        o.parent = parent
        return o

    if back_angle_deg <= 1.0:
        # Flat bench spanning from Y=-0.58 to Y=+0.58
        total_len = 1.16
        add_box(width, total_len, 0.065, (0, 0, seat_z - 0.0325), mat=pad_mat)
        add_box(0.055, total_len * 0.80, 0.055, (0, 0, seat_z - 0.092), mat=steel_mat)
        add_box(0.055, 0.055, seat_z - 0.08, (0, -0.44, (seat_z - 0.08) / 2), mat=steel_mat)
        add_box(0.055, 0.055, seat_z - 0.08, (0, 0.44, (seat_z - 0.08) / 2), mat=steel_mat)
        add_box(0.42, 0.055, 0.035, (0, -0.44, 0.0175), mat=steel_mat)
        add_box(0.42, 0.055, 0.035, (0, 0.44, 0.0175), mat=steel_mat)
    else:
        # Adjustable incline / upright bench: seat near Y=-0.10, backrest hinges at Y=+0.09 going up/+Y
        add_box(width, seat_len, 0.065, (0, -0.10, seat_z - 0.0325), mat=pad_mat)
        rad = math.radians(back_angle_deg)
        hinge = Vector((0, 0.14, seat_z - 0.05))
        back_dir = Vector((0, math.cos(rad), math.sin(rad)))
        bc = hinge + back_dir * (back_len * 0.5)
        add_box(width, back_len, 0.065, bc, rot=(rad, 0, 0), mat=pad_mat)
        # Steel base beam & legs
        add_box(0.055, 0.90, 0.055, (0, 0.18, 0.08), mat=steel_mat)
        add_box(0.055, 0.055, seat_z - 0.08, (0, -0.12, seat_z * 0.5), mat=steel_mat)
        add_box(0.055, 0.055, seat_z - 0.08, (0, 0.34, seat_z * 0.5), mat=steel_mat)
        add_box(0.44, 0.055, 0.035, (0, -0.26, 0.0175), mat=steel_mat)
        add_box(0.44, 0.055, 0.035, (0, 0.58, 0.0175), mat=steel_mat)
    return parent

def create_pullup_rig(bar_z=2.18, width=1.18):
    parent = bpy.data.objects.new("PullUpRig", None)
    bpy.context.collection.objects.link(parent)
    steel_mat = make_mat("M_Steel", STEEL_HEX, roughness=0.38, metallic=0.72)
    chrome_mat = make_mat("M_Chrome", CHROME_HEX, roughness=0.22, metallic=0.92)
    for sx in (-1, 1):
        bpy.ops.mesh.primitive_cylinder_add(vertices=16, radius=0.028, depth=bar_z + 0.08, location=(sx * width / 2, 0, (bar_z + 0.08) / 2))
        post = bpy.context.active_object
        post.data.materials.append(steel_mat)
        post.parent = parent
        bpy.ops.mesh.primitive_cube_add(size=1.0, location=(sx * width / 2, 0, 0.018))
        foot = bpy.context.active_object
        foot.scale = (0.10, 0.72, 0.036)
        foot.data.materials.append(steel_mat)
        foot.parent = parent
    bpy.ops.mesh.primitive_cylinder_add(vertices=20, radius=0.018, depth=width + 0.14, location=(0, 0, bar_z), rotation=(0, math.pi/2, 0))
    bar = bpy.context.active_object
    bar.data.materials.append(chrome_mat)
    bar.parent = parent
    return parent

def create_wall_panel(y_pos=0.22):
    bpy.ops.mesh.primitive_cube_add(size=1.0, location=(0, y_pos + 0.04, 1.3))
    wall = bpy.context.active_object
    wall.scale = (6.0, 0.06, 3.6)
    wall.data.materials.append(make_mat("M_Wall", WALL_HEX, roughness=0.90, metallic=0.0))
    return wall

# --- Rig Helpers ---
def reset_pose(arm):
    for pb in arm.pose.bones:
        pb.rotation_mode = 'QUATERNION'
        pb.rotation_quaternion = Quaternion((1, 0, 0, 0))
        pb.location = Vector((0, 0, 0))
        pb.scale = Vector((1, 1, 1))
    bpy.context.view_layer.update()

def set_pelvis(arm, loc, fwd_dir=(0, -1, 0), up_dir=(0, 0, 1)):
    pb = arm.pose.bones["pelvis"]
    bpy.context.view_layer.update()
    # Pelvis rest local +Y points slightly back (+0.357 Y) & up (+0.934 Z); +Z points forward/down
    # Instead, build clean orthonormal delta from rest pose using look vectors!
    reset_pelvis_rot = Quaternion((1, 0, 0, 0))
    mw_pos = Vector(loc)
    # Use up_dir for bone +Y and fwd_dir as reference heading around Z/X
    aim_bone_at(arm, "pelvis", up_dir, fwd_ref=fwd_dir)
    bpy.context.view_layer.update()
    mw = arm.matrix_world @ pb.matrix
    mw.translation = mw_pos
    pb.matrix = arm.matrix_world.inverted() @ mw
    bpy.context.view_layer.update()

def aim_bone_at(arm, bone_name, target_dir, fwd_ref=None):
    pb = arm.pose.bones.get(bone_name)
    if pb is None:
        return
    bpy.context.view_layer.update()
    td = Vector(target_dir).normalized()
    mw = arm.matrix_world @ pb.matrix
    cur_y = (mw.to_3x3() @ Vector((0, 1, 0))).normalized()
    rot_delta = cur_y.rotation_difference(td)
    new_q = rot_delta @ mw.to_quaternion()

    if fwd_ref is not None:
        # Rest front of MakeHuman torso/head/pelvis is local +Z pointing roughly along -Y?
        # Compute bone rest forward from rest matrix directly:
        rest_mat = arm.matrix_world @ arm.data.bones[bone_name].matrix_local
        # World -Y mapped into bone's rest local space
        local_fwd = (rest_mat.to_3x3().inverted() @ Vector((0, -1, 0))).normalized()
        cur_fwd = (new_q @ local_fwd).normalized()
        fr = Vector(fwd_ref).normalized()
        p_cur = cur_fwd - td * cur_fwd.dot(td)
        p_tgt = fr - td * fr.dot(td)
        if p_cur.length > 1e-4 and p_tgt.length > 1e-4:
            p_cur.normalize()
            p_tgt.normalize()
            twist = p_cur.rotation_difference(p_tgt)
            new_q = twist @ new_q

    new_mw = Matrix.LocRotScale(mw.to_translation(), new_q, mw.to_scale())
    pb.matrix = arm.matrix_world.inverted() @ new_mw
    bpy.context.view_layer.update()

def bone_pos(arm, name, tail=False):
    bpy.context.view_layer.update()
    pb = arm.pose.bones[name]
    return arm.matrix_world @ (pb.tail if tail else pb.head)

def curl_fingers(arm, side="l", amount=0.85):
    for f in ("index", "middle", "ring", "pinky"):
        for seg, mult in (("01", 1.0), ("02", 1.15), ("03", 0.85)):
            pb = arm.pose.bones.get(f"{f}_{seg}_{side}")
            if pb:
                pb.rotation_mode = 'XYZ'
                pb.rotation_euler = Euler((amount * 1.1 * mult, 0, 0), 'XYZ')
    bpy.context.view_layer.update()

def place_db(db, arm, side="l", axis_dir=(1, 0, 0)):
    w = bone_pos(arm, f"hand_{side}", False)
    k = bone_pos(arm, f"hand_{side}", True)
    db.location = w.lerp(k, 1.05)
    v = Vector(axis_dir).normalized()
    db.rotation_euler = v.to_track_quat('X', 'Z').to_euler()

def ground_feet(arm, bones=("ball_l", "ball_r", "foot_l", "foot_r"), z_target=0.0):
    bpy.context.view_layer.update()
    min_z = min(min(bone_pos(arm, b, False).z, bone_pos(arm, b, True).z) for b in bones)
    pb = arm.pose.bones["pelvis"]
    mw = arm.matrix_world @ pb.matrix
    mw.translation.z += (z_target - min_z)
    pb.matrix = arm.matrix_world.inverted() @ mw
    bpy.context.view_layer.update()

def set_standing_legs(arm, spread=0.14):
    aim_bone_at(arm, "thigh_l", (spread * 0.35, -0.02, -1.0))
    aim_bone_at(arm, "calf_l", (0.02, 0.01, -1.0))
    aim_bone_at(arm, "foot_l", (0.04, -0.92, -0.38))
    aim_bone_at(arm, "ball_l", (0.02, -1.0, 0.0))
    aim_bone_at(arm, "thigh_r", (-spread * 0.35, -0.02, -1.0))
    aim_bone_at(arm, "calf_r", (-0.02, 0.01, -1.0))
    aim_bone_at(arm, "foot_r", (-0.04, -0.92, -0.38))
    aim_bone_at(arm, "ball_r", (-0.02, -1.0, 0.0))

def smooth_tempo(t):
    """0..1 cyclic progress with crisp concentric, brief peak hold, smooth eccentric."""
    if t < 0.40:
        u = t / 0.40
        return 0.5 - 0.5 * math.cos(u * math.pi)
    elif t < 0.54:
        return 1.0
    else:
        u = (t - 0.54) / 0.46
        return 0.5 + 0.5 * math.cos(u * math.pi)

def lerp_v(a, b, s):
    return (a[0] + (b[0] - a[0]) * s, a[1] + (b[1] - a[1]) * s, a[2] + (b[2] - a[2]) * s)

# --- 12 Exercise Choreographies ---
def build_exercise(ex_id):
    arm, scene = init_scene(width=448, height=300, samples=6)
    props = {}

    if ex_id == "arm_circles":
        style_athlete_materials(["frontDelts", "sideDelts", "rearDelts"], ["upperBack"], AMBER_HEX)
        set_camera_and_lights((0.55, -3.25, 1.42), (0, 0, 1.24), 40)
        def pose(t):
            reset_pose(arm)
            set_pelvis(arm, (0, 0, 0.98))
            set_standing_legs(arm, 0.14)
            # First half sweeping forward circles, second half backward circles
            ang = (t * 2.0 * 2.0 * math.pi) if t < 0.5 else ((1.0 - t) * 2.0 * 2.0 * math.pi)
            r = 0.44
            aim_bone_at(arm, "upperarm_l", (1.0, math.cos(ang) * r, math.sin(ang) * r))
            aim_bone_at(arm, "lowerarm_l", (1.0, math.cos(ang) * r, math.sin(ang) * r))
            aim_bone_at(arm, "upperarm_r", (-1.0, math.cos(ang) * r, math.sin(ang) * r))
            aim_bone_at(arm, "lowerarm_r", (-1.0, math.cos(ang) * r, math.sin(ang) * r))
            ground_feet(arm)
        return arm, scene, pose

    elif ex_id == "torso_twists":
        style_athlete_materials(["obliques", "lowerBack", "hams"], ["glutes", "abs"], AMBER_HEX)
        set_camera_and_lights((2.25, -2.75, 1.32), (0, 0, 0.95), 38)
        def pose(t):
            reset_pose(arm)
            if t < 0.5:
                yaw = math.sin(t * 2.0 * 2.0 * math.pi) * 0.65
                fwd = (math.sin(yaw), -math.cos(yaw), 0)
                set_pelvis(arm, (0, 0, 0.98), fwd_dir=(0, -1, 0), up_dir=(0, 0, 1))
                set_standing_legs(arm, 0.20)
                aim_bone_at(arm, "spine_01", (0, 0, 1), fwd_ref=(math.sin(yaw * 0.4), -math.cos(yaw * 0.4), 0))
                aim_bone_at(arm, "spine_02", (0, 0, 1), fwd_ref=(math.sin(yaw * 0.75), -math.cos(yaw * 0.75), 0))
                aim_bone_at(arm, "spine_03", (0, 0, 1), fwd_ref=fwd)
                aim_bone_at(arm, "neck_01", (0, 0, 1), fwd_ref=fwd)
                aim_bone_at(arm, "head", (0, 0, 1), fwd_ref=fwd)
                side_l = (math.cos(yaw), math.sin(yaw), 0)
                side_r = (-math.cos(yaw), -math.sin(yaw), 0)
                aim_bone_at(arm, "upperarm_l", lerp_v(side_l, fwd, 0.5))
                aim_bone_at(arm, "lowerarm_l", lerp_v(fwd, side_r, 0.6))
                aim_bone_at(arm, "upperarm_r", lerp_v(side_r, fwd, 0.5))
                aim_bone_at(arm, "lowerarm_r", lerp_v(fwd, side_l, 0.6))
            else:
                s = math.sin(((t - 0.5) / 0.5) * math.pi)
                lean = s * 0.95  # hip hinge angle (rad)
                torso_dir = (0, -math.sin(lean), math.cos(lean))
                hip_y = s * 0.19
                set_pelvis(arm, (0, hip_y, 0.96 - s * 0.06), fwd_dir=(0, -math.cos(lean), -math.sin(lean)), up_dir=torso_dir)
                aim_bone_at(arm, "thigh_l", (0.04, -0.26 * s, -1.0))
                aim_bone_at(arm, "calf_l", (0.01, 0.08 * s, -1.0))
                aim_bone_at(arm, "foot_l", (0.0, -0.92, -0.38))
                aim_bone_at(arm, "ball_l", (0.0, -1.0, 0.0))
                aim_bone_at(arm, "thigh_r", (-0.04, -0.26 * s, -1.0))
                aim_bone_at(arm, "calf_r", (-0.01, 0.08 * s, -1.0))
                aim_bone_at(arm, "foot_r", (0.0, -0.92, -0.38))
                aim_bone_at(arm, "ball_r", (0.0, -1.0, 0.0))
                aim_bone_at(arm, "spine_01", torso_dir, fwd_ref=(0, -math.cos(lean), -math.sin(lean)))
                aim_bone_at(arm, "spine_02", torso_dir, fwd_ref=(0, -math.cos(lean), -math.sin(lean)))
                aim_bone_at(arm, "spine_03", torso_dir, fwd_ref=(0, -math.cos(lean), -math.sin(lean)))
                aim_bone_at(arm, "neck_01", torso_dir, fwd_ref=(0, -math.cos(lean), -math.sin(lean)))
                aim_bone_at(arm, "head", torso_dir, fwd_ref=(0, -math.cos(lean), -math.sin(lean)))
                aim_bone_at(arm, "upperarm_l", (0.14, -0.15, -1.0))
                aim_bone_at(arm, "lowerarm_l", (0.0, -0.10, -1.0))
                aim_bone_at(arm, "upperarm_r", (-0.14, -0.15, -1.0))
                aim_bone_at(arm, "lowerarm_r", (0.0, -0.10, -1.0))
            ground_feet(arm)
        return arm, scene, pose

    elif ex_id == "reverse_lunges":
        style_athlete_materials(["quads", "glutes"], ["hams", "calves"], AMBER_HEX)
        set_camera_and_lights((3.15, -1.85, 1.25), (0, 0.08, 0.90), 36)
        def pose(t):
            reset_pose(arm)
            s = smooth_tempo(t)
            hip_z = 0.98 - s * 0.34
            set_pelvis(arm, (0, s * 0.06, hip_z), fwd_dir=(0, -1, 0), up_dir=(0, -0.10 * s, 1.0))
            aim_bone_at(arm, "thigh_l", (0.04, lerp_v((0, -0.02, -1), (0, -0.95, -0.22), s)[1], lerp_v((0, -0.02, -1), (0, -0.95, -0.22), s)[2]))
            aim_bone_at(arm, "calf_l", (0.02, 0.04, -1.0))
            aim_bone_at(arm, "foot_l", (0.02, -0.92, -0.38))
            aim_bone_at(arm, "ball_l", (0.0, -1.0, 0.0))
            aim_bone_at(arm, "thigh_r", (-0.04, lerp_v((0, -0.02, -1), (0, 0.42, -0.90), s)[1], lerp_v((0, -0.02, -1), (0, 0.42, -0.90), s)[2]))
            aim_bone_at(arm, "calf_r", (-0.02, lerp_v((0, 0.01, -1), (0, 0.95, -0.26), s)[1], lerp_v((0, 0.01, -1), (0, 0.95, -0.26), s)[2]))
            aim_bone_at(arm, "foot_r", (0.0, -0.35, -0.92))
            aim_bone_at(arm, "ball_r", (0.0, -1.0, 0.0))
            torso = (0, -0.10 * s, 1.0)
            for b in ("spine_01", "spine_02", "spine_03", "neck_01", "head"):
                aim_bone_at(arm, b, torso, fwd_ref=(0, -1, 0))
            aim_bone_at(arm, "upperarm_l", lerp_v((0.18, -0.05, -0.98), (0.14, -0.45, -0.88), s))
            aim_bone_at(arm, "lowerarm_l", lerp_v((0.05, -0.15, -0.98), (-0.08, -0.92, 0.25), s))
            aim_bone_at(arm, "upperarm_r", lerp_v((-0.18, -0.05, -0.98), (-0.14, -0.45, -0.88), s))
            aim_bone_at(arm, "lowerarm_r", lerp_v((-0.05, -0.15, -0.98), (0.08, -0.92, 0.25), s))
            ground_feet(arm, ("ball_l", "foot_l", "ball_r"))
        return arm, scene, pose

    elif ex_id == "wall_slides":
        style_athlete_materials(["upperBack", "rearDelts", "lats"], ["sideDelts"], AMBER_HEX)
        create_wall_panel(y_pos=0.14)
        set_camera_and_lights((0.65, -3.15, 1.44), (0, 0, 1.32), 40)
        def pose(t):
            reset_pose(arm)
            s = smooth_tempo(t)
            set_pelvis(arm, (0, 0, 0.96))
            aim_bone_at(arm, "thigh_l", (0.08, -0.22, -0.97))
            aim_bone_at(arm, "calf_l", (0.02, 0.08, -0.99))
            aim_bone_at(arm, "foot_l", (0.0, -0.92, -0.38))
            aim_bone_at(arm, "ball_l", (0.0, -1.0, 0.0))
            aim_bone_at(arm, "thigh_r", (-0.08, -0.22, -0.97))
            aim_bone_at(arm, "calf_r", (-0.02, 0.08, -0.99))
            aim_bone_at(arm, "foot_r", (0.0, -0.92, -0.38))
            aim_bone_at(arm, "ball_r", (0.0, -1.0, 0.0))
            ua_l = lerp_v((0.92, 0.06, -0.36), (0.68, 0.06, 0.72), s)
            ua_r = lerp_v((-0.92, 0.06, -0.36), (-0.68, 0.06, 0.72), s)
            la_l = lerp_v((0.08, 0.02, 1.0), (0.34, 0.02, 0.94), s)
            la_r = lerp_v((-0.08, 0.02, 1.0), (-0.34, 0.02, 0.94), s)
            aim_bone_at(arm, "upperarm_l", ua_l)
            aim_bone_at(arm, "lowerarm_l", la_l)
            aim_bone_at(arm, "upperarm_r", ua_r)
            aim_bone_at(arm, "lowerarm_r", la_r)
            ground_feet(arm)
        return arm, scene, pose

    elif ex_id == "incline_bench":
        style_athlete_materials(["chest", "frontDelts"], ["triceps"], VOLT_HEX)
        create_bench(seat_z=0.43, seat_len=0.38, back_len=0.80, back_angle_deg=38.0)
        db_l = create_dumbbell("DB_L", VOLT_HEX)
        db_r = create_dumbbell("DB_R", VOLT_HEX)
        set_camera_and_lights((2.65, -2.05, 1.48), (0, 0.14, 0.96), 38)
        def pose(t):
            reset_pose(arm)
            s = smooth_tempo(t)
            rad = math.radians(38.0)
            torso_up = (0, math.cos(rad), math.sin(rad))
            torso_fwd = (0, -math.sin(rad), math.cos(rad))
            set_pelvis(arm, (0, 0.02, 0.50), fwd_dir=torso_fwd, up_dir=torso_up)
            for b in ("spine_01", "spine_02", "spine_03", "neck_01", "head"):
                aim_bone_at(arm, b, torso_up, fwd_ref=torso_fwd)
            aim_bone_at(arm, "thigh_l", (0.14, -0.96, -0.10))
            aim_bone_at(arm, "calf_l", (0.04, -0.08, -0.99))
            aim_bone_at(arm, "foot_l", (0.0, -0.92, -0.38))
            aim_bone_at(arm, "ball_l", (0.0, -1.0, 0.0))
            aim_bone_at(arm, "thigh_r", (-0.14, -0.96, -0.10))
            aim_bone_at(arm, "calf_r", (-0.04, -0.08, -0.99))
            aim_bone_at(arm, "foot_r", (0.0, -0.92, -0.38))
            aim_bone_at(arm, "ball_r", (0.0, -1.0, 0.0))
            ua_l = lerp_v((0.88, -0.15, -0.18), (0.18, -0.06, 0.98), s)
            ua_r = lerp_v((-0.88, -0.15, -0.18), (-0.18, -0.06, 0.98), s)
            la_l = lerp_v((0.06, -0.04, 1.0), (-0.06, -0.04, 1.0), s)
            la_r = lerp_v((-0.06, -0.04, 1.0), (0.06, -0.04, 1.0), s)
            aim_bone_at(arm, "upperarm_l", ua_l)
            aim_bone_at(arm, "lowerarm_l", la_l)
            aim_bone_at(arm, "upperarm_r", ua_r)
            aim_bone_at(arm, "lowerarm_r", la_r)
            curl_fingers(arm, "l", 0.95)
            curl_fingers(arm, "r", 0.95)
            place_db(db_l, arm, "l", axis_dir=(1.0, 0.15, 0.0))
            place_db(db_r, arm, "r", axis_dir=(1.0, -0.15, 0.0))
        return arm, scene, pose

    elif ex_id == "single_arm_row":
        style_athlete_materials(["lats", "upperBack", "rearDelts"], ["biceps", "lowerBack"], VOLT_HEX)
        create_bench(seat_z=0.44, back_angle_deg=0.0)
        db_r = create_dumbbell("DB_R", VOLT_HEX)
        set_camera_and_lights((-2.65, -1.55, 1.28), (0, 0.0, 0.72), 40)
        def pose(t):
            reset_pose(arm)
            s = smooth_tempo(t)
            torso_up = (0, -0.99, 0.10)
            torso_fwd = (0, -0.10, -0.99)
            set_pelvis(arm, (-0.04, 0.30, 0.92), fwd_dir=torso_fwd, up_dir=torso_up)
            for b in ("spine_01", "spine_02", "spine_03", "neck_01", "head"):
                aim_bone_at(arm, b, torso_up, fwd_ref=torso_fwd)
            aim_bone_at(arm, "thigh_l", (0.04, -0.05, -1.0))
            aim_bone_at(arm, "calf_l", (0.02, 0.98, 0.06))
            aim_bone_at(arm, "foot_l", (0.0, 0.0, -1.0))
            aim_bone_at(arm, "thigh_r", (-0.32, 0.25, -0.91))
            aim_bone_at(arm, "calf_r", (-0.10, 0.08, -0.99))
            aim_bone_at(arm, "foot_r", (-0.05, -0.92, -0.38))
            aim_bone_at(arm, "ball_r", (-0.05, -1.0, 0.0))
            aim_bone_at(arm, "upperarm_l", (0.08, -0.12, -0.99))
            aim_bone_at(arm, "lowerarm_l", (0.02, 0.0, -1.0))
            ua_r = lerp_v((-0.08, -0.14, -0.98), (-0.18, 0.85, 0.45), s)
            la_r = lerp_v((-0.04, -0.05, -1.0), (0.0, 0.28, -0.96), s)
            aim_bone_at(arm, "upperarm_r", ua_r)
            aim_bone_at(arm, "lowerarm_r", la_r)
            curl_fingers(arm, "r", 0.95)
            place_db(db_r, arm, "r", axis_dir=(0, 1, 0))
        return arm, scene, pose

    elif ex_id == "split_squat":
        style_athlete_materials(["quads", "glutes"], ["hams", "abductors"], VOLT_HEX)
        bench = create_bench(seat_z=0.42, back_angle_deg=0.0)
        bench.location = (0, 0.86, 0)
        db_l = create_dumbbell("DB_L", VOLT_HEX)
        db_r = create_dumbbell("DB_R", VOLT_HEX)
        set_camera_and_lights((3.15, -1.75, 1.24), (0, 0.14, 0.88), 35)
        def pose(t):
            reset_pose(arm)
            s = smooth_tempo(t)
            hip_z = 0.95 - s * 0.31
            torso = (0, -0.18 * s, 1.0)
            set_pelvis(arm, (0, -0.12, hip_z), fwd_dir=(0, -1, 0), up_dir=torso)
            for b in ("spine_01", "spine_02", "spine_03", "neck_01", "head"):
                aim_bone_at(arm, b, torso, fwd_ref=(0, -1, 0))
            th_l = lerp_v((0.02, -0.22, -0.97), (0.02, -0.92, -0.34), s)
            aim_bone_at(arm, "thigh_l", th_l)
            aim_bone_at(arm, "calf_l", (0.01, 0.08, -0.99))
            aim_bone_at(arm, "foot_l", (0.0, -0.92, -0.38))
            aim_bone_at(arm, "ball_l", (0.0, -1.0, 0.0))
            th_r = lerp_v((-0.02, 0.40, -0.91), (-0.02, 0.68, -0.73), s)
            cf_r = lerp_v((0.0, 0.96, -0.16), (0.0, 0.88, 0.45), s)
            aim_bone_at(arm, "thigh_r", th_r)
            aim_bone_at(arm, "calf_r", cf_r)
            aim_bone_at(arm, "foot_r", (0.0, 0.95, 0.25))
            aim_bone_at(arm, "upperarm_l", (0.14, 0.0, -0.99))
            aim_bone_at(arm, "lowerarm_l", (0.04, 0.0, -1.0))
            aim_bone_at(arm, "upperarm_r", (-0.14, 0.0, -0.99))
            aim_bone_at(arm, "lowerarm_r", (-0.04, 0.0, -1.0))
            curl_fingers(arm, "l", 0.95)
            curl_fingers(arm, "r", 0.95)
            ground_feet(arm, ("ball_l", "foot_l"))
            place_db(db_l, arm, "l", axis_dir=(0, 1, 0))
            place_db(db_r, arm, "r", axis_dir=(0, 1, 0))
        return arm, scene, pose

    elif ex_id == "lateral_raise":
        style_athlete_materials(["sideDelts"], ["frontDelts", "upperBack"], VOLT_HEX)
        db_l = create_dumbbell("DB_L", VOLT_HEX)
        db_r = create_dumbbell("DB_R", VOLT_HEX)
        set_camera_and_lights((0.75, -3.20, 1.40), (0, 0, 1.18), 40)
        def pose(t):
            reset_pose(arm)
            s = smooth_tempo(t)
            set_pelvis(arm, (0, 0, 0.98))
            set_standing_legs(arm, 0.14)
            ua_l = lerp_v((0.18, -0.05, -0.98), (0.96, -0.22, 0.12), s)
            ua_r = lerp_v((-0.18, -0.05, -0.98), (-0.96, -0.22, 0.12), s)
            la_l = lerp_v((0.08, -0.18, -0.98), (0.95, -0.26, 0.08), s)
            la_r = lerp_v((-0.08, -0.18, -0.98), (-0.95, -0.26, 0.08), s)
            aim_bone_at(arm, "upperarm_l", ua_l)
            aim_bone_at(arm, "lowerarm_l", la_l)
            aim_bone_at(arm, "upperarm_r", ua_r)
            aim_bone_at(arm, "lowerarm_r", la_r)
            curl_fingers(arm, "l", 0.95)
            curl_fingers(arm, "r", 0.95)
            ground_feet(arm)
            place_db(db_l, arm, "l", axis_dir=(0, 1, 0))
            place_db(db_r, arm, "r", axis_dir=(0, 1, 0))
        return arm, scene, pose

    elif ex_id == "rdl":
        style_athlete_materials(["hams", "glutes"], ["lowerBack", "forearms"], VOLT_HEX)
        db_l = create_dumbbell("DB_L", VOLT_HEX)
        db_r = create_dumbbell("DB_R", VOLT_HEX)
        set_camera_and_lights((3.05, -1.85, 1.25), (0, 0.08, 0.92), 35)
        def pose(t):
            reset_pose(arm)
            s = smooth_tempo(t)
            lean = s * 1.18
            torso_up = (0, -math.sin(lean), math.cos(lean))
            torso_fwd = (0, -math.cos(lean), -math.sin(lean))
            set_pelvis(arm, (0, s * 0.24, 0.96 - s * 0.08), fwd_dir=torso_fwd, up_dir=torso_up)
            for b in ("spine_01", "spine_02", "spine_03", "neck_01", "head"):
                aim_bone_at(arm, b, torso_up, fwd_ref=torso_fwd)
            aim_bone_at(arm, "thigh_l", (0.04, -0.32 * s, -0.95))
            aim_bone_at(arm, "calf_l", (0.01, 0.12 * s, -0.99))
            aim_bone_at(arm, "foot_l", (0.0, -0.92, -0.38))
            aim_bone_at(arm, "ball_l", (0.0, -1.0, 0.0))
            aim_bone_at(arm, "thigh_r", (-0.04, -0.32 * s, -0.95))
            aim_bone_at(arm, "calf_r", (-0.01, 0.12 * s, -0.99))
            aim_bone_at(arm, "foot_r", (0.0, -0.92, -0.38))
            aim_bone_at(arm, "ball_r", (0.0, -1.0, 0.0))
            aim_bone_at(arm, "upperarm_l", (0.08, -0.02, -1.0))
            aim_bone_at(arm, "lowerarm_l", (0.0, -0.02, -1.0))
            aim_bone_at(arm, "upperarm_r", (-0.08, -0.02, -1.0))
            aim_bone_at(arm, "lowerarm_r", (0.0, -0.02, -1.0))
            curl_fingers(arm, "l", 0.95)
            curl_fingers(arm, "r", 0.95)
            ground_feet(arm)
            place_db(db_l, arm, "l", axis_dir=(1, 0, 0))
            place_db(db_r, arm, "r", axis_dir=(1, 0, 0))
        return arm, scene, pose

    elif ex_id == "overhead_press":
        style_athlete_materials(["frontDelts", "sideDelts", "triceps"], ["chest", "upperBack"], VOLT_HEX)
        create_bench(seat_z=0.44, seat_len=0.38, back_len=0.72, back_angle_deg=82.0)
        db_l = create_dumbbell("DB_L", VOLT_HEX)
        db_r = create_dumbbell("DB_R", VOLT_HEX)
        set_camera_and_lights((1.55, -2.95, 1.56), (0, 0.02, 1.24), 35)
        def pose(t):
            reset_pose(arm)
            s = smooth_tempo(t)
            set_pelvis(arm, (0, 0.0, 0.50), fwd_dir=(0, -1, 0), up_dir=(0, 0.08, 0.99))
            for b in ("spine_01", "spine_02", "spine_03", "neck_01", "head"):
                aim_bone_at(arm, b, (0, 0.08, 0.99), fwd_ref=(0, -1, 0))
            aim_bone_at(arm, "thigh_l", (0.14, -0.96, -0.10))
            aim_bone_at(arm, "calf_l", (0.04, -0.06, -0.99))
            aim_bone_at(arm, "foot_l", (0.0, -0.92, -0.38))
            aim_bone_at(arm, "ball_l", (0.0, -1.0, 0.0))
            aim_bone_at(arm, "thigh_r", (-0.14, -0.96, -0.10))
            aim_bone_at(arm, "calf_r", (-0.04, -0.06, -0.99))
            aim_bone_at(arm, "foot_r", (0.0, -0.92, -0.38))
            aim_bone_at(arm, "ball_r", (0.0, -1.0, 0.0))
            ua_l = lerp_v((0.92, -0.22, -0.12), (0.28, -0.10, 0.95), s)
            ua_r = lerp_v((-0.92, -0.22, -0.12), (-0.28, -0.10, 0.95), s)
            la_l = lerp_v((0.05, -0.08, 0.99), (-0.08, -0.06, 0.99), s)
            la_r = lerp_v((-0.05, -0.08, 0.99), (0.08, -0.06, 0.99), s)
            aim_bone_at(arm, "upperarm_l", ua_l)
            aim_bone_at(arm, "lowerarm_l", la_l)
            aim_bone_at(arm, "upperarm_r", ua_r)
            aim_bone_at(arm, "lowerarm_r", la_r)
            curl_fingers(arm, "l", 0.95)
            curl_fingers(arm, "r", 0.95)
            place_db(db_l, arm, "l", axis_dir=(1.0, 0.12, 0.0))
            place_db(db_r, arm, "r", axis_dir=(1.0, -0.12, 0.0))
        return arm, scene, pose

    elif ex_id == "pull_up":
        style_athlete_materials(["lats", "upperBack"], ["biceps", "rearDelts"], VOLT_HEX)
        create_pullup_rig(bar_z=2.16, width=1.18)
        set_camera_and_lights((-1.45, 3.15, 1.56), (0, 0, 1.52), 35)
        def pose(t):
            reset_pose(arm)
            s = smooth_tempo(t)
            pelvis_z = 0.90 + s * 0.56
            torso = (0, 0.08 * s, 1.0)
            set_pelvis(arm, (0, 0, pelvis_z), fwd_dir=(0, -1, 0), up_dir=torso)
            for b in ("spine_01", "spine_02", "spine_03", "neck_01", "head"):
                aim_bone_at(arm, b, torso, fwd_ref=(0, -1, 0))
            aim_bone_at(arm, "thigh_l", (0.06, -0.05, -0.99))
            aim_bone_at(arm, "calf_l", (0.02, 0.42, -0.91))
            aim_bone_at(arm, "thigh_r", (-0.06, -0.05, -0.99))
            aim_bone_at(arm, "calf_r", (-0.02, 0.42, -0.91))
            ua_l = lerp_v((0.36, -0.04, 0.93), (0.88, -0.12, -0.34), s)
            ua_r = lerp_v((-0.36, -0.04, 0.93), (-0.88, -0.12, -0.34), s)
            la_l = lerp_v((0.10, -0.02, 0.99), (-0.10, -0.08, 0.99), s)
            la_r = lerp_v((-0.10, -0.02, 0.99), (0.10, -0.08, 0.99), s)
            aim_bone_at(arm, "upperarm_l", ua_l)
            aim_bone_at(arm, "lowerarm_l", la_l)
            aim_bone_at(arm, "upperarm_r", ua_r)
            aim_bone_at(arm, "lowerarm_r", la_r)
            curl_fingers(arm, "l", 0.95)
            curl_fingers(arm, "r", 0.95)
            hand_z = (bone_pos(arm, "hand_l", True).z + bone_pos(arm, "hand_r", True).z) * 0.5
            pb = arm.pose.bones["pelvis"]
            mw = arm.matrix_world @ pb.matrix
            mw.translation.z += (2.15 - hand_z)
            pb.matrix = arm.matrix_world.inverted() @ mw
            bpy.context.view_layer.update()
        return arm, scene, pose

    elif ex_id == "hammer_curl":
        style_athlete_materials(["biceps", "forearms"], ["frontDelts"], VOLT_HEX)
        db_l = create_dumbbell("DB_L", VOLT_HEX)
        db_r = create_dumbbell("DB_R", VOLT_HEX)
        set_camera_and_lights((1.20, -2.75, 1.32), (0, 0, 1.12), 42)
        def pose(t):
            reset_pose(arm)
            s = smooth_tempo(t)
            set_pelvis(arm, (0, 0, 0.98))
            set_standing_legs(arm, 0.14)
            aim_bone_at(arm, "upperarm_l", (0.16, -0.06 * s, -0.98))
            aim_bone_at(arm, "upperarm_r", (-0.16, -0.06 * s, -0.98))
            ang = math.radians(-82.0 + s * 134.0)
            la_dir_l = (0.0, -math.cos(ang), math.sin(ang))
            la_dir_r = (0.0, -math.cos(ang), math.sin(ang))
            aim_bone_at(arm, "lowerarm_l", la_dir_l)
            aim_bone_at(arm, "lowerarm_r", la_dir_r)
            curl_fingers(arm, "l", 0.95)
            curl_fingers(arm, "r", 0.95)
            ground_feet(arm)
            grip_axis = (0.0, math.sin(ang), math.cos(ang))
            place_db(db_l, arm, "l", axis_dir=grip_axis)
            place_db(db_r, arm, "r", axis_dir=grip_axis)
        return arm, scene, pose

    else:
        raise ValueError(f"Unknown exercise: {ex_id}")

def render_exercise(ex_id, num_frames=16, preview_only=False):
    out_dir = os.path.join(OUT_ROOT, ex_id)
    os.makedirs(out_dir, exist_ok=True)
    arm, scene, pose_fn = build_exercise(ex_id)
    if preview_only:
        # Render bottom (0.0) and peak (0.47) frames side check
        for idx, t in [(0, 0.0), (1, 0.47)]:
            pose_fn(t)
            scene.render.filepath = os.path.join(out_dir, f"preview_{idx}.png")
            bpy.ops.render.render(write_still=True)
        print(f"PREVIEW DONE: {ex_id}")
        return

    for i in range(num_frames):
        t = i / float(num_frames)
        pose_fn(t)
        scene.render.filepath = os.path.join(out_dir, f"frame_{i:03d}.png")
        bpy.ops.render.render(write_still=True)
    print(f"RENDER DONE: {ex_id} ({num_frames} frames)")

if __name__ == "__main__":
    args = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
    preview_only = "--preview" in args
    ex_arg = next((a for a in args if not a.startswith("--")), "")
    num_frames = 16
    for a in args:
        if a.startswith("--frames="):
            num_frames = int(a.split("=")[1])
    for eid in [x.strip() for x in ex_arg.split(",") if x.strip()]:
        render_exercise(eid, num_frames=num_frames, preview_only=preview_only)
