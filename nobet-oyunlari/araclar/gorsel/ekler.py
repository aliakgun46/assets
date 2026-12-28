from insan import *; from parca import *
def yuzeye(p,pay=.006):
    """Kameradan bakınca kumaşın ya da bedenin arkasında kalan noktayı yüzeyin hemen önüne alır."""
    c=bpy.context.scene.camera.location; p=Vector(p); d=p-c; ok,h,*_=bpy.context.scene.ray_cast(bpy.context.evaluated_depsgraph_get(),c,d.normalized(),distance=d.length); return h-d.normalized()*pay if ok else p
def sikla(P,n=5): return [Vector(a).lerp(Vector(b),i/n) for a,b in zip(P,P[1:]) for i in range(n)]+[Vector(P[-1])]
def maske(k):
    m=(ek(k,'oris05____head')+ek(k,'oris01____head'))/2; n=lambda a:nokta(k,'head',m+np.array(a)); o=[]
    C=cam('maske',(.86,.97,.92),.34,.08); C.node_tree.nodes['Principled BSDF'].inputs['Coat Weight'].default_value=1
    # yüze oturan koni: halkalar ağızdan öne doğru daralır
    V=[];F=[];N=40; kat=[(.62,.80,-.28),(.60,.76,.0),(.52,.64,.28),(.36,.42,.52),(.16,.18,.62)]
    for a,b,z in kat:
        for i in range(N): t=2*math.pi*i/N; ust=max(0,math.sin(t)); V.append(n((a*math.cos(t)*(1-.35*ust),.10+b*math.sin(t),z-.18*abs(math.cos(t))**2*(a>.5)+.12*ust*(a>.5))))
    for r in range(len(kat)-1):
        for i in range(N): j=(i+1)%N; F.append((r*N+i,r*N+j,r*N+N+j,r*N+N+i))
    F.append(tuple(range((len(kat)-1)*N,len(kat)*N))); me=bpy.data.meshes.new('maske'); me.from_pydata(V,[],F); q=bpy.data.objects.new('maske',me); bpy.context.collection.objects.link(q); me.materials.append(C)
    s=q.modifiers.new('k','SOLIDIFY'); s.thickness=.002; s=q.modifiers.new('s','SUBSURF'); s.levels=s.render_levels=2; [setattr(p,'use_smooth',True) for p in me.polygons]; o.append(q)
    Y=sade('conta',(.25,.55,.42),.4); o.append(arasi(n((0,.02,.55)),n((0,-.12,1.0)),.011,Y)); L=sade('lastik',(.2,.5,.38),.6)
    for s in(-1,1): o.append(hortum([n((s*.55,.25,-.1)),n((s*.86,.55,-.75)),n((s*.90,.75,-1.4))],.0022,L))
    g=nokta(k,'spine01',ek(k,'spine01____head')+np.array([1.1,-1.2,1.7])); u=nokta(k,'spine03',ek(k,'spine03____head')+np.array([2.8,-2.,.6])); o.append(hortum([n((0,-.12,1.0)),n((.35,-.9,1.1))]+[yuzeye(p,.007) for p in sikla([g,u,u+Vector((.5,-.35,-.02))],4)],.0045,cam('hortum',(.75,.95,.85),.6)))
    return o
def parmak(k,y='R'):
    a=nokta(k,'finger2-3.'+y,ek(k,f'finger2-3.{y}____head')); b=nokta(k,'finger2-3.'+y,ek(k,f'finger2-3.{y}____tail')); d=(b-a).normalized(); M=sade('prob',(.12,.2,.34),.35)
    bpy.ops.mesh.primitive_cube_add(size=1,location=(a+b)/2); q=bpy.context.object; q.scale=(.022,.022,.052); q.rotation_euler=d.to_track_quat('Z','Y').to_euler(); m=q.modifiers.new('p','BEVEL'); m.width=.3; m.segments=5; bpy.ops.object.transform_apply(location=False,rotation=False,scale=True); m.width=.007; bpy.ops.object.shade_smooth(); q.data.materials.append(M)
    w=nokta(k,'wrist.'+y,ek(k,f'wrist.{y}____head')); s=-1 if y=='R' else 1
    return [q,hortum([a-d*.01,w+Vector((s*.05,-.03,.02)),w+Vector((s*.2,.1,-.01)),w+Vector((s*.6,.25,-.02))],.0024,sade('kablo',(.62,.64,.66),.5))]
