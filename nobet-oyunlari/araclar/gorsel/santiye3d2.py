"""Şantiye Nöbeti'nin ikinci bölüm sahneleri: iskele, vinç, elektrik, kalıp, çatı, iş makinesi, sıcak."""
from santiye3d import *
KZ=(.75,.03,.02); BY=(.75,.76,.76)
EGIL={**AYAKTA,'spine05':(28,0,0),'spine03':(12,0,0),'upperarm01.L':[('z',-22),('x',-52)],'upperarm01.R':[('z',22),('x',-48)],'head':(14,0,0)}
def ekip(x,y,don,z=0,poz=EGIL,cilt='middleage_caucasian_male'):  # kırmızı baretli kurtarma ekibi
    a=isci(cilt,gom=(.09,.09,.10),pan=(.09,.09,.10),yel=(.70,.62,.03),bar=KZ,poz=poz,goz=.8); dik(a,x,y,don,z=z); return a
def usta(x,y,don,z=0,poz=EGIL,cilt='young_caucasian_male2',gom=(.10,.22,.16),bar=SARI):
    a=isci(cilt,gom=gom,poz=poz,goz=.85,bar=bar); dik(a,x,y,don,z=z); return a
def celik(): return mat('celik',renk=(.55,.56,.58),puruz=.4,metal=1)
def ahsap(ad='kalas',c=(.9,.72,.5)):
    y=P+'brown_planks_04/brown_planks_04_diff_2k.jpg'; return mat(ad,y if os.path.exists(y) else None,renk=(.45,.29,.15),puruz=.8,carp=c if os.path.exists(y) else None)
def tugla_duvar(x0,x1,y,h,tohum=3,bos=()):
    random.seed(tohum); M_=[mat('tugla%d'%i,renk=c,puruz=.9) for i,c in enumerate([(.42,.15,.07),(.48,.19,.09),(.36,.12,.06)])]; V=[[],[],[]]; F=[[],[],[]]
    r=0
    while r*.2<h:
        x=x0+(r%2)*.15-.15
        while x<x1:
            z=r*.2
            if not any(a<x+.14<b and c<z+.1<d for a,b,c,d in bos):
                i=random.randrange(3); n=len(V[i]); p=random.uniform(-.006,.006); X=(x,x+.288); Y=(y+p,y+p+.18); Z=(z,z+.188); V[i]+=[(a,b,c) for a in X for b in Y for c in Z]; F[i]+=[tuple(n+q for q in f) for f in((0,1,3,2),(4,6,7,5),(0,4,5,1),(2,3,7,6),(1,5,7,3),(0,2,6,4))]
            x+=.3
        r+=1
    for i in range(3): me=bpy.data.meshes.new('t'); me.from_pydata(V[i],[],F[i]); me.update(); o=bpy.data.objects.new('t',me); bpy.context.collection.objects.link(o); me.materials.append(M_[i])
    kutu((x1-x0,.02,h),((x0+x1)/2,y+.06,h/2),mat('harc',renk=(.42,.40,.37),puruz=.95),pah=0) if not bos else None
def bagla(ad,yeni,konum=(0,0,0),don=(0,0,0)):
    e=bpy.data.objects.new(ad,None); bpy.context.collection.objects.link(e)
    for o in yeni:
        if not o.parent: o.parent=e
    e.location=konum; e.rotation_euler=[math.radians(a) for a in don]; bpy.context.view_layer.update(); return e
def yeniler(yap): once=set(bpy.data.objects); yap(); return [o for o in bpy.data.objects if o not in once]

def gok(y=45,z0=-6):
    """Uzakta bulutlu gökyüzü; yalnız kamera görür, ışığı değiştirmez."""
    bpy.ops.mesh.primitive_plane_add(size=120,location=(0,y,z0+50),rotation=(math.radians(90),0,0)); o=bpy.context.object; o.visible_diffuse=o.visible_shadow=o.visible_glossy=False
    m=bpy.data.materials.new('gok'); m.use_nodes=True; t=m.node_tree; t.nodes.clear(); N=t.nodes.new; L=t.links.new; co=N('ShaderNodeTexCoord'); sx=N('ShaderNodeSeparateXYZ'); L(co.outputs['Generated'],sx.inputs[0])
    g_=N('ShaderNodeValToRGB'); e=g_.color_ramp.elements; e[0].position=.05; e[0].color=(.62,.72,.80,1); e[1].position=.45; e[1].color=(.13,.30,.60,1); L(sx.outputs[1],g_.inputs[0])
    mp=N('ShaderNodeMapping'); mp.inputs['Scale'].default_value=(9,16,1); L(co.outputs['Generated'],mp.inputs[0]); n=N('ShaderNodeTexNoise'); n.inputs['Detail'].default_value=8; n.inputs['Scale'].default_value=1; L(mp.outputs[0],n.inputs[0]); b=N('ShaderNodeValToRGB'); b.color_ramp.elements[0].position=.50; b.color_ramp.elements[1].position=.72; L(n.outputs[0],b.inputs[0])
    x=N('ShaderNodeMix'); x.data_type='RGBA'; L(b.outputs[0],x.inputs[0]); L(g_.outputs[0],x.inputs[6]); x.inputs[7].default_value=(.85,.88,.90,1); em=N('ShaderNodeEmission'); L(x.outputs[2],em.inputs[0]); em.inputs[1].default_value=1.1; out=N('ShaderNodeOutputMaterial'); L(em.outputs[0],out.inputs[0]); o.data.materials.append(m)
