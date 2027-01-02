# Các cảnh, theo thứ tự truyện. Chạy bên trong films.py.
DEN = 'vaeloria:festival_lantern'; HERO = 'hero'
# ---------------------------------------------------------------- 1. Đêm Thả Đèn: đèn bay lên, chuông tự ngân, đèn rơi, sương tràn
moc('lantern_tree', 473.5, 68, 1054.5); M, H = (484.2, 68, 1049.6), (485.9, 68, 1050.4)      # bà Maren và bạn, trước gốc cây
film('le', 'lantern_tree', 33, [
 shot(0, [(487.6, 69.5, 1047.5), (488.9, 69.8, 1047.4), (491.0, 70.9, 1047.3)], [(484.9, 69.5, 1050.1), (484.6, 70.2, 1050.6)], (46, 58)),
 shot(5.9, [(490.4, 69.0, 1063.2), (490.1, 68.95, 1062.7)], [(489.5, 69.45, 1059.7), (489.5, 69.9, 1059.7)], 52),
 shot(10.6, [(489, 93, 1041), (485, 96, 1037), (478, 100, 1032)], [(487, 80, 1078), (490, 84, 1082), (494, 90, 1090)], (62, 66)),
 shot(17.5, [(487.2, 69.8, 1047.4), (486.0, 69.7, 1048.2)], [(484.6, 69.5, 1050.0), (484.3, 69.45, 1049.8)], (48, 38)),
 shot(22.4, [(489.0, 68.7, 1065.9), (489.3, 68.8, 1066.3)], [(493, 75.5, 1077), (492.6, 71.3, 1077)], 66, 'in'),
 shot(26.5, [(484.9, 69.1, 1049.2), (486.3, 69.2, 1048.7)], [(491.5, 69.1, 1048.1), (494.6, 69.75, 1046.9)], (60, 46))],
 dict(
  maren=cast('npc:maren', key(0, M, 'nang_den', yaw(M, (488, 0, 1046)), hand=DEN), key(3.6, M, 'tha_den', yaw(M, (488, 0, 1046))), key(5.6, M, 'ngua', yaw(M, (488, 0, 1046))),
   key(17.4, M, 'ngua', yaw(M, (487, 0, 1046)), look=(490, 84, 1040)), key(18.4, M, 'sung_so', yaw(M, (487, 0, 1046)), look=(487, 69.4, 1046)), key(19.2, M, 'sung_so', yaw(M, (492, 0, 1052)), look=(520, 92, 1110)), key(26.4, M, hide=True), slim=True, scale=.95),
  ban=cast(HERO, key(0, H, 'cam_den', yaw(H, (488, 0, 1046)), hand=DEN, who='maren'), key(4.4, H, 'ngua', yaw(H, (488, 0, 1046)), who='den'), key(17.4, H, 'ngua', yaw(H, (487, 0, 1046)), look=(490, 84, 1040)), key(18.7, H, None, yaw(H, (496, 0, 1052)), look=(520, 92, 1110)),
   key(22.3, (490.8, 68, 1068.4), 'ngua', yaw((490.8, 0, 1068.4), (493, 0, 1077)), cut=True), key(24.6, (490.8, 68, 1068.4), 'sung_so', yaw((490.8, 0, 1068.4), (493, 0, 1077)), look=(492, 73, 1077)),
   key(26.5, (487.9, 68, 1047.3), 'sung_so', yaw((487.9, 0, 1047.3), (490, 0, 1050)), cut=True), key(28.6, (487.9, 68, 1047.3), 'thu_the', yaw((487.9, 0, 1047.3), (486, 0, 1052))), key(30.2, (487.9, 68, 1047.3), None, yaw((487.9, 0, 1047.3), (495, 0, 1046.6)), who='garrick'), key(30.8, (487.9, 68, 1047.3)), key(33, (493.2, 69, 1046.6))),
  den=cast('item:'+DEN, key(0, M, hide=True), key(4.35, (485.0, 70.4, 1048.6), 'xoay'), key(8, (485.6, 75.5, 1047.2), 'xoay'), key(13, (486.5, 86, 1044), 'xoay'), key(13.1, M, hide=True), glow=True, scale=.6),
  milo=cast('npc:milo', key(0, (488.8, 68, 1059.6), 'nhay', 8, look=(490, 73, 1075)), key(8.2, (488.8, 68, 1059.6), 'chi_len', 8, look=(490, 73, 1075)), key(17, (488.8, 68, 1059.6), hide=True), scale=.7),
  mina=cast('npc:mina', key(0, (490.2, 68, 1059.9), 'ngua', -6, look=(490, 74, 1075)), key(7.4, (490.2, 68, 1059.9), 'chi_len', -6, look=(492, 74, 1075)), key(9.2, (490.2, 68, 1059.9), 'nhay', -6, look=(492, 74, 1075)), key(17, (490.2, 68, 1059.9), hide=True), scale=.68, slim=True),
  orin=cast('npc:orin', key(0, M, hide=True), key(26.4, (489.0, 68, 1049.9), 'dung', 120, cut=True), key(27.6, (489.0, 68, 1049.9), 'khuyu', 120)),
  hilda=cast('npc:hilda', key(0, M, hide=True), key(26.4, (491.0, 68, 1049.3), 'sung_so', 150, cut=True), key(28.3, (491.0, 68, 1049.3), 'khuyu', 150), slim=True),
  garrick=cast('npc:garrick', key(0, M, hide=True), key(26.4, (494.8, 69, 1046.5), 'goi', 90, cut=True, who='ban'), key(31.2, (494.8, 69, 1046.5), 'vay', 90, who='ban'), scale=1.05)),
 hide=('maren', 'garrick', 'milo', 'mina', 'orin', 'hilda'), music='solbrook', noises=[noise(17.4, 'nhac_tat')],
 mists=[mist(25.6, 36, (482, 69.0, 1052), (36, 2.6, 30), (1.5, 0, -.9), alpha=.62, count=130), mist(27.5, 36, (480, 71.5, 1054), (34, 5, 30), (1.1, 0, -.6), alpha=.42, count=60)])
