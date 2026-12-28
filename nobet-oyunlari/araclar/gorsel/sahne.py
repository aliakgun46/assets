import bpy, math, os
from mathutils import Vector
B=os.path.dirname(bpy.__file__) if hasattr(bpy,'__file__') and bpy.__file__ else ''
import glob
import bpy as _b, os; WD=os.path.dirname(_b.__file__)+'/'+'.'.join(map(str,_b.app.version[:2]))+'/datafiles/studiolights/world/'
from paket import VERI
P=VERI+'aframe-enviropacks/package/asset/'
def temizle(): bpy.ops.wm.read_factory_settings(use_empty=True)
def dunya(hdr='courtyard.exr',guc=1.,don=0,arka=None):
    w=bpy.data.worlds.new('w'); bpy.context.scene.world=w; w.use_nodes=True; n=w.node_tree; L=n.links.new
    bg=n.nodes['Background']; e=n.nodes.new('ShaderNodeTexEnvironment'); e.image=bpy.data.images.load(hdr if '/' in hdr else WD+hdr)
    c=n.nodes.new('ShaderNodeTexCoord'); m=n.nodes.new('ShaderNodeMapping'); m.inputs['Rotation'].default_value[2]=math.radians(don)
    L(c.outputs['Generated'],m.inputs[0]); L(m.outputs[0],e.inputs[0]); L(e.outputs[0],bg.inputs[0]); bg.inputs[1].default_value=guc
def gunes(yon=(50,0,30),guc=3,renk=(1,.93,.82),yumusak=1.5):
    l=bpy.data.lights.new('g','SUN'); l.energy=guc; l.color=renk; l.angle=math.radians(yumusak); o=bpy.data.objects.new('g',l); o.rotation_euler=[math.radians(a) for a in yon]; bpy.context.collection.objects.link(o)
def alan(yer,bak,guc,boy=1,renk=(1,1,1)):
    l=bpy.data.lights.new('a','AREA'); l.energy=guc; l.size=boy; l.color=renk; o=bpy.data.objects.new('a',l); o.location=yer; o.rotation_euler=(Vector(bak)-Vector(yer)).to_track_quat('-Z','Y').to_euler(); bpy.context.collection.objects.link(o)
def kamera(yer,bak,mm=50,f=None,odak=None,donus=0):
    c=bpy.data.cameras.new('k'); c.lens=mm; c.sensor_fit='VERTICAL'; c.sensor_height=36; o=bpy.data.objects.new('k',c); o.location=yer; q=(Vector(bak)-Vector(yer)).to_track_quat('-Z','Y'); o.rotation_euler=q.to_euler()
    if donus: o.rotation_euler.rotate_axis('Z',math.radians(donus))
    bpy.context.collection.objects.link(o); bpy.context.scene.camera=o
    if f: c.dof.use_dof=True; c.dof.aperture_fstop=f; c.dof.focus_distance=(Vector(odak or bak)-Vector(yer)).length
    return o
def cek(yol,en=720,boy=1120,ornek=64,pozlama=0,bakis='AgX - Medium High Contrast'):
    s=bpy.context.scene; s.render.engine='CYCLES'; s.cycles.device='CPU'; s.cycles.samples=ornek; s.cycles.use_adaptive_sampling=True; s.cycles.adaptive_threshold=.03; s.cycles.use_denoising=True; s.cycles.denoiser='OPENIMAGEDENOISE'
    s.cycles.max_bounces=6; s.cycles.transparent_max_bounces=24; s.cycles.sample_clamp_indirect=6; s.render.resolution_x=en; s.render.resolution_y=boy; s.render.resolution_percentage=100
    s.view_settings.view_transform='AgX'
    try: s.view_settings.look=bakis
    except Exception as e: print(e)
    s.view_settings.exposure=pozlama; s.render.image_settings.file_format='JPEG' if yol.endswith('jpg') else 'PNG'; s.render.image_settings.quality=92; s.render.filepath=yol
    bpy.ops.render.render(write_still=True)
def olcu(yer):  # dünya noktası -> görüntüde (x,y) oran
    from bpy_extras.object_utils import world_to_camera_view as w
    bpy.context.view_layer.update(); s=bpy.context.scene; p=w(s,s.camera,Vector(yer)); return round(p.x,3),round(1-p.y,3)
