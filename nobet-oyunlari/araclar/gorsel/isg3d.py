"""İSG Nöbeti sahneleri: üç tehlike avı ve on vaka. python isg3d.py <sahne> [kare] [-h]"""
from santiye3d2 import *
MAVI=(.05,.16,.38); YES=(.02,.30,.12); KRM=(.62,.02,.02); BEYAZ=(.82,.83,.82); GR=(.42,.43,.44); SY=(.03,.03,.032)
_m={}
def R(renk,puruz=.5,**k): return sade('r%d'%(hash((renk,puruz,str(k)))%99991),renk,puruz,**k)
def met(c=(.55,.56,.58),p=.35): return mat('met',renk=c,puruz=p,metal=1)
def isik(ad,renk,guc):
    m=sade(ad,renk,.4); b=m.node_tree.nodes['Principled BSDF']; b.inputs['Emission Color'].default_value=(*renk,1); b.inputs['Emission Strength'].default_value=guc; return m
def yazi(t,yer_,boy,m,don=(90,0,0)):
    bpy.ops.object.text_add(location=yer_,rotation=[math.radians(a) for a in don]); o=bpy.context.object; o.data.body=t; o.data.size=boy; o.data.align_x='CENTER'; o.data.align_y='CENTER'; o.data.extrude=.002; o.data.materials.append(m); return o
def tavan(h,renk=(.55,.57,.58)):
    o=yer(R(renk,.9),60,z=h); o.visible_diffuse=o.visible_shadow=o.visible_glossy=False
def salon(en=8.4,y=6.2,h=4.2,duvar=(.62,.65,.66),serit_=True,alt=(.20,.27,.31)):
    yer(islem_doku('zemin',(.29,.295,.29),(.40,.405,.40),.42,14,.05),26)
    kutu((en,.1,h),(0,y,h/2),R(duvar,.85),pah=0); kutu((en,.02,1.1),(0,y-.06,.55),R(alt,.7),pah=0)
    for s in(-1,1): kutu((.1,18,h),(s*en/2,y-9,h/2),R(duvar,.85),pah=0)
    [kutu((.22,1.3,.05),(-1.7+i*1.7,y-1.2-j*2.6,h-.06),isik('tl',(1,.98,.94),3),pah=0) for i in range(3) for j in range(2)]
    tavan(h)
    if serit_:
        for s in(-1,1): kutu((.09,14,.004),(s*1.05,y-7.2,.003),R((.80,.52,.02),.7),pah=0)
def isiklar(guc=1.,renk=(1,.96,.90)):
    dunya('interior.exr',.55*guc,60); alan((-1.8,-2.4,3.9),(0,1,.6),190*guc,1.6,renk); alan((1.9,.6,3.9),(0,1.4,.6),150*guc,1.6,renk); alan((0,4.2,3.9),(0,4.6,.5),110*guc,1.6,renk)
def bos_k(yerler): e=bpy.data.objects.new('kk',None); bpy.context.collection.objects.link(e); e['yer']=json.dumps(yerler); e['yok']=1; return e
def koli(b,p,don=0,c=(.50,.33,.18)):
    kutu(b,p,R(c,.85),don=(0,0,don),pah=.006); q=kutu((b[0]*.12,b[1]*1.004,b[2]*1.004),p,R((.62,.47,.28),.4),don=(0,0,don),pah=0); return q
def palet(x,y,z=0,en=1.1,boy=.9,don=0):
    def yap():
        A=ahsap('palet',(1.0,.78,.52))
        for a in(-.46,0,.46): kutu((.09,boy,.09),(a*en,0,.055),A)
        for i in range(5): kutu((en,.13,.022),(0,-boy/2+.07+i*(boy-.14)/4,.112),A)
    return bagla('palet',yeniler(yap),(x,y,z),(0,0,don))
def tup(x,y,z=.0,don=0):
    K=R(KRM,.25); S=R(SY,.5); silindir(.082,.42,(x,y,z+.21),K); kure(.081,(x,y,z+.42),K,(1,1,.55)); silindir(.022,.07,(x,y,z+.48),met()); kutu((.03,.13,.025),(x,y-.04,z+.525),S); kutu((.03,.12,.018),(x,y-.045,z+.56),S,don=(10,0,0)); hortum([(x+.02,y,z+.50),(x+.10,y-.01,z+.44),(x+.105,y-.02,z+.24)],.011,S); kutu((.10,.004,.15),(x,y-.083,z+.23),R(BEYAZ),pah=0)
def levha_(x,y,z,en,boy,zemin_,ciz=None): kutu((en,.012,boy),(x,y,z),zemin_,pah=.002); ciz and ciz(x,y-.009,z)
def tup_isareti(x,y,z): 
    def c(x,y,z): B=R(BEYAZ,.5); silindir(.035,.004,(x-.02,y,z-.02),B,don=(90,0,0)) and kutu((.05,.004,.13),(x-.02,y,z-.02),B,pah=0); kutu((.025,.004,.03),(x-.02,y,z+.065),B,pah=0)
    levha_(x,y,z,.24,.24,R(KRM,.4),c)
def cikis(x,y,acik=True,kilit=False):
    Y=R((.02,.26,.13),.45); kutu((1.02,.08,2.12),(x,y,1.06),R(GR,.5),pah=.01); kutu((.90,.06,2.02),(x,y-.03,1.02),Y,pah=.004); kutu((.74,.05,.06),(x,y-.09,1.0),met((.7,.7,.72),.3)); kutu((.28,.01,.62),(x+.2,y-.065,1.55),cam('camk',(.5,.65,.7),.9,.05),pah=0)
    kutu((.62,.08,.25),(x,y-.05,2.36),isik('cik',(.02,.42,.16),1.1),pah=.006); yazi('ÇIKIŞ',(x,y-.095,2.355),.17,isik('cy',(.95,1,.95),1.6))
    if kilit:
        for i in range(9): halka(.028,.007,(x-.22+i*.05,y-.13,1.0+.02*math.sin(i)),met((.6,.6,.62)),(90 if i%2 else 0,0,90))
def raf_sis(x,y0,n=3,don=0,kat=3,tasan=None,tohum=1):
    random.seed(tohum); D=R((.04,.12,.32),.45); T=R((.78,.24,.02),.45); L=1.9; d=.95; H=1.35
    for i in range(n+1):
        for a in(-d/2,d/2): kutu((.08,.08,kat*H-.1),(x+a,y0+i*L,(kat*H-.1)/2),D,pah=.004)
        for j in range(5): arasi((x-d/2,y0+i*L,.3+j*.75),(x+d/2,y0+i*L,.3+(j+1)*.75 if j<4 else 3.5),.014,D)
    for j in range(1,kat):
        for a in(-d/2,d/2): kutu((.05,n*L,.11),(x+a,y0+n*L/2,j*H),T,pah=.004)
    for i in range(n):
        for j in range(kat):
            z=j*H+(.06 if j else 0); q=random.random(); C_=random.choice([(.50,.33,.18),(.44,.29,.15),(.56,.39,.22)]); xx=x
            palet(xx,y0+(i+.5)*L,z,en=.9,boy=1.5)
            for a in range(2):
                for b_ in range(3):
                    if random.random()<.12 and b_: continue
                    koli((.42,.62,.27),(xx-.22+a*.44,y0+(i+.5)*L-.0+(random.uniform(-.02,.02)),z+.26+b_*.275),random.uniform(-2,2),C_)
