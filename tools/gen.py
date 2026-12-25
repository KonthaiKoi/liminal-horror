#!/usr/bin/env python3
"""Regenerates dimensions, models, animations, textures, recipes and Dim.java. Run from project root."""
import json, os, random
from PIL import Image, ImageDraw

R='src/main/resources'; A=R+'/assets/horror'; D=R+'/data/horror'
def dump(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path,'w'), indent=1, ensure_ascii=False)
def png(path, im):
    os.makedirs(os.path.dirname(path), exist_ok=True); im.save(path)

# ---------- dimensions ----------
# id, ring, style, fog, sky, fixed_time, particle, ambient, has_home, roster, english, thai
P=lambda s:'minecraft:'+s
DIMS=[
('intersection_00',1,'ROAD',0x14181e,0x0a0a0f,18000,'white_ash','basalt_deltas',True,'SILHOUETTE,WANDERER,MOURNER,CARETAKER','Intersection 00','แยกที่ 00'),
('waiting_room',1,'ROOMS',0xb8b29a,0x8a866f,6000,None,'crimson_forest',True,'SOMEONE,SILHOUETTE,CARETAKER,MOURNER','The Waiting Room','ห้องรอ'),
('suburban_hollow',1,'SUBURB',0x3a3550,0x201c30,13000,'white_ash','soul_sand_valley',True,'WANDERER,SOMEONE,PALE_CAT,LURKER','Suburban Hollow','ชานเมืองกลวง'),
('commuter_platform',1,'PLATFORM',0x202428,0x101214,18000,'smoke','basalt_deltas',False,'SILHOUETTE,LURKER,MOURNER,FLICKER','Commuter Platform','ชานชาลา'),
('notice_ward',1,'WARD',0x7f9a92,0x55706a,18000,None,'warped_forest',True,'FOLLOWER,TALL_MOTHER,CARETAKER','Public Notice Ward','หอประกาศ'),
('wonderland',2,'GARDEN',0x6b2f8f,0x2a0f4a,12800,'spore_blossom_air','warped_forest',False,'SOMEONE,SPHERE,WOODSEEKER,LANTERN_CHILD,GAUNT_DEER','Wonderland','แดนมหัศจรรย์'),
('false_wonderland',2,'GARDEN',0x8f2f3a,0x40080f,13500,'crimson_spore','crimson_forest',False,'FLICKER,SPHERE,LURKER','False Wonderland','แดนมหัศจรรย์ปลอม'),
('winter_wonderland',2,'SNOW',0xc8d8e8,0x8fa0b8,6000,'snowflake','soul_sand_valley',False,'WOODSEEKER,FOLLOWER,GAUNT_DEER,PALE_CAT','Winter Wonderland','เหมันต์มหัศจรรย์'),
('dreamworld',2,'ISLANDS',0xf0a8d0,0x9a70c8,1000,'end_rod','warped_forest',True,'SOMEONE,SPHERE,LANTERN_CHILD,PALE_CAT','Dreamworld','โลกฝัน'),
('endless_house',2,'HOUSE',0x2a1c10,0x120a04,18000,'ash','soul_sand_valley',True,'LURKER,FOLLOWER,SOMEONE,PALE_CAT','Endless House','บ้านไม่รู้จบ'),
('endless_library',2,'LIBRARY',0x3c2a18,0x1c1208,18000,'white_ash','crimson_forest',False,'COMPLIANCE_ANGEL,SILHOUETTE,CARETAKER,MOURNER','Endless Library','หอสมุดไม่รู้จบ'),
('lapis_labyrinth',2,'LAPIS',0x0c2a6a,0x041030,18000,'dripping_water','warped_forest',False,'DEMONIC_FISH,WANDERER','Lapis Labyrinth','วงกตลาพิส'),
('bedrock_hallways',2,'BEDROCK',0x0a0a0a,0x000000,18000,'ash','basalt_deltas',False,'THE_ENTITY,LURKER','Bedrock Hallways','โถงหินดาน'),
('corners',2,'MAZE',0x503030,0x201010,18000,None,'nether_wastes',False,'FLICKER,BLOCK_ANOMALY','Corners','มุมอับ'),
('shattered_dreams',2,'RUINS',0x55606a,0x2a3038,13000,'ash','soul_sand_valley',True,'WOODSEEKER,TALL_MOTHER,MOURNER,LANTERN_CHILD','Shattered Dreams','ฝันที่แตกสลาย'),
('pipes',2,'PIPES',0x1a140c,0x0a0804,18000,'smoke','nether_wastes',False,'LURKER,BLOCK_ANOMALY','Pipes','ท่อลึก'),
('fog_flat',3,'FOG',0xbfc4c4,0xaab0b0,6000,'white_ash','soul_sand_valley',False,'SILHOUETTE,THE_ENTITY,GAUNT_DEER,LURKER','Endless Fog','ทุ่งหมอก'),
('inverted_monochrome',3,'MONO',0xf4f4f4,0x000000,18000,'white_ash','basalt_deltas',False,'FLICKER,FOLLOWER','Inverted Monochrome','โลกกลับสี'),
('faceless_plaza',3,'PLAZA',0x777777,0x555555,6000,None,'crimson_forest',True,'WANDERER,SILHOUETTE,SOMEONE,MOURNER','Faceless Plaza','ลานคนไร้หน้า'),
('broadcast_static',3,'STATIC',0x202020,0x101010,18000,'white_ash','warped_forest',False,'FLICKER,THE_ENTITY','Broadcast Static','คลื่นรบกวน'),
('overgrown',3,'OVERGROWN',0x1e3a1a,0x0c1c0a,13800,'spore_blossom_air','warped_forest',False,'WOODSEEKER,LURKER,BLOCK_ANOMALY,GAUNT_DEER','Overgrown Dead-Space','แดนรกร้าง'),
('sunken_reservoir',3,'ABYSS',0x04141a,0x000508,18000,'dripping_water','basalt_deltas',False,'DEMONIC_FISH,SPHERE','Sunken Reservoir','อ่างเก็บน้ำจม'),
('docket_chamber',4,'COURT',0x2a0808,0x100202,18000,'ash','soul_sand_valley',False,'COMPLIANCE_ANGEL,TALL_MOTHER','The Docket Chamber','ห้องพิจารณา'),
('glass_corridor',4,'GLASS',0xa0d8e0,0x203840,6000,'end_rod','warped_forest',False,'SOMEONE,FLICKER,LANTERN_CHILD','Glass Memory Corridor','ระเบียงความจำแก้ว'),
('unwritten_registry',4,'UNWRITTEN',0xe8e4d8,0xd0ccc0,6000,'white_ash','crimson_forest',False,'FOLLOWER,COMPLIANCE_ANGEL,CARETAKER','Unwritten Registry','ทะเบียนที่ยังไม่เขียน'),
('deletion_core',4,'CORE',0x100018,0x000000,18000,'portal','nether_wastes',True,'THE_ENTITY,SPHERE','Deletion Core','แกนลบโลก'),
]
for (i,ring,style,fog,sky,time,particle,amb,home,roster,en,th) in DIMS:
    dump(f'{D}/dimension_type/{i}.json', dict(ultrawarm=False,natural=False,coordinate_scale=1.0,has_skylight=style not in('BEDROCK','PIPES'),
      has_ceiling=False,ambient_light=0.12 if style in('BEDROCK','PIPES','HOUSE','LIBRARY') else 0.06,fixed_time=time,
      monster_spawn_light_level=0,monster_spawn_block_light_limit=0,piglin_safe=True,bed_works=True,respawn_anchor_works=False,
      has_raids=False,logical_height=128,min_y=0,height=128,infiniburn='#minecraft:infiniburn_overworld',effects='minecraft:overworld'))
    eff=dict(fog_color=fog,sky_color=sky,water_color=0x20405a,water_fog_color=0x050a14,ambient_sound=f'minecraft:ambient.{amb}.loop')
    if particle: eff['particle']=dict(options=dict(type=P(particle)),probability=0.006)
    dump(f'{D}/worldgen/biome/{i}.json', dict(has_precipitation=False,temperature=0.5,downfall=0.0,effects=eff,spawners={},spawn_costs={},carvers={},features=[]))
    dump(f'{D}/dimension/{i}.json', dict(type='horror:'+i, generator=dict(type='horror:liminal',dim=i,
      biome_source=dict(type='minecraft:fixed',biome='horror:'+i))))