act('khuyu', (.7, dict(down=3.4, rlx=-46, rk=66, llx=-30, lk=62, lean=16, hx=26, rax=-10, lax=-6)), (.7, dict(down=6.2, rlx=-86, rk=92, llx=0, lk=90, lean=22, hx=38, rax=-16, re=16, lax=-16, le=16)), (.9, dict(down=8.6, rlx=-30, rk=118, llx=-24, lk=116, lean=36, hx=46, hy=8, rax=-26, re=10, lax=-22, le=10)))
act('xoay', (4, dict(twist=0)), (4, dict(twist=180)), loop=True)
gio('le', _0=.45, _1=.45, _2=(.7, dict(value=86)), _3=(1.7, dict(value=82)), _4=(6.3, dict(act='sub', who='Milo', value=44)), _5=(8.6, dict(act='sub', who='Mina', value=40)), _6=(10.9, dict(value=68)), _7=(14.4, dict(value=60)), _8=-1, _9=-1, _10=-1, _11=-1,
 _12=17.5, _13=17.5, _14=17.45, _15=-1, _16=(19.3, dict(act='sub', who='Bà Maren', value=52)), _17=22.2, _18=22.4, _19=22.4, _20=22.6, _21=(23.1, dict(value=64)), _22=26.5, _23=26.5, _24=(27.0, dict(value=56)), _25=(29.9, dict(value=60)), _26=42, _27=46)
# ---------------------------------------------------------------- 2. Garrick chắn cửa: đẩy bạn vào sau bệ than, ném búa, đứng chắn sương
moc('garrick_chan', 495.5, 69, 1046.5); BUA = 'vaeloria:garrick_hammer'; NG, BT = (497.3, 69, 1050.0), (500.4, 69, 1051.3)      # chỗ Garrick, chỗ bạn ngã sau bệ than
film('chan_cua', 'garrick_chan', 34.5, [
 shot(0, [(500.3, 70.6, 1049.6), (499.8, 70.5, 1049.7)], [(494.4, 69.9, 1050.3), (495.2, 69.8, 1050.3)], (58, 52)),
 shot(5.2, [(497.5, 70.2, 1051.5), (497.8, 70.1, 1051.6)], [(499.0, 69.9, 1050.4), (500.2, 69.5, 1051.0)], (72, 62), 'out', .9),
 shot(8.6, [(499.9, 69.8, 1051.5), (499.6, 69.9, 1051.4)], [(497.5, 70.5, 1050.1), (497.5, 70.55, 1050.1)], (52, 42)),
 shot(14.95, [(498.4, 69.95, 1051.55), (498.65, 69.95, 1051.5)], [(500.2, 69.85, 1051.15), (500.25, 69.85, 1051.15)], 48, hand=.8),
 shot(17.9, [(499.5, 70.0, 1050.6), (497.7, 70.0, 1050.6)], [(494.2, 70.2, 1050.6), (493.6, 70.2, 1050.6)], (58, 50)),
 shot(24.5, [(497.9, 70.35, 1050.9), (497.5, 70.3, 1050.7)], [(494.7, 70.0, 1048.9), (494.8, 70.0, 1048.9)], (56, 50)),
 shot(28.9, [(484.9, 70.6, 1046.3), (486.6, 70.0, 1046.9)], [(481, 69.3, 1054), (486, 69, 1054)], (62, 58))],
 dict(
  garrick=cast('npc:garrick', key(0, (495.4, 69, 1050.4), 'goi', 90), key(2.9, (495.4, 69, 1050.4)), key(4.3, (497.0, 69, 1049.9), None, who='ban'), key(5.2, (498.0, 69, 1050.5), 'xo', yaw((498.0, 0, 1050.5), BT), cut=True, who='ban'),
   key(8.6, NG, 'tay_kiem', yaw(NG, BT), cut=True, who='ban', hand=BUA), key(14.4, NG, 'nem', yaw(NG, BT), who='ban', hand=BUA), key(14.78, NG, 'nem', yaw(NG, BT), who='ban'), key(16.6, NG, None), key(17.9, (497.2, 69, 1050.6), None, cut=True), key(20.0, (494.3, 69, 1050.6), 'chan_cua', 90),
   key(23.0, (494.3, 69, 1050.6), 'quy', 90), key(24.5, P('garrick_cot'), 'tua_cot', 90, cut=True), scale=1.05),
  vaelen=cast('npc:vaelen', key(0, NG, hide=True), key(24.5, (492.4, 69, 1050.2), None, cut=True), key(25.6, (494.0, 69, 1049.3), 'hai_tay_dua', yaw((494.0, 0, 1049.3), (495.2, 0, 1048.5)), who='garrick'), key(27.0, (494.0, 69, 1049.3), 'cui_dau', yaw((494.0, 0, 1049.3), (495.2, 0, 1048.5)), who='garrick'), scale=1.08),
  ban=cast(HERO, key(0, (490.6, 68, 1050.0)), key(2.5, (494.4, 69, 1051.2), None, who='garrick'), key(3.0, (494.4, 69, 1051.2)), key(4.4, (497.4, 69, 1051.1), 'sung_so', -90), key(5.2, (499.2, 69, 1051.0), 'sung_so', yaw(BT, NG), cut=True, who='garrick'), key(5.45, (499.2, 69, 1051.0), 'nga_ngua', yaw(BT, NG), who='garrick'), key(5.8, BT, 'nga_ngua', yaw(BT, NG), who='garrick'),
   key(14.95, BT, 'bat', yaw(BT, NG), who='garrick'), key(15.18, BT, 'bat', yaw(BT, NG), who='garrick', hand=BUA), key(17.9, BT, hide=True), key(25.0, P('sau_be_than'), hide=True)),
  bua=cast('item:'+BUA, key(0, NG, hide=True), key(14.78, (497.9, 70.45, 1050.3), 'xoay_nhanh'), key(15.18, (499.95, 69.95, 1051.12), 'xoay_nhanh'), key(15.19, NG, hide=True), scale=.5)),
 hide=('garrick', 'vaelen', 'vaelen_dem'), music='none', fades=[(23.9, .5, .2, .5), (28.0, .7, .7, 1.1)],
 noises=[noise(5.45, 'entity.player.attack.knockback', .7), noise(5.95, 'entity.player.small_fall', .8, .8), noise(14.7, 'entity.player.attack.sweep', .5, .8), noise(15.18, 'item.armor.equip_iron', .9), noise(20.1, 'block.fire.ambient', .8), noise(23.0, 'item.armor.equip_leather', .7, .7)],
 mists=[mist(-5, 28.8, (481, 69.6, 1051), (24, 4, 30), (1.3, 0, 0), alpha=.6, count=110), mist(18.5, 24.9, (490.2, 70.2, 1050.6), (7, 4.5, 9), (1.2, .05, 0), alpha=.6, count=46), mist(22, 24.9, (495, 70, 1050.5), (6, 3, 6), (1.4, 0, 0), alpha=.5, count=26)])
