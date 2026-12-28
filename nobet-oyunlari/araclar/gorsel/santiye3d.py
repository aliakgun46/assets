from vaka3d import *
import bmesh
SARI=(.80,.50,.02); TURUNCU=(.85,.20,.02)
def toprak(ad='toprak',a=(.10,.058,.032),b=(.27,.17,.10)): m=islem_doku(ad,a,b,.95,14,1.); m.node_tree.nodes['Bump'].inputs['Distance'].default_value=.05; return m
def baret(k,renk=SARI):
    c=ek(k,'eye.L____head').copy(); c[0]=0; c+=np.array([0,.62,-.72]); n=lambda a:nokta(k,'head',c+np.array(a)); V=[];F=[];N,Mm=56,14
    for i in range(Mm+1):
        f=math.pi/2*i/Mm
        for j in range(N):
            t=2*math.pi*j/N; r=1+.05*(abs(math.cos(t))<.13)*math.sin(2*f)
            V.append(n((.98*math.sin(f)*math.cos(t)*r,1.02*math.cos(f)*r,1.24*math.sin(f)*math.sin(t)*r)))
    for i in range(Mm):
        for j in range(N): F.append((i*N+j,i*N+(j+1)%N,(i+1)*N+(j+1)%N,(i+1)*N+j))
    b=len(V)
    for j in range(N): t=2*math.pi*j/N; o=.10+.42*max(0,math.sin(t))**1.5; V.append(n(((.98+o*.5)*math.cos(t),-.05-.10*max(0,math.sin(t)),(1.24+o)*math.sin(t))))
    for j in range(N): F.append((Mm*N+j,Mm*N+(j+1)%N,b+(j+1)%N,b+j))
    me=bpy.data.meshes.new('baret'); me.from_pydata(V,[],F); o=bpy.data.objects.new('baret',me); bpy.context.collection.objects.link(o); m=sade('baret%d'%(hash(renk)%997),renk,.28); m.node_tree.nodes['Principled BSDF'].inputs['Coat Weight'].default_value=.6; me.materials.append(m); [setattr(p,'use_smooth',True) for p in me.polygons]; s=o.modifiers.new('k','SOLIDIFY'); s.thickness=.004; return [o]
def yelek(k,renk=TURUNCU):
    g=next(c for c in k.children if 'casualsuit' in c.name); o=g.copy(); o.data=g.data.copy(); bpy.context.collection.objects.link(o); y=list(g['dinlenme']); x=list(g['dinx']); R=json.loads(k['R']); al=R['pelvis.L____head'][1]+.35; us=R['neck01____head'][1]+.2; om=abs(R['upperarm01.L____head'][0])-.12
    o.data.materials.clear(); o.data.materials.append(sade('yelek%d'%(hash(renk)%997),renk,.75,kabar=.4,kabar_olcek=500,kirisik=.35)); o.data.materials.append(sade('reflektor',(.72,.74,.74),.25,metal=.4))
    bm=bmesh.new(); bm.from_mesh(o.data); bm.verts.ensure_lookup_table(); bm.normal_update()
    sil=[f for f in bm.faces if any(y[v.index]<al or y[v.index]>us or abs(x[v.index])>om for v in f.verts)]
    for f in bm.faces:
        c=sum(y[v.index] for v in f.verts)/len(f.verts); cx=abs(sum(x[v.index] for v in f.verts)/len(f.verts)); f.material_index=1 if al+.55<c<al+1.05 or al+1.7<c<al+2.15 or (c>al+2.15 and .62<cx<1.0) else 0
    for v in bm.verts: v.co+=v.normal*.013
    bmesh.ops.delete(bm,geom=sil,context='FACES'); bm.to_mesh(o.data); bm.free(); return [o]
def isci(cilt='young_caucasian_male',gom=(.16,.20,.27),pan=(.13,.16,.22),poz={},goz=1,sac='short01',yel=TURUNCU,bar=SARI,**k):
    kk=kisi(cilt,[g('male_casualsuit03',carp=gom,alt=pan)],poz,goz,sac=sac,sacrenk=k.pop('sacrenk',KOYU),ayak='shoes06',**k); kk['yel']=json.dumps(yel); kk['bar']=json.dumps(bar); return kk
def giydir(k): 
    if json.loads(k['yel']): yelek(k,tuple(json.loads(k['yel'])))
    if json.loads(k['bar']): baret(k,tuple(json.loads(k['bar'])))
