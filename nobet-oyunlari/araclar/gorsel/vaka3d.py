import sys, json, time, glob
from sahne import *
from ekler import *
C=os.environ.get('CIKTI','cikti/'); os.makedirs(C,exist_ok=True)
HIZLI='-h' in sys.argv; EN,BOY,ORN=(270,420,24) if HIZLI else (540,840,24) if '-o' in sys.argv else (720,1120,36)
YAT={'el.L':'yer','el.R':'yer','head':(-4,12,3),'neck01':(0,7,0),'upperleg01.L':(-9,0,4),'lowerleg01.L':(17,0,0),'upperleg01.R':(0,0,-3)}
KOL=lambda s,dis,on,diz,ic:{f'upperarm01.{"L" if s>0 else "R"}':[('z',-s*dis),('x',-on)],f'lowerarm01.{"L" if s>0 else "R"}':[('x',-diz),('y',-s*ic)]}
OTUR={'upperleg01.L':[('z',-3),('x',-84)],'upperleg01.R':[('z',3),('x',-84)],'lowerleg01.L':[('x',82)],'lowerleg01.R':[('x',86)],'foot.L':[('x',2)],'foot.R':[('x',-2)],'el.L':'diz','el.R':'diz','spine05':(5,0,0),'head':(4,5,0)}
OLU={'middleage':'orta','old':'old','young':'young'}
def kisi(cilt,kiyafet,poz,goz=1,**k):
    p=dict(poz); 
    if goz<1:
        for a,(x,y,z) in GOZKAPA.items(): p[a]=(x*(1-goz),0,0)
    return insan(cilt=cilt,yas=OLU[cilt.split('_')[0]],cins='female' if 'female' in cilt else 'male',kiyafet=kiyafet,poz=p,**k)
def ust(y=.33,z=1.72,rx=-5.5,ry=1.5,x=.05): c=kamera((x,y,z),(0,0,0),35); c.rotation_euler=(math.radians(rx),math.radians(ry),0); return c
KOYU=(.13,.10,.08); GRI=(.62,.60,.57); KUMRAL=(.34,.21,.13)
def g(id,**k):
    if id=='female_casualsuit01': k.setdefault('sis',.05)
    return dict(id=id,doku=k.pop('doku','solid'),**k)

def ari_sokmasi(f):
    sis=0 if f=='iyi' else 1; s=[('cheek/l-cheek-volume-incr',sis),('cheek/r-cheek-volume-incr',sis),('mouth/mouth-upperlip-volume-incr',.9*sis),('mouth/mouth-lowerlip-volume-incr',.9*sis)]
    k=kisi('middleage_caucasian_male',[g('male_casualsuit03',carp=(.62,.68,.72),alt=(.2,.2,.17))],YAT,{'kotu':.62,'kapali':0,'iyi':1}[f],sac='short02',sacrenk=KOYU,ayak='shoes02',ek=s,ter=.12,**dict(kotu=dict(ciltcarp=(1,.86,.8),leke=((1,.45,.4),.7)),kapali=dict(ciltcarp=(.86,.84,.88),leke=((1,.6,.6),.4)),iyi=dict(leke=((1,.7,.66),.3)))[f]); yatir(k,(0,-.05),3,.028)
    zemin('aerial_grass_rock_2k_jpg',1.6,carp=(.62,.74,.5)); ortu(1.22,2.6,(.02,-.1),kareli((.5,.035,.035),(.80,.76,.68),7),z=.02,don=-4)
    cimen([(-1.5,1.5,-1.2,1.5)],30000,bos=lambda x,y:abs(x+y*.07)<.6 and y<1.2)
    H=mat('hasir',P+'Wood027_2K-JPG/Wood027_2K_Color.jpg',puruz=.8,carp=(.8,.6,.4)); silindir(.13,.16,(-.50,.80,.09),H,r2=.17); halka(.15,.012,(-.50,.80,.18),H); halka(.14,.01,(-.50,.80,.2),H,(80,0,30)); kure(.038,(-.47,.83,.2),sade('elma',(.5,.02,.02),.25)); kure(.038,(-.55,.77,.2),sade('elma2',(.35,.45,.05),.25))
    dunya('forest.exr',.5,40); gunes((46,0,-60),4,yumusak=5); ust()
    def arilar():
        o=[]; S=sade('ari',(.75,.42,.03),.5); K=sade('ari2',(.02,.015,.01),.5); KN=cam('kanat',(.9,.95,1),.3)
        for x,y,z,a in((.40,.62,.42,20),(-.33,.38,.5,140),(.46,.2,.4,250),(.12,.93,.36,80),(-.42,.05,.35,310)):
            d=Vector((math.cos(math.radians(a)),math.sin(math.radians(a)),0)); p=Vector((x,y,z))
            for i in range(5): o.append(kure(.0095-.0012*i,p-d*(.0065*i),[S,K][i%2]))
            o.append(kure(.0075,p+d*.012,K))
            for s in(-1,1): q=kure(.011,p+Vector((-d.y,d.x,0))*s*.012+Vector((0,0,.006)),KN,(1,.45,.08)); q.rotation_euler=(0,0,math.radians(a+s*60)); o.append(q)
        return o
    return k,dict(ari=arilar,maske=lambda:maske(k),damar=lambda:damaryolu(k),monitor=lambda:parmak(k))