act('xoay_nhanh', (.1, dict(twist=0)), (.1, dict(twist=180)), loop=True)
gio('chan_cua', _0=0, _1=(.9, dict(value=76)), _2=(15.7, dict(value=18)), _3=-1, _4=(8.9, dict(value=108)), _5=(15.6, dict(value=46)), _6=-1, _7=24.2, _8=-1, _9=-1, _10=28.75, _11=28.75, _12=28.75, _13=28.8, _14=28.8, _15=(30.0, dict(value=100)))

def mang(nhom, goc, chon=lambda x, y, z: True, bat=False):
    """Các khối của một nhóm đổi trạng thái (variants.json) thành một mảng chuyển động được, tính từ điểm goc. Đặt key có yaw=180 thì mảng nằm đúng hướng."""
    return [f'{x-goc[0]-DOI[0]:g} {y-goc[1]-DOI[1]:g} {z-goc[2]-DOI[2]:g} '+PAL[q[3+bat]] for q in VAR[nhom]['blocks'] for x, y, z in [q[:3]] if not PAL[q[3+bat]].endswith('air') and chon(x-DOI[0], y-DOI[1], z-DOI[2])]
KIEM = 'vaeloria:oathbreaker'
# ---------------------------------------------------------------- 3. Đáy Giếng Sâu: rơi theo lòng giếng, gặp Vaelen
moc('ham3', 565.5, 18, 1112.5); V = (565.5, 18, 1109.5)
film('gieng_day', 'ham3', 17, [
 shot(0, [(566.4, 54, 1113.6), (566.2, 36, 1114.6), (567.4, 23.5, 1119.0)], [(565.4, 18, 1112.0), (565.5, 18, 1110.2), (565.5, 19.2, 1109.5)], (74, 56)),
 shot(6.6, [(567.6, 18.9, 1113.0), (566.8, 19.1, 1112.3)], [(565.4, 19.45, 1109.5), (565.4, 19.6, 1109.5)], (48, 40)),
 shot(11.4, [(567.2, 20.3, 1107.3), (567.0, 20.25, 1107.6)], [(565.0, 19.2, 1113.5), (565.0, 19.2, 1113.5)], 54)],
 dict(vaelen=cast('npc:vaelen', key(0, V, 'chong_kiem', 0, hand=KIEM, look=(565.5, 18.4, 1113)), key(8.2, V, 'chong_kiem', 0, hand=KIEM, look=(565.9, 19.4, 1116)), key(13.2, V, 'tay_kiem', 0, hand=KIEM, who='ban'), scale=1.08),
  ban=cast(HERO, key(0, (565.3, 18, 1122.0), hide=True), key(11.4, (565.0, 18, 1121.2), None, 180, cut=True, hand='main', who='vaelen'), key(13.2, (565.0, 18, 1115.6), 'thu_the', 180, hand='main', who='vaelen'))),
 hide=('vaelen',), music='none', noises=[noise(0.3, 'vaeloria:event.hush', .8), noise(3, 'block.pointed_dripstone.drip_water', .9), noise(5.2, 'block.pointed_dripstone.drip_water', .7), noise(9.4, 'block.pointed_dripstone.drip_water', .6), noise(13.2, 'item.armor.equip_chain', .5)],
 mists=[mist(-5, 99, (565.5, 18.6, 1110), (24, 1.8, 24), (.25, 0, .1), alpha=.5, count=70), mist(-5, 99, (565.5, 30, 1112), (8, 24, 8), (0, -.2, 0), alpha=.22, count=26)])