def forklift(x,y,don,yuk=None,catal=.1,surucu=True,far=False,kemer=True):
    S=R((.82,.40,.02),.3); K=R(SY,.55); M=met((.30,.30,.32),.4); once=set(bpy.data.objects); E_=bpy.data.objects.new('fork',None); bpy.context.collection.objects.link(E_); once.add(E_)
    kutu((1.05,1.75,.55),(0,.25,.52),S,pah=.07); kutu((1.02,.62,.62),(0,.95,.85),S,pah=.12); kutu((.95,.5,.10),(0,-.45,.82),K,pah=.03)
    for s in(-1,1): silindir(.31,.2,(s*.47,-.48,.31),K,don=(0,90,0)); silindir(.14,.21,(s*.47,-.48,.31),S,don=(0,90,0)); silindir(.24,.18,(s*.47,.88,.24),K,don=(0,90,0)); silindir(.11,.19,(s*.47,.88,.24),S,don=(0,90,0))
    for s in(-1,1): arasi((s*.46,-.52,.78),(s*.42,-.22,2.12),.032,K); arasi((s*.46,.88,1.1),(s*.42,.62,2.12),.032,K); arasi((s*.42,-.22,2.12),(s*.42,.62,2.12),.035,K)
    for i in range(6): arasi((-.42,-.22+i*.168,2.13),(.42,-.22+i*.168,2.13),.018,K)
    kutu((.50,.46,.13),(0,.33,.88),K,pah=.05); kutu((.50,.12,.52),(0,.58,1.16),K,don=(-8,0,0),pah=.05); arasi((0,-.42,.80),(0,-.16,1.14),.025,K); halka(.17,.016,(0,-.13,1.17),K,(35,0,0))
    for s in(-1,1): kutu((.09,.12,2.1),(s*.33,-.92,1.12),M,pah=.01); kutu((.10,1.05,.045),(s*.24,-1.50,catal+.02),M,pah=.01); kutu((.10,.05,.5),(s*.24,-1.0,catal+.25),M)
    kutu((.85,.06,.09),(0,-.98,catal+.42),M); kutu((.85,.06,.09),(0,-.98,catal+.12),M); arasi((0,-.90,.2),(0,-.90,2.0),.035,met())
    for s in(-1,1): silindir(.065,.05,(s*.36,-.60,1.80),isik('far%d'%s,(1,.95,.8),6 if far else .3),don=(90,0,0))
    silindir(.05,.10,(.0,.70,2.2),isik('dep',(1,.32,.02),3),pah=.01)
    if yuk: yuk()
    for o in bpy.data.objects:
        if o not in once and not o.parent: o.parent=E_
    if surucu:
        k=isci('middleage_caucasian_male',gom=(.16,.20,.27),yel=TURUNCU,bar=None,poz={**OTUR,'el.L':'sark','el.R':'sark','upperarm01.L':[('z',-22),('x',-58)],'upperarm01.R':[('z',22),('x',-58)],'lowerarm01.L':[('x',-34)],'lowerarm01.R':[('x',-34)]})
        k.rotation_euler=(0,0,0); k.location=(0,.30,0); oturt(k,0,0); z=nokta(k,'pelvis.L',ek(k,'pelvis.L____head')).z; k.location.z+=1.02-z; bpy.context.view_layer.update(); giydir(k)
        for o in bpy.data.objects:
            if o not in once and not o.parent: o.parent=E_
    E_.location=(x,y,0); E_.rotation_euler=(0,0,math.radians(don)); bpy.context.view_layer.update(); return E_
def forklift_yuk(n=3,z=.15):
    def y():
        for i in range(n): pass
        A=ahsap('py',(1.0,.78,.52)); [kutu((1.0,.12,.02),(0,-1.98+i*.22,z+.10),A) for i in range(5)]; [kutu((.08,.98,.08),(a,-1.54,z+.05),A) for a in(-.44,0,.44)]
        for i in range(n):
            for a in(-.25,.25):
                for b_ in(-.24,.24): koli((.48,.46,.36),(a,-1.54+b_,z+.30+i*.365))
    return y
def birik(x,y,r,renk=(.02,.02,.022),t=2): return birikinti((x,y),r,renk,t,z=.004)
def tasiyici(y,x0,x1,h,m,en=.7):
    kutu((x1-x0,en,.045),((x0+x1)/2,y,h),m,pah=.006)
    for x in(x0+.05,x1-.05):
        for s in(-1,1): kutu((.05,.05,h),(x,y+s*(en/2-.05),h/2),met((.35,.36,.38),.5),pah=.003)
def gozluk(k):
    """Koruyucu gözlük"""
    G_=cam('gz',(.75,.85,.9),.45,.05); c=(nokta(k,'head',ek(k,'eye.L____head'))+nokta(k,'head',ek(k,'eye.R____head')))/2
    v=nokta(k,'head',ek(k,'eye.L____head'))-nokta(k,'head',ek(k,'eye.R____head')); on=Vector((v.y,-v.x,0)).normalized(); don=math.degrees(math.atan2(v.y,v.x)); kutu((.135,.016,.045),c+on*.030,G_,don=(0,0,don),pah=.008)
    for s in(-1,1): arasi(c+on*.03+v.normalized()*s*.066,c-on*.07+v.normalized()*s*.078,.0035,R(SY))
def kulaklik(k,renk=(.75,.04,.02)):
    e=lambda s:nokta(k,'head',ek(k,'eye.%s____head'%s)); c=(e('L')+e('R'))/2; v=(e('L')-e('R')).normalized(); on=Vector((v.y,-v.x,0)).normalized(); u=nokta(k,'head',ek(k,'head____head')); a=c-on*.095-Vector((0,0,.012)); P_=[]
    for s in(-1,1): q=silindir(.036,.034,a+v*s*.083,R(renk,.35)); q.rotation_euler=v.to_track_quat('Z','Y').to_euler(); q=silindir(.030,.02,a+v*s*.070,R(SY,.8)); q.rotation_euler=v.to_track_quat('Z','Y').to_euler()
    for i in range(13): t=math.pi*i/12; P_.append(a+v*math.cos(t)*.092+Vector((0,0,math.sin(t)*.150)))
    hortum(P_,.008,R(SY,.5))
def maske_toz(k):
    e=lambda s:nokta(k,'head',ek(k,'eye.%s____head'%s)); c=(e('L')+e('R'))/2; v=(e('L')-e('R')).normalized(); on=Vector((v.y,-v.x,0)).normalized(); q=kure(.045,c+on*.012-Vector((0,0,.062)),R((.86,.87,.86),.9,kabar=.4,kabar_olcek=300),(1,.75,1)); silindir(.012,.012,c+on*.047-Vector((0,0,.070)),R(GR),don=(90,0,math.degrees(math.atan2(v.y,v.x))))
def monitor_(x,y,z,don=0,acik=True,en=.54):
    def yap(): kutu((en,.03,en*.6),(0,0,.30),R(SY,.4),pah=.006); kutu((en-.03,.004,en*.6-.03),(0,-.017,.30),isik('ek',(.25,.42,.55),.8 if acik else 0),pah=0); kutu((.05,.04,.2),(0,.03,.10),R(SY)); kutu((.22,.16,.012),(0,.03,.006),R(SY)); [kutu((en*.7-.09*(i%3),.003,.012),(-.05,-.021,.40-i*.035),R(BEYAZ),pah=0) for i in range(6)]
    return bagla('mon',yeniler(yap),(x,y,z),(0,0,don))
def ofis_koltuk(x,y,don=0,renk=(.05,.06,.07),z=.47):
    def yap():
        K=R(renk,.8,kabar=.3,kabar_olcek=400); M=R(SY,.4); kutu((.48,.46,.08),(0,0,z),K,pah=.035); kutu((.46,.07,.56),(0,.25,z+.40),K,don=(-7,0,0),pah=.035); silindir(.03,z-.1,(0,0,(z-.1)/2+.06),met())
        for i in range(5): a=math.radians(72*i); arasi((0,0,.09),(.27*math.cos(a),.27*math.sin(a),.06),.02,M); kure(.03,(.27*math.cos(a),.27*math.sin(a),.03),M)
        for s in(-1,1): kutu((.05,.26,.03),(s*.27,.02,z+.20),M,pah=.01); kutu((.03,.03,.2),(s*.27,.06,z+.10),M)
    return bagla('koltuk',yeniler(yap),(x,y,0),(0,0,don))
def merdiven(x,y,don,h=2.1,yat=None):
    def yap():
        A_=met((.70,.71,.73),.35); w=.24
        for s in(-1,1): arasi((s*w,-.42,0),(s*(w-.05),0,h),.022,A_); arasi((s*w,.42,0),(s*(w-.05),.02,h),.016,A_)
        for i in range(1,8): t=i/8; kutu((2*(w-.05*t),.09,.025),(0,-.42*(1-t),h*t),A_,pah=.003)
        kutu((.40,.22,.03),(0,0,h),R((.75,.10,.02)),pah=.006); [arasi((-w+.05,.42*(1-t),h*t),(w-.05,.42*(1-t),h*t),.010,A_) for t in(.3,.7)]
    o=yeniler(yap); return bagla('merdiven',o,(x,y,0) if not yat else (x,y,yat[1]),(0,0,don) if not yat else yat[0])
IS_=dict(yel=None,bar=None)
def tulum(cilt='young_caucasian_male',c=(.06,.13,.26),poz={},goz=1,**k): return isci(cilt,gom=c,pan=tuple(x*.75 for x in c),poz=poz,goz=goz,**{**IS_,**k})
UZAN={**AYAKTA,'spine05':(16,0,0),'head':(14,0,0),'upperarm01.L':[('z',-14),('x',-62)],'upperarm01.R':[('z',14),('x',-62)],'lowerarm01.L':[('x',-28)],'lowerarm01.R':[('x',-28)]}