def halisaha_arrest(f):
    cp={'kotu':(.80,.84,.98),'ped':(.84,.86,.97),'iyi':(1,.95,.92)}[f]
    k=kisi('middleage_caucasian_male',[g('male_casualsuit04',carp=(.85,.55,.03),alt=(.05,.09,.3),ustsuz=f!='kotu')],YAT,{'kotu':.12,'ped':.12,'iyi':.7}[f],sac='short04',sacrenk=GRI,ayak='shoes03',kilo='averageweight',ciltcarp=cp,ter=.1); yatir(k,(0,-.05),2,.012)
    zemin('aerial_grass_rock_2k_jpg',1,carp=(.22,.5,.14)); cimen([(-1.3,1.3,-1.1,1.4)],42000,boy=(.012,.022)); kutu((3,.1,.012),(0,.18,.008),sade('cizgi',(.85,.86,.84),.9),don=(0,0,9))
    T_=kure(.108,(-.44,.83,.11),sade('top',(.88,.88,.86),.35))
    for a,b in((20,40),(140,35),(260,50),(80,85),(200,5)): d=Vector((math.cos(math.radians(a))*math.cos(math.radians(b)),math.sin(math.radians(a))*math.cos(math.radians(b)),math.sin(math.radians(b)))); q=silindir(.034,.004,Vector((-.44,.83,.11))+d*.1035,sade('bes',(.02,.02,.025),.4),n=5); q.rotation_euler=d.to_track_quat('Z','Y').to_euler()
    dunya('night.exr',.8,20); alan((-2.5,2,3.4),(0,0,0),260,.7,(1,.96,.88)); alan((2.8,-1.5,3.6),(0,0,0),150,.7,(.92,.96,1)); ust()
    return k,(dict(ped=lambda:pedler(k),balon=lambda:maske(k),damar=lambda:damaryolu(k)) if f!='kotu' else dict(balon=lambda:maske(k),damar=lambda:damaryolu(k)))
def spor_hipoglisemi(f):
    k=kisi('young_caucasian_female2',[g('female_casualsuit01',carp=(.42,.22,.5),alt=(.10,.10,.13))],YAT,0 if f=='kotu' else 1,sac='ponytail01',sacrenk=KUMRAL,ayak='shoes03',ciltcarp=(.92,.90,.90) if f=='kotu' else (1,.95,.92),ter=.45 if f=='kotu' else .1); yatir(k,(0,-.08),-2,.03)
    zemin(renk=(.055,.058,.065),puruz=.75); m=kutu((.78,2.3,.024),(0,-.02,.012),sade('minder',(.02,.22,.24),.7,kabar=.9,kabar_olcek=260),don=(0,0,2)); K=sade('demir',(.02,.02,.022),.45); G=mat('krom',renk=(.7,.71,.73),puruz=.25,metal=1)
    def dam(x,y,a):
        d=Vector((math.cos(math.radians(a)),math.sin(math.radians(a)),0)); p=Vector((x,y,.06)); arasi(p-d*.1,p+d*.1,.013,G)
        for s in(-1,1): q=silindir(.06,.075,p+d*s*.115,K,n=6,pah=.008); q.rotation_euler=d.to_track_quat('Z','Y').to_euler()
    dam(-.50,.42,75); dam(.46,.80,20); dam(.50,.02,110); silindir(.033,.2,(-.40,.90,.1),cam('sise',(.45,.75,.95),.75)); silindir(.02,.03,(-.40,.90,.215),sade('kapak',(.02,.05,.2),.4))
    p=nokta(k,'upperarm02.L',ek(k,'upperarm02.L____head')+np.array([.55,-.1,.25])); q=silindir(.016,.005,p,sade('sensor',(.92,.92,.92),.4)); q.rotation_euler=(0,math.radians(55),0)
    dunya('interior.exr',.8,60); alan((-1.8,1.6,2.8),(0,0,0),110,1.2); alan((1.5,-1.4,2.8),(0,0,0),45,1.4,(.9,.95,1)); ust(y=.28,z=1.62)
    return k,dict(maske=lambda:maske(k),damar=lambda:damaryolu(k),monitor=lambda:parmak(k))