GIO['gieng_day'] = ({}, [])
# ---------------------------------------------------------------- 4. Vaelen bị kéo đi
film('vaelen_di', 'vaelen', 11, [
 shot(0, [(567.1, 19.0, 1112.3), (566.7, 18.95, 1111.9)], [(565.45, 18.9, 1109.5), (565.45, 18.95, 1109.5)], (48, 40)),
 shot(5.5, [(566.6, 19.9, 1116.2), (566.3, 19.8, 1115.4)], [(565.5, 18.7, 1109.5), (565.5, 18.6, 1109.5)], (56, 50))],
 dict(vaelen=cast('npc:vaelen', key(0, V, 'quy_kiem', 0, hand=KIEM, look=(565.5, 18, 1111)), key(1.0, V, 'quy_kiem', 0, hand=KIEM, look=(565.0, 19.5, 1113)), key(4.4, V, 'quy_kiem', 0, hand=KIEM, look=(569, 19.4, 1112)), key(6.5, V, hide=True), scale=1.08),
  ban=cast(HERO, key(0, (565.1, 18, 1113.2), hide=True), key(5.5, (565.1, 18, 1113.0), 'sung_so', 180, cut=True, who='vaelen'), key(7.2, (565.1, 18, 1113.0), None, 180, look=(565.5, 18, 1109.5)), key(8.6, (565.3, 18, 1111.2), 'cui_dau', 180, look=(565.5, 18, 1109.5)))),
 hide=('vaelen',), music='none', noises=[noise(4.3, 'block.amethyst_block.chime', .8, .6), noise(6.3, 'entity.illusioner.mirror_move', .7, .7)],
 sparks=[spark(5.85, 'CAST', 'ICE', (565.5, 18.8, 1109.5), 1.8), spark(6.35, 'BURST', 'ICE', (565.5, 18.9, 1109.5), 2.6)],
 mists=[mist(-5, 99, (565.5, 18.4, 1110), (24, 1.4, 24), (.25, 0, .1), alpha=.45, count=60), mist(4.2, 8.2, (565.5, 18.9, 1109.5), (2.4, 2.6, 2.4), (.1, .5, 0), 0x93A4B6, .7, 44), mist(5.4, 7.6, (565.5, 18.9, 1109.5), (1.5, 2.4, 1.5), (0, .35, 0), 0x9DAEC0, .8, 40)])
gio('vaelen_di', _0=(.9, dict(value=78)), _1=-1, _2=5.6, _3=6.5, _4=-1)
# ---------------------------------------------------------------- 5. Xả mạch: mạch sáng lên, người đầu tiên trong làng tỉnh
moc('fx_vein', 565.5, 18, 1094.5); Q = (564.6, 18, 1096.5)
VEIN = [(565.5, 18, 1094.5), (565.5, 25.5, 1094.5)]
# Làng nằm theo mốc khác với đáy giếng, nên đổi tọa độ làng về tọa độ của cảnh.
LANG = lambda x, y, z: (x-473.5+AN['lantern_tree'][0]-DOI[0], y-68+AN['lantern_tree'][1]-DOI[1], z-1054.5+AN['lantern_tree'][2]-DOI[2])
HI, OR, DB, NH = P('inn_bed0', -.8, .25, -.55), LANG(480.9, 68, 1045.0), LANG(484.3, 68, 1047.4), LANG(478.4, 68, 1048.4)
SOLB_1 = shot(9.9, [P('inn_bed0', -1.8, 1.35, -2.9), P('inn_bed0', -1.6, 1.3, -2.6)], [P('inn_bed0', -.8, 1.1, -.5), P('inn_bed0', -.8, 1.15, -.5)], (58, 52))
SOLB_2 = shot(16.0, [LANG(483.6, 69.5, 1052.4), LANG(482.6, 69.7, 1051.6)], [LANG(481.0, 69.6, 1044.5), LANG(481.0, 69.7, 1044.5)], (60, 54))
SOLB = dict(hilda=cast('npc:hilda', key(0, HI, hide=True), key(9.9, HI, 'vua_tinh', 180, cut=True), slim=True),
 orin=cast('npc:orin', key(0, OR, hide=True), key(16.0, LANG(480.5, 68, 1043.6), None, 0, cut=True), key(18.2, LANG(480.9, 68, 1046.6), 'che_mat', 10, look=LANG(482, 76, 1060))),
 dan_ba=cast('npc:dan_ba', key(0, DB, hide=True), key(16.0, LANG(486.4, 68, 1046.2), None, 60, cut=True), key(18.8, DB, None, 60), key(19.6, DB, 'khoc', 70, who='nho'), slim=True),
 nho=cast('npc:dan_nho_a', key(0, NH, hide=True), key(16.0, LANG(475.6, 68, 1049.6), None, -90, cut=True), key(18.6, LANG(480.2, 68, 1048.6)), key(20.6, LANG(483.5, 68, 1047.6), 'hai_tay_dua', -80, who='dan_ba'), scale=.7))
