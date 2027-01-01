# Nghề Pháp Sư: Soren, Người Chép Bia Dư Âm (nhân vật có trong sách lore, gặp lần đầu ở Aurelia) dạy vẽ nét. Chạy bên trong story.py.
npc('soren', 'Soren', 'Người chép bia dư âm', [S('doi_bia_reu', 'read')], voice='rieng')
quest('net_tren_bia', 'Nét Trên Bia', 'soren', 'Ông lão chép bia trên Đồi Bia Rêu nói chữ trên đá không phải để đọc. Chúng là những nét vẽ, và vẽ lại cho đúng thì đất sẽ trả lời.', [
 st('stroke', 'fire', 'Cầm trượng, giữ chuột phải rồi vẽ hình tam giác, xong thì thả ra'),
 st('stroke', 'bolt', 'Vẽ tam giác rồi vẽ tiếp một nét thẳng từ dưới lên'),
 st('spell', 'hoa_cau', 'Vẽ lại hai nét đó, ngắm vào khoảng trống rồi bấm chuột trái', 3),
 st('spell', 'ao_than_hong', 'Vẽ tam giác rồi vẽ vòng tròn, bấm chuột trái để mặc áo phép'),
 st('clear', 'enc_thu_phap', 'Hai Tàn Giáp vừa trồi lên. Hạ chúng bằng phép', at='doi_bia_reu'),
 st('talk', 'soren', 'Nói chuyện với Soren')], level=2, requires=['sang'], xp=120, copper=30)
ENC['enc_thu_phap'] = dict(at='doi_bia_reu', spread=7, level=2, mobs=['tomb_husk*2'], days=0, near=30, quest='net_tren_bia:4')
_PS = '(Nghề Pháp Sư) '
talk('soren',
 a=('can:net_tren_bia', 'Khẽ thôi. Tôi đang in dở.\n\nÔng lão áp tờ giấy lên mặt đá, cọ cục mực khô qua lại. Một hình tam giác hiện ra, trắng trên nền đen.\n\nNgười ta cứ tưởng đây là chữ. Ba mươi bốn năm tôi mới hiểu: chúng là nét vẽ.', o('Vẽ để làm gì ạ?', '_gi'), o('Xin lỗi, cháu đi ngay.')),
 _gi=(None, 'Nét thứ nhất gọi một hệ. Nét thứ hai bảo nó phải làm gì.\n\nTay tôi run rồi, vẽ không ra nữa. Tay cậu thì còn vững. Muốn thử không? Cầm lấy cây gậy này.', o('Cháu thử.', act='accept:net_tren_bia lend:apprentice_staff'), o('Để khi khác ạ.')),
 b=('net_tren_bia:0-3', 'Giữ chuột phải, vẽ, rồi thả. Mỗi lần thả là xong một nét. Quên nét thì cứ giữ chuột mà đừng vẽ, bảng nét sẽ hiện ra.\n\nVẽ méo cũng được. Méo quá thì nó xịt thôi, chưa chết ai.', o('Cháu làm rơi mất trượng.', act='lend:apprentice_staff'), o('Vâng.')),
 c=('net_tren_bia:4', 'Chúng nghe thấy nét vẽ đấy! Đừng để chúng lại gần, phép cần khoảng trống mới vẽ kịp.'),
 d=('net_tren_bia:5', 'Ra hình ra dáng. Cậu cầm luôn cây gậy ấy đi.\n\nGiờ thì nói tôi nghe: cậu muốn sống bằng nghề này, hay chỉ học thêm cho biết?', o('Cháu theo nghề Pháp Sư.', '_chinh'), o('Cháu chỉ muốn học thêm.', '_phu')),
 _chinh=(None, 'Vậy thì nhớ ba điều.\n\nMana cạn mà cố vẽ thì nét sẽ lấy máu cậu. Phép lớn làm nứt trượng, trượng gãy giữa phép thì nổ. Và phép nào cũng phải dùng cho được việc mới quen tay, bắn lên trời thì không tính.\n\nSổ phép nằm trong sổ tay của cậu rồi.', o('Cháu nhớ rồi.', act='next:net_tren_bia job:phap_su')),
 _phu=(None, 'Cũng hay. Học thêm thì phép yếu hơn một chút và không hòa được hai hệ. Khi nào đổi ý cứ quay lại.', o('Cảm ơn ông.', act='next:net_tren_bia side:phap_su')),
 idle=('net_tren_bia+', 'Tấm thứ sáu. Còn ba tấm nữa là xong ngọn đồi này.\n\nÔng nhìn xuống cây trượng của bạn trước khi nhìn bạn.', o('Hỏi về các nét', '_net'), o('Ráp và sửa trượng', act='staff'), o('Cháu muốn theo hẳn nghề Pháp Sư.', act='job:phap_su', when='job:none|side:phap_su'), o('Cháu cần một cây trượng tập khác.', act='lend:apprentice_staff'), o('Hai hệ vẽ chồng lên nhau thì sao ạ?', '_hoa'), o('Cháu đi đây.')),
 _net=(None, 'Tám nét gọi hệ: tam giác là Hỏa, chữ W là Băng, lượn sóng là Phong, chữ U là Thủy, ô vuông là Thổ, chữ h là Mộc, chữ Z là Lôi, ngôi sao là Quang.\n\nMười nét gọi hình thì cậu tự ghép. Ghép đúng là phép ra, không cần ai dạy.', o('Hình thì có những gì ạ?', '_hinh')),
 _hinh=(None, 'Thẳng lên là bắn, lượn sóng là tỏa ra, xoắn ốc là xoáy. Chữ V thì rơi xuống, lật ngược lại thì trồi lên. Vòng tròn để hộ thân, nét ngang để dựng tường, chữ M để đặt bẫy, móc câu để trói, số tám nằm để lướt đi.', o('Cháu sẽ thử.', '_net')),
 _hoa=(None, 'Thì cậu có một thứ mới, hoặc mất một bên lông mày.\n\nMỗi hệ phải quen tay hai phép đã. Rồi vẽ nét hệ này, nét hệ kia, cuối cùng mới tới nét hình. Có Phong thì vẽ Phong trước.\n\nTôi từng thấy một phiến bia khắc Hỏa với Phong và một cái xoắn ốc. Phiến khác là Mộc với Quang, mũi nhọn chỉ lên trời.', o('Cháu ghi lại rồi.')),
 start=(None, 'Khẽ thôi, mực chưa khô.\n\nÔng lão cọ cục mực khô lên tờ giấy áp vào mặt đá. Từng nét trắng hiện dần ra.', o('Cháu không làm phiền nữa.')))
_K = 'job:phap_su|side:phap_su'
recipe('solbrook_staff', 90, job=_K, solbrook_iron=4, maple_resin=3); recipe('whitestone_staff', 260, job=_K, when='xuong_mo', whitestone_ingot=5, maple_resin=4)
for _w in ('garrick', 'borin'):
    for _n in D[_w].values():
        if any(p.get('act') == 'forge' for p in _n.get('options', [])): _n['options'].insert(next(i for i, p in enumerate(_n['options']) if p.get('act') == 'forge')+1, o('Ráp và sửa trượng', act='staff', when=_K))
