import gzip,json,struct,numpy as np
import os
VERI=os.environ.get('GORSEL_VERI','veri')+'/'
A=VERI+'ara3d-data/package/assets/'
def oku(yol):
    b=open(A+yol,'rb').read()
    if b[:2]==b'\x1f\x8b': b=gzip.decompress(b)
    n=struct.unpack('<I',b[4:8])[0]; h=json.loads(b[8:8+n]); o=8+n
    T=dict(Uint32Array='<u4',Float32Array='<f4',Uint8Array='u1',Uint16Array='<u2',Int16Array='<i2',Int32Array='<i4',Int8Array='i1')
    return h['meta'],{a['name']:np.frombuffer(b,T[a['type']],a['length'],o+a['offset']) for a in h['arrays']}