AYAKTA={'el.L':'sark','el.R':'sark','upperarm01.L':[('z',-36),('x',-4)],'upperarm01.R':[('z',36),('x',-4)],'lowerarm01.L':[('x',-14)],'lowerarm01.R':[('x',-14)],'upperleg01.L':(-4,0,3),'upperleg01.R':(4,0,-3),'lowerleg01.L':(5,0,0)}
def dik(k,x,y,don,z=0): k.rotation_euler=(0,0,math.radians(don)); k.location=(x,y,0); oturt(k,z,.01); giydir(k)
def bas(k,x,y,don,z=0,**a): yatir(k,(x,y),don,z,**a); giydir(k)
def serit(P,z=.95):
    K=sade('serit_k',(.75,.03,.03),.5); B=sade('serit_b',(.85,.85,.82),.5); D=sade('duba',(.85,.14,.02),.5)
    for x,y in P: silindir(.035,1.0,(x,y,z-.45),D,n=20); silindir(.17,.05,(x,y,z-.93),sade('taban',(.03,.03,.03),.8))
    for (x,y),(u,w) in zip(P,P[1:]):
        L=math.hypot(u-x,w-y); n=max(4,int(L/.18)); a=math.degrees(math.atan2(w-y,u-x))
        for i in range(n): t=(i+.5)/n; kutu((L/n*1.02,.003,.075),(x+(u-x)*t,y+(w-y)*t,z-.05*math.sin(math.pi*t)),K if i%2 else B,don=(0,0,a),pah=0)
def ekskavator(x,y,don):
    S=sade('makine',SARI,.35); S.node_tree.nodes['Principled BSDF'].inputs['Coat Weight'].default_value=.5; K=sade('siyah',(.025,.025,.027),.6); C_=sade('cam',(.02,.03,.035),.05); G=mat('celik',renk=(.4,.4,.42),puruz=.35,metal=1); E=bpy.data.objects.new('eks',None); bpy.context.collection.objects.link(E); once=set(bpy.data.objects)
    for s in(-1,1): kutu((.5,3.2,.75),(s*1.0,0,.38),K,pah=.3); kutu((.52,2.4,.25),(s*1.0,0,.40),S,pah=.05)
    kutu((2.3,2.6,.95),(0,.35,1.35),S,pah=.12); kutu((.95,1.35,1.5),(-.62,-.55,2.05),K,pah=.08); kutu((.97,1.1,.95),(-.62,-.60,2.20),C_,pah=.06); kutu((.8,1.38,1.0),(-.62,-.55,2.22),C_,pah=.05)
    a=[(.35,-.9,1.5),(.35,-2.6,3.1),(.35,-3.9,2.6),(.35,-4.3,1.2)]
    for p,q,w in zip(a,a[1:],(.17,.15,.12)):
        o=arasi(p,q,w,S,n=4) if False else arasi(p,q,w,S)
    arasi((.35,-1.0,1.9),(.35,-2.3,2.75),.05,G); arasi((.35,-2.5,3.35),(.35,-3.8,2.85),.045,G); kutu((.8,.65,.6),(.35,-4.35,.85),K,don=(25,0,0),pah=.12)
    for i in range(5): kutu((.07,.22,.07),(.35-.3+i*.15,-4.62,.52),G,don=(35,0,0),pah=.01)
    for o in bpy.data.objects:
        if o not in once and o is not E and not o.parent: o.parent=E
    E.location=(x,y,0); E.rotation_euler=(0,0,math.radians(don)); bpy.context.view_layer.update()