def iskele_cokmesi(f):
    random.seed(4); Y=yer(toprak(),16); C_=celik(); K=ahsap(); tugla_duvar(-3.6,3.6,3.5,7,bos=((-1.0,.5,3.4,5.0),)); kutu((7.4,.5,.3),(0,3.65,3.05),islem_doku('hatil',(.30,.295,.28),(.42,.41,.39),.9,12,.2),pah=.01)
    kutu((7.4,.05,7),(0,4.1,3.5),sade('karanlik',(.03,.03,.03),.9),pah=0)
    # ayakta kalan ama eğilmiş bölüm
    def ayakta():
        for x in(-1.1,.5,2.1):
            for y in(0,.8): arasi((x,y,0),(x,y,5.6),.026,C_)
            for z in(1.0,1.9,2.9,3.9,4.9): arasi((x,0,z),(x,.8,z),.02,C_)
        for z in(1.9,2.9,3.9,4.9):
            for y in(0,.8): arasi((-1.2,y,z),(2.2,y,z),.02,C_)
        arasi((-1.1,0,0),(.5,0,1.9),.018,C_); arasi((.5,0,1.9),(2.1,0,3.9),.018,C_)
        for z in(1.95,3.95): kutu((1.7,.25,.045),(-.25,.2,z),K); kutu((1.6,.25,.045),(-.2,.5,z),K,don=(0,0,3))
        kutu((2.0,.25,.045),(1.2,.15,2.75),K,don=(0,32,8))
    bagla('ayakta',yeniler(ayakta),(0,2.35,0),(9,-7,0))
    # yığın
    for i in range(15): a=random.uniform(-50,50)+(90 if i%4==0 else 0); L=random.uniform(1.1,2.3); c=Vector((random.uniform(-.7,.8),random.uniform(1.15,2.1),random.uniform(.05,.5))); d=Vector((math.cos(math.radians(a)),math.sin(math.radians(a))*.55,random.uniform(-.16,.16)))*L/2; arasi(c-d,c+d,.024,C_)
    for i in range(7): kutu((random.uniform(1.2,2.0),.24,.045),(random.uniform(-.6,.7),random.uniform(1.2,2.0),random.uniform(.06,.55)),K,don=(random.uniform(-14,14),random.uniform(-14,14),random.uniform(-60,60)))
    for i in range(14): kutu((.19,.09,.06),(random.uniform(-1.3,1.3),random.uniform(-.7,1.2),.03),mat('tug',renk=(.42,.15,.07),puruz=.9),don=(0,0,random.uniform(0,180)))
    k=isci('middleage_caucasian_male',gom=(.18,.22,.30),poz=YAT,goz=.8 if f!='cikti' else 1,ciltcarp=(.94,.88,.84),leke=((.5,.38,.28),.3),bar=SARI if f!='cikti' else None); bas(k,.02,-.15,-4,.0)
    if f!='cikti':
        kutu((1.7,.24,.05),(.15,-.62,.25),K,don=(3,-6,14)); arasi((-.75,-.42,.10),(.95,-.72,.33),.025,C_); arasi((.55,-1.1,.03),(.35,.65,.30),.025,C_)
    if f=='kotu': usta(-.78,.35,75); 
    else: serit([(-1.25,-1.6),(-1.3,.9)]); serit([(1.35,-1.2),(1.4,1.0)])
    if f=='cikti': battaniye(-.32,.36,-.95,.02,sade('batt',(.45,.08,.06),.95,kabar=.8,kabar_olcek=500)); ekip(-.72,.25,80)
    dunya('courtyard.exr',.8,120); gunes((46,0,-35),3.4,(1,.95,.87),3); kamera((.0,-3.5,3.5),(.0,1.35,.85),29)
    k['yer']=json.dumps(dict(iskele=[0,2.4,2.6],yigin=[.05,1.5,.35])); return k,{}

def bina(y=10,kat=5,en=6.5):
    B=islem_doku('beton',(.30,.295,.28),(.44,.43,.41),.9,12,.2); T=mat('tuglab',renk=(.42,.15,.07),puruz=.9); IS=celik()
    for i in range(kat+1): kutu((en*2,6,.28),(0,y+3,i*3),B,pah=.01)
    for i in range(kat):
        for x in(-en+.3,-en/3,en/3,en-.3): kutu((.4,.4,2.8),(x,y+.3,i*3+1.5),B,pah=.01)
        if i<2: kutu((en*.62,.2,2.72),(-en*.66+ (i%2)*en*.66,y+.4,i*3+1.5),T,pah=0)
        if i>0:
            for z in(.5,1.0): arasi((-en,y+.05,i*3+.14+z),(en,y+.05,i*3+.14+z),.03,IS)
    for i in range(12): arasi((-en+.4+i*en/6,y+.4,kat*3),(-en+.4+i*en/6,y+.4,kat*3+.9),.018,mat('demir',renk=(.25,.12,.06),puruz=.7,metal=.7))