def otobus_nobet(f):
    poz=dict(YAT); 
    if f=='kotu': poz.update({'el.L':'yumruk','el.R':'yumruk','upperarm01.L':[('z',-24),('x',-4)],'lowerarm01.L':[('x',-88),('y',-30)],'upperarm01.R':[('z',24),('x',-10)],'lowerarm01.R':[('x',-98),('y',38)],'wrist.L':(35,0,0),'wrist.R':(35,0,0),'upperleg01.L':(-24,0,3),'lowerleg01.L':(44,0,0),'upperleg01.R':(-16,0,-3),'lowerleg01.R':(30,0,0),'head':(-16,16,6),'jaw':(5,0,0)})
    k=kisi('young_caucasian_male',[g('male_casualsuit03',carp=(.24,.32,.25),alt=(.10,.11,.16))],poz,{'kotu':.15,'iyi':.9}[f],sac='short02',sacrenk=KOYU,ayak='shoes01',ciltcarp=(.88,.74,.68) if f=='kotu' else (.95,.82,.74),ter=.2); yatir(k,(0,-.05),2)
    beton(); kutu((.10,4,.004),(.50,0,.002),sade('sari',(.75,.5,.03),.7),don=(0,0,4),pah=0)
    def bavul(x,y,a,r,b=(.3,.44,.2)):
        q=kutu(b,(x,y,b[2]/2+.02),sade('bavul',r,.45,kabar=.3,kabar_olcek=120),don=(0,0,a),pah=.03)
        for i in range(-3,4): kutu((.008,b[1]*.86,.006),(x+math.cos(math.radians(a))*i*.038,y+math.sin(math.radians(a))*i*.038,b[2]+.021),sade('oluk',tuple(c*.7 for c in r),.4),don=(0,0,a),pah=.002)
    bavul(-.56,.72,14,(.05,.13,.25)); bavul(.47,.90,-30,(.35,.06,.05),(.26,.38,.18)); bavul(-.62,.02,-8,(.06,.06,.065),(.27,.4,.22))
    dunya('city.exr',.75,120); gunes((58,0,40),1.6,(1,.95,.88),12); ust()
    h=nokta(k,'head',ek(k,'head____head')); ce=lambda:[kutu((.40,.30,.05),(h.x,h.y+.05,.027),sade('ceket',(.30,.17,.10),.9,kabar=1,kabar_olcek=60),don=(0,0,6),pah=.024)]
    return k,dict(bas=ce,maske=lambda:maske(k),damar=lambda:damaryolu(k),monitor=lambda:parmak(k))
def motosiklet_kanama(f):
    poz=dict(YAT); poz.update({'upperleg01.R':(-6,0,-6),'lowerleg01.R':(12,0,0)}); 
    k=kisi('young_caucasian_male2',[g('male_casualsuit05',carp=(.07,.07,.08),alt=(.12,.17,.27))],poz,.75 if f!='iyi' else 1,sac='short01',sacrenk=KOYU,ayak='shoes06',ciltcarp=(.93,.88,.86) if f!='iyi' else (1,.95,.92),ter=.15); yatir(k,(0,-.05),-2)
    asfalt(); kutu((.10,5,.004),(-.50,0,.002),sade('serit',(.72,.72,.70),.85),don=(0,0,-3),pah=0)
    b=nokta(k,'upperleg02.R',ek(k,'upperleg01.R____head')*.35+ek(k,'lowerleg01.R____head')*.65); KAN=(.16,.004,.004); birikinti((b.x-.09,b.y-.04),(.17,.24),KAN,3)
    leke((b.x-.01,b.y+.02),.05,.10,(.10,.004,.004),7)
    # motosiklet: karenin sağ üstünde yan yatar
    K=sade('lastik',(.018,.018,.02),.85); G=mat('jant',renk=(.55,.56,.58),puruz=.3,metal=1); R=sade('boya',(.5,.02,.02),.2); R.node_tree.nodes['Principled BSDF'].inputs['Coat Weight'].default_value=1
    def tek(x,y): 
        halka(.25,.055,(x,y,.09),K,(8,0,0)); halka(.19,.014,(x,y,.09),G,(8,0,0)); silindir(.035,.12,(x,y,.09),G)
        for i in range(6): a=math.radians(60*i); arasi((x,y,.09),(x+.19*math.cos(a),y+.19*math.sin(a),.09),.007,G)
    tek(.60,.36); tek(.56,1.36); q=kure(.2,(.47,.88,.17),R,(.62,1.05,.6)); kutu((.16,.42,.12),(.48,1.16,.13),sade('sele',(.02,.02,.02),.6),pah=.05); arasi((.60,.36,.17),(.47,.76,.18),.02,G); arasi((.25,.70,.2),(.72,.74,.2),.012,K); kutu((.2,.3,.16),(.63,.86,.11),mat('motor',renk=(.2,.2,.21),puruz=.45,metal=1),pah=.03)
    dunya('sunset.exr',.7,200) if False else dunya('courtyard.exr',.5,200); gunes((50,0,55),3.4,(1,.94,.86),5); ust(y=.27,z=1.80)
    return k,{**(dict(kask=lambda:kask(k)) if f=='kotu' else {}),'turnike':lambda:turnike(k),'maske':lambda:maske(k),'damar':lambda:damaryolu(k),'monitor':lambda:parmak(k),'ortu':lambda:battaniye(-.30,.36,-.95,-.16,mat('folyo',renk=(.85,.68,.36),puruz=.42,metal=1,kabar=.6,kabar_olcek=40))}