film('xa_mach', 'fx_vein', 24, [
 shot(0, [(567.2, 20.1, 1099.0), (566.8, 19.9, 1098.6)], [(563.9, 19.2, 1096.4), (564.1, 19.3, 1096.3)], (62, 54)),
 shot(4.2, [(566.4, 18.7, 1099.4), (566.2, 18.6, 1099.0)], [(565.4, 20, 1094.5), (565.4, 23.2, 1094.5)], (66, 72)),
 SOLB_1, SOLB_2],
 dict(ban=cast(HERO, key(0, Q, 'van', 90, look=(562.8, 19.3, 1096.5)), key(4.0, Q, None, -160, look=(565.5, 21, 1094.5)), key(9.6, Q, hide=True)), **SOLB),
 hide=('hilda', 'orin', 'dan_ba', 'dan_nho_a'), music='none', fades=[(8.6, .8, .9, 1.2)], noises=[noise(.3, 'block.grindstone.use', .6, .6), noise(2.1, 'block.grindstone.use', .6, .7), noise(4.6, 'block.beacon.activate', .8)],
 sparks=[spark(4.65, 'ERUPT', 'WATER', VEIN[0], 2.3), spark(4.85, 'BURST', 'LIGHT', VEIN[0], 2.0), *[spark(4.95+i*.48, 'LINE', 'WATER' if i % 2 == 0 else 'LIGHT', (VEIN[0][0]+(i % 3-1)*.16, VEIN[0][1], VEIN[0][2]), 1.9, (VEIN[1][0]+(i % 3-1)*.12, VEIN[1][1], VEIN[1][2]), 16) for i in range(7)]],
 mists=[mist(-5, 9.8, (565.5, 18.5, 1097), (6, 1.4, 8), (0, .05, .2), alpha=.45, count=24)])
gio('xa_mach', [loi(11.6, 'Hilda', 'Sáng rồi à? Sao người tôi lạnh thế này?', 62)], _0=4.5, _1=4.5, _2=-1, _3=4.6, _4=-1, _5=-1, _6=9.5, _7=9.55, _8=(17.0, dict(value=100)))
# ---------------------------------------------------------------- 6. Cửa Đập Cổ mở
moc('fx_dap', 77.5, 63, 776.5); TD = (77.5, 78, 770.7)
film('dap_xong', 'hop_dap', 15, [
 shot(0, [(80.2, 79.9, 771.9), (79.8, 79.8, 771.8)], [(77.3, 79.2, 769.9), (77.3, 79.2, 769.8)], (60, 54)),
 shot(3.2, [(71.2, 65.5, 789.0), (72.9, 65.8, 786.8)], [(77.5, 67.6, 775), (77.5, 66.6, 775)], (58, 52)),
 shot(9.0, [(88, 78, 781), (90.5, 89, 775.5)], [(74, 62, 804), (66, 61, 822)], (60, 62))],
 dict(ban=cast(HERO, key(0, TD, 'van', 180, look=(77.5, 79.2, 769)), key(2.6, TD, 'giat_lui', 180, look=(77.5, 80.4, 769)))),
 music='none', noises=[noise(.3, 'block.grindstone.use', .6, .6), noise(1.9, 'block.iron_trapdoor.open', .8, .6), noise(3.4, 'block.iron_door.open', .9, .5), noise(4.6, 'entity.generic.splash', .9, .6), noise(5.4, 'entity.player.splash.high_speed', .9, .7), noise(6.5, 'block.water.ambient', 1), noise(9, 'block.water.ambient', 1)],
 sparks=[spark(4.2+i*.5, k, 'WATER', (77.5+(i % 3-1)*1.4, 64.5+(i % 2)*.6, 776.2+i % 2), 2.8) for i, k in enumerate(('ERUPT', 'BURST', 'ERUPT', 'BURST', 'ERUPT', 'BURST', 'ERUPT', 'BURST', 'ERUPT', 'BURST'))],
 mists=[mist(4.0, 20, (77.5, 66.0, 776.4), (4.6, 4.6, 2.6), (0, .5, 1.2), 0xC3D2DB, .72, 60), mist(4.2, 20, (77.8, 64.6, 781), (5, 1.8, 8), (0, .1, 2.6), 0xBFCFD8, .5, 40), mist(4.6, 20, (77.5, 64.0, 794), (9, 1.4, 20), (0, .05, 4), 0xC8D6DE, .34, 40)])
