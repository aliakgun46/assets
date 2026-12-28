"""Render çıktısını uygulama görseline çevirir: python isle.py <cikti klasörü> <assets/gorsel klasörü>"""
import sys, glob, json, os
from PIL import Image, ImageFilter, ImageChops
G,H=sys.argv[1],sys.argv[2]; os.makedirs(H,exist_ok=True); S={}
for j in sorted(glob.glob(G+'/*.json')):
    y=j[:-5]
    if not os.path.exists(y+'.png'): continue
    ad,kare=os.path.basename(y).split('-'); im=Image.open(y+'.png').convert('RGB'); im.save(f'{H}/{ad}-{kare}.webp',quality=84,method=6)
    s=S.setdefault(ad,dict(kareler={})); W,B=im.size; p=[]
    for m in sorted(glob.glob(y+'+*.maske.png')):
        n=m[:-10]
        if not os.path.exists(n+'.png'): continue
        q=Image.open(n+'.png').convert('RGB'); a=Image.open(m).convert('RGBA').split()[3].point(lambda x:255 if x>12 else 0)
        ince=n.split('+')[1] in('maske','balon','damar','monitor')  # üst üste binen katmanlar hale bırakmasın
        a=a.filter(ImageFilter.MaxFilter(3 if ince else 15)).filter(ImageFilter.GaussianBlur(1 if ince else 4)); k=a.getbbox(); q=q.convert('RGBA'); q.putalpha(a); e=n.split('+')[1]
        q.crop(k).save(f'{H}/{ad}-{kare}-{e}.webp',quality=84,alpha_quality=80,method=6); p.append(dict(ad=e,x=round(k[0]*360/W,2),y=round(k[1]*560/B,2),en=round((k[2]-k[0])*360/W,2),boy=round((k[3]-k[1])*560/B,2)))
    s['kareler'][kare]=dict(bolgeler=json.load(open(j)),parcalar=p)
y=G+'/yol.png'
if os.path.exists(y): Image.open(y).convert('RGB').save(H+'/yol.webp',quality=84,method=6)
json.dump(S,open(H+'/sahneler.json','w'),ensure_ascii=False,indent=1); print(len(S),sum(os.path.getsize(x) for x in glob.glob(H+'/*'))//1024,'KB')
