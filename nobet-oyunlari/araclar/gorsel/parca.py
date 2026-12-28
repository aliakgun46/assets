import bpy, math, random, glob, numpy as np
from mathutils import Vector
from sahne import P
from insan import mat
def zemin(tex=None,olcek=1.,boy=12,z=0,puruz=.9,carp=None,ngu=1,yer=(0,0),don=0,renk=None,yan=None):
    bpy.ops.mesh.primitive_plane_add(size=boy,location=(yer[0],yer[1],z),rotation=(0,0,math.radians(don))); o=bpy.context.object
    f=lambda *a:next(iter(sum([glob.glob(P+tex+'/*'+x+'*') for x in a],[])),None) if tex else None
    m=mat('zemin',f('diff','Color'),puruz=puruz,normal=f('_nor','Normal'),carp=carp,ngu=ngu,renk=renk)
    for l in o.data.uv_layers[0].data: l.uv=l.uv*boy/olcek
    o.data.materials.append(m); return o
def kutu(b,yer,m,don=(0,0,0),pah=.006):
    bpy.ops.mesh.primitive_cube_add(size=1,location=yer,rotation=[math.radians(a) for a in don]); o=bpy.context.object; o.scale=b; bpy.ops.object.transform_apply(location=False,rotation=False,scale=True)
    if pah: d=o.modifiers.new('p','BEVEL'); d.width=pah; d.segments=3; bpy.ops.object.shade_smooth_by_angle(angle=.6)
    o.data.materials.append(m); return o
def silindir(r,h,yer,m,don=(0,0,0),n=48,pah=.004,r2=None):
    if r2 is None: bpy.ops.mesh.primitive_cylinder_add(radius=r,depth=h,location=yer,rotation=[math.radians(a) for a in don],vertices=n)
    else: bpy.ops.mesh.primitive_cone_add(radius1=r,radius2=r2,depth=h,location=yer,rotation=[math.radians(a) for a in don],vertices=n)
    o=bpy.context.object
    if pah: d=o.modifiers.new('p','BEVEL'); d.width=pah; d.segments=3; d.limit_method='ANGLE'
    bpy.ops.object.shade_smooth_by_angle(angle=.6); o.data.materials.append(m); return o
def arasi(a,b,r,m,n=24):
    a=Vector(a);b=Vector(b); o=silindir(r,(b-a).length,(a+b)/2,m,n=n,pah=0); o.rotation_euler=(b-a).to_track_quat('Z','Y').to_euler(); return o
def kure(r,yer,m,olcek=(1,1,1)):
    bpy.ops.mesh.primitive_uv_sphere_add(radius=r,location=yer,segments=48,ring_count=24); o=bpy.context.object; o.scale=olcek; bpy.ops.object.shade_smooth(); o.data.materials.append(m); return o
def halka(R,r,yer,m,don=(0,0,0)):
    bpy.ops.mesh.primitive_torus_add(major_radius=R,minor_radius=r,location=yer,rotation=[math.radians(a) for a in don],major_segments=64,minor_segments=20); o=bpy.context.object; bpy.ops.object.shade_smooth(); o.data.materials.append(m); return o
def hortum(nk,r,m):
    c=bpy.data.curves.new('h','CURVE'); c.dimensions='3D'; c.bevel_depth=r; c.bevel_resolution=4; s=c.splines.new('BEZIER'); s.bezier_points.add(len(nk)-1)
    for p,q in zip(s.bezier_points,nk): p.co=q; p.handle_left_type=p.handle_right_type='AUTO'
    c.materials.append(m); o=bpy.data.objects.new('h',c); bpy.context.collection.objects.link(o); return o
def sade(ad,renk,puruz=.5,**k): return mat(ad,renk=renk,puruz=puruz,**k)
def cam(ad,renk=(1,1,1),alfa=.3,puruz=.12):
    m=mat(ad,renk=renk,puruz=puruz); b=m.node_tree.nodes['Principled BSDF']; b.inputs['Alpha'].default_value=alfa; return m