def soba_zehirlenmesi(f):
    k=kisi('middleage_caucasian_female',[g('female_casualsuit01',carp=(.18,.42,.42),alt=(.22,.18,.26))],YAT,.35 if f!='iyi' else 1,sac='toigo_curled_under_bob',sacrenk=KUMRAL,ayak='shoes04',kilo='averageweight',ciltcarp=(1,.84,.80) if f!='iyi' else (1,.95,.92),leke=((1,.55,.5),.5) if f!='iyi' else None); 
    if f=='kotu':
        yatir(k,(0,-.05),2,.014); zemin('WoodFloor041_2K-JPG',1.8,puruz=.45); ortu(.92,2.5,(0,-.1),mat('kilim',P+'Fabric026_2K-JPG/Fabric026_2K_Color.jpg',puruz=.95,carp=(.55,.5,.5)),z=.008,kirisik=.004,don=1)
        D=sade('dokum',(.03,.03,.032),.55,kabar=.5,kabar_olcek=90); kutu((.36,.36,.5),(-.50,1.02,.27),D,pah=.03); silindir(.06,1.4,(-.56,1.1,1.2),D); kutu((.2,.012,.16),(-.50,.835,.30),mat('kor',renk=(1,.2,.02),puruz=.5),pah=.004); bpy.data.materials['kor'].node_tree.nodes['Principled BSDF'].inputs['Emission Color'].default_value=(1,.25,.04,1); bpy.data.materials['kor'].node_tree.nodes['Principled BSDF'].inputs['Emission Strength'].default_value=5
        KN=sade('kanepe',(.20,.25,.22),.95,kabar=.9,kabar_olcek=350); kutu((.5,2.2,.4),(.74,.2,.2),KN,pah=.07); kutu((.42,.7,.14),(.70,.62,.46),KN,pah=.05); kutu((.42,.7,.14),(.70,-.12,.46),KN,pah=.05)
        dunya('interior.exr',.7,0); alan((-1.2,-1.0,2.5),(0,.2,0),75,1.3,(1,.93,.84)); alan((-.66,.5,.35),(0,.2,.1),7,.25,(1,.4,.12))
    else:
        yatir(k,(0,-.05),2,.012); zemin('sandstone_cracks_2k_jpg',2,carp=(.9,.95,1),puruz=.85); ortu(1.05,2.5,(0,-.1),sade('batt',(.32,.36,.42),.95,kabar=.8,kabar_olcek=500),z=.008,kirisik=.006); silindir(.13,.22,(-.68,.74,.11),sade('saksi',(.45,.17,.08),.8),r2=.16); cimen([(-.79,-.57,.63,.85)],700,boy=(.1,.25)); [setattr(o,'location',(0,0,.2)) for o in bpy.data.objects if o.name.startswith('cimen')]
        dunya('courtyard.exr',.7,60); gunes((48,0,-50),3,yumusak=5)
    ust(); return k,dict(maske=lambda:maske(k),damar=lambda:damaryolu(k),monitor=lambda:parmak(k))
