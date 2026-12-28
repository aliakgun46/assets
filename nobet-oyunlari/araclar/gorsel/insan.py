import bpy, json, os, math, numpy as np
from mathutils import Matrix, Vector
from paket import oku, A
KAT=json.load(open(A+'catalog.json')); IDX=json.load(open(A+'web/index.json'))['targets']
BM,BA=oku('base.pack'); V0=BA['positions'].reshape(-1,3).astype(float)
def hedef(ad):
    m,a=oku('web/targets/'+IDX[ad]); o,n,s=m['targets'][ad] if ad in m['targets'] else list(m['targets'].values())[0]
    d=np.zeros_like(V0); f=lambda c:np.cumsum((a[c+'lo'].astype(np.int64)|a[c+'hi'].astype(np.int64)<<8)[o:o+n]).astype(np.uint16).astype(np.int16)*s
    i=np.cumsum(a['idx'][o:o+n].astype(np.int64)); d[i]=np.stack([f('x'),f('y'),f('z')],1); return d
def govde(cins='male',yas='young',kilo='averageweight',kas='averagemuscle',irk='caucasian',ek=()):
    v=V0.copy()
    yk={'young':[('young',1)],'old':[('old',1)],'orta':[('young',.5),('old',.5)],'cocuk':[('child',1)]}[yas]
    for y,w in yk:
        v+=w*hedef(f'macrodetails/{irk}-{cins}-{y}')+w*hedef(f'macrodetails/universal-{cins}-{y}-{kas}-{kilo}')
    for ad,w in ek:
        d=w*hedef(ad.split('@')[0])
        if '@' in ad: d*=np.clip((V0[:,0] if ad.endswith('L') else -V0[:,0])/.15+.5,0,1)[:,None]
        v+=d
    return v
def eksen(ax,der):
    return np.array(Matrix.Rotation(math.radians(der),3,Vector(ax)))
def euler(r):  # (x,y,z) derece, karakter ekseninde: x sağ-sol, y yukarı, z ön
    return eksen((0,0,1),r[2])@eksen((0,1,0),r[1])@eksen((1,0,0),r[0])
def iskelet(v,poz):
    J={k:v[i].mean(0) for k,i in BM['joints'].items()}; G={}; B={b['name']:b for b in BM['bones']}
    def g(ad):
        if ad in G: return G[ad]
        b=B[ad]; R=np.eye(4); h=J[b['head']]
        P_=g(b['parent']) if b.get('parent') else np.eye(4); q=poz.get(ad)
        if isinstance(q,list):  # dünya ekseninde, sırayla: [('z',-40),('x',-20)]
            for e,d in q: R[:3,:3]=eksen({'x':(1,0,0),'y':(0,1,0),'z':(0,0,1)}[e],d)@R[:3,:3]
            c=(P_@np.append(h,1))[:3]; R[:3,3]=c-R[:3,:3]@c; G[ad]=R@P_; return G[ad]
        if isinstance(q,np.ndarray): R[:3,:3]=q; R[:3,3]=h-q@h
        elif q: R[:3,:3]=euler(q); R[:3,3]=h-R[:3,:3]@h
        G[ad]=P_@R; return G[ad]
    return np.stack([g(b['name']) for b in BM['bones']]),J
def deri(v,M,W):
    T=np.einsum('vb,bij->vij',W,M); return np.einsum('vij,vj->vi',T[:,:3,:3],v)+T[:,:3,3]
