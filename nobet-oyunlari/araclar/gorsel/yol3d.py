import sys
from sahne import *; from ekler import *
C='cikti/'
def ambulans3d():
    B=sade('boya',(.86,.86,.84),.2); B.node_tree.nodes['Principled BSDF'].inputs['Coat Weight'].default_value=1; K=sade('serit',(.62,.03,.03),.3); N=sade('serit2',(.03,.09,.24),.3); CM=sade('cam',(.012,.016,.02),.05); LS=sade('lastik',(.018,.018,.02),.85); J=mat('jant',renk=(.6,.61,.63),puruz=.3,metal=1); S=sade('siyah',(.025,.025,.028),.5)
    def isik(ad,r,g): m=sade(ad,r,.3); b=m.node_tree.nodes['Principled BSDF']; b.inputs['Emission Color'].default_value=(*r,1); b.inputs['Emission Strength'].default_value=g; return m
    kutu((2.0,3.7,1.95),(0,.5,1.40),B,pah=.14)
    # ön kabin: burun ve eğik cam
    V=[(-.98,-1.25,.45),(.98,-1.25,.45),(.98,-2.55,.45),(-.98,-2.55,.45),(-.98,-1.25,2.2),(.98,-1.25,2.2),(.90,-1.55,2.18),(-.90,-1.55,2.18),(.96,-2.15,1.22),(-.96,-2.15,1.22),(.94,-2.60,1.02),(-.94,-2.60,1.02)]
    F=[(0,1,5,4),(4,5,6,7),(7,6,8,9),(9,8,10,11),(11,10,2,3),(0,3,2,1),(1,2,10,8,6,5),(0,4,7,9,11,3)]
    me=bpy.data.meshes.new('kabin'); me.from_pydata(V,[],F); o=bpy.data.objects.new('kabin',me); bpy.context.collection.objects.link(o); me.materials.append(B); m=o.modifiers.new('p','BEVEL'); m.width=.07; m.segments=5; [setattr(p,'use_smooth',True) for p in me.polygons]
    def levha(P,mt): me=bpy.data.meshes.new('l'); me.from_pydata(P,[],[tuple(range(len(P)))]); o=bpy.data.objects.new('l',me); bpy.context.collection.objects.link(o); me.materials.append(mt); s=o.modifiers.new('k','SOLIDIFY'); s.thickness=.02; s.offset=0; return o
    levha([(-.80,-1.615,2.10),(.80,-1.615,2.10),(.86,-2.10,1.33),(-.86,-2.10,1.33)],CM)
    for s in(-1,1):
        levha([(s*.985,-1.35,2.02),(s*.955,-1.58,2.02),(s*.985,-2.02,1.36),(s*.99,-1.35,1.36)],CM); kutu((.012,3.5,.24),(s*1.002,.5,1.12),K,pah=.002); kutu((.012,3.5,.07),(s*1.002,.5,.93),N,pah=.002); kutu((.012,1.2,.2),(s*.99,-1.85,1.12),K,pah=.002)
        kutu((.012,.9,.5),(s*1.002,-.45,1.75),CM,pah=.04); kutu((.1,.16,.28),(s*1.12,-1.75,1.4),S,pah=.03); kutu((.36,.05,.17),(s*.70,-2.60,.88),isik('far',(1,.93,.78),14),pah=.03)
        for y in(-1.75,1.45): silindir(.36,.26,(s*.90,y,.36),LS,don=(0,90,0),pah=.05); silindir(.22,.27,(s*.905,y,.36),J,don=(0,90,0),pah=.03)
        for y in(-1.75,1.45): silindir(.43,.05,(s*.985,y,.42),S,don=(0,90,0),pah=.01)
        kutu((.42,.24,.13),(s*.62,-1.18,2.42),isik('tepe',(.05,.22,1),16),pah=.04)
    kutu((.8,.22,.11),(0,-1.18,2.41),B,pah=.03); kutu((1.0,.03,.2),(0,-2.62,.90),S,pah=.02); kutu((1.9,.12,.25),(0,-2.60,.55),S,pah=.05); kutu((.5,.02,.11),(0,-2.67,.55),B,pah=.005)
    # sade nabız çizgisi
    P=[(-.55,1.30),(-.25,1.30),(-.12,1.58),(.06,1.02),(.18,1.30),(.55,1.30)]
    for s in(-1,1):
        for (a,b),(c,d) in zip(P,P[1:]): arasi((s*1.012,1.15+a,b+.42),(s*1.012,1.15+c,d+.42),.018,K)
if __name__=='__main__':
    H='-h' in sys.argv
    temizle(); asfalt(); zemin('forrest_ground_03_2k_jpg',2,boy=60,yer=(-34.5,0),z=.02); zemin('forrest_ground_03_2k_jpg',2,boy=60,yer=(34.5,0),z=.02)
    bpy.context.scene.objects
    a=islem_doku('asfalt2',(.05,.05,.053),(.16,.16,.16),.55,75,1.); yer(a,80,z=.004); 
    for s in(-1,1): zemin('forrest_ground_03_2k_jpg',2,boy=70,yer=(s*39.2,0),z=.03)
    W=sade('serit3',(.8,.8,.77),.7)
    for i in range(-3,14): kutu((.13,2.2,.004),(1.55,-6+i*5,.012),W,pah=0)
    for s in(-1,1): kutu((.12,80,.004),(-2.1 if s<0 else 3.9,0,.012),W,pah=0)
    cimen([(-7,-4.25,-6,14),(4.25,8,-6,14)],26000,boy=(.10,.32)); ambulans3d()
    G=mat('direk',renk=(.5,.5,.52),puruz=.4,metal=1)
    for i in range(6): kutu((.06,.1,.7),(-3.6,-4+i*4,.35),G); 
    kutu((.05,40,.28),(-3.56,8,.62),G,pah=.01)
    dunya('sunset.exr',.55,float(next((x[1:] for x in sys.argv if x[0]=='a'),160))); alan((-3.5,-7,3.5),(0,-1,1),260,2,(1,.86,.72)); kamera((-3.0,-8.4,1.35),(-.02,-1.0,1.72),46)
    cek(C+'yol.png',*((270,480,24) if H else (720,1280,40)))