# ---------------------------------------------------------------- tehlike avları
def av_depo(f):
    iyi=f=='iyi'; salon(8.4,8.2,4.4); raf_sis(-2.55,-.8,4,tohum=3); raf_sis(2.55,-.8,4,tohum=5); cikis(-1.05,8.12)
    tx=-1.92; ty=-1.15
    # raf başındaki direk: söndürücü
    kutu((.34,.34,4.2),(-1.85,-1.35,2.1),R((.72,.73,.72),.8),pah=.01); tup_isareti(-1.85,-1.53,1.75); tup(-1.85,-1.62,.62)
    if not iyi:
        for i in range(3): koli((.50,.40,.34),(-1.80+.03*i,-2.05,.17+i*.345),i*4-3)
        koli((.44,.38,.3),(-2.32,-2.1,.15),12)
        for i in range(2): palet(-1.0+.05*i,7.0,.0+i*.13,en=1.1,don=6*i)
        for a in(-.27,.27):
            for i in range(3): koli((.5,.6,.32),(-1.0+a,7.0,.42+i*.325))
        birik(-.62,.35,(.46,.30),(.015,.013,.012)); birik(-.30,.12,(.24,.17),(.015,.013,.012),5)
        # raftan taşan palet
        palet(1.86,.15,2.76,en=1.0,boy=1.1,don=9); [koli((.44,.5,.34),(1.86+a,.15+b_,3.05+j*.35),9) for a in(-.23,.23) for b_ in(-.26,.26) for j in range(2) if not(j and a<0 and b_<0)]
        forklift(.62,4.4,3,forklift_yuk(4),far=True); y=isci('young_caucasian_female' if False else 'young_caucasian_male2',gom=(.28,.10,.10),pan=(.12,.13,.17),yel=None,bar=None,poz={**AYAKTA,'head':(26,0,0),'upperarm01.R':[('z',22),('x',-38)],'lowerarm01.R':[('x',-92)],'upperleg01.L':(-22,0,3),'lowerleg01.L':(16,0,0),'upperleg01.R':(16,0,-3)}); dik(y,.62,1.55,-8)
        e=nokta(y,'wrist.R',ek(y,'wrist.R____head')); kutu((.07,.012,.14),(e.x+.03,e.y-.09,e.z+.05),R(SY,.2),don=(-35,0,0),pah=.006)
    else:
        forklift(-.15,4.6,3,forklift_yuk(2),far=True); y=isci('young_caucasian_male2',gom=(.28,.10,.10),pan=(.12,.13,.17),yel=SARI,bar=BY,poz=AYAKTA); dik(y,1.48,1.2,-10); kutu((.8,11,.004),(1.48,2,.004),R((.05,.26,.14),.7),pah=0)
    isiklar(1.05); kamera((.05,-6.6,3.2),(.0,2.2,1.05),30)
    return bos_k(dict(sondurucu=[[(-2.1,-2.1,.1),(-1.6,-2.1,1.9)],60,70],cikis=[[(-1.55,7,.1),(-.5,7,2.2)],52,60],dokulme=[[(-1.05,.05,0),(-.05,.6,0)],76,52],palet=[[(1.35,-.4,2.7),(2.4,.4,3.7)],60,70],yaya=[[(.45,1.55,.1),(.8,1.55,1.75)],54,110])),{}
def tezgah_taslama(x,y,h,siper):
    G_=R((.05,.22,.20),.4); kutu((.22,.20,.20),(x,y,h+.12),G_,pah=.03); arasi((x-.26,y,h+.15),(x+.26,y,h+.15),.02,met())
    for s in(-1,1):
        silindir(.105,.035,(x+s*.21,y,h+.15),R((.36,.35,.33),.95),don=(0,90,0)); 
        if siper: silindir(.125,.055,(x+s*.21,y+.02,h+.16),G_,don=(0,90,0)); kutu((.10,.005,.10),(x+s*.21,y-.13,h+.27),cam('sp',(.8,.9,.9),.35,.05),don=(-25,0,0),pah=0)
def torna(x,y,koruma,don=0):
    def yap():
        G_=R((.10,.30,.26),.38); C_=met((.6,.61,.63),.25); kutu((2.2,.62,.62),(0,0,.31),G_,pah=.03); kutu((2.2,.5,.12),(0,0,.74),C_,pah=.01); kutu((.56,.56,.62),(-.82,0,1.08),G_,pah=.04); kutu((.30,.36,.34),(.86,0,.97),G_,pah=.03)
        silindir(.16,.12,(-.48,0,1.10),C_,don=(0,90,0)); [kutu((.10,.07,.08),(-.40,.10*math.cos(a),1.10+.10*math.sin(a)),met((.3,.3,.32))) for a in(0,2.1,4.2)]; silindir(.045,1.05,(.10,0,1.10),C_,don=(0,90,0)); kutu((.30,.44,.14),(.12,-.05,.87),R((.35,.36,.38),.4),pah=.01); kutu((.07,.10,.07),(.12,-.16,1.03),met()); halka(.09,.012,(.30,-.36,.80),C_,(90,0,0))
        [silindir(.022,.03,(-.98+i*.10,-.29,1.27),R(c,.3),don=(90,0,0)) for i,c in enumerate(((.7,.02,.02),(.02,.4,.08),(.8,.6,.02)))]
        if koruma: kutu((.42,.52,.46),(-.40,-.02,1.14),cam('kor',(.95,.75,.10),.35,.1),pah=.02)
    return bagla('torna',yeniler(yap),(x,y,0),(0,0,don))
def kimyasal_bidon(x,y,z,etiketli,c=(.75,.77,.75)):
    B_=cam('bid',c,.92,.3); kutu((.20,.15,.26),(x,y,z+.13),B_,pah=.03); silindir(.03,.04,(x-.05,y,z+.28),R(MAVI if etiketli else SY,.4)); 
    if etiketli: kutu((.15,.004,.15),(x,y-.077,z+.13),R(BEYAZ),pah=0); [kutu((.05,.004,.05),(x-.035+i*.07,y-.080,z+.155),R(KRM),don=(0,45,0),pah=0) for i in(0,1)]
def av_atolye(f):
    iyi=f=='iyi'; salon(7.4,5.2,4.0,(.66,.64,.58),alt=(.16,.24,.22)); torna(-1.35,3.2,iyi,0)
    # taşlama tezgâhı ve işçi
    A=ahsap('tez',(.9,.7,.45)); tasiyici(1.55,.62,2.6,.88,A,.75); tezgah_taslama(1.25,1.45,.90,iyi); kimyasal_bidon(2.02,1.50,.90,iyi); kutu((.34,.2,.14),(2.45,1.7,.97),R(KRM,.4),pah=.02)
    k=tulum('young_caucasian_male',poz={**UZAN,'spine05':(20,0,0),'head':(18,0,0)}); dik(k,1.12,.86,172); 
    if iyi: kulaklik(k)
    if not iyi:
        random.seed(2); K_=isik('kiv',(1,.45,.08),14)
        for i in range(46): a=random.uniform(-.5,.35); d=random.uniform(.05,.55); q=Vector((1.02-d*math.cos(a),1.32-random.uniform(0,.12),1.0+d*math.sin(a)*.6-.55*d*d)); arasi(q,q+Vector((-.03,-.003,-.012*(1+2*d))),.0028,K_,n=6)
    # pano
    kutu((.62,.22,.95),(.35,5.02,1.45),R((.70,.69,.62),.45),pah=.012); 
    if not iyi:
        kutu((.60,.02,.92),(.90,4.78,1.45),R((.70,.69,.62),.45),don=(0,0,-62),pah=.004); kutu((.54,.02,.86),(.35,4.90,1.45),R((.10,.10,.11),.6),pah=0); [kutu((.055,.04,.10),(.17+i*.09,4.87,1.62),R(SY),pah=.004) for i in range(5)]; [hortum([(.17+i*.09,4.86,1.56),(.15+i*.10,4.83,1.38),(.22+i*.06,4.86,1.12)],.008,R(c,.5)) for i,c in enumerate(((.6,.02,.02),(.02,.1,.5),(.7,.6,.02),(.25,.12,.05),(.02,.35,.1)))]
    else: kutu((.05,.03,.12),(.58,4.90,1.45),met())
    ucgen=kutu((.20,.006,.17),(.35,4.898 if iyi else 5.2,1.55),R((.90,.62,.02),.5),pah=.003)
    # zemin: kablo ve dağınıklık
    KB=R((.75,.12,.02),.5)
    if not iyi:
        hortum([(-.55,2.8,.3),(-.35,2.3,.012),(-.75,1.4,.012),(.15,.85,.012),(-.35,.15,.012),(.45,-.35,.012),(1.4,-.55,.012),(2.7,-.35,.012)],.012,KB); halka(.016,.007,(-.05,.47,.014),met((.7,.3,.12)),(90,0,30))
        for i in range(8): arasi((-2.0+i*.05,.25+.02*i,.03+.02*(i%2)),(-1.15+i*.07,.55-.03*i,.03+.02*(i%3)),.016,met((.4,.4,.42),.5))
        kutu((.42,.26,.06),(-1.5,-.35,.03),ahsap('t2'),don=(0,0,30)); kutu((.22,.05,.03),(-1.05,-.15,.02),R((.6,.05,.02)),don=(0,0,-25)); koli((.36,.3,.24),(-2.05,-.15,.12),20)
    else: kutu((.9,.5,.9),(-2.7,.6,.45),R((.06,.18,.32),.4),pah=.02)
    tup(2.95,4.9,.75); tup_isareti(2.95,5.1,1.75)
    isiklar(1.0,(1,.95,.88)); kamera((.10,-4.7,3.0),(.12,1.75,.80),33)
    return bos_k(dict(torna=[[(-1.95,3.0,.9),(-1.0,3.0,1.35)],80,66],kivilcim=[[(.95,.95,1.25),(1.3,.95,1.80)],58,66],pano=[[(.05,4.9,1.0),(1.0,4.8,1.9)],60,66],kablo=[[(-.4,.1,0),(.6,-.4,0)],84,52],bidon=[[(1.90,1.4,.9),(2.14,1.4,1.2)],50,56],dagini=[[(-2.0,-.3,0),(-1.2,.5,.1)],80,60])),{}