nB=len(BM['bones']); W0=np.zeros((len(V0),nB)); off=BA['wOff'].astype(int); sat=np.repeat(np.arange(len(V0)),np.diff(off)); np.add.at(W0,(sat,BA['wBone'].astype(int)),BA['wVal']); W0/=np.maximum(W0.sum(1,keepdims=True),1e-6)
def bl(v): return np.stack([v[:,0],-v[:,2],v[:,1]],1)*.1
def ag(ad,v,sizes,fv,fu,uv,mat,alt=1):
    m=bpy.data.meshes.new(ad); st=np.concatenate([[0],np.cumsum(sizes)[:-1]])
    m.vertices.add(len(v)); m.vertices.foreach_set('co',bl(v).ravel().astype(np.float32))
    m.loops.add(len(fv)); m.loops.foreach_set('vertex_index',fv.astype(np.int32))
    m.polygons.add(len(sizes)); m.polygons.foreach_set('loop_start',st.astype(np.int32))
    u=m.uv_layers.new(name='uv'); u.data.foreach_set('uv',uv.reshape(-1,2)[fu].ravel().astype(np.float32))
    m.update(calc_edges=True); m.validate(); m.polygons.foreach_set('use_smooth',[True]*len(m.polygons))
    o=bpy.data.objects.new(ad,m); bpy.context.collection.objects.link(o); m.materials.append(mat)
    if alt: s=o.modifiers.new('s','SUBSURF'); s.levels=s.render_levels=alt
    return o
def resim(yol,renk=True):
    i=bpy.data.images.load(yol,check_existing=True)
    if not renk: i.colorspace_settings.name='Non-Color'
    return i
def mat(ad,tex=None,renk=None,puruz=.6,normal=None,alfa=False,sss=0,metal=0,kabar=0,kabar_olcek=300,carp=None,ngu=1,leke=None,ter=0,kirisik=0,**k):
    m=bpy.data.materials.new(ad); m.use_nodes=True; n=m.node_tree; b=n.nodes['Principled BSDF']; L=n.links.new
    b.inputs['Roughness'].default_value=puruz; b.inputs['Metallic'].default_value=metal
    if renk: b.inputs['Base Color'].default_value=(*renk,1)
    if tex:
        t=n.nodes.new('ShaderNodeTexImage'); t.image=resim(tex); c=t.outputs['Color']
        if carp:
            x=n.nodes.new('ShaderNodeMix'); x.data_type='RGBA'; x.blend_type='MULTIPLY'; x.inputs[0].default_value=1; x.inputs[7].default_value=(*carp,1); L(c,x.inputs[6]); c=x.outputs[2]
        if leke:  # kızarıklık: (renk, miktar)
            no=n.nodes.new('ShaderNodeTexNoise'); no.inputs['Scale'].default_value=22; no.inputs['Detail'].default_value=3; co=n.nodes.new('ShaderNodeTexCoord'); L(co.outputs['Object'],no.inputs[0])
            r=n.nodes.new('ShaderNodeMapRange'); r.inputs[1].default_value=.42; r.inputs[2].default_value=.62; r.inputs[4].default_value=leke[1]; L(no.outputs[0],r.inputs[0])
            x=n.nodes.new('ShaderNodeMix'); x.data_type='RGBA'; x.blend_type='MULTIPLY'; L(r.outputs[0],x.inputs[0]); L(c,x.inputs[6]); x.inputs[7].default_value=(*leke[0],1); c=x.outputs[2]
        if ter: b.inputs['Coat Weight'].default_value=ter; b.inputs['Coat Roughness'].default_value=.18
        L(c,b.inputs['Base Color'])
        if alfa: L(t.outputs['Alpha'],b.inputs['Alpha'])
        if sss: b.inputs['Subsurface Weight'].default_value=sss; b.inputs['Subsurface Radius'].default_value=(1,.32,.16); b.inputs['Subsurface Scale'].default_value=.006
    ns=None
    if normal: t=n.nodes.new('ShaderNodeTexImage'); t.image=resim(normal,False); nm=n.nodes.new('ShaderNodeNormalMap'); nm.inputs['Strength'].default_value=ngu; L(t.outputs['Color'],nm.inputs['Color']); ns=nm.outputs[0]
    if kabar:
        co=n.nodes.new('ShaderNodeTexCoord'); no=n.nodes.new('ShaderNodeTexNoise'); no.inputs['Scale'].default_value=kabar_olcek; no.inputs['Detail'].default_value=6; L(co.outputs['Object'],no.inputs['Vector'])
        bu=n.nodes.new('ShaderNodeBump'); bu.inputs['Strength'].default_value=kabar; bu.inputs['Distance'].default_value=.002; L(no.outputs[0],bu.inputs['Height'])
        if ns: L(ns,bu.inputs['Normal'])
        ns=bu.outputs[0]
    if kirisik:
        co=n.nodes.new('ShaderNodeTexCoord'); mp=n.nodes.new('ShaderNodeMapping'); mp.inputs['Rotation'].default_value=(.3,.5,.6); mp.inputs['Scale'].default_value=(9,9,4); no=n.nodes.new('ShaderNodeTexNoise'); no.inputs['Scale'].default_value=1.3; no.inputs['Detail'].default_value=2.5; no.inputs['Distortion'].default_value=1.2; L(co.outputs['Object'],mp.inputs[0]); L(mp.outputs[0],no.inputs['Vector'])
        bu=n.nodes.new('ShaderNodeBump'); bu.inputs['Strength'].default_value=kirisik; bu.inputs['Distance'].default_value=.03; L(no.outputs[0],bu.inputs['Height'])
        if ns: L(ns,bu.inputs['Normal'])
        ns=bu.outputs[0]
    if ns: L(ns,b.inputs['Normal'])
    return m