def damaryolu(k,y='L'):
    e=nokta(k,'lowerarm01.'+y,(ek(k,f'lowerarm01.{y}____head')*.65+ek(k,f'wrist.{y}____head')*.35)+np.array([0,0,.42])); w=nokta(k,'wrist.'+y,ek(k,f'wrist.{y}____head')); u=nokta(k,'upperarm01.'+y,ek(k,f'upperarm01.{y}____head')); d=(w-u).normalized(); s=1 if y=='L' else -1; o=[]; e=yuzeye(e,.004)
    bpy.ops.mesh.primitive_cube_add(size=1,location=e); q=bpy.context.object; q.scale=(.05,.012,.075); q.rotation_euler=d.to_track_quat('Z','Y').to_euler(); bpy.ops.object.transform_apply(location=False,rotation=False,scale=True); m=q.modifiers.new('p','BEVEL'); m.width=.005; m.segments=3; bpy.ops.object.shade_smooth(); q.data.materials.append(sade('bant',(.9,.88,.84),.8)); o.append(q)
    o.append(silindir(.007,.03,e+Vector((0,0,.012)),sade('kanul',(.85,.35,.5),.4),don=(0,90,20)))
    o.append(hortum([yuzeye(q,.004) for q in(e+Vector((0,0,.014)),e+Vector((s*.09,.06,.02)),e+Vector((s*.13,.28,.0)),e+Vector((s*.5,.6,.1)))],.0024,cam('serum',(.9,.95,1),.65))); return o
def turnike(k,y='R'):
    a=ek(k,f'upperleg01.{y}____head'); b=ek(k,f'lowerleg01.{y}____head'); p=nokta(k,'upperleg02.'+y,a*.5+b*.5); d=(nokta(k,'upperleg02.'+y,b)-nokta(k,'upperleg01.'+y,a)).normalized(); M=sade('turnike',(.025,.025,.028),.75,kabar=.6,kabar_olcek=900)
    # bandı bacağın gerçek kesitine sar
    q=d.to_track_quat('Z','Y'); N=48; V=[];F=[]; dg=bpy.context.evaluated_depsgraph_get()
    for h in(-.02,.02):
        for i in range(N):
            t=2*math.pi*i/N; r=q@Vector((math.cos(t),math.sin(t),0)); o0=p+d*h+r*.3; ok,c,*_=bpy.context.scene.ray_cast(dg,o0,-r,distance=.3); c=c if ok and (c-p).length<.16 else p+d*h+r*.085; V.append(c+r*.004)
    for i in range(N): j=(i+1)%N; F.append((i,j,N+j,N+i))
    me=bpy.data.meshes.new('t'); me.from_pydata(V,[],F); o=bpy.data.objects.new('t',me); bpy.context.collection.objects.link(o); me.materials.append(M); s=o.modifiers.new('k','SOLIDIFY'); s.thickness=.005; s.offset=1; [setattr(x,'use_smooth',True) for x in me.polygons]
    u=max(V,key=lambda c:c.z); y1=q@Vector((1,0,0)); return [o,arasi(u-y1*.065+Vector((0,0,.014)),u+y1*.065+Vector((0,0,.014)),.0065,sade('cubuk',(.03,.03,.03),.3)),kutu((.03,.05,.004),u+d*.0+Vector((.035,0,.012)),sade('etiket',(.9,.9,.86),.6),don=(0,18,0),pah=.001)]