def sandalye(z,renk):
    m=mat('ahsap',P+'Wood027_2K-JPG/Wood027_2K_Color.jpg',puruz=.45,carp=renk); kutu((.46,.44,.035),(0,.05,z),m,pah=.012)
    for x in(-.2,.2): kutu((.036,.036,z),(x,-.14,z/2),m); kutu((.036,.036,z+.5),(x,.25,(z+.5)/2),m)
    for h in(.22,.34,.46): kutu((.38,.02,.06),(0,.255,z+h),m)
def oturan(k): oturt(k,0,0); return nokta(k,'pelvis.L',ek(k,'pelvis.L____head')).z
def karsi(z=.80,x=.30,y=-2.45,h=1.28,mm=52): return kamera((x,y,h),(0,-.18,z-.10),mm,2.2,(0,-.12,1.05))
def raf(y=1.15):
    m=mat('raf',P+'Wood027_2K-JPG/Wood027_2K_Color.jpg',puruz=.6,carp=(.6,.45,.35)); random.seed(4); R=[(.55,.07,.05),(.06,.25,.35),(.75,.5,.08),(.12,.3,.12),(.75,.72,.66),(.3,.1,.25),(.05,.1,.3)]
    for i in range(6): kutu((3.4,.32,.03),(0,y,.12+i*.38),m)
    for x in(-1.7,-.57,.57,1.7): kutu((.03,.32,2.2),(x,y,1.1),m)
    for i in range(6):
        x=-1.66
        while x<1.62:
            w=random.uniform(.06,.13); h=random.uniform(.16,.30); r=random.choice(R); n=random.randint(1,3)
            for _ in range(n):
                if random.random()<.45: silindir(w*.45,h,(x+w/2,y-.07,.135+i*.38+h/2),sade('u',r,.35),n=20,pah=0); silindir(w*.455,h*.4,(x+w/2,y-.07,.135+i*.38+h*.5),sade('e',(.85,.83,.78),.5),n=20,pah=0)
                else: kutu((w*.92,.14,h),(x+w/2,y-.05,.135+i*.38+h/2),sade('u',r,.5),pah=.003); kutu((w*.7,.004,h*.35),(x+w/2,y-.122,.135+i*.38+h*.55),sade('e',(.85,.83,.78),.5),pah=0)
                x+=w+.006
            x+=random.uniform(0,.03)
def gogus_agrisi(f):
    p=dict(OTUR); p.update({'el.R':'gogus'} if f=='kotu' else {})
    p.update({'spine05':(11,0,0),'head':(10,5,3)} if f=='kotu' else {})
    k=kisi('old_caucasian_male',[g('male_casualsuit03',carp=(.36,.48,.60),alt=(.13,.11,.09))],p,.68 if f=='kotu' else 1,sac='short04',sacrenk=GRI,ayak='shoes01',kilo='maxweight',ciltcarp=(.90,.89,.90) if f=='kotu' else (1,.94,.90),ter=.4 if f=='kotu' else .08)
    z=oturan(k); sandalye(z-.13,(.75,.5,.35)); karo(); raf(); kutu((6,.05,3),(0,1.4,1.5),sade('d',(.62,.57,.47),.9))
    dunya('interior.exr',.7,30); alan((-1.6,-1.6,2.5),(0,0,.9),75,1,(1,.95,.86)); alan((1.6,.2,2.5),(0,.3,1),35,1,(1,.9,.75)); alan((0,.4,2.6),(0,1.2,.8),40,1.6,(1,.95,.88)); karsi()
    return k,dict(maske=lambda:maske(k),damar=lambda:damaryolu(k),monitor=lambda:parmak(k,'L'))