T=A+'textures/'
def giy(v,M,dosya,m,alt=1,W=None,sis=0):
    me,a=oku(dosya); r=a['refs'].reshape(-1,3).astype(int); w=a['weights'].reshape(-1,3); of=a['offsets'].reshape(-1,3)
    sc=np.array([abs(v[int(s[0]),i]-v[int(s[1]),i])/s[2] for i,s in enumerate(me['scale'])]) if me.get('scale') else 1
    p=np.einsum('vk,vki->vi',w,v[r])+of*sc; ww=np.einsum('vk,vkb->vb',np.clip(w,0,None),W0[r]); ww/=np.maximum(ww.sum(1,keepdims=True),1e-6)
    o=ag(me['id'],deri(p,M,ww),a['faceSizes'],a['faceVerts'],a['faceUVs'],a['uvs'],m,alt)
    o['dinlenme']=(p[:,1]).tolist(); o['dinx']=(p[:,0]).tolist()
    return o,(a['deleteVerts'] if 'deleteVerts' in a else np.array([],int))
def ayir(o,m2,sinir):
    # bağlantısız parçalardan ortası sınırın altında kalanlar ikinci malzemeyi alır (dinlenme duruşunda ölçülür)
    o.data.materials.append(m2); n=len(o.data.vertices); pr=np.arange(n)
    e=np.zeros(len(o.data.edges)*2,int); o.data.edges.foreach_get('vertices',e); e=e.reshape(-1,2)
    while True:
        y=pr.copy(); m=np.minimum(pr[e[:,0]],pr[e[:,1]]); np.minimum.at(y,e[:,0],m); np.minimum.at(y,e[:,1],m); y=y[y]
        if (y==pr).all(): break
        pr=y
    h=o['dinlenme']; h=np.array(h); alt={r for r in np.unique(pr) if h[pr==r].mean()<sinir}
    for p in o.data.polygons:
        if pr[p.vertices[0]] in alt: p.material_index=1