gio('dap_xong', _0=3.3, _1=(3.3, {}), _2=-1, _3=4.4, _4=4.4, _5=(9.8, dict(value=78)))
# ---------------------------------------------------------------- 7. Tới Bạch Thành
moc('bt_plaza', -330.5, 106, 709.5); B1, B2 = (-327.0, 106, 708.3), (-327.2, 106, 710.3)
film('toi_bach_thanh', 'bt_plaza', 17, [
 shot(0, [(-331.5, 107.1, 711.6), (-330.9, 107.3, 710.9)], [(-326.5, 107.5, 709.3), (-326.9, 107.6, 709.3)], (52, 48)),
 shot(4.6, [(-323.3, 107.7, 713.4), (-321.6, 115.0, 712.0), (-319.5, 132.0, 710.2)], [(-340, 110.5, 711.0), (-360, 113, 714), (-372, 112, 714)], (62, 60)),
 shot(12.4, [(-329.2, 107.35, 711.4), (-328.9, 107.4, 711.1)], [(-327.2, 107.55, 710.3), (-327.2, 107.6, 710.3)], (46, 42))],
 dict(ban=cast(HERO, key(0, (-320.5, 106, 708.3)), key(3.8, B1, None, 90, look=(-372, 122, 716)), key(12.4, B1, None, 90, who='lyra')),
  lyra=cast('npc:lyra', key(0, (-320.8, 106, 710.5)), key(3.9, B2, None, 90, look=(-372, 122, 716)), key(12.4, B2, 'khoanh_tay', 90, look=(-342, 108.8, 712.5)), key(14.6, B2, 'khoanh_tay', 90, look=(-329.6, 107.5, 708.2)), slim=True)),
 hide=('lyra',), music='bachthanh')
GIO['toi_bach_thanh'] = ({}, [])
# ---------------------------------------------------------------- 8. Sàn trước ngai mở ra
moc('regent', -396.5, 108, 716.5); AL = (-396.5, 108, 716.5); LO = lambda x, y, z: y < 106
film('mo_san', 'regent', 16, [
 shot(0, [(-392.6, 108.9, 714.6), (-393.1, 109.1, 714.9)], [(-396.5, 109.4, 716.5), (-396.5, 109.5, 716.5)], (52, 44)),
 shot(3.6, [(-376.0, 109.0, 719.6), (-378.0, 108.4, 718.9)], [(-383.0, 106.2, 716.2), (-384.5, 106.0, 716.2)], (64, 58)),
 shot(10.2, [(-381.1, 105.8, 716.2), (-381.4, 105.9, 716.3)], [(-386.4, 107.6, 716.9), (-386.4, 107.6, 716.9)], (56, 48))],
 dict(aldric=cast('npc:aldric', key(0, AL, 'dung', -90, look=(-390, 109, 716)), key(.7, AL, 'dung', -90, look=(-395.5, 108.8, 712.5)), key(2.0, AL, 'ra_lenh', -90, look=(-388, 107, 716)), key(5, AL, 'tay_kiem', -90, look=(-383, 105, 716)), scale=.96),
  sybil=cast('npc:sybil', key(0, (-394.9, 107, 712.9), 'cui_dau', -60), key(2.2, (-394.9, 107, 712.9), None, -90), key(5, (-391.2, 106, 711.6), None, -90), slim=True),
  ban=cast(HERO, key(0, (-387.2, 106, 716.4), None, 90, who='aldric'), key(3.4, (-386.0, 106, 716.2), 'sung_so', -90, cut=True, look=(-382, 105, 716)), key(5.4, (-386.4, 106, 716.2), None, -90, look=(-381, 104, 716))),
  lyra=cast('npc:lyra', key(0, (-387.0, 106, 718.2), None, 90, who='aldric'), key(3.4, (-385.9, 106, 718.2), 'sung_so', -90, cut=True, look=(-382, 105, 716)), key(5.6, (-386.3, 106, 718.0), 'khoanh_tay', -90, look=(-381, 104, 716)), slim=True),
  trai=cast('mang:', key(0, (-382, 106, 716), hide=True), key(4.0, (-382, 105.97, 716), None, 180, cut=True), key(4.6, (-382, 105.75, 716), None, 180), key(9.4, (-382, 105.75, 712.9), None, 180), key(9.5, (-382, 106, 716), hide=True), blocks=mang('san_ngai', (-382, 106, 716), lambda x, y, z: z < 716)),
  phai=cast('mang:', key(0, (-382, 106, 716), hide=True), key(4.0, (-382, 105.97, 716), None, 180, cut=True), key(4.6, (-382, 105.75, 716), None, 180), key(9.4, (-382, 105.75, 719.1), None, 180), key(9.5, (-382, 106, 716), hide=True), blocks=mang('san_ngai', (-382, 106, 716), lambda x, y, z: z >= 716))),
 hide=('aldric', 'sybil', 'lyra'), music='none', noises=[noise(4.0, 'block.piston.extend', .7, .5), noise(4.6, 'block.grindstone.use', .9, .5), noise(6.6, 'block.grindstone.use', .8, .5), noise(9.2, 'block.stone.place', 1, .5), noise(9.8, 'vaeloria:event.hush', .7)],
 sparks=[spark(4.2, 'CAST', 'LIGHT', (-382.0, 106.1, 716.5), 1.8), spark(6.8, 'CAST', 'LIGHT', (-382.2, 105.8, 716.5), 1.6), spark(10.4, 'CAST', 'LIGHT', (-384.5, 107.0, 716.5), 1.9)],
 mists=[mist(6.5, 30, (-382, 105.4, 716), (3.6, 1.6, 3.6), (-.5, .5, 0), 0xDCE2E6, .4, 22)])
