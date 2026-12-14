"""Check packed prototype assets. Usage: python art_source/check.py build/libs/kontur-0.1.0.jar"""
from PIL import Image
import io, json, zipfile, sys
z=zipfile.ZipFile(sys.argv[1])
assert z.testzip() is None
base='assets/kontur/'
def read(path):return json.loads(z.read(base+path+'.json'))
for n in ('station','focus','echo'):
 model='kontur:block/'+n
 assert read('blockstates/'+n)['variants']['']['model']==model
 assert read('models/item/'+n)['parent']==model
 for tex in read('models/block/'+n)['textures'].values():
  if not tex.startswith('#'):assert base+'textures/'+tex.split(':')[1]+'.png' in z.namelist()
 for locale in ('ru_ru','en_us'):assert 'block.kontur.'+n in read('lang/'+locale)
for n in ('block/station','block/echo','block/focus','entity/researcher','entity/infected'):
 size=64 if n in ('block/echo','block/focus') else 128
 im=Image.open(io.BytesIO(z.read(base+'textures/'+n+'.png')))
 assert im.size==(size,size)
 im.verify()
assert len(read('models/block/station')['elements'])==21
print('Packed assets OK')
for locale in ('ru_ru','en_us'):
 labels=read('lang/'+locale)
 assert labels['itemGroup.kontur.lab']
 for person in ('infected','researcher'):
  name=person+'_spawn_egg'
  assert labels['item.kontur.'+name]
  assert read('models/item/'+name)['parent']=='minecraft:item/template_spawn_egg'
print('Creative tab translations and spawn egg models OK')