def cimen(alanlar,n=9000,boy=(.03,.09),bos=None,tohum=1):
    random.seed(tohum); np.random.seed(tohum); V=[];F=[]
    for i in range(n):
        x0,x1,y0,y1=random.choice(alanlar); x=random.uniform(x0,x1); y=random.uniform(y0,y1)
        if bos and bos(x,y): continue
        h=random.uniform(*boy); a=random.uniform(0,6.28); w=random.uniform(.0018,.0035); e=random.uniform(.1,.7)*h; b=random.uniform(0,6.28)
        dx,dy=math.cos(a)*w,math.sin(a)*w; ex,ey=math.cos(b)*e,math.sin(b)*e; k=len(V)
        V+=[(x-dx,y-dy,0),(x+dx,y+dy,0),(x-dx*.7+ex*.35,y-dy*.7+ey*.35,h*.6),(x+dx*.7+ex*.35,y+dy*.7+ey*.35,h*.6),(x+ex,y+ey,h)]; F+=[(k,k+1,k+3,k+2),(k+2,k+3,k+4)]
    m=bpy.data.meshes.new('cimen'); m.from_pydata(V,[],F); o=bpy.data.objects.new('cimen',m); bpy.context.collection.objects.link(o)
    mt=mat('cimen',renk=(.09,.17,.03),puruz=.6); t=mt.node_tree; no=t.nodes.new('ShaderNodeTexNoise'); no.inputs['Scale'].default_value=9; r=t.nodes.new('ShaderNodeValToRGB'); r.color_ramp.elements[0].color=(.05,.12,.02,1); r.color_ramp.elements[1].color=(.24,.3,.07,1); r.color_ramp.elements[0].position=.35; r.color_ramp.elements[1].position=.7
    co=t.nodes.new('ShaderNodeTexCoord'); t.links.new(co.outputs['Object'],no.inputs[0]); t.links.new(no.outputs[0],r.inputs[0]); t.links.new(r.outputs[0],t.nodes['Principled BSDF'].inputs['Base Color']); t.nodes['Principled BSDF'].inputs['Transmission Weight'].default_value=0; m.materials.append(mt); return o
def ortu(en,boy,yer,ciz,z=.012,don=0,kirisik=.012,cozunur=90,tohum=3):
    """Kırışık kumaş. ciz(malzeme düğümleri) desen kurar."""
    bpy.ops.mesh.primitive_grid_add(x_subdivisions=cozunur,y_subdivisions=int(cozunur*boy/en),size=1,location=(*yer,z),rotation=(0,0,math.radians(don))); o=bpy.context.object; o.scale=(en,boy,1); bpy.ops.object.transform_apply(location=False,rotation=False)
    from mathutils import noise
    for v in o.data.vertices:
        p=v.co; a=noise.noise((p.x*2.2+tohum,p.y*2.2,0)); b=noise.noise((p.x*7+tohum,p.y*5,3)); v.co.z+=max(0,abs(a)*-.6+.12+b*.35)*kirisik*2
        v.co.x+=noise.noise((p.y*3,tohum,1))*.02; v.co.y+=noise.noise((p.x*3,tohum,5))*.02
    s=o.modifiers.new('s','SUBSURF'); s.levels=s.render_levels=1; bpy.ops.object.shade_smooth(); o.data.materials.append(ciz); return o