def av_ofis(f):
    iyi=f=='iyi'; zemin('WoodFloor041_2K-JPG',2.0,boy=20,puruz=.45,carp=(.95,.85,.75)); tavan(3,(.78,.78,.76)); kutu((7.2,.1,3),(0,4.2,1.5),R((.74,.75,.72),.9),pah=0); [kutu((.1,12,3),(s*2.9,0,1.5),R((.70,.72,.70),.9),pah=0) for s in(-1,1)]; kutu((7.2,.03,.1),(0,4.13,.05),R(BEYAZ,.5))
    cikis(1.75,4.14)
    M_=mat('masa',P+'Wood027_2K-JPG/Wood027_2K_Color.jpg',puruz=.35,carp=(1,.85,.65))
    # sol: çalışma masası
    tasiyici(1.15,-2.25,-.62,.73,M_,.75); 
    if iyi: monitor_(-1.42,1.42,.90,0); kutu((.5,.25,.15),(-1.42,1.42,.82),M_,pah=.005)
    else: monitor_(-1.42,1.05,.73,0,en=.36)
    kutu((.40,.14,.02),(-1.42,.95 if iyi else .86,.755),R(SY),pah=.004)
    koltuk=ofis_koltuk(-1.42,.33,180,(.04,.10,.20)); k=kisi('young_caucasian_male2',[g('male_casualsuit03',carp=(.55,.60,.66),alt=(.12,.13,.17))],{**OTUR,'el.L':'sark','el.R':'sark','spine05':(4,0,0) if iyi else (34,0,0),'spine03':(0,0,0) if iyi else (12,0,0),'neck01':(0,0,0) if iyi else (14,0,0),'head':(2,0,0) if iyi else (16,0,0),'upperarm01.L':[('z',-12),('x',-40)],'upperarm01.R':[('z',12),('x',-40)],'lowerarm01.L':[('x',-52)],'lowerarm01.R':[('x',-52)]},1,sac='short01',sacrenk=KOYU,ayak='shoes06')
    k.rotation_euler=(0,0,math.radians(180)); k.location=(-1.42,.38,0); oturt(k,0,0); z=nokta(k,'pelvis.L',ek(k,'pelvis.L____head')).z; k.location.z+=.58-z
    # arka: dolap ve üst raftan dosya alan kişi
    D=R((.60,.62,.63),.4); kutu((1.5,.45,2.0),(-.35,3.9,1.0),D,pah=.01); [kutu((.72,.01,1.9),(-.35+s*.37,3.67,1.0),R((.66,.68,.69),.4),pah=.004) for s in(-1,1)]; [kutu((.10,.28,.32),(-.85+i*.115,3.85,2.17),R(c,.5),pah=.004) for i,c in enumerate(((.55,.05,.04),(.05,.2,.45),(.05,.2,.45),(.06,.3,.12),(.7,.5,.05),(.55,.05,.04),(.05,.2,.45)))]
    UZ_={**AYAKTA,'head':(-22,0,0),'upperarm01.L':[('z',-30),('x',-145)],'upperarm01.R':[('z',30),('x',-150)],'lowerarm01.L':[('x',-14)],'lowerarm01.R':[('x',-14)],'upperleg01.L':(-6,0,5)}
    b=kisi('young_caucasian_female',[g('female_casualsuit01',carp=(.18,.36,.34),alt=(.12,.12,.16))],UZ_ if not iyi else {**UZ_,'upperarm01.L':[('z',-26),('x',-118)],'upperarm01.R':[('z',26),('x',-122)]},1,sac='ponytail01',sacrenk=KOYU,ayak='shoes03'); b.rotation_euler=(0,0,math.radians(176)); b.location=(-.30,3.12 if not iyi else 3.18,0); oturt(b,.51 if not iyi else .52,.0)
    if not iyi: ofis_koltuk(-.30,3.10,20,(.35,.06,.05))
    else: [kutu((.55,.24,.03),(-.30,2.90+i*.24,.25*(i+1)),met((.7,.7,.72)),pah=.004) for i in(0,1)]; [arasi((-.30+s*.27,2.78,0),(-.30+s*.27,3.25,.52),.02,R((.75,.1,.02))) for s in(-1,1)]; [arasi((-.30+s*.27,3.28,0),(-.30+s*.27,3.25,1.15),.02,R((.75,.1,.02))) for s in(-1,1)]
    # sağ: aşırı yüklü priz ve ısıtıcı
    PR=R(BEYAZ,.35)
    if not iyi:
        kutu((.34,.07,.045),(1.05,.35,.025),PR,don=(0,0,12),pah=.01); [kutu((.045,.05,.05),(0.92+i*.075,.32+i*.016,.07),R(SY),pah=.01) for i in range(4)]
        KS=R(SY,.5); [hortum([(0.92+i*.075,.32+i*.016,.09),(.95+i*.14,.12-.05*i,.09),(1.0+i*.25,-.1+.1*i,.012),(1.45+i*.12,.9,.012)],.008,KS) for i in range(4)]
        kutu((.52,.18,.42),(1.72,1.15,.27),R(BEYAZ,.4),pah=.03); [kutu((.44,.01,.025),(1.72,1.055,.15+i*.06),isik('is',(1,.22,.03),7),pah=0) for i in range(5)]; [kutu((.03,.16,.3),(2.0,1.15,.2+.05*i),R((.75,.76,.72)),pah=0) for i in range(1)]; kutu((.36,.27,.22),(2.0,.78,.11),R((.62,.60,.52),.8),don=(0,0,15)); [kutu((.21,.29,.02),(1.98,.78,.23+i*.02),R(BEYAZ),don=(0,0,15+4*i),pah=0) for i in range(3)]
        hortum([(-.66,1.3,.5),(-.62,.9,.012),(-.55,.35,.012),(.05,.62,.012),(.45,.20,.012),(.86,.30,.02)],.010,KS)
        for i in range(3): koli((.52,.42,.36),(1.70+.03*i,3.45,.18+i*.365),4*i)
        koli((.45,.4,.34),(2.28,3.35,.17),-8); koli((.40,.36,.3),(1.15,3.40,.15),9)
    else:
        kutu((.30,.012,.08),(1.6,4.13,.35),PR); kutu((.9,.5,1.1),(2.35,1.6,.55),D,pah=.01)
    silindir(.14,.3,(.95,3.85,.15),R((.70,.70,.68),.6),r2=.17); [kure(.14,(.95+random.uniform(-.12,.12),3.85+random.uniform(-.1,.1),.6+i*.12),R((.03,.16,.05),.7),(1,1,.8)) for i in range(5)]
    dunya('interior.exr',.65,60); alan((-1.2,-1.6,2.9),(-.6,1.5,.6),110,1.5,(1,.97,.93)); alan((1.6,1.2,2.9),(.4,2.6,.6),90,1.5,(1,.97,.93)); kamera((.0,-4.3,2.75),(.12,1.9,.80),33)
    return bos_k(dict(durus=[[(-1.7,.4,.5),(-1.1,.8,1.45)],78,90],koltuk=[[(-.55,3.1,.2),(-.05,3.1,1.9)],60,110],cikis=[[(1.35,3.6,.1),(2.15,4,1.9)],66,90],priz=[[(.85,.3,0),(1.25,.35,.15)],58,50],isitici=[[(1.45,1.1,.05),(2.0,1.1,.48)],62,60],kablo=[[(-.5,.4,0),(.45,.3,0)],84,50])),{}

# ---------------------------------------------------------------- vakalar
def yardimci(x,y,don,c=(.35,.12,.08),cilt='middleage_caucasian_male',poz=EGIL,**k): a=tulum(cilt,c,poz,1,**k); dik(a,x,y,don); return a
def ilk_canta(x,y): 
    kutu((.38,.26,.22),(x,y,.11),R((.02,.32,.13),.45),pah=.03); kutu((.14,.02,.02),(x,y,.235),R(SY)); [kutu((a,b_,.004),(x,y-.02,.222),R(BEYAZ),pah=0) for a,b_ in((.12,.035),(.035,.12))]