gio('mo_san', _0=(.9, dict(value=50)), _1=4.0, _2=4.0, _3=4.0, _4=-1, _5=(11.2, dict(value=80)))
# ---------------------------------------------------------------- 9. Thạch Vệ đứng dậy
moc('fx_tru', -320.5, 47, 705.5); G0 = (-305.5, 46, 705.5); T0 = (-323.4, 46, 705.5)
film('ve_day', 'tru_an', 15, [
 shot(0, [(-325.6, 48.1, 707.9), (-325.2, 47.9, 707.5)], [(-322.8, 47.5, 705.5), (-322.8, 47.5, 705.5)], (56, 50)),
 shot(3.6, [(-313.6, 46.9, 708.9), (-312.8, 47.0, 708.5)], [(-305.6, 49.0, 705.5), (-305.6, 51.0, 705.5)], (64, 56), hand=.8),
 shot(7.5, [(-316.5, 47.6, 713.5), (-317.8, 47.9, 714.2)], [(-308.0, 49.0, 706.5), (-310.6, 48.6, 707.2)], (56, 60), hand=.9)],
 dict(ban=cast(HERO, key(0, T0, 'cham', -90, look=(-320.5, 48.5, 705.5)), key(2.5, T0, 'giat_lui', -90, look=(-320.5, 52, 705.5)), key(3.6, T0, hide=True), key(7.5, (-316.2, 46, 710.2), 'sung_so', -120, cut=True, look=(-306, 51, 706)), key(9.2, (-316.2, 46, 710.2), None, -120, who='ve'), key(10.6, (-317.6, 46, 710.8), 'thu_the', -115, hand='main', who='ve')),
  ve=cast('mob:guardian', key(0, G0, hide=True), key(7.5, G0, 'da_day', 90, cut=True), key(10.4, G0, None, 90), key(13.0, (-310.4, 46, 707.0), 'da_dam', 82))),
 hide=(), music='none', noises=[noise(2.4, 'block.beacon.power_select', .7, .6), noise(3.9, 'block.stone.break', .8, .5), noise(5.0, 'block.deepslate.break', .9, .5), noise(6.2, 'block.stone.break', .9, .4), noise(7.6, 'entity.iron_golem.step', 1, .5), noise(8.8, 'entity.iron_golem.step', 1, .5), noise(11.4, 'entity.iron_golem.step', 1, .5), noise(12.2, 'entity.iron_golem.step', 1, .5), noise(13.45, 'entity.iron_golem.attack', 1, .5), noise(13.5, 'block.anvil.land', .5, .4)],
 sparks=[spark(2.3, 'CAST', 'LIGHT', (-322.9, 47.4, 705.5), 1.2), spark(4.0, 'STEP', 'EARTH', (-306, 50, 705.5), 2), spark(5.1, 'BURST', 'EARTH', (-305.5, 46.3, 707.5), 1.4), spark(6.3, 'BURST', 'EARTH', (-305.5, 46.3, 703.5), 1.6), spark(7.6, 'QUAKE', 'EARTH', G0, 3), spark(13.45, 'QUAKE', 'EARTH', (-313.5, 46, 708.0), 4)],
 mists=[mist(4.0, 12, (-305.5, 46.8, 705.5), (8, 3, 8), (0, .2, 0), 0xCFC7B8, .5, 34)])
pose('da_quy', down=14, rlx=-60, llx=10, lean=30, hx=28, rax=-20, lax=-20)
act('da_day', (.01, dict(down=14, lean=34, hx=30, rlx=-50, llx=10, rax=-30, lax=-30)), (1.0, dict(down=11, lean=30, hx=10, rlx=-46, llx=10, rax=-44, lax=-36)), (1.4, dict(down=3, lean=10, hx=-8, rlx=-14, llx=4, rax=-12, lax=-12)), (.5, dict(hx=-4)))
act('da_dam', (.45, dict(rax=-150, lax=-150, lean=-12)), (.14, dict(rax=-40, lax=-40, lean=30, down=3)), (.8, dict(rax=-20, lax=-20, lean=10)))
gio('ve_day', _0=(2.4, dict(value=100)), _1=2.4, _2=-1, _3=(9.0, dict(value=84)), _4=7.45, _5=7.45, _6=(15.6, {}))
# ---------------------------------------------------------------- 10. Lấy Mảnh Địa Mạch
L0, AN_ = (-323.3, 46, 705.5), 'vaeloria:seal_aurelia'
film('lay_an', 'loi_tru', 17.4, [
 shot(0, [(-325.4, 47.9, 707.7), (-324.9, 47.8, 707.3)], [(-322.0, 47.5, 705.5), (-322.2, 47.55, 705.5)], (54, 46)),
 shot(4.8, [(-321.85, 47.2, 707.45), (-321.55, 47.28, 707.25)], [(-323.3, 47.58, 705.5), (-323.3, 47.62, 705.5)], (50, 42)),
 shot(10.8, [(-334, 50.5, 708.5), (-335.5, 53.5, 709.5)], [(-321, 50, 705.5), (-321, 56, 705.5)], (62, 66))],
 dict(ban=cast(HERO, key(0, L0, 'nang_an', -90, look=(-321, 47.55, 705.5)), key(3.4, L0, 'nang_an', -90, who='an'), key(4.6, L0, 'nang_an', -90, look=(-321.3, 47.5, 706.6)), key(10.8, L0, None, -90, look=(-320, 66, 705.5))),
  an=cast('item:'+AN_, key(0, (-321.1, 47.5, 705.5), 'xoay'), key(1.6, (-321.1, 47.5, 705.5), 'xoay'), key(4.0, (-322.58, 47.55, 705.5), 'xoay'), key(10.8, L0, cut=True, hide=True), glow=True, scale=.5)),
 music='none', noises=[noise(1.5, 'block.amethyst_block.resonate', 1, .7), noise(4.0, 'block.amethyst_block.chime', 1, .8), noise(10.8, 'block.beacon.deactivate', .8, .6)],
 sparks=[spark(1.6, 'CAST', 'LIGHT', (-321.2, 47.4, 705.5), 1.2), spark(3.9, 'BURST', 'LIGHT', (-322.5, 47.4, 705.5), 1.1), spark(11.0, 'LINE', 'LIGHT', (-320.5, 50, 705.5), 1.4, (-320.5, 84, 705.5), 20), spark(12.0, 'LINE', 'LIGHT', (-320.5, 50, 705.5), 1.4, (-320.5, 84, 705.5), 20)])
