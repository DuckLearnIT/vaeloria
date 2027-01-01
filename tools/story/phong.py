# Nghề Tiên Phong: khiên rèn dở của Garrick, ông Harek ở Cửa Đập Cổ dạy đỡ. Chạy bên trong story.py, sau cung.py.
# Lời viết theo tools/loi-thoai/huong-dan.md. Câu cũ giữ nguyên; lựa chọn mới chỉ thêm ở cuối.
quest('khien_do', 'Chiếc Khiên Dở', 'garrick', 'Trong góc lò của Garrick có chiếc khiên bỏ dở nhiều năm. Rèn nốt nó, rồi mang xuống Cửa Đập Cổ nhờ ông Harek dạy cách đỡ.', [
 st('collect', 'solbrook_iron', 'Kiếm 3 thỏi sắt Solbrook', 3),
 st('talk', 'garrick', 'Đưa sắt cho Garrick', take=['solbrook_iron*3']),
 st('use', 'forge_anvil', 'Quai búa lên đe cho tới khi khiên lành', 5, prompt='Quai búa lên mặt khiên'),
 st('talk', 'garrick', 'Đưa Garrick xem chiếc khiên', give=['rough_bulwark']),
 st('block', 'any', 'Giữ chuột phải giơ khiên, đỡ 3 đòn của quái', 3),
 st('talk', 'harek', 'Xuống Cửa Đập Cổ, mang khiên cho ông Harek xem', at='harek'),
 st('sluice', 'any', 'Đứng chắn trước cửa đập, giữ con thuyền. Nói với ông Harek khi sẵn sàng', at='harek'),
 st('talk', 'harek', 'Nói chuyện với ông Harek')], level=3, requires=['sang'], xp=150, copper=30, items=['willow_tower'])
_MAT = o('Con để lạc mất cái khiên rồi.', act='lend:rough_bulwark')
truoc('garrick',
 _khien=(None, 'Khiên ta rèn dở. Ngày trước làm cho lính gác cổng, rồi ta nghỉ.\n\nCon muốn thì rèn nốt. Kiếm ba thỏi sắt về đây.', o('Để con đi kiếm.', act='accept:khien_do'), o('Để sau đi thầy.')),
 khien_a=('khien_do:0', 'Ba thỏi. Sắt Solbrook ấy, đừng mang đồng về.', o('Vâng.'), o('Mở lò rèn', act='forge')),
 khien_b=('khien_do:1', 'Đủ ba thỏi chưa?', o('Đủ rồi thầy.', act='next:khien_do')),
 khien_c=('khien_do:2', 'Đe kia. Năm nhát, nện từ giữa ra mép. Nhẹ tay là nó gợn.', o('Vâng.')),
 khien_d=('khien_do:3', 'Nửa kia vẫn thô. Kệ, đỡ được là được.\n\nCầm khiên lên tay, búa tay kia. Đi đỡ thử vài đòn cho quen.', o('Con cầm đi nhé.', act='next:khien_do')),
 khien_e=('khien_do:4', 'Đỡ thì đứng cho vững. Ta chỉ biết rèn, không biết đánh.\n\nDưới Cửa Đập Cổ có ông lão câu cá. Hỏi ông ấy. Đừng để ý ông ấy nói gì.', _MAT, o('Vâng.'), o('Mở lò rèn', act='forge')))