def kareli(a,b,adet=9):
    m=mat('kareli',renk=a,puruz=.9,kabar=.4,kabar_olcek=700); t=m.node_tree; L=t.links.new; co=t.nodes.new('ShaderNodeTexCoord'); w=[]
    for e in 'XY':
        wv=t.nodes.new('ShaderNodeSeparateXYZ'); L(co.outputs['UV'],wv.inputs[0]); k=t.nodes.new('ShaderNodeMath'); k.operation='MULTIPLY'; k.inputs[1].default_value=adet*(1 if e=='X' else 1.35); L(wv.outputs[e],k.inputs[0]); f=t.nodes.new('ShaderNodeMath'); f.operation='FRACT'; L(k.outputs[0],f.inputs[0]); g=t.nodes.new('ShaderNodeMath'); g.operation='GREATER_THAN'; g.inputs[1].default_value=.5; L(f.outputs[0],g.inputs[0]); w.append(g)
    s=t.nodes.new('ShaderNodeMath'); s.operation='ADD'; L(w[0].outputs[0],s.inputs[0]); L(w[1].outputs[0],s.inputs[1]); h=t.nodes.new('ShaderNodeMath'); h.operation='MULTIPLY'; h.inputs[1].default_value=.5; L(s.outputs[0],h.inputs[0])
    x=t.nodes.new('ShaderNodeMix'); x.data_type='RGBA'; L(h.outputs[0],x.inputs[0]); x.inputs[6].default_value=(*b,1); x.inputs[7].default_value=(*a,1); L(x.outputs[2],t.nodes['Principled BSDF'].inputs['Base Color']); return m

def islem_doku(ad,a,b,puruz,olcek,kabar,cizgi=None,boy=1.):
    """Taneli yüzey (asfalt, beton) ya da derzli karo."""
    m=mat(ad,renk=a,puruz=puruz); t=m.node_tree; N=t.nodes.new; L=t.links.new; B=t.nodes['Principled BSDF']; co=N('ShaderNodeTexCoord'); v=co.outputs['Object']
    n1=N('ShaderNodeTexNoise'); n1.inputs['Scale'].default_value=olcek; n1.inputs['Detail'].default_value=8; L(v,n1.inputs[0]); n2=N('ShaderNodeTexNoise'); n2.inputs['Scale'].default_value=1.6; n2.inputs['Detail'].default_value=6; L(v,n2.inputs[0])
    mx=N('ShaderNodeMath'); mx.operation='MULTIPLY_ADD'; L(n1.outputs[0],mx.inputs[0]); mx.inputs[1].default_value=.6; h=N('ShaderNodeMath'); h.operation='MULTIPLY'; h.inputs[1].default_value=.4; L(n2.outputs[0],h.inputs[0]); L(h.outputs[0],mx.inputs[2])
    r=N('ShaderNodeValToRGB'); r.color_ramp.elements[0].position=.36; r.color_ramp.elements[1].position=.64; r.color_ramp.elements[0].color=(*a,1); r.color_ramp.elements[1].color=(*b,1); L(mx.outputs[0],r.inputs[0]); c=r.outputs[0]; yuk=n1.outputs[0]
    if cizgi:
        k=N('ShaderNodeTexBrick'); k.offset=0; k.inputs['Scale'].default_value=1; k.inputs['Brick Width'].default_value=boy; k.inputs['Row Height'].default_value=boy; k.inputs['Mortar Size'].default_value=.004; L(v,k.inputs[0]); x=N('ShaderNodeMix'); x.data_type='RGBA'; L(k.outputs['Fac'],x.inputs[0]); L(c,x.inputs[6]); x.inputs[7].default_value=(*cizgi,1); c=x.outputs[2]
    L(c,B.inputs['Base Color']); bu=N('ShaderNodeBump'); bu.inputs['Strength'].default_value=kabar; bu.inputs['Distance'].default_value=.006; L(yuk,bu.inputs['Height']); L(bu.outputs[0],B.inputs['Normal']); return m
def yer(m,boy=14,z=0,konum=(0,0),don=0): bpy.ops.mesh.primitive_plane_add(size=boy,location=(*konum,z),rotation=(0,0,math.radians(don))); o=bpy.context.object; o.data.materials.append(m); return o
def asfalt(): return yer(islem_doku('asfalt',(.06,.06,.063),(.24,.24,.235),.9,150,1.))
def beton(): return yer(islem_doku('beton',(.27,.265,.25),(.42,.41,.39),.8,60,.15,(.13,.13,.125),1.2),don=4)
def karo(a=(.55,.52,.46),b=(.66,.63,.57)): return yer(islem_doku('karo',a,b,.25,5,.02,(.28,.26,.23),.42))