def vinc_yuk(f):
    yer(toprak(),40); bina(); S=sade('vinc',SARI,.4); H=mat('halat',renk=(.12,.12,.13),puruz=.5,metal=.8); SP=sade('sapan',(.55,.10,.45),.8)
    vx,vy=-1.9,17
    for sx in(-.8,.8):
        for sy in(-.8,.8): arasi((vx+sx,vy+sy,0),(vx+sx,vy+sy,19.4),.09,S)
    for i in range(13):
        z=i*1.5
        for (a_,b_),(c_,d_) in(((-.8,-.8),(.8,-.8)),((.8,-.8),(-.8,-.8))): arasi((vx+a_,vy+b_,z),(vx+c_,vy+d_,z+1.5),.05,S)
    kutu((1.9,1.9,1.8),(vx+1.6,vy-.6,18.6),S,pah=.1); kutu((1.5,.1,1.0),(vx+1.6,vy-1.58,18.8),sade('cam',(.03,.05,.07),.05),pah=.02)
    for y in(-.5,.5): arasi((vx-6,vy+y,20),(vx+16,vy+y,20),.08,S)
    arasi((vx-6,vy,21.3),(vx+16,vy,21.3),.08,S)
    for i in range(14): x=vx-6+i*1.5; arasi((x,vy-.5,20),(x+.75,vy,21.3),.05,S); arasi((x+.75,vy,21.3),(x+1.5,vy-.5,20),.05,S)
    yx,yy,yz=.25,2.4,{'kotu':4.7,'bos':4.3,'indi':.52}[f]
    def yuk():
        A=ahsap('palet'); G_=sade('gazbeton',(.80,.80,.76),.95,kabar=.4,kabar_olcek=200)
        for x in(-.55,0,.55): kutu((.10,1.0,.10),(x,0,-.45),A)
        for y in(-.42,-.14,.14,.42): kutu((1.25,.14,.025),(0,y,-.385),A)
        for i in range(4):
            for x in(-.31,.31):
                for y in(-.36,-.12,.12,.36): kutu((.60,.23,.19),(x,y,-.27+i*.2),G_,pah=.008)
        for y in(-.3,.3):
            for s in(-1,1): kutu((.02,.07,1.0),(s*.635,y,.0),SP,pah=0)
            kutu((1.27,.07,.02),(0,y,-.505),SP,pah=0)
    e=bagla('yuk',yeniler(yuk),(yx,yy,yz),(5,17,12) if f=='kotu' else (0,0,8)); bpy.context.view_layer.update()
    ust_=Vector((yx+(.12 if f=='kotu' else 0),yy,yz+1.75)); [arasi(e.matrix_world@Vector((s*.635,y,.5)),ust_,.018,SP) for s in(-1,1) for y in(-.3,.3)]
    kutu((.22,.16,.34),(ust_.x,yy,ust_.z+.25),S,pah=.04); halka(.09,.025,(ust_.x,yy,ust_.z+.02),mat('kanca',renk=(.4,.4,.42),puruz=.3,metal=1),(90,0,0)); arasi((ust_.x,yy,ust_.z+.4),(ust_.x-(1.6 if f=='kotu' else .1),yy+2,24),.016,H)
    if f=='kotu': 
        usta(-.55,1.7,20,poz={**AYAKTA,'head':(-22,10,0),'neck01':(-10,0,0),'upperarm01.R':[('z',20),('x',-95)],'lowerarm01.R':[('x',-55)]}); usta(.75,2.6,-25,poz={**AYAKTA,'head':(4,0,0)},cilt='middleage_caucasian_male',gom=(.35,.12,.08))
    else: serit([(-1.5,.9),(.1,.7),(1.7,.9)]); 
    if f!='kotu': a=isci('young_caucasian_male',gom=(.16,.20,.27),yel=(.70,.62,.03),bar=BY,poz={**AYAKTA,'upperarm01.L':[('z',-85)],'lowerarm01.L':[('x',-4)],'head':(-14 if f=='bos' else 4,0,0)} if f=='bos' else {**AYAKTA,'upperarm01.R':[('z',20),('x',-60)],'lowerarm01.R':[('x',-40)]},goz=1); dik(a,-.45,-1.2,170 if f=='bos' else 150)
    dunya('sunset.exr',.85,60); gunes((52,0,-50),3.2,(1,.90,.78),3); kamera((.1,-6.2,1.75),(.05,2.4,2.9 if f!='indi' else 2.3),29)
    k=bpy.data.objects['yuk']; k['yok']=1; k['yer']=json.dumps(dict(yuk=[yx,yy,yz],alt=[0,1.7,.7],vinc=[vx+1.6,vy-1,18.6])); return k,{}