DER=2.1
def kazi_zemin(goc):
    from mathutils import noise
    X=np.unique(np.concatenate([np.linspace(-7,-1.6,36),np.linspace(-1.6,1.2,86),np.linspace(1.2,7,38)])); Y=np.linspace(-4.5,12,230); V=[];F=[]
    for x in X:
        for y in Y:
            n1=noise.noise((x*.9,y*.9,0)); n2=noise.noise((x*4,y*4,3)); n3=noise.noise((x*13,y*13,5)); w=.56+.05*noise.noise((y*2.2,1.7*(1 if x>0 else -1),0)); z=.05*n1+.02*n2+.012*n3
            d=max(abs(x)-w,-1.15-y); 
            if d<0: z=max(-DER+.05*n2+.02*n3,-DER)*min(1,(-d)/.07)+z*(1-min(1,(-d)/.07))
            if goc:
                s=math.exp(-((y-.55)/1.0)**4)
                # sol duvar kaymış, toprak işçinin beline kadar dolmuş
                yuz=-1.13+.10*n2+.05*n3; e=(x+1.5)/1.0; kay=max(yuz,-.02-1.15*min(1,max(0,e))+.12*n2+.05*n3)
                if x<w-.03 and x>-1.55: z=z*(1-s)+(max(z,kay) if x>-.56 else min(z,kay))*s
            if 1.55<x<3.6 and y>-1.8: q=1-((x-2.55)/1.0)**2; z=max(z,max(0,q)*.85*(1+.35*n1)*min(1,(y+1.8)/.9)+.09*n2+.05*n3)
            V.append((x,y,z))
    m=len(Y); F=[(i*m+j,(i+1)*m+j,(i+1)*m+j+1,i*m+j+1) for i in range(len(X)-1) for j in range(m-1)]; me=bpy.data.meshes.new('kazi'); me.from_pydata(V,[],F); o=bpy.data.objects.new('kazi',me); bpy.context.collection.objects.link(o); me.materials.append(toprak()); [setattr(p,'use_smooth',True) for p in me.polygons]
    random.seed(8); T=toprak('kesek',(.09,.05,.03),(.22,.14,.085))
    for i in range(130):
        x=random.choice([random.uniform(-1.9,-.7),random.uniform(.75,1.6),random.uniform(-.5,.45)]); y=random.uniform(-.4,1.6) if abs(x)<.6 else random.uniform(-2.2,6); r=random.uniform(.02,.075); z=(-1.13 if goc else -DER+.02) if abs(x)<.6 else .02
        q=kure(r,(x,y,z),T,(1,random.uniform(.6,1),random.uniform(.5,.9))); q.rotation_euler=(random.random()*3,random.random()*3,0)
def kazi_gocmesi(f):
    kazi_zemin(f!='cikti')
    if f=='cikti': k=isci(poz={**OTUR,'spine05':(12,0,0),'head':(8,-10,0),'upperleg01.L':[('x',-100)],'upperleg01.R':[('x',-106)],'lowerleg01.L':[('x',70)],'lowerleg01.R':[('x',84)]},ciltcarp=(.92,.86,.80),leke=((.55,.42,.32),.35)); dik(k,-2.15,-.45,24,z=.03); bpy.context.view_layer.update(); p=(nokta(k,'pelvis.L',ek(k,'pelvis.L____head'))+nokta(k,'pelvis.R',ek(k,'pelvis.R____head')))/2; h=max(.12,p.z-.13); print('KALCA',p); [kutu((.75,.42,h/4-.006),(p.x,p.y+.05,h/8+i*h/4),mat('istif',renk=(.36,.22,.11),puruz=.8),don=(0,0,24+(i%2)*5-2),pah=.008) for i in range(4)]
    else: k=isci(poz={**AYAKTA,'el.L':'sark','upperarm01.L':[('z',-20),('x',-30)],'upperarm01.R':[('z',22),('x',-26)],'lowerarm01.L':[('x',-52),('y',-18)],'lowerarm01.R':[('x',-46),('y',22)],'head':(-20,-6,0),'neck01':(-8,0,0)},ciltcarp=(.92,.84,.78),leke=((.5,.38,.28),.45),bar=SARI); dik(k,.03,.62,0,z=-DER+.02)
    ekskavator(3.1,7.6,-42 if f=='kotu' else -8)
    if f=='kotu':
        a=isci('middleage_caucasian_male',gom=(.35,.12,.08),poz={**AYAKTA,'spine05':(24,0,0),'spine03':(10,0,0),'upperarm01.R':[('z',20),('x',-46)],'head':(10,0,0)},bar=(.75,.76,.76),goz=.8); dik(a,-1.0,2.3,60)
        b=isci('young_caucasian_male2',gom=(.10,.22,.16),poz={**AYAKTA,'spine05':(16,0,0),'upperarm01.L':[('z',-30),('x',-52)],'head':(14,0,0)},goz=.8); dik(b,.92,1.9,-62)
    else: serit([(-2.0,-.6),(-2.05,2.2),(-2.1,5.2)] if f!='cikti' else [(-2.0,1.4),(-2.05,3.2),(-2.1,5.2)]); serit([(1.35,5.6),(-2.1,5.2)])
    if f in('destek','cikti'):
        W=mat('kalas',P+'brown_planks_04/brown_planks_04_diff_2k.jpg' if os.path.exists(P+'brown_planks_04/brown_planks_04_diff_2k.jpg') else P+'Wood027_2K-JPG/Wood027_2K_Color.jpg',puruz=.8,carp=(.9,.75,.55)); C_=mat('celik',renk=(.55,.56,.58),puruz=.35,metal=1)
        for y in((1.55,2.65,3.75) if f=='destek' else(-.2,.9,2.0,3.1)):
            for s in(-1,1): kutu((.05,1.0,1.95),(s*.50,y,-1.0),W,pah=.006); kutu((.07,.12,2.15),(s*.455,y,-.95),W,pah=.01)
            for z in(-.45,-1.35): arasi((-.43,y,z),(.43,y,z),.035,C_)
        al=mat('alu',renk=(.75,.76,.78),puruz=.3,metal=1); y0=2.35
        for s in(-1,1): arasi((.22+s*.2,y0-.45,.95),(.22+s*.2,y0+.15,-DER),.024,al)
        for i in range(11): t=i/10.5; arasi((.02,y0-.45+.6*t,.85-2.85*t),(.42,y0-.45+.6*t,.85-2.85*t),.015,al)
    if f=='destek':
        for x,y,d,c in((-1.15,1.15,75,'middleage_caucasian_male'),(1.05,1.0,-80,'young_caucasian_male2')): a=isci(c,gom=(.09,.09,.10),pan=(.09,.09,.10),yel=(.70,.62,.03),bar=(.75,.03,.02),poz={**AYAKTA,'spine05':(26,0,0),'upperarm01.L':[('z',-22),('x',-50)],'upperarm01.R':[('z',22),('x',-50)],'head':(12,0,0)},goz=.8); dik(a,x,y,d)
    dunya('sunrise.exr',.85,200); gunes((48,0,-28),3.6,(1,.95,.87),4); kamera((.10,-2.55,2.75),(-.02,1.15,-.60),29) if f!='cikti' else kamera((-1.90,-4.1,2.9),(-1.80,.55,-.05),34)
    k['yer']=json.dumps(dict(kanal=[0,2.3,-1.2],kenar=[-1.0,2.3,.85],makine=[.6,4.1,1.15])); return k,{}