rows=',\n'.join(f'    {i.upper()}("{i}", {ring}, Style.{style}, {str(home).lower()}, "{roster}")' for (i,ring,style,_,_,_,_,_,home,roster,_,_) in DIMS)
styles=', '.join(dict.fromkeys(d[2] for d in DIMS))
open('src/main/java/com/example/horror/dimension/Dim.java','w').write(f'''package com.example.horror.dimension;

import com.example.horror.HorrorMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Generated by tools/gen.py. */
public enum Dim {{
{rows};

    public enum Style {{ {styles} }}

    public final String id;
    public final int ring;
    public final Style style;
    public final boolean home;
    private final String roster;

    Dim(String id, int ring, Style style, boolean home, String roster) {{
        this.id = id;
        this.ring = ring;
        this.style = style;
        this.home = home;
        this.roster = roster;
    }}

    public String[] roster() {{
        return roster.split(",");
    }}

    public ResourceKey<Level> key() {{
        return ResourceKey.create(Registries.DIMENSION, HorrorMod.id(id));
    }}

    public static Dim byId(String id) {{
        for (Dim d : values()) if (d.id.equals(id)) return d;
        return null;
    }}

    public static Dim of(Level level) {{
        return level.dimension().location().getNamespace().equals(HorrorMod.MODID)
                ? byId(level.dimension().location().getPath()) : null;
    }}
}}
''')

# ---------- entities: geo, animations, textures ----------
def noise(base, size=128, seed=1, streak=True):
    rnd=random.Random(seed); im=Image.new('RGBA',(size,size))
    px=im.load()
    for x in range(size):
        col=rnd.randint(-10,10) if streak else 0
        for y in range(size):
            n=rnd.randint(-14,14)+col
            px[x,y]=tuple(max(0,min(255,c+n)) for c in base)+(255,)
    return im