def bul(kat,id): return next(x for x in KAT[kat] if x['id']==id)
def insan(cilt='young_caucasian_male',sac='short02',sacrenk=(.1,.07,.05),kas='eyebrow001',goz='brown',kiyafet=(),ayak=None,poz={},ciltcarp=(1,1,1),leke=None,ter=0,**k):
    v=govde(**k); poz=eller(v,poz); M,J=iskelet(v,poz); sil=set(); par=[]
    for kd in kiyafet:
        kd=dict(kd) if isinstance(kd,dict) else dict(id=kd); e=bul(kd.get('kat','outfits'),kd.pop('id')); kd.pop('kat',None); mm=e['material']
        tex=mm.get(kd.pop('doku','diffuse'),mm['diffuse']); al=mm['alpha']!='opaque'; alt=kd.pop('alt',None); usts=kd.pop('ustsuz',False); altdoku=kd.pop('altdoku',None)
        o,d=giy(v,M,e['file'],mat(e['id'],T+tex,puruz=mm['roughness'],normal=T+mm['normal'] if mm.get('normal') else None,alfa=al,kabar=.35,kabar_olcek=900,kirisik=.5,**kd)); par.append(o); sil|=set(d.tolist()) if not usts else {x for x in d.tolist() if v[x,1]<J['spine05____head'][1]-.35}
        if alt or altdoku: ayir(o,mat(e['id']+'2',T+mm.get(altdoku or 'solid',mm['diffuse']),puruz=.85,normal=T+mm['normal'] if mm.get('normal') else None,kabar=.35,kabar_olcek=900,carp=alt),J['spine05____head'][1])
        if usts:
            import bmesh; bm=bmesh.new(); bm.from_mesh(o.data); bmesh.ops.delete(bm,geom=[f for f in bm.faces if f.material_index==0],context='FACES'); bm.to_mesh(o.data); bm.free()
    if ayak:
        e=bul('shoes',ayak); mm=e['material']; o,d=giy(v,M,e['file'],mat(ayak,T+mm['diffuse'],puruz=.55,normal=T+mm['normal'] if mm.get('normal') else None)); par.append(o); sil|=set(d.tolist())
        if kiyafet:  # paçanın altında kalan boğazı at
            import bmesh; y=o['dinlenme']; sn=J['foot.L____head'][1]+.30; bm=bmesh.new(); bm.from_mesh(o.data); bm.verts.ensure_lookup_table(); bmesh.ops.delete(bm,geom=[q for q in bm.faces if all(y[z.index]>sn for z in q.verts)],context='FACES'); bm.to_mesh(o.data); bm.free()
    f=BA['faceVerts'].reshape(-1,4).astype(int); fu=BA['faceUVs'].reshape(-1,4); s=np.zeros(len(v),bool); s[list(sil)]=True
    tut=(BA['regions'][f]!=255).all(1)&~s[f].all(1)
    cm=mat('cilt',T+f'skin_{cilt}.jpg',puruz=.48,sss=.22,kabar=.12,kabar_olcek=500,carp=ciltcarp,leke=leke,ter=ter)
    kul,ters=np.unique(f[tut],return_inverse=True); dv=deri(v,M,W0)[kul]
    g=ag('govde',dv,np.full(tut.sum(),4),ters.ravel(),fu[tut].ravel(),BA['uvs'],cm,2); par.append(g)
    par.append(giy(v,M,KAT['eyeMesh'],mat('goz',T+f'eyes_{goz}.png',puruz=.05,alfa=True))[0])
    par.append(giy(v,M,bul('eyebrows',kas)['file'],mat('kas',T+f'eyebrows_{kas}.png',puruz=.8,alfa=True,carp=(.45,.4,.36)),0)[0])
    par.append(giy(v,M,'proxies/eyelashes_eyelashes02.pack',mat('kirpik',T+'eyelashes_eyelashes02.png',puruz=.8,alfa=True),0)[0])
    if sac:
        e=bul('hair',sac); par.append(giy(v,M,e['file'],mat('sac',T+e['material'].get('dye',e['material']['diffuse']),puruz=.5,alfa=True,carp=tuple(x*.55 for x in sacrenk),kabar=0),1)[0])
    kok=bpy.data.objects.new('kok',None); bpy.context.collection.objects.link(kok)
    for p in par: p.parent=kok
    kok['M']=json.dumps({b['name']:M[i].tolist() for i,b in enumerate(BM['bones'])}); kok['R']=json.dumps({a:x.tolist() for a,x in J.items()})
    kok['J']=json.dumps({b['name']:bl((M[i]@np.append(J[b['head']],1))[:3][None])[0].tolist() for i,b in enumerate(BM['bones'])})
    return kok