def kisi_yer(k,**y): k['yer']=json.dumps(y); return k
def otur_yere(k,x,y,don,h=.42,m=None):
    kutu((.46,.42,.06),(x,y,h),m or R((.06,.16,.32),.5),pah=.01); [kutu((.035,.035,h),(x+a*.2,y+b_*.18,h/2),met((.35,.36,.38))) for a in(-1,1) for b_ in(-1,1)]
    k.rotation_euler=(0,0,math.radians(don)); k.location=(x,y,0); oturt(k,0,0); z=nokta(k,'pelvis.L',ek(k,'pelvis.L____head')).z; k.location.z+=h+.115-z; bpy.context.view_layer.update(); giydir(k)
def pres(x,y,calisir,kilitli,koruma=False,strok=.0):
    G_=R((.06,.20,.34),.4); C_=met((.62,.63,.65),.25); K_=R(SY,.5); kutu((1.25,.75,.80),(x,y,.40),G_,pah=.03); kutu((1.05,.62,.10),(x,y-.06,.86),C_,pah=.008); kutu((1.25,.30,1.45),(x,y+.30,1.50),G_,pah=.03); kutu((1.25,.85,.62),(x,y+.02,1.98),G_,pah=.05); kutu((.60,.42,.36),(x,y-.10,1.52-strok),C_,pah=.01); kutu((.42,.34,.06),(x,y-.12,.94),met((.35,.35,.37)),pah=.006); [arasi((x+s*.24,y-.10,1.3),(x+s*.24,y-.10,1.85),.03,C_) for s in(-1,1)]
    for i in range(7): kutu((.09,.006,.12),(x-.52+i*.173,y-.415,1.76),R((.85,.60,.02) if i%2 else SY,.5),don=(0,22,0),pah=0)
    kutu((.24,.12,.34),(x+.74,y-.42,1.18),R((.62,.63,.62),.4),pah=.015); silindir(.036,.035,(x+.74,y-.49,1.26),R((.75,.02,.02),.3),don=(90,0,0)); silindir(.05,.008,(x+.74,y-.482,1.26),R((.9,.65,.02)),don=(90,0,0)); silindir(.018,.02,(x+.74,y-.49,1.12),isik('l1',(.02,.6,.1) if calisir else (.6,.02,.02),4 if calisir else .3),don=(90,0,0)); arasi((x+.74,y-.42,1.02),(x+.60,y-.3,.6),.02,K_)
    if koruma: [kutu((1.1,.012,.62),(x,y-.44,1.28),cam('kr',(.9,.75,.15),.3,.1),pah=0)]; [kutu((1.12,.025,.03),(x,y-.44,z),R((.85,.60,.02))) for z in(.97,1.6)]
    if kilitli: halka(.03,.007,(x+.90,y-.45,1.32),C_,(90,0,0)); kutu((.065,.03,.055),(x+.90,y-.45,1.27),R((.75,.02,.02),.3),pah=.008); kutu((.09,.004,.14),(x+.90,y-.47,1.16),R((.9,.88,.8)),pah=0)
def makine_el(f):
    salon(7.4,4.6,4.0,(.64,.65,.62)); pres(.12,1.25,f=='kotu',f!='kotu',strok=.30 if f=='kotu' else .05); torna(2.6,3.4,True,0)
    kutu((.55,.40,.42),(-.95,1.15,.21),R((.12,.14,.16)),pah=.02); random.seed(1); [kutu((.12,.08,.02),(-.95+random.uniform(-.18,.18),1.15+random.uniform(-.12,.12),.43+.015*i),met(),don=(random.uniform(-20,20),random.uniform(-20,20),random.uniform(0,90)),pah=.002) for i in range(12)]
    if f=='kotu':
        k=tulum('young_caucasian_male',poz={**AYAKTA,'spine05':(18,0,8),'head':(6,-30,0),'upperarm01.R':[('z',10),('x',-74)],'lowerarm01.R':[('x',-14)],'upperarm01.L':[('z',-40),('x',-46)],'lowerarm01.L':[('x',-70)],'jaw':(12,0,0)},ciltcarp=(.94,.86,.84),ter=.3); dik(k,-.50,.72,118); yardimci(.98,.05,-120,poz={**AYAKTA,'upperarm01.L':[('z',-30),('x',-78)],'upperarm01.R':[('z',30),('x',-60)],'lowerarm01.L':[('x',-30)]})
    else:
        k=tulum('young_caucasian_male',poz={**OTUR,'el.R':'gogus','spine05':(8,0,0)},goz=.8 if f=='kesik' else 1,ciltcarp=(.92,.88,.87) if f=='kesik' else (1,.95,.92)); otur_yere(k,-.12,-.55,6); 
        w=nokta(k,'wrist.R',ek(k,'wrist.R____head')); h=nokta(k,'wrist.R',ek(k,'wrist.R____head')+np.array([0,0,0])); kure(.062,(w.x+.035,w.y-.02,w.z+.02),R((.86,.86,.83),.95,kabar=.6,kabar_olcek=120),(1.25,.9,1)); arasi(w+Vector((.03,0,.02)),w+Vector((-.05,.03,-.03)),.046,R((.86,.86,.83),.95,kabar=.6,kabar_olcek=120))
        ekip(-.88,-.35,78) if f=='iyi' else yardimci(-.86,-.35,78); ilk_canta(.52,-.85)
    isiklar(1.05); kamera((.02,-4.3,1.75),(.02,.2,1.0),35); return kisi_yer(k,pres=[.12,.9,1.3],dugme=[.86,.8,1.2]),{}
def forklift_kaza(f):
    salon(8.4,7.0,4.4); raf_sis(-2.75,-.5,3,tohum=3); raf_sis(2.75,-.5,3,tohum=5); forklift(-.05,2.55,0,forklift_yuk(4) if f=='kotu' else None,catal=.35 if f=='kotu' else .02,surucu=f=='kotu',far=f=='kotu')
    if f!='kotu': [ (palet(1.35,3.6,0),) ]; [koli((.48,.46,.36),(1.35+a,3.6+b_,.30+i*.365)) for i in range(3) for a in(-.25,.25) for b_ in(-.24,.24)]
    k=isci('young_caucasian_male',gom=(.30,.12,.10),pan=(.13,.14,.18),yel=None,bar=None,poz={**YAT,'upperleg01.R':(-12,0,-12),'lowerleg01.R':(26,0,0)},goz=.7 if f!='iyi' else 1,ciltcarp=(.93,.87,.85)); bas(k,.02,-.55,5)
    if f=='kotu': yardimci(-.86,-.30,82); baret_yer(.55,.05)
    else:
        T_=R(SARI,.6); [kutu((.2,.16,.14),(-.05+s_*.47,3.75,.07),T_,don=(-18,0,0),pah=.02) for s_ in(-1,1)]; serit([(-1.35,-2.0),(-1.4,.35),(1.4,.35),(1.35,-2.0)])
        if f=='iyi': battaniye(-.32,.36,-1.45,-.45,sade('batt',(.45,.08,.06),.95,kabar=.8,kabar_olcek=500)); ekip(-.80,-.05,86)
        else: yardimci(-.84,-.20,84)
        ilk_canta(.62,-.25)
    isiklar(1.05); kamera((.0,-3.5,3.7),(.0,.45,.38),27); return kisi_yer(k,forklift=[-.05,1.8,1.3]),{}
def boya_yangini(f):
    salon(7.4,4.6,4.0,(.60,.60,.58),serit_=False); random.seed(7)
    D=R((.10,.18,.26),.4); [kutu((1.9,.45,.03),(-1.35,4.2,.35+i*.55),D) for i in range(4)]; [kutu((.04,.45,2.2),(-1.35+s*.95,4.2,1.1),D) for s in(-1,1)]
    for i in range(3):
        for j in range(6): silindir(.10,.22,(-2.1+j*.3,4.15,.48+i*.55),R(random.choice([(.5,.05,.04),(.05,.2,.4),(.7,.5,.05),(.75,.75,.72),(.05,.3,.15)]),.3)); 
    kutu((.9,.7,.8),(.15,2.2,.40),met((.40,.42,.44),.5),pah=.01); [silindir(.09,.20,(-.10+i*.24,2.1,.90),R(c,.3)) for i,c in enumerate(((.05,.2,.4),(.5,.05,.04)))]
    silindir(.20,.52,(.12,1.05,.26),met((.30,.31,.33),.5) if f!='sondu' else R((.05,.05,.05),.9)); tup(1.15,4.4,.75); tup_isareti(1.15,4.5,1.75); cikis(2.2,4.52)
    if f=='kotu': alevler(.12,1.05,.40,.55,1.1,1.)
    if f!='sondu':
        k=tulum('young_caucasian_male',(.30,.31,.33),poz={**AYAKTA,'spine05':(-6,0,0),'head':(10,0,0),'upperarm01.L':[('z',-44),('x',-62)],'upperarm01.R':[('z',44),('x',-56)],'lowerarm01.L':[('x',-50)],'lowerarm01.R':[('x',-50)]}); dik(k,-.62,.75,58)
    else: k=tulum('young_caucasian_male',(.30,.31,.33),poz=AYAKTA); dik(k,-.72,.65,30); kure(.42,(.12,1.05,.02),R((.80,.81,.80),.98,kabar=1,kabar_olcek=40),(1.2,1,.06)); tup(.62,.45,0)
    isiklar(.55 if f=='kotu' else 1.0); kamera((.05,-3.7,1.75),(.05,1.2,.95),33); return kisi_yer(k,ates=[.12,1.05,.75],tup=[1.15,4.4,1.1],raf=[-1.3,4.1,1.1]),{}
