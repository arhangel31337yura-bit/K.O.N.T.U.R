"""Rebuild original prototype UV sheets and models with Pillow."""
from PIL import Image,ImageDraw
from pathlib import Path
from math import sin,cos
import json, random
root=Path(__file__).resolve().parents[1]/'src/main/resources/assets/kontur'
def write(name,obj):
 (root/(name+'.json')).write_text(json.dumps(obj,ensure_ascii=False,indent=2),encoding='utf8')
def sheet(color,n=128):
 global im,d
 im=Image.new('RGB',(n,n),'#'+color)
 d=ImageDraw.Draw(im)
def rect(x,y,w,h,c): d.rectangle((x,y,x+w-1,y+h-1),'#'+c)
def save(name): im.save(root/'textures'/ (name+'.png'))
rng=random.Random(41)
for name in ['researcher','infected']:
 sick=name=='infected'
 skin='bc9e80' if sick else 'd7a47a'
 hair='42312c' if sick else '674434'
 sheet('303834')
 rect(0,0,64,32,skin)
 rect(0,0,64,19,hair)
 rect(0,18,16,10,hair)
 rect(32,18,32,11,hair)
 rect(16,18,4,3,hair)
 rect(27,18,5,2,hair)
 for x in [18,26]:
  rect(x,21,5,1,hair)
  rect(x,23,4,2,'ece4ce')
  rect(x+1,23,2,2,'262223')
 rect(23,25,2,2,'ac7055')
 rect(21,28,6,1,'864b42')
 rect(0,32,32,32,'373f44')
 rect(0,60,32,4,'211e1a')
 coat='778277' if sick else 'dad7c4'
 rect(32,32,80,32,coat)
 rect(40,40,16,24,'a3a99d')
 rect(41,40,14,22,coat)
 rect(44,40,8,3,skin)
 rect(46,43,4,5,'2d4347')
 rect(47,48,1,16,'858f87')
 for y in range(49,62,4): rect(48,y,1,1,'54524c')
 rect(50,48,5,4,'9fa89e')
 rect(50,48,5,1,'9e4234')
 rect(80,57,32,2,'8b9488')
 rect(80,59,32,5,skin)
 if sick:
  for i in range(55):
   x,y=rng.choice([(rng.randrange(25,36),rng.randrange(15,29)),(rng.randrange(50,63),rng.randrange(40,57))])
   rect(x,y,3,3,'61372a')
   rect(x,y,2,1,rng.choice(['db8643','f8c679']))
 # Humanoid model uses both left and right limb regions
 im.paste(im.crop((0,32,32,64)),(32,96))
 im.paste(im.crop((80,32,112,64)),(64,96))
 im=im.convert('RGBA')
 ImageDraw.Draw(im).rectangle((64,0,127,31),(0,0,0,0))
 save('entity/'+name)
for name in ['focus','echo']:
 sheet('251e22',64)
 if name=='focus':
  for i in range(54):
   a=rng.random()*6.28
   pts=[(32+int(t*cos(a)+3*sin(t*.4+a)),32+int(t*sin(a))) for t in range(47)]
   d.line(pts,fill=rng.choice(['#955033','#633731','#cb7540']))
  for i in range(65):
   x,y=rng.randrange(12,51),rng.randrange(12,51)
   d.ellipse((x,y,x+7,y+6),'#492527','#bd6135')
   d.arc((x+1,y+1,x+6,y+5),170,330,'#f8bf71')
 else:
  for i in range(1,31,3):
   d.rectangle((i,i,63-i,63-i),outline='#a0c8b7' if i%2 else '#45716b')
   rect(30,i,4,2,'251e22')
  rect(29,29,6,6,'f8df99')
 save('block/'+name)
 write('models/block/'+name,{'parent':'minecraft:block/cube_all','textures':{'all':'kontur:block/'+name}})
sheet('616b60')
rect(1,1,126,126,'a6ab95')
rect(3,3,122,122,'858e7e')
for y in [6,118]:
 for x in [6,118]:
  rect(x,y,5,5,'414739')
  rect(x+1,y+2,3,1,'c4c6ad')
for i in range(12): rect(20+i*7,92,4,21,'424d44')
rect(14,15,100,66,'3a4039')
rect(17,18,94,60,'172622')
for i in range(10): rect(22+i*9,21,1,53,'25443a')
for i in range(6): rect(20,25+i*9,88,1,'25443a')
d.line([(x,47+sin(x*.26)*(7+6*cos(x*.11))) for x in range(21,108)],'#a5f2b4',2)
rect(15,81,98,8,'d5c9a7')
for x in range(18,112,4): rect(x,81,1,6 if x%12==2 else 3,'38372c')
rect(0,115,16,13,'242824')
rect(16,115,16,13,'da6b39')
rect(32,115,16,13,'dfd4b8')
save('block/station')
parts=[]
def box(a,b,uv,front=None):
 faces={f:{'texture':'#panel','uv':front if f=='north' and front else uv} for f in ('up','down','north','south','east','west')}
 parts.append({'from':a,'to':b,'faces':faces})
black=[0,14.5,2,16]
steel=[0,0,16,1.8]
box([1,1,2],[15,13,15],steel,[0,0,16,16])
for x in (2,12):
 for z in (3,12): box([x,0,z],[x+2,1,z+2],black)
for x in (3,12): box([x,13,7],[x+1,15,9],black)
box([3,15,7],[13,16,9],black)
for x in (3,6,9,12):
 box([x,2,1],[x+1.5,4,2],black)
 box([x+.4,3,.8],[x+1,4,1],[2,14.5,4,16] if x==12 else [4,14.5,6,16])
for z in range(4,13,2): box([5,13,z],[11,13.1,z+.4],black)
write('models/block/station',{'parent':'minecraft:block/block','textures':{'panel':'kontur:block/station','particle':'#panel'},'elements':parts})
for name in ['station','focus','echo']:
 model='kontur:block/'+name
 write('blockstates/'+name,{'variants':{'':{'model':model}}})
 write('models/item/'+name,{'parent':model})
for locale,names in [('ru_ru',['Индикатор поля ИП-41','Очаг О-41','Объект «Эхо»','Исследователь','Заражённый исследователь']),('en_us',['IP-41 Field Monitor','O-41 Focus','Echo Object','Researcher','Infected Researcher'])]:
 write('lang/'+locale,dict(zip(['block.kontur.'+n for n in ('station','focus','echo')]+['entity.kontur.researcher','entity.kontur.infected'],names)))

for person in ('researcher','infected'):
 write('models/item/'+person+'_spawn_egg',{'parent':'minecraft:item/template_spawn_egg'})
for locale,title,human,infected in [
 ('ru_ru','К.О.Н.Т.У.Р.','Яйцо призыва исследователя','Яйцо призыва заражённого исследователя'),
 ('en_us','K.O.N.T.U.R.','Researcher Spawn Egg','Infected Researcher Spawn Egg')]:
 key='lang/'+locale
 labels=json.loads((root/(key+'.json')).read_text(encoding='utf8'))
 labels.update({'itemGroup.kontur.lab':title,'item.kontur.researcher_spawn_egg':human,
                'item.kontur.infected_spawn_egg':infected})
 write(key,labels)