gio('lay_an', _0=(1.4, dict(value=60)), _1=1.5, _2=1.4, _3=-1, _4=(5.6, dict(value=90)), _5=-1, _6=-1, _7=17.2)
# ---------------------------------------------------------------- 11. Cổng Đèo Sương mở
moc('o_khoa', 667.5, 87, 846.5); D0, LY = (667.5, 87, 846.0), (665.2, 87, 847.4); HT, HP = (662, 87, 842), (673, 87, 842)
film('mo_deo', 'o_khoa', 19, [
 shot(0, [(669.9, 88.9, 847.2), (669.5, 88.7, 846.8)], [(667.4, 88.3, 845.0), (667.4, 88.4, 844.9)], (54, 48)),
 shot(3.6, [(667.5, 88.3, 857.5), (667.5, 89.2, 853.5)], [(667.5, 92.5, 842), (667.5, 91.5, 838)], (62, 58)),
 shot(11.4, [(667.5, 91.5, 845.5), (667.5, 95.0, 834.0), (668.5, 98.2, 828.5)], [(669.0, 92.5, 830.0), (674.0, 96.5, 822.0), (677.0, 97.5, 820.0)], (54, 60))],
 dict(ban=cast(HERO, key(0, (667.5, 87, 845.9), 'cham', 180, hand=AN_, look=(667.5, 88.5, 844)), key(2.6, (667.5, 87, 845.9), 'giat_lui', 180, look=(667.5, 92, 842)), key(3.6, (668.6, 87, 848.0), 'sung_so', 180, cut=True, look=(667.5, 92, 841)), key(7.6, (668.6, 87, 848.0), None, 180, look=(667.5, 91, 835)), key(11.4, D0, hide=True)),
  lyra=cast('npc:lyra', key(0, (665.0, 87, 847.4), None, 180, who='ban'), key(3.6, (666.2, 87, 848.6), None, 180, cut=True, look=(667.5, 92, 841)), key(7.8, (666.2, 87, 848.6), 'khoanh_tay', 180, look=(667.5, 91, 835)), key(11.4, D0, hide=True), slim=True),
  trai=cast('mang:', key(0, HT, hide=True), key(4.6, HT, 'mo_trai', 180, cut=True), key(10.6, HT, hide=True), blocks=mang('cua_deo', HT, lambda x, y, z: x < 667)),
  phai=cast('mang:', key(0, HP, hide=True), key(4.6, HP, 'mo_phai', 180, cut=True), key(10.6, HP, hide=True), blocks=mang('cua_deo', HP, lambda x, y, z: x >= 667))),
 hide=('lyra',), music='none',
 noises=[noise(.9, 'block.amethyst_block.resonate', 1, .9), noise(4.6, 'block.grindstone.use', 1, .4), noise(6.2, 'block.grindstone.use', 1, .45), noise(7.8, 'block.grindstone.use', .9, .4), noise(9.9, 'block.anvil.land', .5, .4),
  *[noise(12.0+t, 'block.note_block.flute', .7, p) for t, p in ((0, .84), (.55, 1.0), (.9, 1.12), (1.7, 1.26), (2.3, 1.12), (2.65, 1.0), (3.5, .84), (4.6, .75), (5.2, .84))]],
 sparks=[spark(.9, 'CAST', 'LIGHT', (667.5, 88.5, 844.5), 1), spark(2.4, 'BURST', 'LIGHT', (667.5, 88.5, 844.4), 1.2)],
 mists=[mist(5.0, 40, (667.5, 88.0, 838), (10, 3.2, 8), (0, .05, .9), 0xE4EAEE, .46, 48), mist(7.0, 40, (667.5, 87.8, 847), (14, 2.6, 12), (0, .05, .7), 0xE4EAEE, .38, 38), mist(0, 40, (670, 94, 811), (52, 8, 28), (.3, 0, .2), 0xE4EAEE, .32, 54)])
act('mo_trai', (.9, dict(twist=3)), (4.4, dict(twist=86)), (.5, dict(twist=90))); act('mo_phai', (.9, dict(twist=-3)), (4.4, dict(twist=-86)), (.5, dict(twist=-90)))
gio('mo_deo', _0=.9, _1=-1, _2=4.6, _3=4.6, _4=4.6, _5=-1, _6=-1, _7=-1, _8=(13.0, dict(value=70)))