def pano_bakim(f):
    salon(7.0,3.6,3.6,(.66,.67,.66),serit_=False); G_=R((.66,.67,.64),.45); 
    for i in range(3):
        x=-1.05+i*.85+.15; kutu((.82,.5,2.05),(x,3.30,1.03),G_,pah=.012); kutu((.05,.03,.16),(x+.33,3.03,1.15),R(SY)); [silindir(.018,.02,(x-.2+j*.1,3.04,1.75),isik('p%d%d'%(i,j),c,4 if f=='kotu' else .2),don=(90,0,0)) for j,c in enumerate(((.7,.02,.02),(.8,.6,.02),(.02,.5,.08)))]
    kutu((.74,.02,1.86),(-.32,2.76,1.03),G_,don=(0,0,72),pah=.004); kutu((.72,.02,1.8),(-.05,3.03,1.03),R((.10,.10,.11),.6),pah=0); [kutu((.09,.05,.16),(-.28+j*.115,3.0,1.45),R(SY),pah=.006) for j in range(5)]; [hortum([(-.28+j*.115,2.98,1.36),(-.30+j*.12,2.95,1.0),(-.22+j*.09,2.98,.4)],.012,R(c,.5)) for j,c in enumerate(((.6,.02,.02),(.02,.1,.5),(.7,.6,.02),(.25,.12,.05),(.02,.35,.1)))]
    kutu((1.6,1.0,.012),(0,1.9,.006),R((.05,.06,.07),.9,kabar=.6,kabar_olcek=90),pah=0)
    if f!='kotu':
        halka(.035,.008,(.42,2.98,1.12),met(),(90,0,0)); kutu((.08,.035,.07),(.42,2.98,1.06),R((.75,.02,.02),.3),pah=.01); kutu((.11,.004,.17),(.42,2.96,.93),R((.9,.88,.8)),pah=0)
    k=tulum('young_caucasian_male2',(.10,.16,.28),poz={**YAT,'upperarm01.R':[('z',30),('x',-10)]},goz=0 if f!='iyi' else 1,ciltcarp=(.90,.86,.89) if f!='iyi' else (1,.95,.92))
    if f=='iyi': ortu(.85,2.1,(0,-.35),sade('batt0',(.12,.20,.32),.95,kabar=.8,kabar_olcek=500),z=.008,kirisik=.006)
    bas(k,0,-.35,3,.01 if f=='iyi' else 0); kutu((.03,.20,.025),(.52,.15,.013),R((.75,.05,.02),.4),don=(0,0,35)); arasi((.56,.28,.012),(.62,.40,.012),.006,met())
    yardimci(-.86,.15,82) if f!='iyi' else ekip(-.82,.10,84)
    if f!='kotu': kutu((.42,.30,.16),(.72,-.45,.08),sade('oed',(.02,.35,.14),.45),pah=.03); kutu((.20,.02,.02),(.72,-.45,.175),R(SY)); [kutu((a,b_,.004),(.72,-.51,.163),R(BEYAZ),pah=0) for a,b_ in((.10,.03),(.03,.10))]
    dunya('interior.exr',.6,60); alan((-1.6,-2,3.4),(0,.4,.3),130,1.5,(1,.97,.93)); alan((1.6,.6,3.4),(0,1.6,.6),110,1.5,(1,.97,.93)); kamera((.0,-3.2,3.5),(.0,.80,.42),27); return kisi_yer(k,pano=[-.05,2.95,1.3]),{}
def kimyasal_goz(f):
    salon(7.0,3.4,3.6,(.72,.76,.76),serit_=False,alt=(.45,.56,.58)); A=met((.66,.67,.69),.3); tasiyici(2.75,-2.6,.1,.88,A,.7); [kimyasal_bidon(-2.2+i*.36,2.75,.90,True) for i in range(4)]
    # göz yıkama istasyonu
    x,y=.72,2.7; silindir(.03,1.0,(x,y,.5),R((.02,.30,.13),.4)); silindir(.20,.07,(x,y-.05,1.0),R((.03,.36,.16),.35),r2=.24); silindir(.21,.005,(x,y-.05,1.037),cam('su',(.8,.92,1),.6,.03)); [arasi((x+s*.07,y-.05,1.02),(x+s*.07,y-.05,1.13),.012,met()) for s in(-1,1)]; [hortum([(x+s*.07,y-.05,1.13),(x+s*.05,y-.05,1.25),(x+s*.01,y-.05,1.20)],.010,cam('sj',(.85,.95,1),.5,.03)) for s in(-1,1)]; levha_(x,3.32,1.75,.30,.30,R((.02,.38,.16),.4),lambda a,b_,c:[kutu((.18,.004,.05),(a,b_,c),R(BEYAZ),pah=0),kutu((.05,.004,.18),(a,b_,c),R(BEYAZ),pah=0)])
    if f=='kotu':
        k=tulum('young_caucasian_female' if False else 'young_caucasian_male',(.20,.32,.34),poz={**AYAKTA,'spine05':(14,0,0),'head':(10,0,0),'upperarm01.L':[('z',-24),('x',-66)],'upperarm01.R':[('z',24),('x',-66)],'lowerarm01.L':[('x',-118),('y',18)],'lowerarm01.R':[('x',-118),('y',-18)]},goz=0,leke=((1,.45,.4),.6)); dik(k,-.12,1.0,4); birik(-.20,.35,(.42,.26),(.20,.42,.30)); q=bagla('bid',yeniler(lambda:kimyasal_bidon(0,0,0,True)),(.36,.45,.09),(90,0,40)); yardimci(-1.10,1.55,70,poz={**AYAKTA,'upperarm01.L':[('z',-26),('x',-60)]})
    elif f=='yikama':
        k=tulum('young_caucasian_male',(.20,.32,.34),poz={**AYAKTA,'spine05':(46,0,0),'spine03':(18,0,0),'head':(4,0,0),'upperarm01.L':[('z',-22),('x',-40)],'upperarm01.R':[('z',22),('x',-40)],'lowerarm01.L':[('x',-30)],'lowerarm01.R':[('x',-30)]},goz=.9); dik(k,.66,1.98,176); a=yardimci(-.18,1.95,95,poz={**EGIL,'spine05':(16,0,0)}); gozluk(a); birik(-.20,.35,(.42,.26),(.20,.42,.30)); serit([(-.95,-.25),(-.2,-.45),(.6,-.25)])
    else:
        k=tulum('young_caucasian_male',(.20,.32,.34),poz=OTUR,goz=.95,leke=((1,.6,.55),.35)); otur_yere(k,-.02,.55,4); a=ekip(-.86,.75,80); kutu((.21,.30,.02),(.46,.25,.45),R(BEYAZ)); tasiyici(.25,.28,.68,.43,A,.4); kimyasal_bidon(.55,.30,.45,True)
    dunya('interior.exr',.7,60); alan((-1.6,-2,3.4),(0,.8,.8),120,1.5,(1,.98,.96)); alan((1.6,.6,3.4),(.4,2,1),90,1.5,(1,.98,.96)); kamera((.0,-3.2,1.75),(.05,1.2,.98),28); return kisi_yer(k,dokulme=[-.10,.40,.02],dus=[.72,2.65,1.2]),{}