def pano(x,y,don,acik):
    def yap():
        G_=sade('pano',(.72,.70,.62),.45); K=sade('siyah',(.02,.02,.02),.5); kutu((.62,.30,.85),(0,0,.80),G_,pah=.012); [kutu((.05,.05,.40),(s*.26,0,.19),K) for s in(-1,1)]
        if acik: kutu((.60,.02,.82),(-.58,-.24,.80),G_,don=(0,0,55),pah=.004); kutu((.54,.02,.76),(0,-.152,.80),sade('ic',(.20,.21,.22),.6),pah=0)
        y_=-.165
        for i in range(5): kutu((.055,.03,.10),(-.17+i*.085,y_,.97),K if acik else G_,pah=.004) if acik else None
        for i,c in enumerate(((.7,.02,.02),(.9,.65,.02),(.02,.45,.08))):
            m=sade('lamba%d'%i,c,.3)
            if not acik: b=m.node_tree.nodes['Principled BSDF']; b.inputs['Emission Color'].default_value=(*c,1); b.inputs['Emission Strength'].default_value=5
            silindir(.022,.03,(-.12+i*.12,y_,1.13),m,don=(90,0,0))
        kutu((.20,.02,.17),(0,y_-(.0),.62),sade('uyari',(.90,.62,.02),.5),pah=.003); arasi((.02,y_-.013,.68),(-.02,y_-.013,.63),.008,K); arasi((-.02,y_-.013,.63),(.025,y_-.013,.62),.008,K); arasi((.025,y_-.013,.62),(-.01,y_-.013,.565),.008,K)
        if acik: halka(.035,.008,(.22,-.20,.80),celik(),(90,0,0)); kutu((.07,.03,.06),(.22,-.20,.745),sade('kilit',(.75,.03,.02),.35),pah=.01); kutu((.09,.004,.15),(.22,-.215,.63),sade('etiket',(.88,.86,.80),.7),pah=0)
    return bagla('pano',yeniler(yap),(x,y,0),(0,0,don))
def elektrik_carpmasi(f):
    B=islem_doku('beton',(.26,.255,.24),(.42,.41,.385),.85,45,.35); yer(B,14); birikinti((.42,-.18),(.50,.34),(.10,.10,.10),4,z=.003); birikinti((.62,.30),(.22,.16),(.10,.10,.10),7,z=.003)
    k=isci('young_caucasian_male2',gom=(.18,.24,.33),pan=(.18,.18,.17),poz={**YAT,'upperarm01.L':[('z',-14),('x',-6)]},goz=1 if f=='iyi' else 0,ciltcarp=(.90,.86,.90) if f!='iyi' else (1,.95,.92),bar=None); 
    if f=='iyi': ortu(.8,2.1,(-.03,-.05),sade('batt0',(.12,.20,.32),.95,kabar=.8,kabar_olcek=500),z=.008,kirisik=.006)
    bas(k,-.05,-.05,3,.0 if f!='iyi' else .01); q=kure(.001,(0,0,-1),B)
    # uzatma kablosu ve taşlama; kesikte panodan çekilmiş
    K=sade('kablo',(.75,.12,.02),.55); el=nokta(k,'wrist.L',ek(k,'wrist.L____head')); tx,ty=(el.x+.10,el.y-.10) if f=='kotu' else (.68,-.30)
    S=sade('taslama',(.02,.20,.24),.4); silindir(.035,.26,(tx,ty,.045),S,don=(90,0,18)); silindir(.045,.07,(tx+.05,ty-.15,.05),mat('disli',renk=(.5,.5,.52),puruz=.35,metal=1)); silindir(.075,.006,(tx+.05,ty-.15,.02),sade('disk',(.16,.13,.11),.9))
    hortum([(tx-.04,ty+.12,.05),(tx+.05,ty+.30,.012),(tx-.12,ty+.62,.012),(.72,.75,.012),(.42,1.15,.012),(.50,1.62,.20)],.009,K)
    halka(.012,.006,(tx+.05,ty+.30,.014),mat('bakir',renk=(.70,.30,.12),puruz=.3,metal=1),(90,0,0)); kutu((.03,.022,.022),(tx+.045,ty+.31,.014),mat('bakir2',renk=(.70,.30,.12),puruz=.3,metal=1),pah=.004)
    pano(.38,1.85,-4,f!='kotu')
    if f=='kotu': usta(-.82,.35,80,poz={**EGIL,'spine05':(34,0,0),'upperleg01.L':[('x',-30)],'lowerleg01.L':[('x',42)]})
    else:
        kutu((.42,.30,.16),(-.62,.42,.08),sade('oed',(.02,.35,.14),.45),pah=.03); kutu((.20,.02,.02),(-.62,.42,.175),sade('sap',(.02,.02,.02),.5)); [kutu((a,b,.004),(-.62,.36,.163),sade('art',(.9,.9,.88),.5),pah=0) for a,b in((.10,.03),(.03,.10))]
    for x in(-1.5,): kutu((.5,.3,.12),(x,1.7,.06),ahsap(),don=(0,0,20))
    for i in range(5): kutu((1.0,.2,.04),(-.75+.01*i,2.0+.02*i,.03+i*.045),ahsap(),don=(0,0,3*i-6))
    dunya('courtyard.exr',.75,80); gunes((28,0,-38),2.4,(1,.95,.88),5); kamera((.0,-1.9,3.5),(.0,.42,.05),30)
    k['yer']=json.dumps(dict(pano=[.38,1.7,.85],kablo=[.62,.05,.05])); return k,{}