def delikli(w,h,kal,mt,boy=9):
    for x,y,a,b in((-(boy+w)/4-0,0,(boy-w)/2,boy),((boy+w)/4,0,(boy-w)/2,boy),(0,(boy+h)/4,w,(boy-h)/2),(0,-(boy+h)/4,w,(boy-h)/2)): kutu((a,b,kal),(x,y,-kal/2),mt,pah=0)
def kapali_alan_gaz(f):
    B=islem_doku('beton',(.26,.255,.24),(.42,.41,.385),.85,45,.35); W,H,D=1.25,1.65,2.5; delikli(W,H,.25,B); SU=islem_doku('icbeton',(.12,.13,.13),(.25,.26,.25),.7,20,.3)
    kutu((6,6,.1),(0,0,-D-.05),SU,pah=0)
    for x,y,a,b in((-2.6,0,.1,6),(2.6,0,.1,6),(0,2.8,6,.1),(0,-2.8,6,.1)): kutu((a,b,D-.3),(x,y,-D/2-.15),SU,pah=0)
    birikinti((.25,-.5),(.45,.3),(.02,.05,.10),4,z=-D+.004); silindir(.14,.26,(-.45,.55,-D+.13),sade('kova',(.55,.56,.58),.3,metal=1)); silindir(.12,.004,(-.45,.55,-D+.262),sade('astar',(.02,.05,.10),.12))
    C_=sade('cerceve',(.62,.38,.02),.5,metal=.3)
    for a,b,c,d in((0,H/2+.03,W+.12,.06),(0,-H/2-.03,W+.12,.06),(-W/2-.03,0,.06,H),(W/2+.03,0,.06,H)): kutu((c,d,.03),(a,b,.012),C_,pah=.004)
    kutu((W+.1,H+.1,.04),(1.38,.25,.03),mat('kapak',renk=(.35,.36,.38),puruz=.45,metal=.8,kabar=.6,kabar_olcek=60),don=(0,0,12),pah=.01)
    al=mat('alu',renk=(.75,.76,.78),puruz=.3,metal=1)
    for s in(-1,1): arasi((-.42,.62+s*.17,.35),(-.34,.62+s*.17,-D),.022,al)
    for i in range(10): t=(i+1)/10.5; arasi((-.42+.08*t,.45,.35-2.85*t),(-.42+.08*t,.79,.35-2.85*t),.014,al)
    if f in('kotu','dur'):
        k=isci('middleage_caucasian_male',gom=(.30,.34,.38),pan=(.18,.18,.17),poz=YAT,goz=0,ciltcarp=(.90,.86,.90)); bas(k,.12,.10,-8,-D); kemer=(.12,.42,-D+.26); hortum([kemer,(.2,.55,-1.6),(.35,.80,-.25),(.5,.95,.02),(.85,1.25,.015)],.009,sade('halat',(.75,.10,.03),.7))
    else:
        k=isci('middleage_caucasian_male',gom=(.30,.34,.38),pan=(.18,.18,.17),poz=YAT,goz=0 if f=='cikti' else 1,ciltcarp=(.92,.88,.90) if f=='cikti' else (1,.95,.92),bar=None); ortu(.8,2.1,(-1.13,-.15),sade('batt',(.45,.08,.06),.95,kabar=.8,kabar_olcek=500),z=.008,kirisik=.006); bas(k,-1.13,-.2,3,.01)
    if f=='kotu': a=isci('young_caucasian_male2',gom=(.12,.2,.14),poz={**AYAKTA,'spine05':(30,0,0),'spine03':(10,0,0),'upperleg01.L':[('x',-38)],'lowerleg01.L':[('x',52)],'upperarm01.L':[('z',-22),('x',-55)],'upperarm01.R':[('z',22),('x',-48)],'head':(16,0,0)},goz=.8); dik(a,-1.02,.72,88)
    else: serit([(-1.75,1.55),(0,1.62),(1.75,1.5)])
    dunya('courtyard.exr',.9,80); gunes((24,0,-35),2.6,(1,.96,.9),4); alan((0,-.4,-.35),(0,.1,-D),26,.7,(.9,.95,1)); c=kamera((.0,-2.0,3.45) if f in('kotu','dur') else (-.92,-2.0,3.45),(-.05,.10,-.75) if f in('kotu','dur') else (-.95,-.10,-.1),33 if f in('kotu','dur') else 34)
    k['yer']=json.dumps(dict(aciklik=[-.25,.75,-.1],fan=[.47,-.12,.1]))
    def fan():
        o=[]; S=sade('fan',(.85,.30,.02),.4); K=sade('siyah',(.02,.02,.02),.5); once=set(bpy.data.objects); silindir(.21,.32,(.98,-.62,.24),S,don=(90,0,40)); halka(.2,.018,(1.08,-.74,.24),K,(90,0,40)); 
        for i in range(4): arasi((1.08-.13*math.cos(i*.8),-.74-.15*math.cos(i*.8),.24+.19*math.sin(i*.8)),(1.08+.13*math.cos(i*.8),-.74+.15*math.cos(i*.8),.24-.19*math.sin(i*.8)),.006,K)
        kutu((.34,.3,.04),(.98,-.62,.03),K); P_=[Vector((.86,-.5,.25)),Vector((.66,-.32,.30)),Vector((.47,-.12,.12)),Vector((.42,-.02,-.5)),Vector((.45,.05,-1.4)),Vector((.50,.12,-2.2))]; hortum(P_,.13,sade('hortum',(.80,.62,.05),.6))
        from mathutils.geometry import interpolate_bezier
        for a,b in zip(P_,P_[1:]):
            for i in range(9): c=a.lerp(b,i/9); q=halka(.132,.007,c,K); q.rotation_euler=(b-a).to_track_quat('Z','Y').to_euler()
        return [x for x in bpy.data.objects if x not in once]
    return k,dict(fan=fan)