def _b(x): x=np.asarray(x,float); return x/np.linalg.norm(x)
def eller(v,poz):
    """poz['el.L'] / poz['el.R'] = 'yer' | 'diz' | 'gogus' | 'sark' | 'yumruk': eli yüzeye oturtur, parmakları doğal kıvırır."""
    poz=dict(poz); ist={y:poz.pop('el.'+y,None) for y in 'LR'}; bas=dict(poz); M0,J=iskelet(v,bas); ix={b['name']:i for i,b in enumerate(BM['bones'])}
    T=lambda M,b,ad: (M[ix[b]]@np.append(J[ad],1))[:3]
    for y,ne in ist.items():
        s=1 if y=='L' else -1; W=J[f'wrist.{y}____head']; K2=J[f'finger2-1.{y}____head']; K5=J[f'finger5-1.{y}____head']; d0=_b((K2+K5)/2-W); t0=_b(K2-K5); n0=_b(s*np.cross(d0,t0)); boyu=np.linalg.norm((K2+K5)/2-W); en=np.linalg.norm(K2-K5)
        kiv=dict(yer=(12,17,14),diz=(5,10,8),gogus=(5,11,9),sark=(14,22,18),yumruk=(55,70,50)).get(ne,(10,15,12)); ek_=_b(np.cross(d0,n0))
        for p in range(2,6):
            for b in range(1,4): poz[f'finger{p}-{b}.{y}']=eksen(ek_,kiv[b-1]*(1+.14*(p-2)))
        poz[f'finger1-2.{y}']=eksen(ek_,12); poz[f'finger1-3.{y}']=eksen(ek_,14)
        if ne in(None,'sark','yumruk'): continue
        sirt=v[(v[:,1]>J['pelvis.L____head'][1])&(v[:,1]<J['spine01____head'][1])&(abs(v[:,0])<1),2].min(); dirsek=None
        if ne=='yer':
            P=J[f'pelvis.{y}____head']; w=np.array([s*3.0,P[1]+.1,sirt+.42]); d=_b((s*.12,-1,-.10)); n=_b((-s*.75,0,-.65)); dirsek=sirt+.55
        elif ne=='diz':
            a=T(M0,f'upperleg01.{y}',f'upperleg01.{y}____head'); b=T(M0,f'lowerleg01.{y}',f'lowerleg01.{y}____head'); u=_b(b-a); up=_b(np.array([0,1,.0])-u*u[1]); w=a+(b-a)*.42+up*1.12+np.array([s*.15,0,0]); d=_b(u-up*.12-np.array([s*.18,0,0])); n=-up
        else:
            q=J['spine01____head'].copy(); q[1]-=.2; m=(abs(v[:,0]-s*-.3)<.6)&(abs(v[:,1]-q[1])<.4); q[2]=v[m,2].max()+.42; H=M0[ix['spine01']]; c=(H@np.append(q+np.array([.35,0,0])*-s*0,1))[:3]; d=_b(H[:3,:3]@_b((-s,.42,.05))); n=_b(H[:3,:3]@np.array([0,-.12,-1.])); w=c-d*.95
        t=-s*np.cross(d,n); k=w+d*boyu; hw,h2,h5=w,k+t*en/2,k-t*en/2
        ua,la,wr=f'upperarm01.{y}',f'lowerarm01.{y}',f'wrist.{y}'
        def kur(x): return {**bas,ua:[('z',-s*x[0]),('x',-x[1])],la:[('x',-x[2]),('y',-s*x[3])],wr:[('y',-s*x[4]),('x',x[5]),('z',s*x[6])]}
        # yalnız kol zinciri hesaplanır
        ana=M0[ix[next(b['parent'] for b in BM['bones'] if b['name']==ua)]]; zin=[]; b=wr
        while b!=ua: zin.append(b); b=next(z['parent'] for z in BM['bones'] if z['name']==b)
        zin=[ua]+zin[::-1]
        def fk(x):
            p=kur(x); G=ana; o={}
            for b in zin:
                q=p.get(b); h=J[next(z['head'] for z in BM['bones'] if z['name']==b)]
                if isinstance(q,list):
                    R=np.eye(4)
                    for e,dd in q: R[:3,:3]=eksen({'x':(1,0,0),'y':(0,1,0),'z':(0,0,1)}[e],dd)@R[:3,:3]
                    c=(G@np.append(h,1))[:3]; R[:3,3]=c-R[:3,:3]@c; G=R@G
                o[b]=G
            return o
        def bedel(x):
            o=fk(x); f=lambda b,a:(o[b]@np.append(a,1))[:3]; z=np.array([1,1,2.2 if ne!='diz' else 1]); c=2*np.sum(((f(wr,W)-hw)*z)**2)+np.sum(((f(wr,K2)-h2)*z)**2)+np.sum(((f(wr,K5)-h5)*z)**2)
            if dirsek is not None: c+=4*(f(la,J[f'lowerarm01.{y}____head'])[2]-dirsek)**2
            return c+2e-5*np.sum(np.array(x)**2)+1e-3*max(0,-x[2])**2+2e-4*sum(max(0,abs(a)-55)**2 for a in x[4:])
        def in_(x):
            x=np.array(x,float); c=bedel(x); adim=12.
            while adim>.4:
                iyi=False
                for i in range(7):
                    for a_ in(adim,-adim):
                        z=x.copy(); z[i]+=a_; cz=bedel(z)
                        if cz<c-1e-6: x,c,iyi=z,cz,True; break
                if not iyi: adim/=2
            return c,x
        en_c,en_x=min((in_(x0) for x0 in dict(yer=[(27,-10,8,0,0,0,0)],diz=[(20,25,40,20,0,0,0),(20,25,40,20,60,0,0)],gogus=[(28,25,75,60,0,0,0),(40,10,95,75,40,0,0)])[ne]),key=lambda r:r[0])
        poz.update({a:b for a,b in kur(en_x).items() if a in(ua,la,wr)}); print('EL',y,ne,round(float(en_c),2),np.round(en_x))
    return poz