def cube(x,y,z,w,h,d): return dict(origin=[x,y,z],size=[w,h,d],uv=[0,0])
def eye(x,y,z,w=1.5,h=1):
    f=dict(uv=[121,121],uv_size=[4,4])
    return dict(origin=[x,y,z],size=[w,h,0.1],uv={k:f for k in('north','south','east','west','up','down')})
def bone(name,parent,pivot,cubes=(),rot=None):
    b=dict(name=name,pivot=pivot,cubes=list(cubes))
    if parent: b['parent']=parent
    if rot: b['rotation']=rot
    return b
def humanoid(leg,torso,arm,limb,width,hw,hh,eyes=2,extra=()):
    hip=leg; neck=hip+torso; half=width/2
    ec=[]
    if eyes==2: ec=[eye(-hw/2+1,neck+hh*0.55,-hw/2-0.2), eye(hw/2-2.5,neck+hh*0.55,-hw/2-0.2)]
    elif eyes==1: ec=[eye(-2,neck+hh*0.4,-hw/2-0.2,4,3)]
    elif eyes>2:
        r=random.Random(eyes); ec=[eye(r.uniform(-hw/2,hw/2-1.5),neck+r.uniform(1,hh-2),-hw/2-0.2,1,1) for _ in range(eyes)]
    upper=arm*0.5
    b=[bone('root',None,[0,0,0]),
       bone('body','root',[0,hip,0],[cube(-half,hip,-2,width,torso,4)]),
       bone('head','body',[0,neck,0],[cube(-hw/2,neck,-hw/2,hw,hh,hw)]+ec)]
    for side,n in((-1,'r'),(1,'l')):
        x=-half-limb if side<0 else half
        b.append(bone('arm_'+n,'body',[side*half,neck-1,0],[cube(x,neck-1-upper,-limb/2,limb,upper,limb)]))
        b.append(bone('fore_'+n,'arm_'+n,[x+limb/2,neck-1-upper,0],[cube(x,neck-1-arm,-limb/2,limb,upper,limb),
            cube(x-0.3,neck-4-arm,-limb/2,0.6,3,0.6),cube(x+limb-0.3,neck-4-arm,-limb/2,0.6,3,0.6)]))
        lx=side*width/4
        b.append(bone('leg_'+n,'root',[lx,hip,0],[cube(lx-limb/2,0,-limb/2,limb,leg,limb)]))
    return b+list(extra)
def spikes(n,y,spread,length):
    r=random.Random(n+int(y)); out=[]
    for i in range(n):
        out.append(bone(f'extra{i}','body',[0,y,2],[cube(-0.5,y,1.5,1,length,1)],[r.uniform(-50,-10),r.uniform(-60,60),r.uniform(-spread,spread)]))
    return out
def quad(leg,width,length,head):
    b=[bone('root',None,[0,0,0]), bone('body','root',[0,leg,0],[cube(-width/2,leg,-length/2,width,6,length)]),
       bone('head','body',[0,leg+3,-length/2],[cube(-head/2,leg,-length/2-head,head,head,head),
            eye(-head/2+1,leg+head*0.6,-length/2-head-0.2),eye(head/2-2.5,leg+head*0.6,-length/2-head-0.2)])]
    for n,sx,sz in(('arm_r',-1,-1),('arm_l',1,-1),('leg_r',-1,1),('leg_l',1,1)):
        x=sx*(width/2+1); z=sz*(length/2-2)
        b.append(bone(n,'root',[sx*width/2,leg+2,z],[cube(x-1,0,z-1,2,leg+3,2)],[0,0,sx*-12]))
    return b
def sphere_bones():
    b=[bone('root',None,[0,0,0]), bone('body','root',[0,14,0],[cube(-7,7,-7,14,14,14),cube(-5,5,-5,10,18,10),cube(-9,9,-5,18,10,10)]),
       bone('head','body',[0,14,0],[eye(-4,11,-9.3,8,6)])]
    r=random.Random(5)
    for i,n in enumerate(['arm_r','arm_l','leg_r','leg_l','extra0','extra1','extra2']):
        x=r.uniform(-5,5); z=r.uniform(-5,5)
        b.append(bone(n,'body',[x,8,z],[cube(x-0.5,-6-i%3*3,z-0.5,1,14+i%3*3,1)]))
    return b
def fish():
    return [bone('root',None,[0,0,0]), bone('body','root',[0,8,0],[cube(-4,3,-10,8,11,20),cube(-0.5,14,-4,1,6,10)]),
      bone('head','body',[0,8,-10],[cube(-5,3,-19,10,11,9),eye(-4,10,-19.3,2.5,2.5),eye(1.5,10,-19.3,2.5,2.5)]+[cube(-4.5+i*1.5,0,-18.5,0.6,3,0.6) for i in range(7)]),
      bone('leg_r','body',[0,8,10],[cube(-1,6,10,2,5,10)]), bone('leg_l','leg_r',[0,8,20],[cube(-0.5,1,20,1,15,6)]),
      bone('arm_r','body',[-4,6,-4],[cube(-12,6,-5,8,1,5)]), bone('arm_l','body',[4,6,-4],[cube(4,6,-5,8,1,5)])]