def alevler(x,y,z,en,boy,guc=1.):
    """Hacimsel alev: gürültüyle bozulan dil biçimleri."""
    bpy.ops.mesh.primitive_cube_add(size=1,location=(x,y,z+boy/2)); o=bpy.context.object; o.scale=(en*1.5,en*1.0,boy); m=bpy.data.materials.new('alev'); m.use_nodes=True; t=m.node_tree; t.nodes.clear(); N=t.nodes.new; L=t.links.new
    out=N('ShaderNodeOutputMaterial'); co=N('ShaderNodeTexCoord'); sx=N('ShaderNodeSeparateXYZ'); L(co.outputs['Generated'],sx.inputs[0])
    mp=N('ShaderNodeMapping'); mp.inputs['Scale'].default_value=(5.5,4,2.1); L(co.outputs['Generated'],mp.inputs[0]); no=N('ShaderNodeTexNoise'); no.inputs['Scale'].default_value=1.; no.inputs['Detail'].default_value=5; no.inputs['Distortion'].default_value=1.4; L(mp.outputs[0],no.inputs[0])
    def M(op,a,b=None):
        q=N('ShaderNodeMath'); q.operation=op
        for i,v in enumerate((a,b)):
            if v is None: continue
            if isinstance(v,(int,float)): q.inputs[i].default_value=v
            else: L(v,q.inputs[i])
        return q.outputs[0]
    kay=M('MULTIPLY',M('SUBTRACT',no.outputs[0],.5),M('ADD',M('MULTIPLY',sx.outputs[2],1.1),.18)); dx=M('ADD',M('SUBTRACT',sx.outputs[0],.5),kay); dy=M('SUBTRACT',sx.outputs[1],.5); r=M('SQRT',M('ADD',M('MULTIPLY',dx,dx),M('MULTIPLY',dy,dy)))
    h=M('ADD',sx.outputs[2],M('MULTIPLY',M('SUBTRACT',no.outputs[0],.5),.9)); yar=M('MULTIPLY',M('SUBTRACT',.95,h),.40); d=M('SUBTRACT',yar,r); d=M('MULTIPLY',M('MAXIMUM',d,0),9.); d=M('MINIMUM',d,1.); d=M('MULTIPLY',d,M('MINIMUM',M('MULTIPLY',sx.outputs[2],14.),1.))
    rp=N('ShaderNodeValToRGB'); e=rp.color_ramp.elements; e[0].position=.0; e[0].color=(.50,.02,.0,1); e[1].position=1; e[1].color=(1,.50,.10,1); q=e.new(.35); q.color=(1,.20,.015,1); L(d,rp.inputs[0])
    em=N('ShaderNodeEmission'); L(rp.outputs[0],em.inputs['Color']); L(M('MULTIPLY',M('POWER',d,1.6),15.*guc),em.inputs['Strength']); L(em.outputs[0],out.inputs['Volume']); o.data.materials.append(m); return o