for _n in ('done', 'idle'): D['garrick'][_n]['options'].append(o('Cái khiên trong góc kia của ai vậy thầy?', '_khien', when='can:khien_do'))
_L = '!ba_chia:2'
truoc('harek',
 khien_a=(f'khien_do:5 {_L}', 'Cái nắp vung đẹp đấy. Cậu định nấu gì?\n\nÀ, khiên. Giơ lên xem nào. Cứng quá. Đập mà cứng đơ thế là vỡ.', o('Ông dạy tôi đỡ được không?', '_khien_day'), o('Ông cứ câu tiếp đi.')),
 _khien_day=(None, 'Nước dâng đều thì đứng yên mà trụ. Nước cao quá thì lùi, nhường nó.\n\nGỗ trôi lệch bên nào thì lái nó sang bên ấy. Gỗ kẹt trước mặt thì tiến lên mà đẩy.', o('Tôi hiểu rồi.', '_khien_thu', act='next:khien_do'), o('Ông nói lại được không?', '_khien_day')),
 _khien_thu=(None, 'Hiểu bằng tai thì cá cũng hiểu.\n\nRa tảng đá giữa dòng kia. Tôi xả nước, cậu giữ con thuyền sau lưng. Trôi mất là cậu đền.', o('Tôi sẵn sàng.', act='sluice:go'), o('Để tôi chuẩn bị đã.')),
 khien_b=(f'khien_do:6 {_L}', 'Chín đợt. Nhìn nước chứ đừng nhìn tôi.\n\nĐứng yên là trụ, lùi là nhường, sang bên là lái, tiến là ép. Lúc nào cũng phải giơ khiên.', o('Tôi sẵn sàng.', act='sluice:go'), _MAT, o('Chờ tôi một chút.')),
 khien_c=(f'khien_do:7 {_L}', 'Thuyền còn nguyên. Mười ba năm nay chưa ai giữ được nó.\n\nCậu có tính theo nghề này không?', o('Tôi theo nghề cầm khiên.', '_khien_chinh'), o('Học cho biết thôi.', '_khien_phu')),
 _khien_chinh=(None, 'Vậy nhớ: đỡ xong đừng hạ khiên vội. Lực nó còn nằm trong khiên đấy, búa đỏ lên là thấy.\n\nGõ búa vào khiên một cái, con nào cũng quay lại nhìn cậu. Cái khiên lớn này cầm về, tháo từ cửa cống ra.', o('Cảm ơn ông.', act='next:khien_do job:tien_phong art:tieng_de art:dam_qua_khe')),
 _khien_phu=(None, 'Cũng được. Chỉ cho một ngón thôi. Đỡ xong, gõ búa vào khiên một cái, con nào cũng quay lại nhìn cậu.\n\nĐổi ý thì lại đây. Tôi có đi đâu đâu.', o('Cảm ơn ông.', act='next:khien_do side:tien_phong art:tieng_de')),
 _khien_them=(None, 'Hỏi nhanh. Cá đang nghe.', o('Khiên búa: Trả Búa', '_khien_tra', when='!a:tra_bua'), o('Khiên búa: Đóng Cọc', '_khien_coc', when='!a:dong_coc'), o('Khiên tháp: Cắm Khiên', '_khien_cam', when='!a:cam_khien'), o('Khiên tháp: Phóng Giáo', '_khien_phong', when='!a:phong_giao'), o('Đòn nào thì không đỡ được?', '_khien_ne'), o('Thôi.')),
 _khien_tra=(None, 'Vừa đỡ vừa tiến, rồi bấm chuột trái. Nó đánh mạnh bao nhiêu, búa trả lại bấy nhiêu.', o('Hiểu rồi.', '_khien_them', act='art:tra_bua')),
 _khien_coc=(None, 'Nhảy lên rồi nện xuống. Đóng cọc đập cũng thế thôi, khác là cái cọc nó biết kêu.', o('Hiểu rồi.', '_khien_them', act='art:dong_coc')),
 _khien_cam=(None, 'Ngồi xuống rồi giơ khiên. Cắm phập xuống đất, buông tay ra nó vẫn đứng đó một lúc.', o('Hiểu rồi.', '_khien_them', act='art:cam_khien')),
 _khien_phong=(None, 'Giữ chuột trái, thấy vòng đầy thì thả. Giáo đi rồi bấm cái nữa nó về. Tôi làm với cần câu suốt.', o('Hiểu rồi.', '_khien_them', act='art:phong_giao')),
 _khien_ne=(None, 'Con nào to mà vung tay thấy viền đỏ thì tránh ra, đừng đỡ. Đập nào cũng có mực nước của nó.\n\nVới lại hết hơi là khiên rơi. Để ý hơi của cậu.', o('Tôi nhớ rồi.', '_khien_them')),
 _khien_la=(None, 'Trôi sông xuống, mắc vào cọc câu của tôi. Dùng quanh đây thì được, đi xa tôi lấy lại.\n\nCái nào?', o('Găng sắt', act='yard:yard_gauntlets'), o('Xích chùy', act='yard:yard_flail'), o('Rìu chiến', act='yard:yard_waraxe'), o('Cho tôi một người tập cùng.', act='spar:deserter', when='p:yard'), o('Trả ông này.', act='yard:', when='p:yard'), o('Thôi.')))
for _n in ('idle', 'c'): D['harek'][_n].setdefault('options', []).extend([o('Ông dạy tôi thêm đi.', '_khien_them', when='khien_do+'), o('Mấy món sắt kia ở đâu ra vậy?', '_khien_la', when='khien_do+'), o('Tôi muốn theo hẳn nghề cầm khiên.', act='job:tien_phong art:tieng_de art:dam_qua_khe', when='khien_do+ !job:tien_phong'), o('Cho tôi mượn cái khiên tập.', act='lend:rough_bulwark', when='khien_do+')])
_K = 'job:tien_phong|side:tien_phong'
recipe('solbrook_bulwark', 95, job=_K, solbrook_iron=6, maple_resin=2); recipe('willow_tower', 80, job=_K, solbrook_iron=4, reed_fiber=3, maple_resin=2)
recipe('whitestone_bulwark', 260, job=_K, when='xuong_mo', whitestone_ingot=6, maple_resin=2); recipe('whitestone_tower', 270, job=_K, when='xuong_mo', whitestone_ingot=6, iron_feather=1)
recipe('dent_hammer', 6, job=_K, solbrook_iron=1)