def kalip_acilmasi(f):
    B=yer(islem_doku('beton',(.26,.255,.24),(.42,.41,.385),.85,45,.35),24); A=ahsap('plywood',(1.0,.70,.38)); R=sade('dikme',(.55,.05,.03),.5,metal=.3); CC=sade('taze',(.33,.33,.32),.55,kabar=.8,kabar_olcek=60,kirisik=.3); DM=mat('demir',renk=(.25,.12,.06),puruz=.7,metal=.7); B2=islem_doku('perde',(.30,.295,.28),(.44,.43,.41),.9,12,.2)
    kutu((9,.3,3.3),(0,7.6,1.6),B2,pah=0); [kutu((.45,.45,3.3),(x,y,1.6),B2,pah=.01) for x in(-2.9,2.9) for y in(1.3,6.5)]
    H=2.95; nx,ny=64,44; cok=f=='coktu'
    def z(x,y):
        s=math.exp(-((x-.15)/ (1.15 if not cok else 1.6))**2-((y-1.0)/(1.3 if not cok else 1.9))**2); return H-(.42*s if not cok else min(H-.12,2.95*1.25*s))
    X=np.linspace(-3.4,3.4,nx); Y=np.linspace(1.0,7.4,ny)
    def levha(pay,mt,kal):
        V=[(x,y,z(x,y)+pay) for x in X for y in Y]; F=[(i*ny+j,(i+1)*ny+j,(i+1)*ny+j+1,i*ny+j+1) for i in range(nx-1) for j in range(ny-1)]; me=bpy.data.meshes.new('l'); me.from_pydata(V,[],F); o=bpy.data.objects.new('l',me); bpy.context.collection.objects.link(o); me.materials.append(mt); s=o.modifiers.new('k','SOLIDIFY'); s.thickness=kal; s.offset=-1; return o
    levha(0,A,.04); levha(.17,CC,.165)
    for i in range(23): x=-3.3+i*.3; arasi((x,1.0,z(x,1.0)+.12),(x,.78,z(x,1.0)+.13),.010,DM); 
    for i in range(12): 
        x0=-3.4+i*.57; m=sade('yan',(.70,.50,.06),.6); a=Vector((x0,.98,z(x0,1.0)+.08)); b=Vector((x0+.57,.98,z(x0+.57,1.0)+.08)); o=kutu(((b-a).length*1.02,.035,.26),(a+b)/2,m,don=(0,-math.degrees(math.atan2(b.z-a.z,.57)),0),pah=.004)
    for y in(1.2,2.4,3.6,4.8,6.0):
        for x in(-2.3,-1.25,-.2,.85,1.9):
            t=z(x,y)-.13
            if cok and t<2.3: continue
            if t<H-.23: d=.30 if x<.3 else -.26; hortum([(x,y,0),(x+d*.35,y-.06,t*.28),(x+d,y-.16,t*.52),(x+d*.3,y-.05,t*.8),(x,y,t)],.032,R)
            else: silindir(.032,t*.55,(x,y,t*.275),R,n=20); silindir(.024,t*.5,(x,y,t*.75),celik(),n=20); silindir(.045,.05,(x,y,t*.55),R,n=20)
            kutu((.14,.14,.012),(x,y,.008),R,pah=0); kutu((.9,.09,.12),(x,y,t+.03),ahsap('kiris',(.95,.8,.3)),pah=.004)
    random.seed(6)
    if cok:
        for i in range(8): x=random.uniform(-1.1,1.4); y=random.uniform(.1,1.4); a=random.uniform(-70,70); d=Vector((math.cos(math.radians(a)),math.sin(math.radians(a))*.6,random.uniform(-.1,.25)))*.9; c=Vector((x,y,.25)); arasi(c-d,c+d,.03,R)
        for i in range(6): kutu((1.3,.5,.03),(random.uniform(-1,1.2),random.uniform(.2,1.2),random.uniform(.1,.5)),A,don=(random.uniform(-25,25),random.uniform(-20,20),random.uniform(-50,50)))
        for i in range(60): r=random.uniform(.05,.22); kure(r,(random.gauss(.15,.8),random.gauss(.55,.35),r*.25),CC,(1.3,1.1,.55))
        duman((0,1.6,1.4),(6,4,2.6),.35)
    else:
        for i in range(26): r=random.uniform(.03,.13); kure(r,(random.gauss(.2,.35),random.gauss(.75,.18),r*.2),CC,(1.4,1.2,.45))
        for i in range(4): x=-.15+i*.2; arasi((x,.96,z(x,1.0)-.02),(x+.02,.94,z(x,1.0)-.35-.2*(i%3)),.014,CC)
    if f=='kotu':
        usta(-.95,1.75,10,z=z(-.95,1.75)+.16,poz={**AYAKTA,'spine05':(20,0,0),'upperarm01.L':[('z',-18),('x',-42)],'upperarm01.R':[('z',18),('x',-42)],'head':(10,0,0)}); usta(1.0,2.4,-20,z=z(1.0,2.4)+.16,poz={**AYAKTA},cilt='middleage_caucasian_male',gom=(.35,.12,.08)); usta(.85,.35,150,poz={**AYAKTA,'upperarm01.R':[('z',10),('x',-115)],'head':(-16,0,0)})
    else: serit([(-1.7,-.75),(0,-.9),(1.7,-.75)])
    goz=dict(poz={**{a:b for a,b in AYAKTA.items() if a!='el.L'},'spine05':(8,0,0),'head':(6,0,0),'upperarm01.L':[('z',-56),('x',-21)],'lowerarm01.L':[('x',-108),('y',29)],'upperarm01.R':[('z',18),('x',-30)],'lowerarm01.R':[('x',-40)]})
    k=isci('young_caucasian_male',gom=(.30,.32,.35),pan=(.14,.15,.18),goz=0,leke=((.42,.41,.40),.35),**goz); dik(k,-.62 if f=='kotu' else -.42,-.2 if f=='kotu' else -2.2,8)
    if f!='kotu': kutu((.36,.28,.30),(.32,-2.1,.15),sade('kasa',(.05,.20,.42),.5),pah=.02); silindir(.05,.26,(.27,-2.12,.43),cam('su',(.75,.88,.95),.45),pah=.01); silindir(.05,.26,(.40,-2.08,.43),cam('su2',(.75,.88,.95),.45),pah=.01)
    dunya('courtyard.exr',.95,40); gunes((50,0,-30),3.0,(1,.95,.88),3); alan((0,-1.5,2.2),(0,3,1),60,2,(1,.97,.92)); gok(); kamera((.05,-6.6,1.9),(.05,1.2,2.0),31)
    k['yer']=json.dumps(dict(dikme=[.1,1.2,1.5],doseme=[0,1.6,3.6])); return k,{}