def duman(yer,olcu_,yog):
    bpy.ops.mesh.primitive_cube_add(size=1,location=yer); o=bpy.context.object; o.scale=olcu_; m=bpy.data.materials.new('duman'); m.use_nodes=True; t=m.node_tree; t.nodes.clear(); N=t.nodes.new; L=t.links.new; out=N('ShaderNodeOutputMaterial'); v=N('ShaderNodeVolumePrincipled'); v.inputs['Color'].default_value=(.10,.10,.105,1); co=N('ShaderNodeTexCoord'); no=N('ShaderNodeTexNoise'); no.inputs['Scale'].default_value=1.5; no.inputs['Detail'].default_value=4; L(co.outputs['Object'],no.inputs[0]); sx=N('ShaderNodeSeparateXYZ'); L(co.outputs['Generated'],sx.inputs[0])
    a=N('ShaderNodeMath'); a.operation='SUBTRACT'; L(no.outputs[0],a.inputs[0]); a.inputs[1].default_value=.36; b=N('ShaderNodeMath'); b.operation='MULTIPLY'; b.use_clamp=False; L(a.outputs[0],b.inputs[0]); L(sx.outputs[2],b.inputs[1]); c=N('ShaderNodeMath'); c.operation='MULTIPLY'; L(b.outputs[0],c.inputs[0]); c.inputs[1].default_value=yog*8; d=N('ShaderNodeMath'); d.operation='MAXIMUM'; L(c.outputs[0],d.inputs[0]); d.inputs[1].default_value=0; L(d.outputs[0],v.inputs['Density']); L(v.outputs[0],out.inputs['Volume']); o.data.materials.append(m)