def astim_atagi(f):
    p=dict(OTUR); 
    if f=='kotu': p.update({'spine05':(16,0,0),'spine03':(6,0,0),'head':(-8,3,0),'neck01':(-6,0,0),'shoulder01.L':(0,0,9),'shoulder01.R':(0,0,-9),'jaw':(6,0,0),'el.L':'diz','el.R':'diz'})
    k=kisi('young_caucasian_female',[g('female_casualsuit02',carp=(.62,.24,.16),alt=(.14,.2,.32)) if False else g('female_casualsuit01',carp=(.62,.24,.16),alt=(.14,.2,.32))],p,1,sac='culturalibre_hair_01',sacrenk=KOYU,ayak='shoes03',ciltcarp=(.90,.88,.93) if f=='kotu' else (1,.95,.92),ter=.25 if f=='kotu' else 0)
    z=oturan(k); sandalye(z-.12,(.9,.85,.8)); zemin('WoodFloor041_2K-JPG',1.6,puruz=.4)
    kutu((6,.05,3),(0,1.3,1.5),sade('duvar',(.78,.75,.68),.9)); b=kutu((2.1,.01,3),(-1.35,1.27,1.5),sade('boya',(.18,.40,.36),.55)); 
    for i in range(9): kutu((random.uniform(.1,.3),.01,.21),(-.30+random.uniform(-.05,.09),1.268,.2+i*.33),sade('boya',(.18,.40,.36),.55),pah=0)
    for x in(-.62,.66): silindir(.12,.24,(x,.45,.12),mat('teneke',renk=(.75,.76,.78),puruz=.3,metal=1)); silindir(.112,.004,(x,.45,.242),sade('boya',(.18,.40,.36),.15)); halka(.118,.006,(x,.45,.24),mat('teneke',renk=(.75,.76,.78),puruz=.3,metal=1))
    for s in(-1,1): arasi((1.05+s*.28,.9,0),(1.05+s*.05,1.0,1.7),.02,mat('mrd',renk=(.7,.7,.72),puruz=.35,metal=1))
    for i in range(6): t=(i+.7)/6.2; arasi((1.05-.28+.23*t,.9+.1*t,1.7*t),(1.05+.28-.23*t,.9+.1*t,1.7*t),.014,mat('mrd',renk=(.7,.7,.72),puruz=.35,metal=1))
    dunya('interior.exr',.8,140); alan((-2.0,-1.0,2.0),(0,0,.9),85,1.3,(.93,.97,1)); alan((1.8,-1.4,2.3),(0,0,1),25,1); karsi()
    return k,dict(maske=lambda:maske(k),damar=lambda:damaryolu(k),monitor=lambda:parmak(k))
def kahvalti_inme(f):
    p=dict(OTUR); p.update({'el.L':'sark','upperarm01.L':[('z',-40),('x',4)],'lowerarm01.L':[('x',-8)],'spine05':(4,0,-5),'head':(8,3,-9)})
    k=kisi('old_caucasian_female',[g('female_casualsuit01',carp=(.42,.17,.24),alt=(.16,.14,.2))],p,.8,sac='rehmanpolanski_hair_bun_brown',sacrenk=(.95,.92,.88),ayak='shoes04',kilo='maxweight',ciltcarp=(1,.95,.92),ek=[('mouth/mouth-lowerlip-ext-down@L',1.),('mouth/mouth-upperlip-ext-down@L',1.),('cheek/l-cheek-trans-down',1.)])
    z=oturan(k); sandalye(z-.13,(.95,.7,.5)); zemin('WoodFloor041_2K-JPG',1.6,puruz=.45,carp=(.85,.7,.6)); kutu((6,.05,3),(0,1.35,1.5),sade('d',(.68,.60,.48),.9)); kutu((6,.03,.1),(0,1.32,.05),sade('s',(.85,.83,.78),.6))
    W=mat('masa',P+'Wood027_2K-JPG/Wood027_2K_Color.jpg',puruz=.35,carp=(.7,.5,.38)); kutu((.9,.7,.04),(-1.0,.25,.74),W,pah=.01); kutu((.05,.05,.72),(-.6,-.05,.36),W); kutu((.05,.05,.72),(-.6,.55,.36),W); PR=sade('porselen',(.88,.87,.84),.2); silindir(.10,.012,(-.78,.08,.768),PR,r2=.115); silindir(.055,.008,(-.70,.38,.766),PR); q=silindir(.021,.075,(-.70,.38,.81),cam('cay',(.5,.10,.02),.85,.05),r2=.027); kure(.05,(-.80,.08,.80),mat('ekmek',renk=(.55,.32,.12),puruz=.9,kabar=1,kabar_olcek=60),(1.3,.8,.6))
    kutu((.5,.02,.38),(.75,1.31,1.62),mat('cerceve',renk=(.2,.11,.06),puruz=.4)); kutu((.42,.02,.3),(.75,1.30,1.62),sade('resim',(.35,.45,.42),.6)); kutu((.7,.35,.8),(.95,1.1,.4),W,pah=.012); silindir(.07,.2,(.85,1.05,.9),sade('vazo',(.12,.2,.35),.25),r2=.05)
    dunya('interior.exr',.7,60); alan((-2.0,-1.0,1.9),(0,0,.9),80,1.3,(1,.93,.82)); alan((1.8,-1.4,2.3),(0,0,1),22,1); karsi()
    return k,dict(maske=lambda:maske(k),damar=lambda:damaryolu(k,'R'),monitor=lambda:parmak(k,'R'))