def asili(k,yx,yy,yz):  # kemerin sırt halkasından asılı
    k.rotation_mode='XYZ'; k.rotation_euler=(math.radians(9),0,math.radians(14)); k.location=(yx,yy,yz); bpy.context.view_layer.update(); giydir(k)
def cati_kenari(f):
    if f=='indi':
        yer(islem_doku('beton',(.26,.255,.24),(.42,.41,.385),.85,45,.35),14); ortu(.85,2.1,(0,-.05),sade('batt',(.45,.08,.06),.95,kabar=.8,kabar_olcek=500),z=.008,kirisik=.006)
        k=isci('young_caucasian_male',gom=(.30,.34,.38),pan=(.16,.18,.22),poz=YAT,goz=1,ciltcarp=(1,.95,.92),bar=None); bas(k,0,-.05,-3,.01); ekip(-.80,.35,82)
        HL=sade('halat',(.80,.55,.03),.7); hortum([(.60,.25,.02),(.75,.05,.015),(.60,-.15,.02),(.48,.02,.03),(.62,.18,.035),(.74,.0,.03),(.60,-.10,.04)],.010,HL); kutu((.10,.16,.03),(.62,.40,.03),sade('kemer',(.03,.03,.035),.7),don=(0,0,25)); kure(.12,(.62,-.62,.06),sade('b',SARI,.3),(1,1.2,.8)); serit([(-1.2,1.75),(0,1.85),(1.3,1.7)])
        dunya('courtyard.exr',.8,120); gunes((34,0,-35),2.8,(1,.95,.88),4); kamera((.0,-1.9,3.5),(.0,.35,.05),30); k['yer']=json.dumps(dict(kenar=[.6,1.6,.5],alt=[.62,.1,.05])); return k,{}
    tugla_duvar(-3.6,3.6,0,6.0,bos=((-1.35,-.15,1.6,3.2),(1.3,2.6,1.6,3.2)))
    kutu((7.6,.5,.28),(0,.18,6.0),islem_doku('hatil',(.30,.295,.28),(.42,.41,.39),.9,12,.2),pah=.01); kutu((7.6,7,.02),(0,3.9,6.15),islem_doku('membran',(.05,.05,.055),(.10,.10,.10),.9,60,.4),pah=0); [kutu((1.4,.10,.14),(x,-.01,z),islem_doku('lento',(.30,.295,.28),(.42,.41,.39),.9,12,.2)) for x in(-.75,1.95) for z in(3.25,1.55)]; kutu((7.2,.05,6),(0,1.4,3),sade('ic',(.03,.03,.03),.9),pah=0)
    yer(toprak(),40)
    HL=sade('halat',(.80,.55,.03),.6); KM=sade('kemer',(.03,.03,.035),.7); TK=sade('tokal',(.75,.10,.02),.6); C_=celik()
    k=isci('young_caucasian_male',gom=(.30,.34,.38),pan=(.16,.18,.22),poz={**AYAKTA,'head':(16,14,0),'spine05':(8,0,0),'upperleg01.L':[('x',-24),('z',-4)],'upperleg01.R':[('x',-12),('z',4)],'lowerleg01.L':[('x',30)],'lowerleg01.R':[('x',18)],'upperarm01.L':[('z',-30),('x',-26)],'lowerarm01.L':[('x',-38)],'foot.L':[('x',22)],'foot.R':[('x',22)]},goz=.8,ciltcarp=(.95,.90,.88)); asili(k,.12,-.48,4.75)
    s=lambda b,u='head':nokta(k,b,ek(k,b+'____'+u)); sirt=(s('neck01')+s('spine03'))/2+Vector((0,.16,0))
    from ekler import yuzeye
    halka(.03,.008,sirt,C_,(90,0,0)); tepe=Vector((.12,-.10,6.17)); arasi(sirt,tepe,.012,HL); arasi(tepe,(.12,2.6,6.20),.012,HL); kutu((.07,.05,.22),sirt.lerp(tepe,.35),sade('sok',(.80,.12,.02),.6)); silindir(.05,.5,(.12,2.7,6.4),C_); 
    for a in(-1,1):  # bacak ve omuz kolonları
        y_='L' if a>0 else 'R'; h_=s('upperleg01.'+y_); d=s('lowerleg01.'+y_); c=h_.lerp(d,.30); o=halka(.105,.014,c,KM); o.rotation_euler=(d-h_).to_track_quat('Z','Y').to_euler(); o.scale=(1,1,1.6)
    if f=='kotu': usta(.62,.42,-20,z=6.16,poz={**EGIL,'spine05':(44,0,0),'spine03':(16,0,0),'upperleg01.L':[('x',-34)],'lowerleg01.L':[('x',44)],'head':(18,0,0)},cilt='middleage_caucasian_male',gom=(.35,.12,.08))
    if f=='sepet':
        TR=sade('sepet',(.85,.30,.02),.45); x0,y0,z0=.0,-1.25,3.62; kutu((1.25,.75,.06),(x0,y0,z0),C_)
        for x in(-.6,0,.6):
            for y in(-.36,.36):
                if x or y<0: arasi((x0+x,y0+y,z0),(x0+x,y0+y,z0+1.05),.022,TR)
        for z in(.5,1.05): arasi((x0-.6,y0-.36,z0+z),(x0+.6,y0-.36,z0+z),.022,TR); [arasi((x0+a,y0-.36,z0+z),(x0+a,y0+.36,z0+z),.022,TR) for a in(-.6,.6)]
        kutu((1.24,.02,.18),(x0,y0-.37,z0+.12),TR); arasi((x0,y0,z0-.05),(x0+.9,y0-.3,.4),.13,TR); arasi((x0,y0,z0-.05),(x0,y0,z0-.45),.09,C_); ekip(-.36,-1.22,150,z=z0+.03,poz={**AYAKTA,'upperarm01.L':[('z',-26),('x',-92)],'upperarm01.R':[('z',22),('x',-84)],'lowerarm01.L':[('x',-24)],'lowerarm01.R':[('x',-30)],'head':(-10,0,0)})
    if f!='kotu': [ (arasi((x,.12,6.15),(x,.12,7.2),.022,TK_)) for TK_ in(sade('kork',SARI,.5),) for x in(-2.7,-1.8) ]
    dunya('sunset.exr',.9,60) if False else dunya('courtyard.exr',1.0,200); gunes((48,0,-32),3.2,(1,.94,.85),3); gok(); kamera((.15,-5.9,5.5),(.12,0,5.15),30)
    k['yer']=json.dumps(dict(kenar=[.6,.2,6.8],alt=[.1,-.3,2.9])); return k,{}