def merdiven_dusme(f):
    salon(7.4,4.4,4.0,(.70,.68,.62)); D=R((.40,.42,.44),.4); [kutu((3.4,.6,.04),(0,4.0,.3+i*.75),D) for i in range(5)]; [kutu((.05,.6,3.4),(-1.7+i*1.13,4.0,1.7),D) for i in range(4)]; random.seed(3)
    for i in range(4):
        for j in range(6): koli((random.uniform(.34,.46),.42,random.uniform(.25,.42)),(-1.42+j*.56,3.95,.32+i*.75+.18),random.uniform(-4,4))
    merdiven(.62,1.55,0,yat=((0,84,28),.20)) if f!='iyi' else merdiven(1.5,3.2,20)
    k=tulum('middleage_caucasian_male',(.13,.24,.20),poz={**YAT,'upperarm01.L':[('z',-50),('x',-6)],'upperleg01.L':(-14,0,10),'lowerleg01.L':(24,0,0)},goz=.65 if f=='kotu' else .95,ciltcarp=(.95,.90,.88)); bas(k,-.02,-.35,4); 
    if f=='kotu': koli((.40,.34,.26),(-.62,.95,.13),24); koli((.36,.30,.22),(.30,1.15,.11),-30); yardimci(-.92,.02,80,poz={**EGIL,'spine05':(34,0,0),'upperarm01.R':[('z',10),('x',-72)]})
    else:
        a=tulum('young_caucasian_male2',(.35,.12,.08),{**EGIL,'spine05':(50,0,0),'spine03':(16,0,0),'upperleg01.L':[('x',-92)],'upperleg01.R':[('x',-10)],'lowerleg01.L':[('x',92)],'lowerleg01.R':[('x',96)],'upperarm01.L':[('z',-12),('x',-58)],'upperarm01.R':[('z',12),('x',-58)],'head':(10,0,0)}); dik(a,.02,.98,2); serit([(-1.25,-1.5),(-1.3,.7)])
        if f=='iyi': battaniye(-.34,.36,-1.35,-.35,sade('batt',(.45,.08,.06),.95,kabar=.8,kabar_olcek=500)); ekip(-.86,-.35,84); kutu((.48,1.9,.04),(.78,-.35,.03),R((.85,.45,.02),.5),pah=.02)
    isiklar(1.05); kamera((.0,-3.3,3.6),(.0,.50,.30),27); return kisi_yer(k,merdiven=[.65,1.55,.3] if f!='iyi' else [1.4,3.1,1.0]),{}
def gurultu_makine(f):
    salon(7.4,4.4,4.0,(.62,.64,.64)); iyi=f=='iyi'; x=.75; y=2.3; G_=R((.10,.26,.36),.4); C_=met()
    # kesim makinesi
    kutu((1.5,.9,.85),(x,y,.43),G_,pah=.03); kutu((1.5,.8,.04),(x,y,.88),C_); silindir(.30,.01,(x-.05,y-.05,.98),C_,don=(90,0,0)); kutu((.5,.35,.4),(x+.45,y+.1,1.15),G_,pah=.03); silindir(.12,.4,(x+.45,y+.15,1.55),R(SY,.5),don=(0,90,0)); [kutu((.12,2.2,.03),(x-1.25+.17*i,y+.1,.88),C_) for i in range(2)]
    if iyi:
        kutu((1.7,1.1,1.05),(x,y,1.42),cam('kb',(.70,.80,.84),.30,.08),pah=.01); [arasi((x+a*.85,y+b_*.55,.88),(x+a*.85,y+b_*.55,1.96),.025,R((.75,.76,.75),.4)) for a in(-1,1) for b_ in(-1,1)]; kutu((1.75,1.15,.10),(x,y,2.0),R((.35,.37,.38),.95,kabar=1,kabar_olcek=60),pah=.01)
    else:
        random.seed(3); K_=isik('kiv',(1,.45,.08),10)
        for i in range(24): a=random.uniform(.1,.9); d=random.uniform(.05,.4); q=Vector((x-.30-d*math.cos(a),y-.12,.98+d*math.sin(a)-.6*d*d)); arasi(q,q+Vector((-.03,0,.008)),.0025,K_,n=6)
    levha_(-1.35,4.32,1.75,.42,.42,R(BEYAZ,.5),lambda a,b_,c:silindir(.18,.006,(a,b_,c),R((.02,.16,.45),.4),don=(90,0,0))); yazi('KULAKLIK',(-1.35,4.30,1.42),.09,R(SY))
    k=tulum('middleage_caucasian_male',(.13,.20,.30),poz={**AYAKTA,'head':(8,8,0),'upperarm01.R':[('z',30),('x',-50)],'lowerarm01.R':[('x',-134),('y',-6)],'upperarm01.L':[('z',-30),('x',-6)]} if not iyi else {**AYAKTA,'head':(4,-10,0)},ciltcarp=(1,.94,.9)); dik(k,-.34,1.0,10); 
    if iyi: kulaklik(k)
    if iyi: a=yardimci(-1.15,1.5,52,(.30,.32,.34),'young_caucasian_male',poz={**AYAKTA,'upperarm01.L':[('z',-20),('x',-44)],'lowerarm01.L':[('x',-60)]}); kulaklik(a,SARI); kutu((.07,.03,.16),(-.78,1.35,1.18),R(SARI,.4),pah=.008)
    isiklar(1.0); kamera((.05,-3.1,1.6),(.08,1.3,1.05),29); return kisi_yer(k,makine=[x,1.9,1.1],levha=[-1.35,4.3,1.7]),{}
def toz_kesim(f):
    salon(7.4,4.6,4.0,(.62,.60,.55),serit_=False); iyi=f=='iyi'; A=met((.45,.46,.48),.5); tasiyici(1.75,-.55,1.35,.80,A,.75); TS=R((.62,.60,.56),.8,kabar=.4,kabar_olcek=80); kutu((1.5,.55,.05),(.45,1.72,.85),TS,pah=.004); [kutu((1.2,.5,.05),(-1.7,3.6,.05+i*.055),TS,don=(0,0,2*i),pah=.003) for i in range(9)]
    S_=R((.02,.20,.24),.4); silindir(.045,.28,(.12,1.42,.98),S_,don=(70,0,10)); silindir(.12,.006,(.12,1.62,.92),R((.16,.13,.11),.9),don=(0,90,0))
    k=tulum('young_caucasian_male',(.20,.24,.24),poz={**UZAN,'spine05':(24,0,0),'head':(14,0,0)},leke=((.62,.60,.56),.5) if not iyi else None); dik(k,-.42,1.18,118)
    if not iyi: duman((.25,1.55,1.05),(1.9,1.1,1.5),1.5); duman((.1,2.4,1.7),(5.5,3.4,2.8),.22); [setattr(n.inputs['Color'],'default_value',(.90,.88,.84,1)) for m_ in bpy.data.materials if m_.name.startswith('duman') for n in m_.node_tree.nodes if n.type=='PRINCIPLED_VOLUME']; [kure(random.uniform(.05,.2),(random.uniform(-.8,1.4),random.uniform(.9,1.5),0),R((.66,.64,.60),.98),(1.4,1.2,.08)) for i in range(14)]
    else:
        maske_toz(k); gozluk(k); hortum([(.35,1.75,.95),(.55,2.0,1.35),(.85,2.6,1.6),(1.5,3.4,1.3)],.07,R((.18,.19,.20),.6)); silindir(.13,.12,(.33,1.72,.96),R(GR),don=(60,0,-30),r2=.07); kutu((.6,.6,1.3),(1.7,3.6,.65),R((.75,.36,.03),.4),pah=.03); hortum([(-.2,1.35,.05),(-.1,1.38,.5),(.05,1.45,.95)],.01,R(MAVI)); birik(.35,1.1,(.40,.18),(.18,.19,.19))
    isiklar(.95); kamera((.0,-3.0,1.65),(.05,1.4,1.0),29); return kisi_yer(k,tezgah=[.5,1.6,.9],toz=[.75,2.0,1.7]),{}
def bel_incinme(f):
    salon(7.4,5.0,4.0,(.66,.68,.66)); raf_sis(2.45,.2,2,tohum=5); iyi=f=='iyi'
    if f=='kotu':
        k=tulum('middleage_caucasian_male',(.13,.24,.20),poz={**AYAKTA,'spine05':(40,0,0),'spine03':(14,0,0),'head':(-14,0,0),'upperarm01.R':[('z',26),('x',30)],'lowerarm01.R':[('x',-82),('y',-26)],'upperarm01.L':[('z',-14),('x',-60)],'lowerarm01.L':[('x',-10)],'upperleg01.L':(-14,0,4),'lowerleg01.L':(14,0,0)},goz=.55); dik(k,-.10,.75,38); koli((.62,.46,.42),(.52,.32,.21),10); koli((.62,.46,.42),(.95,1.6,.21),4); koli((.62,.46,.42),(.95,1.6,.64),-3)
    elif f=='dinlen':
        k=tulum('middleage_caucasian_male',(.13,.24,.20),poz={**YAT,'upperleg01.L':(-52,0,2),'lowerleg01.L':(96,0,0),'upperleg01.R':(-52,0,-2),'lowerleg01.R':(96,0,0)},goz=.9); ortu(.85,2.1,(0,.15),sade('batt0',(.12,.20,.32),.95,kabar=.8,kabar_olcek=500),z=.008,kirisik=.006); bas(k,0,.15,3,.01); yardimci(-.90,.55,82); koli((.62,.46,.42),(.95,1.6,.21),4); koli((.62,.46,.42),(.95,1.6,.64),-3)
    else:
        k=tulum('middleage_caucasian_male',(.13,.24,.20),poz={**AYAKTA,'upperarm01.L':[('z',-14),('x',-44)],'upperarm01.R':[('z',14),('x',-44)],'lowerarm01.L':[('x',-46)],'lowerarm01.R':[('x',-46)],'upperleg01.L':(-12,0,3)}); dik(k,-.40,1.30,62)
        T_=R((.75,.10,.02),.4); kutu((1.1,.55,.05),(.52,1.62,.14),T_,pah=.01); [arasi((-.0,1.62+s*.22,.14),(-.06,1.62+s*.22,1.02),.016,met()) for s in(-1,1)]; arasi((-.06,1.40,1.02),(-.06,1.84,1.02),.018,R(SY)); [silindir(.065,.04,(.52+a*.42,1.62+s*.22,.065),R(SY),don=(90,0,0)) for a in(-1,1) for s in(-1,1)]; [koli((.62,.46,.42),(.55,1.62,.38+i*.425),2) for i in range(2)]
    if f=='dinlen': isiklar(1.05); kamera((.0,-2.6,3.4),(.0,.55,.25),28)
    else: isiklar(1.05); kamera((.0,-3.4,1.65),(.10,1.0,.92),29)
    return kisi_yer(k,koli=[.52,.32,.25] if f=='kotu' else [.95,1.6,.5] if f=='dinlen' else [.55,1.6,.5]),{}