def nokta(k,kemik,yer):
    """Dinlenme duruşundaki bir noktayı (desimetre) dünyaya taşır."""
    M=np.array(json.loads(k['M'])[kemik]); p=(M@np.append(np.array(yer),1))[:3]; bpy.context.view_layer.update(); return k.matrix_world@Vector(bl(p[None])[0])
def ek(k,ad): return np.array(json.loads(k['R'])[ad])
GOZKAPA={'orbicularis03.L':(28,0,0),'orbicularis03.R':(28,0,0),'orbicularis04.L':(-6,0,0),'orbicularis04.R':(-6,0,0)}
def yatir(k,yer=(0,0),don=0,z=0,gom=.012):
    """Sırtüstü yatırır, en alt noktasını zemine oturtur. Baş +y yönünde."""
    k.rotation_mode='XYZ'; k.rotation_euler=(math.radians(-90),0,math.radians(don)); k.location=(yer[0],yer[1],0); oturt(k,z,gom)
def oturt(k,z=0,gom=.012):
    bpy.context.view_layer.update(); alt=[]
    for c in k.children:
        a=np.zeros(len(c.data.vertices)*3); c.data.vertices.foreach_get('co',a); a=a.reshape(-1,3); m=np.array(c.matrix_world); alt.append((a@m[2,:3]+m[2,3]).min())
    k.location.z+=z-min(alt)-gom; bpy.context.view_layer.update()