def is_makinesi_yaya(f):
    random.seed(2); yer(toprak(),24); ekskavator(-.1,4.15,180); KS=[sade('ks%d'%i,c,.5) for i,c in enumerate(((.75,.03,.02),(.85,.85,.82)))]
    for i in range(10): kutu((.17,.012,.16),(-.86+i*.17,2.49,1.02),KS[i%2],don=(0,28,0),pah=0)
    for s_ in(-1,1): m=sade('stop',(.7,.02,.02),.3); m.node_tree.nodes['Principled BSDF'].inputs['Emission Color'].default_value=(1,.03,.02,1); m.node_tree.nodes['Principled BSDF'].inputs['Emission Strength'].default_value=4 if f=='kotu' else 0; kutu((.16,.03,.09),(-.1+s_*.85,2.49,1.5),m)
    silindir(.07,.12,(.5,3.2,1.9),sade('tepe',(.9,.40,.02),.3))
    C_=toprak('iz',(.075,.043,.024),(.16,.10,.06))
    for s_ in(-1,1):
        for i in range(13): kutu((.5,.05,.02),(-.1+s_*1.0,2.3-i*.17,.004),C_,pah=.008)
    k=isci('middleage_caucasian_male',gom=(.18,.22,.30),pan=(.17,.19,.22),poz={**YAT,'upperleg01.R':(-10,0,-10),'lowerleg01.R':(20,0,0)},goz=.75 if f!='iyi' else 1,ciltcarp=(.92,.86,.84),leke=((.5,.38,.28),.35),bar=None); bas(k,.05,-.12,6,.0)
    b=nokta(k,'lowerleg01.R',ek(k,'lowerleg01.R____head')); 
    if f!='iyi': leke((b.x,b.y-.06,b.z),.045,.09,(.12,.005,.004),7); birikinti((b.x-.10,b.y-.10),(.10,.14),(.13,.005,.004),3,z=.012)
    [baret_yer(.62,.78)]
    if f=='kotu': usta(-.80,.30,78,poz={**EGIL,'spine05':(36,0,0)})
    else:
        T_=sade('takoz',SARI,.6); [kutu((.42,.22,.18),(-.1+s_*1.0,2.38,.10),T_,don=(-18,0,0),pah=.02) for s_ in(-1,1)]; serit([(-1.35,-1.5),(-1.4,.7)]); serit([(1.45,-1.3),(1.5,.9)])
    if f=='iyi': battaniye(-.32,.40,-1.0,.02,mat('folyo',renk=(.85,.68,.36),puruz=.42,metal=1,kabar=.6,kabar_olcek=40)); ekip(-.78,.35,82)
    dunya('courtyard.exr',.8,200); gunes((44,0,-40),3.3,(1,.94,.85),3); kamera((.0,-2.8,3.7),(.0,.95,.35),29)
    k['yer']=json.dumps(dict(makine=[-.1,2.6,1.3])); return k,{}
def baret_yer(x,y): B=sade('bt',SARI,.28); kure(.135,(x,y,.05),B,(1,1.2,.85)); silindir(.17,.012,(x,y,.035),B)