def minibus_triyaj(f):
    asfalt(); zemin('forrest_ground_03_2k_jpg',1.8,boy=8,yer=(-5.6,2),z=.01); zemin('forrest_ground_03_2k_jpg',1.8,boy=8,yer=(0,8.1),z=.012); cimen([(-3.2,-1.7,-3,4),(-3,3,4.15,5)],14000,boy=(.05,.18)); kutu((.12,14,.004),(-1.45,0,.002),sade('serit',(.72,.72,.70),.85),pah=0)
    G=[('young_caucasian_male',[g('male_casualsuit05',carp=(.35,.12,.08),alt=(.12,.16,.25))],'short01',KOYU,'otur',(.10,-1.55),-12),('young_caucasian_female',[g('female_casualsuit01',carp=(.12,.28,.42),alt=(.1,.1,.12))],'ponytail01',KUMRAL,'yat',(.62,.35),-10),('old_caucasian_male',[g('male_casualsuit03',carp=(.5,.5,.46),alt=(.13,.12,.1))],'short04',GRI,'yat',(-.62,.25),8),('middleage_caucasian_male',[g('male_casualsuit03',carp=(.16,.2,.3),alt=(.18,.15,.12))],'short02',KOYU,'yat0',(-.60,2.25),12),('young_caucasian_male2',[g('male_casualsuit04',carp=(.5,.36,.12),alt=(.16,.18,.26))],'culturalibre_hair_02',KOYU,'yat0',(.62,2.35),-6)]
    K=[]
    for c,kk,s,r,po,yer,don in G:
        p=dict(OTUR) if po=='otur' else dict(YAT)
        if po=='otur': p.update({'upperleg01.L':[('x',-118)],'upperleg01.R':[('x',-112)],'lowerleg01.L':[('x',108)],'lowerleg01.R':[('x',100)],'el.L':'diz','el.R':'diz','spine05':(16,0,0),'head':(16,0,8)})
        k=kisi(c,kk,p,0 if po=='yat0' else .8,sac=s,sacrenk=r,ayak='shoes02',ciltcarp=(.95,.88,.84)); 
        if po=='otur': k.rotation_euler=(math.radians(-8),0,math.radians(don)); k.location=(*yer,0); oturt(k,0)
        else: yatir(k,yer,don)
        K.append(k)
    # yan yatmış minibüs
    B=sade('boya',(.72,.73,.74),.22); B.node_tree.nodes['Principled BSDF'].inputs['Coat Weight'].default_value=1; CM=sade('cam',(.015,.02,.025),.05); LS=sade('lastik',(.018,.018,.02),.85); J_=mat('jant',renk=(.55,.56,.58),puruz=.3,metal=1); A_=sade('alt',(.05,.05,.052),.8); x,y=.25,4.35
    kutu((4.4,1.5,1.7),(x,y,.87),B,don=(0,0,4),pah=.16); q=kutu((4.2,.1,1.5),(x+.05,y-.75,.86),A_,don=(0,0,4),pah=.02)
    def yk(a,b,c): t=math.radians(4); return (x+a*math.cos(t)-b*math.sin(t),y+a*math.sin(t)+b*math.cos(t),c)
    for a in(-1.35,1.35):
        for c in(.2,1.52): silindir(.33,.22,yk(a,-.92,c),LS,don=(0,0,4),pah=.04); silindir(.2,.23,yk(a,-.92,c),J_,don=(0,0,4),pah=.02)
        arasi(yk(a,-.88,.2),yk(a,-.88,1.52),.05,J_)
    for a in(-1.1,0,1.1): kutu((.9,.62,.02),yk(a,.3,1.725),CM,don=(0,0,4),pah=.05)
    arasi(yk(-2,-.86,.5),yk(1.2,-.86,.55),.05,J_); random.seed(2)
    for i in range(160): r=random.uniform(0,1); a=random.uniform(-1,1); s=random.uniform(.008,.03); kutu((s,s*.8,.004),(x+a*2.2,3.5-r*1.4,.006),CM if i%3 else B,don=(random.uniform(-20,20),0,random.uniform(0,90)),pah=0)
    dunya('sunrise.exr',.9,150); gunes((44,0,48),4.4,(1,.93,.84),4); kamera((.02,-3.4,6.6),(.02,.95,0),42)
    k=K[0]; k['kisiler']=[o.name for o in K]; return k,{}