def kaynak_yangini(f):
    B=islem_doku('beton',(.27,.262,.245),(.43,.415,.39),.85,30,.3); T_=islem_doku('tavan',(.30,.295,.28),(.42,.41,.39),.9,12,.2)
    kutu((9,11,.2),(0,1.5,-.1),B,pah=0); kutu((9,11,.25),(0,1.5,3.12),T_,pah=0); TG=mat('tugla',renk=(.42,.15,.07),puruz=.9)
    for x,y in((-2.0,1.6),(2.1,1.6),(-2.0,5.2),(2.1,5.2)): kutu((.42,.42,3.1),(x,y,1.5),T_,pah=.01)
    random.seed(3)
    for r in range(15):
        for i in range(12): kutu((.285,.18,.185),(-3.3+i*.3+(r%2)*.15,6.4,.1+r*.2),mat('tugla%d'%(i%3),renk=[(.42,.15,.07),(.48,.19,.09),(.36,.12,.06)][i%3],puruz=.9),pah=.004)
    # merdiven sağda: iniş boşluğu ve yeşil çıkış levhası
    for i in range(7): kutu((1.2,.28,.17),(3.05,3.0+i*.28,.08+i*.17),T_,pah=.004)
    lv=sade('cikis',(.0,.30,.10),.4); lv.node_tree.nodes['Principled BSDF'].inputs['Emission Color'].default_value=(0,.5,.15,1); lv.node_tree.nodes['Principled BSDF'].inputs['Emission Strength'].default_value=1.2; kutu((.5,.03,.24),(.62,1.42,2.45),lv,pah=.01); 
    w=sade('beyaz',(.9,.9,.88),.5); arasi((0.49,1.40,2.45),(0.72,1.40,2.45),.016,w); arasi((0.72,1.40,2.45),(0.65,1.40,2.51),.016,w); arasi((0.72,1.40,2.45),(0.65,1.40,2.39),.016,w); arasi((0.62,1.42,2.57),(0.62,1.42,3.0),.008,w)
    KP=sade('kopuk',(.62,.70,.74),.85,kabar=.7,kabar_olcek=180); YK=islem_doku('yanik',(.008,.008,.008),(.06,.05,.045),.95,18,1.)
    random.seed(5); yan=(f=='sondu')
    for i in range(9): kutu((1.15,.62,.07),(-.62+random.uniform(-.05,.05),1.05+random.uniform(-.05,.05),.05+i*.075),YK if (yan and i>2) else KP,don=(0,0,random.uniform(-5,5)),pah=.008)
    for i in range(4): kutu((1.15,.07,.62),(-1.65+i*.05,2.35+i*.09,.34),KP,don=(14,0,30),pah=.008)
    kutu((.34,.52,.42),(.62,.35,.24),sade('kaynakm',(.75,.10,.02),.4),pah=.04); kutu((.30,.02,.18),(.62,.085,.32),sade('siyah',(.02,.02,.02),.5),pah=.01); hortum([(.55,.1,.15),(.3,-.25,.02),(-.1,-.05,.02),(-.05,.45,.02),(.15,.62,.02)],.013,sade('kablo',(.02,.02,.02),.6)); arasi((.15,.62,.03),(.02,.72,.05),.012,sade('pens',(.6,.25,.02),.5))
    for x in(1.75,1.98): silindir(.115,1.25,(x,1.15,.64),sade('gaz%d'%int(x*10),(.03,.12,.32) if x<1.8 else (.45,.06,.04),.35),pah=.05); silindir(.03,.12,(x,1.15,1.32),mat('pirinc',renk=(.6,.45,.15),puruz=.3,metal=1))
    if f!='sondu':
        for x,y,b,h in((-.75,1.02,.95,1.35),(-.40,1.10,.75,1.05),(-1.0,1.10,.6,.85)): alevler(x,y,.62,b,h)
        alan((-.62,.75,1.25),(0,-1,.6),150,.7,(1,.42,.10)); duman((-.2,1.6,2.25),(7,7.5,1.5),1.5)
    else:
        duman((-.4,1.6,2.3),(5,6,1.4),.35); TZ=sade('toz',(.72,.72,.66),.95)
        random.seed(9)
        for i in range(520): t=random.random()<.6; q=kure(random.uniform(.004,.016) if not t else random.uniform(.012,.05),(-.62+random.gauss(0,.25 if t else .6),1.0+random.gauss(0,.16 if t else .55),.685 if t else .004),TZ,(1.3,1.2,.45))
    if f=='kotu': k=isci('young_caucasian_male2',gom=(.17,.17,.18),pan=(.12,.14,.18),poz={**AYAKTA,'spine05':(-6,0,0),'upperarm01.L':[('z',-26),('x',-42)],'upperarm01.R':[('z',28),('x',-50)],'lowerarm01.L':[('x',-62),('y',-15)],'lowerarm01.R':[('x',-70),('y',20)],'head':(2,-14,0)},yel=None,bar=(.75,.76,.76)); dik(k,.62,1.75,-30)
    else: k=isci('young_caucasian_male',poz=AYAKTA); dik(k,40,40,0)
    alan((0,-3.2,2.9),(0,1,1),170,2.5,(.90,.95,1)); alan((3.4,2.5,2.2),(0,2,1),150,1.6,(.95,.97,1)); dunya('courtyard.exr',.9,30); kamera((-.12,-3.5,1.62),(-.22,1.2,1.12),29.5)
    if f!='kotu': k['yok']=1
    k['yer']=json.dumps(dict(yangin=[-.65,1.0,1.0],cikis=[.75,1.5,2.35])); return k,{}
SK=dict(kazi_gocmesi=['kotu','uzak','destek','cikti'],kapali_alan_gaz=['kotu','dur','cikti','iyi'],kaynak_yangini=['kotu','bos','sondu'])
def sb(k):
    r={a:alan2(k,[Vector(p)],80,80) for a,p in json.loads(k['yer']).items()}
    r['isci']=alan2(k,[nokta(k,b,ek(k,b+'____head')) for b in('head','spine03')],90,110) if 'yok' not in k else [195,175,290,340]; return r