def sicak_carpmasi(f):
    A=ahsap('kalip',(1.0,.74,.42)); DM=mat('demir',renk=(.30,.15,.08),puruz=.65,metal=.7); random.seed(3)
    for i in range(-3,4):
        for j in range(-2,4): kutu((1.24,2.48,.03),(i*1.25,j*2.49,-.015),A,pah=.003)
    if f=='kotu':
        for i in range(-12,13):
            if not -3<=i<=3 or True:
                x=i*.22
                arasi((x,.98 if abs(x)<.62 else -4,.035),(x,7,.035),.007,DM,n=10); 
        for j in range(-18,34):
            y=j*.22
            if y>1.0: arasi((-3,y,.05),(3,y,.05),.007,DM,n=10)
            else: arasi((-3,y,.05),(-.64,y,.05),.007,DM,n=10); arasi((.64,y,.05),(3,y,.05),.007,DM,n=10)
    pz={**YAT,'head':(-6,16,4)}; S_=dict(kotu=(1.10,.72,.66),golge=(1.08,.78,.72),buz=(1.05,.84,.78),iyi=(1,.93,.89))[f]
    k=isci('young_caucasian_male',gom=(.34,.36,.40) if f=='kotu' else (.20,.23,.28),pan=(.16,.18,.22),poz=pz,goz={'kotu':.45,'golge':.45,'buz':.45,'iyi':1}[f],ciltcarp=S_,ter=.35,yel=TURUNCU if f=='kotu' else None,bar=None)
    if f!='kotu': ortu(.95,2.2,(0,-.05),sade('hasir',(.06,.20,.34),.85,kabar=.6,kabar_olcek=300),z=.010,kirisik=.006)
    bas(k,.0,-.05,-3,.0 if f=='kotu' else .012)
    if f=='kotu':
        baret_yer(.40,.95); usta(-.86,.45,80,poz={**EGIL,'spine05':(22,0,0)}); [arasi((-.95+i*.03,-1.6,.09+.02*(i%2)),(-.85+i*.03,-.4,.09+.02*(i%2)),.012,DM,n=12) for i in range(8)]; kutu((.09,.22,.03),(.42,-.15,.03),sade('pense',(.7,.05,.02),.4),don=(0,0,30))
        dunya('courtyard.exr',.75,80); gunes((22,0,-30),6.0,(1,.90,.70),.8)
    else:
        BZ=mat('buz',renk=(.35,.62,.85),puruz=.25,kabar=.5,kabar_olcek=25); s=lambda b:nokta(k,b,ek(k,b+'____head'))
        for y_,d in(('L',.07),('R',-.07)) if f!='golge' else (): p=s('upperarm01.'+y_); q=kure(.075,(p.x+d,p.y-.10,.10),BZ,(.8,1.25,.45))
        p=(s('upperleg01.L')+s('upperleg01.R'))/2; dg=bpy.context.evaluated_depsgraph_get(); ok,c,*_=bpy.context.scene.ray_cast(dg,(p.x,p.y-.02,1.2),(0,0,-1)); f!='golge' and kure(.075,(p.x,p.y-.02,c.z+.015),BZ,(1.25,.85,.4))
        b=s('head'); e=(s('eye.L')+s('eye.R'))/2; f!='golge' and battaniye(e.x-.085,e.x+.085,e.y+.028,e.y+.105,sade('bez',(.82,.86,.88),.8,kabar=.5,kabar_olcek=400),n=34,pay=.006)
        silindir(.15,.26,(.60,.72,.13),sade('kova',(.10,.32,.55),.45),r2=.17); silindir(.155,.01,(.60,.72,.235),cam('su',(.80,.92,1),.55,.03)); [kutu((.05,.05,.05),(.60+random.uniform(-.09,.09),.72+random.uniform(-.09,.09),.245),cam('b%d'%i,(.9,.96,1),.5,.05),don=(random.random()*90,random.random()*90,0),pah=.008) for i in range(9)]
        silindir(.04,.24,(-.60,.55,.12),cam('sise',(.75,.88,.95),.5),pah=.012); silindir(.02,.03,(-.60,.55,.255),sade('kapak',(.03,.20,.55),.5)); silindir(.04,.24,(-.68,.42,.12),cam('sise2',(.75,.88,.95),.5),pah=.012)
        for x in(-1.0,1.0): arasi((x,1.75,0),(x,1.75,3),.025,celik())
        ekip(-.86,.05,84) if f in('golge','buz') else usta(-.86,.05,84)
        dunya('courtyard.exr',.85,80); gunes((22,0,-30),.8,(1,.94,.85),25)
    kamera((.0,-1.85,3.45),(.0,.30,.05),30); k['yer']=json.dumps(dict(cevre=[.55,.70,.15])); return k,{}
SK2=dict(iskele_cokmesi=['kotu','guvenli','cikti'],vinc_yuk=['kotu','bos','indi'],elektrik_carpmasi=['kotu','kesik','iyi'],kalip_acilmasi=['kotu','bos','coktu'],cati_kenari=['kotu','uzak','sepet','indi'],is_makinesi_yaya=['kotu','guvenli','iyi'],sicak_carpmasi=['kotu','golge','buz','iyi'])
def sb2(k):
    r={a:alan2(k,[Vector(p)],80,80) for a,p in json.loads(k['yer']).items()}
    if 'yok' not in k: r['isci']=alan2(k,[nokta(k,b,ek(k,b+'____head')) for b in('head','spine03')],90,110)
    return r
if __name__=='__main__': calistir(globals(),SK2,sb2)