def taciz_ofis(f):
    zemin('WoodFloor041_2K-JPG',2.0,boy=20,puruz=.45,carp=(.95,.85,.75)); tavan(3,(.78,.78,.76)); kutu((7.2,.1,3),(0,3.4,1.5),R((.70,.72,.72),.9),pah=0); kutu((7.2,.03,.1),(0,3.33,.05),R(BEYAZ,.5)); M_=mat('masa',P+'Wood027_2K-JPG/Wood027_2K_Color.jpg',puruz=.35,carp=(1,.85,.65))
    kutu((1.9,.02,1.2),(-.9,3.33,1.75),cam('pen',(.55,.70,.82),1,.05),pah=0); [kutu((.05,.05,1.25),(-.9+a*.95,3.31,1.75),R(BEYAZ)) for a in(-1,0,1)]; [kutu((1.95,.05,.05),(-.9,3.31,1.75+a*.62),R(BEYAZ)) for a in(-1,1)]
    D=R((.60,.62,.63),.4); kutu((1.1,.45,1.5),(1.55,3.05,.75),D,pah=.01); [kutu((.10,.28,.32),(1.15+i*.12,3.0,1.66),R(c,.5),pah=.004) for i,c in enumerate(((.55,.05,.04),(.05,.2,.45),(.06,.3,.12),(.05,.2,.45),(.7,.5,.05)))]
    KD=[g('female_casualsuit01',carp=(.20,.30,.42),alt=(.12,.12,.16))]
    if f=='kotu':
        k=kisi('young_caucasian_female',KD,{**OTUR,'spine05':(14,0,0),'head':(24,0,0),'neck01':(8,0,0)},.7,sac='ponytail01',sacrenk=KOYU,ayak='shoes03'); k.rotation_euler=(0,0,math.radians(10)); ofis_koltuk(-.10,.62,10); k.location=(-.10,.55,0); oturt(k,0,0); z=nokta(k,'pelvis.L',ek(k,'pelvis.L____head')).z; k.location.z+=.58-z
        b=kisi('middleage_caucasian_male',[g('male_casualsuit03',carp=(.30,.31,.34),alt=(.08,.08,.10))],{**AYAKTA,'spine05':(16,0,0),'head':(8,0,0),'jaw':(16,0,0),'upperarm01.R':[('z',14),('x',-78)],'lowerarm01.R':[('x',-18)],'upperarm01.L':[('z',-46),('x',-20)],'lowerarm01.L':[('x',-60)]},1,sac='short02',sacrenk=KOYU,ayak='shoes01',ciltcarp=(1,.84,.78)); b.rotation_euler=(0,0,math.radians(58)); b.location=(-.92,1.05,0); oturt(b,0,.01)
        tasiyici(1.35,.35,1.65,.73,M_,.7); monitor_(1.0,1.45,.75,-14); [kutu((.22,.30,.03),(.62+.02*i,1.25,.765+i*.03),R(BEYAZ if i%2 else (.7,.62,.4)),don=(0,0,6*i-14),pah=.002) for i in range(8)]
    else:
        k=kisi('young_caucasian_female',KD,{**OTUR,'spine05':(4,0,0),'head':(2,-14,0)},1,sac='ponytail01',sacrenk=KOYU,ayak='shoes03'); ofis_koltuk(.42,.90,-16); k.rotation_euler=(0,0,math.radians(-16)); k.location=(.42,.83,0); oturt(k,0,0); z=nokta(k,'pelvis.L',ek(k,'pelvis.L____head')).z; k.location.z+=.58-z
        b=kisi('old_caucasian_female',[g('female_casualsuit01',carp=(.62,.60,.54),alt=(.14,.16,.2))],{**OTUR,'spine05':(8,0,0),'head':(4,16,0),'upperarm01.R':[('z',12),('x',-44)],'lowerarm01.R':[('x',-60)],'el.R':'sark'},1,sac='short04' if False else 'rehmanpolanski_hair_bun_brown',sacrenk=GRI,ayak='shoes04'); ofis_koltuk(-.52,1.00,28,(.05,.16,.18)); b.rotation_euler=(0,0,math.radians(28)); b.location=(-.52,.93,0); oturt(b,0,0); z=nokta(b,'pelvis.L',ek(b,'pelvis.L____head')).z; b.location.z+=.58-z
        silindir(.32,.03,(-.05,.10,.46),M_); silindir(.03,.44,(-.05,.10,.23),met()); silindir(.2,.02,(-.05,.10,.01),met()); [silindir(.033,.085,(-.15+i*.2,.10,.52),cam('su%d'%i,(.8,.92,1),.5,.03)) for i in(0,1)]; kutu((.15,.21,.012),(-.05,.28,.482),R(BEYAZ),don=(0,0,10),pah=.002)
    dunya('interior.exr',.75,60); alan((-1.8,-1.4,2.7),(0,.8,.9),95,1.5,(1,.97,.93)); alan((1.6,.0,2.8),(0,1,.9),55,1.5,(1,.95,.9)); kamera((.0,-2.7,1.45),(-.05,.95,.90),29)
    n=lambda o:list(nokta(o,'head',ek(o,'head____head'))); return kisi_yer(k,diger=n(b)),{}
def yol_isg():
    salon(8.4,8.6,4.4); raf_sis(-2.75,.6,4,tohum=3); torna(2.5,3.4,True,-90); torna(2.5,6.2,True,-90); cikis(0,8.5)
    a=isci('middleage_caucasian_male',gom=(.16,.2,.27),yel=(.05,.36,.16),poz={**AYAKTA,'upperleg01.L':(-20,0,3),'lowerleg01.L':(10,0,0),'upperleg01.R':(16,0,-3),'lowerleg01.R':(8,0,0)},bar=BY); dik(a,-.42,2.3,180); b=isci('young_caucasian_male2',gom=(.10,.22,.16),yel=(.05,.36,.16),bar=BY,poz={**AYAKTA,'upperleg01.R':(-20,0,-3),'lowerleg01.R':(10,0,0),'upperleg01.L':(16,0,3),'head':(0,-24,0)}); dik(b,.42,2.6,184)
    isiklar(1.05); kamera((.05,-4.6,1.7),(.0,3,1.75),27)
SK3=dict(av_depo=['kotu','iyi'],av_atolye=['kotu','iyi'],av_ofis=['kotu','iyi'],makine_el=['kotu','kesik','iyi'],forklift_kaza=['kotu','guvenli','iyi'],boya_yangini=['kotu','uzak','sondu'],pano_bakim=['kotu','kesik','iyi'],kimyasal_goz=['kotu','yikama','iyi'],merdiven_dusme=['kotu','guvenli','iyi'],gurultu_makine=['kotu','iyi'],toz_kesim=['kotu','iyi'],bel_incinme=['kotu','dinlen','iyi'],taciz_ofis=['kotu','iyi'])
def sb3(k):
    y=json.loads(k['yer'])
    if 'yok' in k: return {a:alan2(k,[Vector(q) for q in p],w,h) for a,(p,w,h) in y.items()}
    r={a:alan2(k,[Vector(p)],78,78) for a,p in y.items()}; r['isci']=alan2(k,[nokta(k,b,ek(k,b+'____head')) for b in('head','spine03')],80,100); return r
if __name__=='__main__':
    if sys.argv[1]=='yol': temizle(); yol_isg(); cek(os.environ['CIKTI']+'yol.png',*((270,480,24) if HIZLI else (720,1280,40)))
    else: calistir(globals(),SK3,sb3)