KARE=dict(ari_sokmasi=['kotu','kapali','iyi'],halisaha_arrest=['kotu','ped','iyi'],spor_hipoglisemi=['kotu','iyi'],otobus_nobet=['kotu','iyi'],motosiklet_kanama=['kotu','iyi'],soba_zehirlenmesi=['kotu','disari','iyi'],gogus_agrisi=['kotu','iyi'],astim_atagi=['kotu','iyi'],kahvalti_inme=['kotu'],minibus_triyaj=['kotu'])
def alan2(k,ps,en,boy):
    q=[olcu(p) for p in ps]; cx=sum(a for a,_ in q)/len(q)*360; cy=sum(b for _,b in q)/len(q)*560; w=max((max(a for a,_ in q)-min(a for a,_ in q))*360,en); h=max((max(b for _,b in q)-min(b for _,b in q))*560,boy); cy=min(max(cy,h/2),560-h/2); cx=min(max(cx,w/2),360-w/2); return [round(x,1) for x in(max(0,cx-w/2),max(0,cy-h/2),min(360,cx+w/2),min(560,cy+h/2))]
def bolgeler(k):
    e=lambda b,u='head':nokta(k,b,ek(k,f'{b}____{u}'))
    if 'kisiler' in k: 
        r={}
        for i,n in enumerate(k['kisiler']): o=bpy.data.objects[n]; r[f'y{i+1}']=alan2(o,[nokta(o,b,ek(o,b+'____head')) for b in('head','spine03','pelvis.L','lowerleg01.L','lowerleg01.R')],66,66)
        return r
    bas=(e('eye.L')+e('eye.R'))/2
    return dict(yuz=alan2(k,[bas],76,92),gogus=alan2(k,[e('spine01'),e('spine03')],84,80),kol=alan2(k,[e('lowerarm01.L'),e('wrist.L')],56,90),uyluk=alan2(k,[e('upperleg02.L').lerp(e('lowerleg01.L'),.5),e('upperleg02.R').lerp(e('lowerleg01.R'),.5)],110,70),bacak=alan2(k,[e('lowerleg01.L').lerp(e('foot.L'),.35),e('lowerleg01.R').lerp(e('foot.R'),.35)],120,80))
def calistir(G,KARE,bolgeler):
    ad=sys.argv[1]; KR=[a for a in sys.argv[2:] if a in KARE[ad]] or KARE[ad]
    for f in KR:
        t=time.time(); temizle(); k,parc=G[ad](f); r=bpy.context.scene.render; r.resolution_x,r.resolution_y=EN,BOY; bpy.context.view_layer.update(); y=C+f'{ad}-{f}'; yalniz=next((a[3:].split(',') for a in sys.argv if a.startswith('-s=')),None); yalniz or json.dump(bolgeler(k),open(y+'.json','w'))
        if '-j' in sys.argv: continue  # yalnız dokunma bölgeleri
        yalniz or cek(y+'.png',EN,BOY,ORN); print('KARE',ad,f,round(time.time()-t),flush=True)
        if HIZLI and '-p' not in sys.argv: continue
        for p,yap in parc.items():
            if (HIZLI and p!=sys.argv[-1]) or (yalniz and p not in yalniz): continue
            t=time.time(); once=set(bpy.data.objects); yap(); yeni=[o for o in bpy.data.objects if o not in once]
            s=bpy.context.scene; s.render.film_transparent=True
            for o in bpy.data.objects: o.is_holdout=o not in yeni
            s.render.image_settings.color_mode='RGBA'; cek(y+f'+{p}.maske.png',EN,BOY,8); s.render.film_transparent=False; s.render.image_settings.color_mode='RGB'
            im=bpy.data.images.load(y+f'+{p}.maske.png',check_existing=False); al=np.array(im.pixels[:]).reshape(BOY,EN,4)[...,3]>.02; yy,xx=np.where(al); pay=int(EN*.05); bpy.data.images.remove(im)
            for o in bpy.data.objects: o.is_holdout=False
            s.render.use_border=True; s.render.use_crop_to_border=False; s.render.border_min_x=max(0,(xx.min()-pay)/EN); s.render.border_max_x=min(1,(xx.max()+pay)/EN); s.render.border_min_y=max(0,(yy.min()-pay)/BOY); s.render.border_max_y=min(1,(yy.max()+pay)/BOY)
            cek(y+f'+{p}.png',EN,BOY,ORN); s.render.use_border=False
            for o in bpy.data.objects: o.is_holdout=False
            for o in yeni: bpy.data.objects.remove(o)
            print('PARCA',ad,f,p,round(time.time()-t),flush=True)
if __name__=='__main__': calistir(globals(),KARE,bolgeler)