def yol(H):
    temizle(); zemin('forrest_ground_03_2k_jpg',3,boy=90,z=-.02); t=toprak(); a=yer(t,10,konum=(.3,-5)); a.scale=(.62,3.4,1)
    B=islem_doku('beton',(.27,.262,.245),(.43,.415,.39),.85,6,.3); 
    for kat in range(6):
        w=5.2; kutu((2*w,9,.22),(1.6,19,kat*2.9+(.11 if kat else .05)),B,pah=.01)
        if kat<5:
            for i in range(5):
                for y in(14.9,19,23): kutu((.4,.4,2.9),(1.6-w+.3+i*2.45,y,kat*2.9+1.45),B,pah=.01)
    TG=mat('tugla0',renk=(.42,.15,.07),puruz=.9); random.seed(1)
    for kat,i in((0,0),(0,2),(1,1),(1,3),(2,0)): kutu((2.0,.16,2.6),(1.6-w+1.52+i*2.45,14.95,kat*2.9+1.5),TG,pah=.005)
    D=sade('demir',(.16,.07,.04),.8)
    for i in range(5):
        for dx in(-.12,.12): arasi((1.6-w+.3+i*2.45+dx,14.9,14.6),(1.6-w+.3+i*2.45+dx*1.2,14.9,15.6),.018,D)
    IS=mat('iskele',renk=(.45,.47,.5),puruz=.4,metal=1); KL=sade('kalas',(.38,.24,.12),.85)
    for x in range(6):
        for y in(13.4,14.4): arasi((-3.4+x*2,y,0),(-3.4+x*2,y,9.4),.035,IS)
    for z in(2.9,5.8,8.7):
        kutu((10.2,.95,.06),(1.6,13.9,z-.1),KL); 
        for d in(.5,1.0): arasi((-3.5,13.4,z+d),(6.7,13.4,z+d),.028,IS)
    S=sade('vinc',SARI,.4); vx,vy=-5.4,20
    for sx in(-.8,.8):
        for sy in(-.8,.8): arasi((vx+sx,vy+sy,0),(vx+sx,vy+sy,24),.09,S)
    for i in range(16):
        z=i*1.5
        for (a_,b_),(c_,d_) in(((-.8,-.8),(.8,-.8)),((.8,-.8),(-.8,-.8)),((-.8,-.8),(-.8,.8)),((.8,.8),(.8,-.8))): arasi((vx+a_,vy+b_,z),(vx+c_,vy+d_,z+1.5),.045,S)
    kutu((1.9,1.9,1.9),(vx+.4,vy-.6,24.6),S,pah=.1); tepe=(vx,vy,29.5); arasi((vx,vy,24),tepe,.16,S)
    for u,v_,z in((0,-.5,25.4),(0,.5,25.4),(0,0,26.6)): arasi((vx-7,vy+v_,z),(vx+24,vy+v_,z),.07,S)
    for i in range(20): x=vx-6+i*1.5; arasi((x,vy-.5,25.4),(x+.75,vy,26.6),.04,S); arasi((x+.75,vy,26.6),(x+1.5,vy-.5,25.4),.04,S)
    arasi(tepe,(vx+15,vy,26.6),.04,S); arasi(tepe,(vx-6,vy,26.6),.04,S); kutu((2.4,1.4,1.6),(vx-5.8,vy,24.7),B,pah=.05); arasi((vx+11,vy,25.3),(vx+11,vy,19.2),.03,D); kutu((2.6,1.1,.12),(vx+11,vy,18.4),KL)
    for s_ in(-1,1): arasi((vx+11,vy,19.2),(vx+11+s_*1.2,vy,18.5),.02,D)
    ekskavator(3.6,6.0,-35)
    CT=mat('cit',renk=(.32,.36,.40),puruz=.5,metal=.6)
    for i in range(7):
        for s_,x in((-1,-2.7),(1,5.6)): kutu((.05,2.3,1.9),(x+(0 if s_<0 else i*.05),-3.2+i*2.4,.95),CT if i%2 else sade('cit2',SARI,.5),pah=.01)
    a=isci('middleage_caucasian_male',gom=(.16,.2,.27),poz=AYAKTA,bar=(.75,.76,.76)); dik(a,-1.35,1.2,12)
    b=isci('young_caucasian_male2',gom=(.10,.22,.16),poz={**AYAKTA,'upperarm01.R':[('z',30),('x',-62)],'head':(-6,20,0)}); dik(b,-.45,2.0,-24)
    dunya('sunset.exr',.8,60); gunes((58,0,-55),3.4,(1,.86,.70),3); kamera((.5,-6.6,1.7),(.25,6,4.6),31); cek(os.environ['CIKTI']+'yol.png',*((270,480,24) if H else (720,1280,40)))
if __name__=='__main__' and sys.argv[1]=='yol': yol('-h' in sys.argv)
elif __name__=='__main__': calistir(globals(),SK,sb)