def pedler(k):
    o=[]
    for kem,yer,don in(('spine01',(-.75,-.35,1.6),12),('spine03',(1.15,.25,1.5),-25)):
        p=nokta(k,kem,ek(k,kem+'____head')+np.array(yer)); dg=bpy.context.evaluated_depsgraph_get(); V=[];F=[];n=14
        for i in range(n):
            for j in range(n):
                u,w=(i/(n-1)-.5),(j/(n-1)-.5); f=max(abs(u),abs(w))*2; r=math.hypot(u,w)*2; s=1 if r<1e-6 else (f/r)**.45; x,y=u*s*.095,w*s*.125; a=math.radians(don); q=p+Vector((x*math.cos(a)-y*math.sin(a),x*math.sin(a)+y*math.cos(a),.4)); ok,c,*_=bpy.context.scene.ray_cast(dg,q,(0,0,-1)); V.append(c+Vector((0,0,.004)))
        for i in range(n-1):
            for j in range(n-1): F.append((i*n+j,(i+1)*n+j,(i+1)*n+j+1,i*n+j+1))
        me=bpy.data.meshes.new('ped'); me.from_pydata(V,[],F); q=bpy.data.objects.new('ped',me); bpy.context.collection.objects.link(q); me.materials.append(sade('ped',(.92,.92,.9),.45)); s=q.modifiers.new('k','SOLIDIFY'); s.thickness=.003; [setattr(z,'use_smooth',True) for z in me.polygons]; o.append(q)
        c=V[n*n//2+n//2]; o.append(silindir(.013,.008,c+Vector((0,0,.004)),sade('pk',(.75,.08,.06),.4))); o.append(hortum([c+Vector((0,0,.01)),c+Vector((-.09,.05,.03)),c+Vector((-.32,.02,-.06)),c+Vector((-.8,.1,-.1))],.003,sade('k2',(.08,.08,.09),.5)))
    return o
def battaniye(x0,x1,y0,y1,mt,n=70,pay=.012):
    dg=bpy.context.evaluated_depsgraph_get(); ny=int(n*(y1-y0)/(x1-x0)); Z=np.zeros((n,ny)); X=np.linspace(x0,x1,n); Y=np.linspace(y0,y1,ny)
    for i,x in enumerate(X):
        for j,y in enumerate(Y): ok,c,*_=bpy.context.scene.ray_cast(dg,(x,y,1.2),(0,0,-1)); Z[i,j]=c.z if ok else 0
    H=Z.copy()
    for _ in range(14): P_=np.pad(H,1,mode='edge'); H=np.maximum(Z,(P_[2:,1:-1]+P_[:-2,1:-1]+P_[1:-1,2:]+P_[1:-1,:-2])/4)
    from mathutils import noise
    V=[(x,y,H[i,j]+pay+.012*abs(noise.noise((x*9,y*9,2)))+.006*noise.noise((x*30,y*30,7))) for i,x in enumerate(X) for j,y in enumerate(Y)]; F=[(i*ny+j,(i+1)*ny+j,(i+1)*ny+j+1,i*ny+j+1) for i in range(n-1) for j in range(ny-1)]
    me=bpy.data.meshes.new('b'); me.from_pydata(V,[],F); o=bpy.data.objects.new('b',me); bpy.context.collection.objects.link(o); me.materials.append(mt); [setattr(z,'use_smooth',True) for z in me.polygons]; s=o.modifiers.new('s','SUBSURF'); s.levels=s.render_levels=1; return [o]
def kask(k,renk=(.55,.03,.03)):
    c=ek(k,'eye.L____head').copy(); c[0]=0; c+=np.array([0,.35,-.75]); o=[]; B=sade('kask',renk,.18); B.node_tree.nodes['Principled BSDF'].inputs['Coat Weight'].default_value=1; S=sade('vizor',(.01,.012,.016),.04); n=lambda a:nokta(k,'head',c+np.array(a)); V=[];F=[];N,Mm=64,40;Q=[]
    for i in range(Mm+1):
        for j in range(N):
            f=math.pi*i/Mm; t=2*math.pi*j/N; V.append(n((1.28*math.sin(f)*math.cos(t),1.42*math.cos(f)-.12,1.52*math.sin(f)*math.sin(t))))
    def yon(i,j): f=math.pi*(i+.5)/Mm;t=2*math.pi*(j+.5)/N; return math.sin(f)*math.cos(t),math.cos(f),math.sin(f)*math.sin(t)
    for i in range(Mm):
        for j in range(N):
            x,y,z=yon(i,j)
            if y<-.80: continue
            F.append((i*N+j,i*N+(j+1)%N,(i+1)*N+(j+1)%N,(i+1)*N+j)); Q.append(1 if z>.25 and -.25<y<.38 else 0)
    me=bpy.data.meshes.new('kask'); me.from_pydata(V,[],F); q=bpy.data.objects.new('kask',me); bpy.context.collection.objects.link(q); me.materials.append(B); me.materials.append(S)
    for p,m in zip(me.polygons,Q): p.material_index=m; p.use_smooth=True
    s=q.modifiers.new('k','SOLIDIFY'); s.thickness=.012; return [q]
def birikinti(yer,r,renk,tohum=1,z=.004):
    random.seed(tohum); N=96; f=[(random.uniform(.05,.16)/(i*.6+1),random.uniform(0,6.28),i) for i in range(2,9)]; V=[(yer[0],yer[1],z)]+[(yer[0]+r[0]*(1+sum(a*math.sin(h*t+p) for a,p,h in f))*math.cos(t),yer[1]+r[1]*(1+sum(a*math.sin(h*t+p) for a,p,h in f))*math.sin(t),z) for t in [2*math.pi*i/N for i in range(N)]]
    me=bpy.data.meshes.new('bk'); me.from_pydata(V,[],[(0,i+1,(i+1)%N+1) for i in range(N)]); o=bpy.data.objects.new('bk',me); bpy.context.collection.objects.link(o); m=sade('bk',renk,.07); m.node_tree.nodes['Principled BSDF'].inputs['Coat Weight'].default_value=1; me.materials.append(m); return [o]

def leke(p,rx,ry,renk,tohum=5,pay=.0015,puruz=.2):
    """Kumaşın üstüne düzensiz kenarlı ıslaklık."""
    random.seed(tohum); h=[(random.uniform(.06,.2)/(i*.5+1),random.uniform(0,6.28),i) for i in range(2,9)]; dg=bpy.context.evaluated_depsgraph_get(); V=[];F=[]; N=48; R=10
    for r in range(R+1):
        for i in range(N): t=2*math.pi*i/N; q=r/R*(1+sum(a*math.sin(k*t+f) for a,f,k in h)); x,y=p[0]+rx*q*math.cos(t),p[1]+ry*q*math.sin(t); ok,c,*_=bpy.context.scene.ray_cast(dg,(x,y,1.2),(0,0,-1)); V.append((x,y,c.z+pay))
    F=[(r*N+i,r*N+(i+1)%N,(r+1)*N+(i+1)%N,(r+1)*N+i) for r in range(R) for i in range(N)]; me=bpy.data.meshes.new('l'); me.from_pydata(V,[],F); o=bpy.data.objects.new('l',me); bpy.context.collection.objects.link(o); me.materials.append(sade('leke',renk,puruz)); [setattr(z,'use_smooth',True) for z in me.polygons]; return [o]