def block_mimic():
    return [bone('root',None,[0,0,0]), bone('body','root',[0,0,0],[cube(-8,0,-8,16,16,16)]),
      bone('head','body',[0,8,0],[eye(-5,9,-8.3,3,2),eye(2,9,-8.3,3,2)]+[cube(-6+i*2,3,-8.4,1,3,0.5) for i in range(7)])]+[
      bone(n,'root',[sx*7,4,sz*7],[cube(sx*7-1,-6,sz*7-1,2,10,2)],[0,0,sx*-35]) for n,sx,sz in(('arm_r',-1,-1),('arm_l',1,-1),('leg_r',-1,1),('leg_l',1,1))]

# id: bones, base colour, eye colour, quadruped-like
MODELS={
 'the_entity':(humanoid(24,18,36,2,7,7,10,2,spikes(7,34,70,12)),(8,6,10),(255,255,255),False),
 'someone':(humanoid(12,12,14,3,8,9,9,1),(120,100,90),(10,10,10),False),
 'compliance_angel':(humanoid(20,16,24,3,8,8,8,8,[
    bone(f'extra{i}','body',[(-1 if i%2==0 else 1)*3,32-(i//2)*5,2],[cube(-24 if i%2==0 else 3,31-(i//2)*5,2,21,3,1)],[0,(25 if i%2==0 else -25),(-1 if i%2==0 else 1)*(35-(i//2)*30)]) for i in range(6)]+
    [bone('extra6','head',[0,48,0],[cube(-8,49,-1,16,1,2),cube(-1,49,-8,2,1,16)])]),(215,212,200),(255,190,40),False),
 'woodseeker':(humanoid(22,14,30,3,7,7,8,2,spikes(9,30,85,16)),(62,40,24),(150,255,90),False),
 'sphere':(sphere_bones(),(18,14,24),(255,40,40),True),
 'demonic_fish':(fish(),(20,50,56),(255,220,60),True),
 'follower':(humanoid(13,12,20,2,6,8,8,2),(60,70,80),(140,220,255),False),
 'wanderer':(humanoid(14,13,20,2,7,8,8,0),(40,40,42),(0,0,0),False),
 'flicker':(humanoid(16,11,26,2,5,6,12,5,spikes(4,26,40,8)),(16,16,16),(255,0,200),False),
 'silhouette':(humanoid(20,14,22,2,6,6,8,0),(2,2,2),(0,0,0),False),
 'lurker':(quad(9,8,18,8),(28,8,8),(255,80,20),True),
 'block_anomaly':(block_mimic(),(110,110,112),(255,30,30),True),
 'tall_mother':(humanoid(28,18,40,3,9,9,11,4,[bone('extra0','body',[0,44,0],[cube(-9,4,-6,18,26,12)]),
    bone('extra1','head',[0,56,2],[cube(-6,18,4.6,12,40,1)])]),(205,205,205),(255,20,20),False),
 'accuser':(humanoid(30,26,44,5,16,11,13,12,spikes(10,52,80,22)),(14,2,4),(255,140,0),False),
}
MODELS.update({
 'gaunt_deer':(quad(20,7,16,6)+[bone(f'extra{i}','head',[(-2 if i<2 else 2),26,-11],[cube(-2.5 if i<2 else 1.5,26,-11,1,13-(i%2)*4,1)],[0,0,(1 if i<2 else -1)*(20+(i%2)*30)]) for i in range(4)],(70,58,48),(200,255,200),True),
 'mourner':(humanoid(10,14,22,2,7,9,9,0,[bone('extra0','head',[0,33,-4],[cube(-5,18,-5.2,10,15,1)])]),(28,26,34),(0,0,0),False),
 'lantern_child':(humanoid(8,8,9,2,6,8,8,2,[bone('extra0','fore_r',[-4,6,0],[cube(-7,2,-2,4,5,4),eye(-6,3,-2.2,2,3)])]),(190,170,130),(255,200,80),False),
 'caretaker':(humanoid(12,14,15,3,9,8,8,2,[bone('extra0','head',[0,34,0],[cube(-6,34,-6,12,1,12),cube(-4,35,-4,8,4,8)])]),(105,120,110),(150,220,255),False),
 'pale_cat':(quad(4,5,9,5)+[bone('extra0','body',[0,9,4],[cube(-0.5,9,4,1,9,1)],[35,0,0])],(225,222,215),(90,255,160),True),
})
def anim(length,bones,loop=True): return dict(loop=loop,animation_length=length,bones=bones)
def keys(*kv): return dict(rotation={str(t):v for t,v in kv})
def animations(i,quadlike):
    r=random.Random(i)
    twitch=lambda a: keys((0.0,[0,0,0]),(1.2,[0,0,0]),(1.25,[r.uniform(-20,20),r.uniform(-30,30),a]),(1.45,[0,0,a*0.8]),(1.5,[0,0,0]),(3.0,[0,0,0]))
    idle={'head':twitch(38),'body':keys((0.0,[0,0,0]),(1.5,[4,0,2]),(3.0,[0,0,0])),
          'arm_r':keys((0.0,[0,0,3]),(1.5,[-6,0,10]),(3.0,[0,0,3])),'arm_l':keys((0.0,[0,0,-3]),(1.5,[5,0,-9]),(3.0,[0,0,-3])),
          'fore_r':keys((0.0,[0,0,0]),(2.1,[-35,0,0]),(2.2,[0,0,0]),(3.0,[0,0,0]))}
    for k in range(10): idle[f'extra{k}']=keys((0.0,[0,0,0]),(1.0+k%3*0.3,[r.uniform(-9,9),r.uniform(-9,9),r.uniform(-9,9)]),(3.0,[0,0,0]))
    def gait(length,s,lean,armbase):
        h=length/2
        return anim(length,{
          'leg_r':keys((0.0,[s,0,0]),(h,[-s,0,0]),(length,[s,0,0])),'leg_l':keys((0.0,[-s,0,0]),(h,[s,0,0]),(length,[-s,0,0])),
          'arm_r':keys((0.0,[armbase-s,0,4]),(h,[armbase+s,0,4]),(length,[armbase-s,0,4])),
          'arm_l':keys((0.0,[armbase+s,0,-4]),(h,[armbase-s,0,-4]),(length,[armbase+s,0,-4])),
          'body':keys((0.0,[lean,0,3]),(h,[lean,0,-3]),(length,[lean,0,3])),
          'head':keys((0.0,[-lean,0,0]),(h*0.6,[-lean,0,28]),(h*0.7,[-lean,0,-6]),(length,[-lean,0,0]))})
    stare=anim(2.0,{'head':keys((0.0,[0,0,0]),(0.6,[0,0,55]),(1.7,[0,0,62]),(2.0,[0,0,0])),
                    'arm_r':keys((0.0,[0,0,0]),(1.0,[0,0,22]),(2.0,[0,0,0])),'arm_l':keys((0.0,[0,0,0]),(1.0,[0,0,-22]),(2.0,[0,0,0]))})
    out={f'animation.{i}.idle':anim(3.0,idle), f'animation.{i}.walk':gait(1.6,28,0 if quadlike else 8,0),
         f'animation.{i}.chase':gait(0.55,55,0 if quadlike else 28,0 if quadlike else -85), f'animation.{i}.stare':stare}
    return dict(format_version='1.8.0',animations=out,geckolib_format_version=2)

for i,(bones,col,eyecol,quadlike) in MODELS.items():
    dump(f'{A}/geo/{i}.geo.json', {'format_version':'1.12.0','minecraft:geometry':[dict(description=dict(identifier='geometry.'+i,
      texture_width=128,texture_height=128,visible_bounds_width=6,visible_bounds_height=8,visible_bounds_offset=[0,3,0]),bones=bones)]})
    names={b['name'] for b in bones}
    an=animations(i,quadlike)
    for a in an['animations'].values(): a['bones']={k:v for k,v in a['bones'].items() if k in names}
    dump(f'{A}/animations/{i}.animation.json', an)
    im=noise(col,seed=len(i)*31+ord(i[0])); d=ImageDraw.Draw(im); d.rectangle([120,120,127,127],fill=eyecol+(255,))
    png(f'{A}/textures/entity/{i}.png', im)
    g=Image.new('RGBA',(128,128),(0,0,0,0))
    if sum(eyecol)>60: ImageDraw.Draw(g).rectangle([120,120,127,127],fill=eyecol+(255,))
    png(f'{A}/textures/entity/{i}_glowmask.png', g)

# ---------- blocks ----------
def tex(name,base,draw=None,seed=3):
    im=noise(base,16,seed,False)
    if draw: draw(ImageDraw.Draw(im))
    png(f'{A}/textures/block/{name}.png', im)
def cube_model(name): dump(f'{A}/models/block/{name}.json', dict(parent='minecraft:block/cube_all',textures=dict(all='horror:block/'+name)))
KINDS=dict(fixed=(90,200,255),random=(190,90,255),sealed=(255,190,40),home=(120,255,120),bait=(100,195,250),once=(255,255,255))
for k,c in KINDS.items():
    def dr(d,c=c,k=k):
        d.rectangle([4,1,11,14],fill=(5,5,10)); d.rectangle([5,2,10,14],fill=c)
        if k=='bait': d.point((8,8),fill=(200,0,0))
        if k=='sealed': d.rectangle([6,7,9,10],fill=(40,20,0))
    tex('warp_'+k,(35,30,45),dr); cube_model('warp_'+k)
dump(f'{A}/blockstates/warp.json', dict(variants={f'kind={k}':dict(model='horror:block/warp_'+k) for k in KINDS}))
FONT=['111101101101111','010110010010111','111001111100111','111001111001111','101101111001001','111100111001111','111100111101111','111001001001001','111101111101111','111101111001111']
for n in range(10):
    def dr(d,n=n):
        for p,ch in enumerate(FONT[n]):
            if ch=='1': x,y=p%3,p//3; d.rectangle([3+x*3,1+y*3,5+x*3,3+y*3],fill=(255,210,60))
    tex(f'lock_{n}',(40,40,46),dr); cube_model(f'lock_{n}')
dump(f'{A}/blockstates/cipher_lock.json', dict(variants={f'digit={n},index={i}':dict(model=f'horror:block/lock_{n}') for n in range(10) for i in range(4)}))
def single(name,base,draw):
    tex(name,base,draw); cube_model(name)
    dump(f'{A}/blockstates/{name}.json', dict(variants={'':dict(model='horror:block/'+name)}))
single('clue_stone',(90,88,80),lambda d:[d.line([3,y,12,y],fill=(20,16,10)) for y in(4,7,10)])
single('memory_shard',(20,20,40),lambda d:d.polygon([(8,2),(12,8),(8,14),(4,8)],fill=(170,240,255)))
single('ending_gate',(10,0,16),lambda d:[d.ellipse([2,2,13,13],outline=(255,60,200)),d.ellipse([6,6,9,9],fill=(255,255,255))])
for name,odd in(('memory_true',False),('memory_false',True)):
    tex(name,(170,200,210),lambda d,odd=odd:[d.rectangle([4,4,11,11],outline=(60,90,100)),d.point((7,7),fill=(30,40,50)),d.point((9 if not odd else 8,7),fill=(30,40,50))],seed=9); cube_model(name)
dump(f'{A}/blockstates/memory_pane.json', dict(variants={'odd=false':dict(model='horror:block/memory_true'),'odd=true':dict(model='horror:block/memory_false')}))
BLOCKS=['warp','cipher_lock','clue_stone','memory_shard','ending_gate','memory_pane']

# ---------- items, recipes, lang ----------
ITEMS={ # id: colour, shape, pattern, key, en, th
 'wooden_ward':((150,110,60),'cross',[' S ','SPS',' S '],dict(S='stick',P='oak_planks'),'Wooden Ward','เครื่องรางไม้'),
 'iron_ward':((200,200,205),'cross',[' I ','IWI',' I '],dict(I='iron_ingot',W='horror:wooden_ward'),'Iron Ward','เครื่องรางเหล็ก'),
 'blessed_ward':((255,215,80),'cross',[' G ','EWE',' G '],dict(G='gold_ingot',E='echo_shard',W='horror:iron_ward'),'Blessed Ward','เครื่องรางศักดิ์สิทธิ์'),
 'return_beacon':((90,255,190),'orb',['AEA','ADA','AAA'],dict(A='amethyst_shard',E='ender_pearl',D='diamond'),'Return Beacon','สัญญาณกลับบ้าน'),
 'dimensional_compass':((190,90,255),'orb',[' A ','ACA',' A '],dict(A='amethyst_shard',C='compass'),'Dimensional Compass','เข็มทิศมิติ'),
 'anchor_lantern':((255,170,60),'box',[' C ','CLC',' C '],dict(C='copper_ingot',L='lantern'),'Anchor Lantern','โคมสมอ'),
 'tuning_fork':((170,220,230),'fork',['I I','III',' I '],dict(I='iron_ingot'),'Memory Tuning Fork','ส้อมเสียงความจำ'),
 'signal_recorder':((90,90,100),'box',['III','IRI','INI'],dict(I='iron_ingot',R='redstone',N='note_block'),'Signal Recorder','เครื่องบันทึกสัญญาณ'),
 'static_detector':((80,200,80),'box',[' R ','ICI','III'],dict(R='redstone_torch',I='iron_ingot',C='comparator'),'Static Detector','เครื่องจับคลื่น'),
 'flashlight':((60,60,70),'stick',['  G',' I ','I  '],dict(G='glass_pane',I='iron_ingot'),'Flashlight','ไฟฉาย'),
 'light_battery':((230,200,40),'box',[' I ',' R ',' C '],dict(I='iron_nugget',R='redstone',C='copper_ingot'),'Light Battery','ถ่านไฟฉาย'),
 'dreamcatcher':((150,230,220),'orb',[' S ','STS',' F '],dict(S='stick',T='string',F='feather'),'Dreamcatcher','ตาข่ายดักฝัน'),
 'ethereal_pillow':((200,170,255),'box',['WWW','WPW','WWW'],dict(W='white_wool',P='phantom_membrane'),'Ethereal Pillow','หมอนล่องลอย'),
 'silver_nugget':((225,235,240),'orb',['NNN','NQN','NNN'],dict(N='iron_nugget',Q='quartz'),'Silver Nugget','ก้อนเงิน'),
 'spirit_box':((150,60,160),'box',['IRI','INI','ICI'],dict(I='iron_ingot',R='redstone',N='note_block',C='copper_ingot'),'Spirit Box','กล่องคุยวิญญาณ'),
 'spirit_camera':((40,40,45),'orb',['III','IGI','IRI'],dict(I='iron_ingot',G='glass_pane',R='redstone'),'Spirit Camera','กล้องจับวิญญาณ'),
 'salt':((245,245,245),'orb',['   ','SQS','   '],dict(S='sugar',Q='quartz'),'Blessed Salt','เกลือปัดเป่า'),
 'lore_book':((120,40,40),'box',['PP ','PI ','PP '],dict(P='paper',I='ink_sac'),'Lore Book','สมุดบันทึก'),
}
for i,(c,shape,pat,key,en,th) in ITEMS.items():
    im=Image.new('RGBA',(16,16),(0,0,0,0)); d=ImageDraw.Draw(im); dk=tuple(v//2 for v in c)
    if shape=='cross': d.rectangle([6,1,9,14],fill=c,outline=dk); d.rectangle([2,4,13,7],fill=c,outline=dk)
    elif shape=='orb': d.ellipse([2,2,13,13],fill=c,outline=dk); d.ellipse([5,4,8,7],fill=(255,255,255))
    elif shape=='box': d.rectangle([3,3,12,13],fill=c,outline=dk); d.rectangle([5,5,10,7],fill=dk)
    elif shape=='fork': d.line([5,1,5,8],fill=c,width=2); d.line([10,1,10,8],fill=c,width=2); d.line([5,8,10,8],fill=c,width=2); d.line([7,9,7,14],fill=dk,width=2)
    else: d.line([2,13,10,5],fill=c,width=3); d.ellipse([9,2,13,6],fill=(255,250,200))
    png(f'{A}/textures/item/{i}.png', im)
    dump(f'{A}/models/item/{i}.json', dict(parent='minecraft:item/generated',textures=dict(layer0='horror:item/'+i)))
    res=dict(item='horror:'+i)
    if i in('light_battery',): res['count']=2
    dump(f'{D}/recipes/{i}.json', dict(type='minecraft:crafting_shaped',pattern=pat,
      key={k:dict(item=v if ':' in v else 'minecraft:'+v) for k,v in key.items()},result=res))

ENT_NAMES=dict(the_entity=('The Entity','สิ่งนั้น'),someone=('Someone','ใครบางคน'),compliance_angel=('Compliance Angel','เทวทูตผู้คุมกฎ'),woodseeker=('Woodseeker','ผู้หาไม้'),
 sphere=('Sphere','ทรงกลม'),demonic_fish=('Demonic Fish','ปลาอสูร'),follower=('Invisible Follower','ผู้ตามที่มองไม่เห็น'),wanderer=('Wanderer','ผู้พเนจร'),flicker=('Flicker','เงากะพริบ'),
 gaunt_deer=('Gaunt Deer','กวางซูบ'),mourner=('Mourner','ผู้ไว้ทุกข์'),lantern_child=('Lantern Child','เด็กถือโคม'),caretaker=('Caretaker','ผู้ดูแล'),pale_cat=('Pale Cat','แมวซีด'),
 silhouette=('Silhouette','เงาดำ'),lurker=('Lurker','ผู้ซุ่ม'),block_anomaly=('Anomaly','สิ่งผิดปกติ'),tall_mother=('Tall Mother','แม่ร่างสูง'),accuser=('The Accuser','ผู้กล่าวโทษ'))
MSG={ # key: (en, th)
 'clue':('Ring %s, position %s: %s','วงที่ %s ตำแหน่ง %s: %s'),'lock_open':('Something unlocks for you.','มีบางอย่างปลดล็อกให้คุณ'),
 'sealed':('Sealed. Solve the lock of ring %s.','ถูกผนึก ต้องไขรหัสวงที่ %s'),'used':('It will not take you twice.','มันจะไม่พาคุณไปอีกครั้ง'),
 'shard':('Memory fragment %s of %s','เศษความจำ %s จาก %s'),'wrong_memory':('That is how it really was. You lied to yourself.','นั่นคือเรื่องจริง คุณโกหกตัวเอง'),
 'true_memory':('You found the memory that was changed.','คุณพบความจำที่ถูกแก้'),'need':('Not yet. Fragments %s/%s, seals %s/3, altered memory: %s','ยังไม่ถึงเวลา เศษ %s/%s ผนึก %s/3 ความจำที่ถูกแก้: %s'),
 'boss':('The Accuser has arrived.','ผู้กล่าวโทษมาแล้ว'),'sneak':('Sneak and touch again to leave without the truth.','ย่อแล้วแตะอีกครั้งเพื่อจากไปโดยไม่รู้ความจริง'),
 'ending.true':('TRUE ENDING','ฉากจบแท้จริง'),'ending.escape':('YOU LEFT. PART OF YOU DID NOT.','คุณออกมาได้ แต่บางส่วนยังอยู่'),
 'ending.corrupted':('YOU ARE PART OF IT NOW','ตอนนี้คุณเป็นส่วนหนึ่งของมัน'),'ending.deletion':('WORLD RECORD DELETED','บันทึกโลกนี้ถูกลบ'),
 'ward':('The ward burns.','เครื่องรางลุกไหม้'),
 'grudge':('It will remember what you did.','มันจะจำสิ่งที่เธอทำ'),'forgiven':('It lets the grudge go.','มันยกโทษให้แล้ว'),'haunted':('Something is following you home.','มีบางอย่างตามเธอกลับบ้าน'),
 'cleansed':('The salt holds. Nothing clings to you.','เกลือกันไว้ ไม่มีอะไรเกาะตามเธอแล้ว'),'gift':('Take it. Do not stay long.','รับไปเถอะ อย่าอยู่นาน'),
 'box.0':('...behind you...','...ข้างหลัง...'),'box.1':('...leave me be...','...อย่ามายุ่งกับฉัน...'),'box.2':('...this way...','...ทางนี้...'),'box.none':('...hsssh...','...ซ่า...'),'compass':('Nearest way: %s, %s blocks','ทางออกใกล้สุด: %s ระยะ %s บล็อก'),'nothing':('Nothing.','ไม่มีอะไร'),
 'detector':('Static: something %s blocks away','คลื่นรบกวน: มีบางอย่างห่าง %s บล็อก'),'anchor':('Anchor set.','ตั้งสมอแล้ว'),'beacon_fail':('You are already in the real world.','คุณอยู่โลกจริงแล้ว'),
 'progress':('Day %s, phase %s, fragments %s, clues %s','วันที่ %s ระยะ %s เศษ %s เบาะแส %s'),
 'lore.0':('I remember headlights. I do not remember whose hands were on the wheel.','ฉันจำไฟหน้ารถได้ แต่จำไม่ได้ว่ามือใครจับพวงมาลัย'),
 'lore.1':('They said it was my fault. My own sister said it first.','ทุกคนบอกว่าเป็นความผิดฉัน พี่สาวของฉันพูดก่อนใคร'),
 'lore.2':('The house was sold. My name stayed on the notices.','บ้านถูกขาย ชื่อฉันยังติดอยู่บนป้ายประกาศ'),
 'lore.3':('In the report the clock reads 11:40. My watch stopped at 11:12.','ในรายงานเวลาคือ 23:40 แต่นาฬิกาฉันหยุดที่ 23:12'),
 'lore.4':('Someone moved to the driver seat before help arrived.','มีคนย้ายที่นั่งคนขับก่อนความช่วยเหลือมาถึง'),
 'lore.5':('I was in the passenger seat. I have always been in the passenger seat.','ฉันนั่งข้างคนขับ ฉันนั่งข้างคนขับมาตลอด'),
 'title.0':('WAKE UP','ตื่น'),'title.1':('IT WAS YOU','เธอเอง'),'title.2':('DO NOT ANSWER','อย่าตอบ'),'title.3':('COME HOME','กลับบ้านสิ'),
 'death.title':('You Died','คุณตายแล้ว'),'death.sub':('Score: -1','คะแนน: -1'),'death.not_yet':('...not yet.','...ยังก่อน'),
}
WH=[('Do not turn around.','อย่าหันหลัง'),('%s, it can see you.','%s มันเห็นเธอ'),('You left the door open.','เธอเปิดประตูทิ้งไว้'),('That was not the wind.','นั่นไม่ใช่เสียงลม'),('Count again. One too many.','นับใหม่สิ เกินมาหนึ่ง'),('%s. %s. %s.','%s... %s... %s...'),('It was your fault.','เป็นความผิดของเธอ'),('Stay.','อยู่ต่อเถอะ')]
CH=[('??? joined the game','??? เข้าร่วมเกม'),('??? left the game','??? ออกจากเกม'),('<???> %s?','<???> %s?'),('<???> let me in','<???> ให้ฉันเข้าไปที'),('<%s> I did it.','<%s> ฉันทำเอง'),('<???> behind you','<???> ข้างหลัง')]
for n,v in enumerate(WH): MSG[f'whisper.{n}']=v
for n,v in enumerate(CH): MSG[f'chat.{n}']=v
for idx,lang in((0,'en_us'),(1,'th_th')):
    L={}
    for i,(*_,en,th) in ((d[0],d) for d in DIMS): L['biome.horror.'+i]=(en,th)[idx]
    for i,v in ITEMS.items(): L['item.horror.'+i]=v[4+idx]
    for i,v in ENT_NAMES.items(): L['entity.horror.'+i]=v[idx]
    for i,v in zip(BLOCKS,[('Warp','ประตูมิติ'),('Cipher Lock','แม่กุญแจรหัส'),('Clue Stone','หินเบาะแส'),('Memory Fragment','เศษความจำ'),('Ending Gate','ประตูสุดท้าย'),('Memory Pane','บานความจำ')]): L['block.horror.'+i]=v[idx]
    for k,v in MSG.items(): L['msg.horror.'+k]=v[idx]
    L['itemGroup.horror']='Liminal Horror'
    for k,v in ENT_NAMES.items():
        L[f'item.horror.{k}_spawn_egg']=('%s Spawn Egg','ไข่เกิด %s')[idx] % v[idx]
    dump(f'{A}/lang/{lang}.json', L)
for k in MODELS: dump(f'{A}/models/item/{k}_spawn_egg.json', dict(parent='minecraft:item/template_spawn_egg'))
for b in BLOCKS: dump(f'{A}/models/item/{b}.json', dict(parent='horror:block/'+dict(warp='warp_fixed',cipher_lock='lock_0',memory_pane='memory_true').get(b,b)))
