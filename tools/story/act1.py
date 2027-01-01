# Hồi 1 — Đêm Thả Đèn và Bóng Tối Dưới Giếng Sâu. Lời của Garrick, Vaelen, Hilda, Bram và các văn bản lấy nguyên từ sách lore của Hoa. Chạy bên trong story.py.
quest('dem', 'Đêm Thả Đèn', 'garrick', 'Tối 15 tháng Chín năm 402. Cả Solbrook sắp thả đèn tiễn dư âm người đã khuất. Garrick còn một mẻ kiếm tập phải tôi cho xong.', [
 st('talk', 'garrick', 'Nói chuyện với Garrick bên đe'),
 st('use', 'mang_toi', 'Tôi 3 lưỡi kiếm tập trong máng nước', 3, prompt='Nhúng lưỡi kiếm vào máng nước tôi'),
 st('hit', 'dummy', 'Ra sân tập cạnh lò, chém hình nhân bằng chuột trái', 6, at='hinh_nhan'),
 st('dodge', 'any', 'Né sang bên: giữ phím đi rồi bấm Alt trái', 2, at='san_tap'),
 st('talk', 'garrick', 'Quay lại chỗ Garrick', give=['festival_lantern']),
 st('talk', 'lyra', 'Mang chiếc đèn lồng đồng ra bờ suối cho Lyra', take=['festival_lantern']),
 st('talk', 'maren', 'Tới quảng trường gặp bà Maren'),
 st('flag', 'mist', 'Ngắm đèn bay lên trời đêm', at='lantern_tree'),
 st('reach', 'garrick_chan', 'Sương đang tràn xuống! Chạy về lò rèn', radius=5, play='chan_cua'),
 st('flag', 'morning', 'Nấp sau bệ than đang cháy', at='sau_be_than')], main=True, xp=90, copper=20, next='sang')
quest('sang', 'Buổi Sáng Không Tiếng Gà', 'lyra', 'Lửa lò đã tàn. Cả làng ngủ, không ai chết, cũng không ai tỉnh. Garrick đứng dựa cột, hơi thở kéo dài hai phút một nhịp.', [
 st('see', 'garrick', 'Tới bên Garrick', at='garrick_cot'),
 st('use', 'bua_ren', 'Nhặt chiếc búa rèn cũ', prompt='Nhặt chiếc búa Garrick ném cho bạn', give=['garrick_hammer'], set=['p_bua']),
 st('talk', 'lyra', 'Tìm Lyra trong hốc đá ven suối')], main=True, xp=70, next='xe_den')
quest('xe_den', 'Chuyến Xe Đèn Cuối', 'bram', 'Đoàn xe áo tro đang rút về phía Giếng Sâu. Muốn đuổi kịp thì phải có ngựa, mà Trạm Ngựa chỉ còn một chiếc xe gãy trục.', [
 st('talk', 'bram', 'Tới Trạm Ngựa gặp lão Bram'),
 st('clear', 'enc_truc', 'Đánh đuổi toán cướp giữ trục sắt trên sườn đồi phía đông', at='enc_truc'),
 st('use', 'truc_sat', 'Lấy lại trục sắt', prompt='Vác trục sắt lên', give=['iron_axle']),
 st('use', 'thanh_sat', 'Về lò rèn lấy thanh sắt Garrick để lại', prompt='Cầm thanh sắt còn dấu búa của Garrick', give=['garrick_bar']),
 st('use', 'lantern_cart', 'Lắp trục và nẹp thanh sắt vào Xe Đèn', prompt='Sửa Xe Đèn Solbrook', take=['iron_axle', 'garrick_bar'], play='sua_xe'),
 st('talk', 'bram', 'Báo cho lão Bram', give=['horse_whistle'])], main=True, xp=160, copper=40, next='dau_bun')
quest('dau_bun', 'Dấu Bùn Trên Bậc Đá', 'lyra', 'Sương không gọi từ trời xuống. Nó được bơm lên từ Giếng Cổ. Phải có người lên Đỉnh Hương Ấn xem ai đã làm việc đó, và họ đi đâu.', [
 st('use', 'bia_reu_1', 'Lên Đồi Bia Rêu xem tấm bia lớn', prompt='Gạt rêu trên mặt bia', play='xem_bia'),
 st('clear', 'enc_huong', 'Lên Đỉnh Hương Ấn, đuổi toán tuần tra áo tro', at='enc_huong'),
 st('use', 'huong_ban', 'Xem bàn hương dưới quả chuông', prompt='Xem thứ họ để lại trên bàn hương', play='xem_huong'),
 st('use', 'mieng_gieng', 'Lần theo ống đồng xuống Giếng Cổ', prompt='Cúi nhìn xuống Giếng Cổ', set=['lyra_ham'], play='xem_gieng'),
 st('talk', 'lyra', 'Gặp Lyra trước cửa Hầm Mộ Giếng Sâu')], main=True, xp=330, copper=45, set=[], next='gieng_sau')
quest('gieng_sau', 'Hầm Mộ Giếng Sâu', 'lyra', 'Hầm mộ sau nghĩa trang không phải lăng mộ. Dấu bùn của Hội Tịch Mạch đi thẳng xuống dưới.', [
 st('reach', 'ham1', 'Xuống tầng một', radius=9),
 st('doc', 'nhiet_do', 'Tìm giấy tờ của Hội Tịch Mạch ở tầng mộ', at='doc_nhietdo'),
 st('reach', 'ham2', 'Tìm lối xuống tầng hai', radius=10),
 st('flag', 'van_xong', 'Mở 3 van đồng theo chiều nước chảy, ít khoanh đồng trước', at='van_1'),
 st('reach', 'ham3', 'Xuống đáy giếng', radius=13, play='gieng_day'),
 st('talk', 'vaelen', 'Đối mặt Đội trưởng Vaelen'),
 st('flag', 'vaelen_down', 'Đánh bại Vaelen', at='vaelen'),
 st('talk', 'vaelen', 'Nghe Vaelen nói', give=['well_key', 'cassian_letter']),
 st('use', 'van_xa', 'Dùng chìa khóa mở Van Xả ở đáy giếng', prompt='Tra chìa, xoay Van Xả', play='xa_mach')], main=True, xp=620, copper=120, next='du_am')
quest('du_am', 'Dư Âm Trở Về', 'hilda', 'Một luồng khí ấm yếu ớt dâng lên mặt đất. Trên làng có người vừa cựa mình.', [
 st('talk', 'hilda', 'Về làng. Quán Trọ Đèn Lồng có người đang khóc'),
 st('talk', 'lyra', 'Lyra đang ở bên Garrick'),
 st('talk', 'maren', 'Báo tin cho bà Maren ghi vào Sổ Cư Dân')], main=True, xp=180, copper=60, items=['solbrook_mail'], set=['hoi_1'])

# ---------------------------------------------------------------- hội thoại
talk('_asleep', start=(None, 'Hơi thở rất chậm và đều. Trên người có tấm chăn ai đó đã đắp ngay ngắn, góc chăn gài dưới vai để khỏi tuột.'))
talk('_bed', start=(None, 'Đang ngủ say. Để sáng mai hãy hỏi.')); talk('_none', start=(None, 'Chào bạn.'))
talk('garrick',
 a=('dem:0', 'Học việc. Mấy giờ rồi mà còn đứng đó ngắm lửa?\n\nLũ trẻ sắp kéo ra quảng trường cả rồi. Mà mẻ kiếm tập này còn ba lưỡi chưa tôi.', o('Để con làm nốt.', '_toi'), o('Tối nay thầy có ra thả đèn không?', '_den')),
 _den=(None, 'Để xem đã.\n\nLò còn đỏ thì ta còn đứng đây. Con thì đi. Trẻ con mà không thả đèn thì phí mất một mùa thu.', o('Con hai mươi rồi thầy.', '_toi')),
 _toi=(None, 'Ba lưỡi. Kẹp ở sống, nhúng một hơi, đừng khuấy. Thép không sợ lửa mạnh, chỉ sợ lửa chập chờn. Làm người cũng vậy.\n\nMáng nước ở góc kia.', o('Vâng.', act='next:dem')),
 b=('dem:1', 'Một hơi thôi. Nghe nó xèo cho tới lúc im hẳn.'),
 c=('dem:2', 'Đập lệch một li thì khi ra trận lệch một mạng. Ra sân mà thử. Hình nhân nó không biết giận đâu.'),
 d=('dem:3', 'Chém giỏi mà đứng im thì cũng thành hình nhân. Tập né đi.'),
 e=('dem:4', '…\n\nTạm được rồi.', o('Thầy vừa khen con đấy ạ?', '_khen'), o('Còn việc gì nữa không thầy?', '_dem')),
 _khen=(None, 'Ta bảo tạm được. Đem cái đèn này đi.', o('Đèn của ai vậy thầy?', '_dem')),
 _dem=(None, 'Đèn của con bé Lyra. Quai đồng gãy, ta hàn lại rồi. Nó đang ngồi bờ suối phía sau lò, từ chiều tới giờ, đo gió với đo giếc gì đó.\n\nĐưa xong thì ra quảng trường luôn. Khỏi quay lại đây.', o('Con đi đây.', act='next:dem')),
 f=('dem:5', 'Bờ suối, phía sau lò. Đừng để đèn va vào đá, ta không hàn lại lần nữa đâu.'),
 g=('dem:6', 'Đi đi. Ta tắt bễ rồi ra sau.'),
 h=('f:le_dang', 'Đèn của con vẽ hình cái búa à?\n\n…Vẽ xấu quá.'),
 i=('f:mist', 'Ra sau bệ than! Ngay!'),
 done=('f:seal_4', 'Lửa còn, người còn.', o('Mở lò rèn', act='forge')),
 idle=(None, 'Lò còn đỏ là còn việc.', o('Mở lò rèn', act='forge')),
 _mien=(None, 'Garrick đứng dựa vào cột gỗ, mắt nhắm nghiền. Bàn tay vẫn nắm mép cửa, như thể gió còn đang lùa.\n\nBạn đếm. Hai phút mới có một nhịp thở.'))
talk('lyra',
 a=('dem:5', 'Đứng yên! Đừng bước qua sợi chỉ đó. Rồi, cảm ơn, giờ thì thở đi.\n\nBạn thấy không? Sợi chỉ bay về phía mình. Gió tối nay thổi ngược từ miệng Giếng Cổ lên, lạ lắm.', o('Đèn của bạn đây. Thầy tôi hàn lại quai rồi.', '_den'), o('Gió thổi ngược thì sao?', '_gio')),
 _gio=(None, 'Thì giếng đang thở ra. Mà giếng thì không thở, đúng không?\n\nTôi hỏi bà Maren, bà bảo chuyện dưới giếng cứ để nắp đá lo. Tôi ghét câu đó kinh khủng.', o('Đèn của bạn đây.', '_den')),
 _den=(None, 'Ôi, hàn còn đẹp hơn lúc mới! Bác ấy có càu nhàu không? Có chứ gì.\n\nBạn ra quảng trường trước đi, sắp tới giờ Tý rồi. Tôi đo nốt chỗ này. Nếu có gì lạ tôi sẽ hét lên.', o('Đừng ngồi sát mép nước quá.', act='next:dem')),
 b=('f:le_dang', 'Từ đây nhìn đèn đẹp hơn ở quảng trường đấy. Suỵt. Gió lại đổi rồi.'),
 c=('sang:0-1', 'Bạn… bạn còn thức. Ơn trời. Bác Garrick đâu?'),
 d=('sang:2', 'Bạn còn thức! Đưa tay đây. Ấm. Là người thật.\n\nTôi nấp trong hốc đá này cả đêm. Sương trôi tới sát mép nước chảy xiết thì tan ra, như muối. Chỗ này, chỗ này, và chỗ này nữa.', o('Cả làng ngủ hết rồi. Thầy tôi cũng vậy.', '_ho'), o('Bọn áo tro là ai?', '_ao')),
 _ao=(None, 'Tôi không biết tên họ. Tôi chỉ thấy họ bế từng người vào nhà. Có một người quay lại nhặt chiếc giày của thằng bé Milo, xỏ vào chân cho nó, rồi mới đi tiếp.\n\nCướp mà làm vậy sao?', o('Cả làng ngủ hết rồi. Thầy tôi cũng vậy.', '_ho')),
 _ho=(None, '…Tôi xin lỗi.\n\nNhìn cái này đi. Tôi vẽ suốt đêm, tay run nên hơi xấu. Sương không phải từ trên trời xuống. Nó được bơm lên, từ Giếng Cổ dưới chân Đỉnh Hương Ấn. Có ống, có người đứng canh.', o('Vậy thì có thể tắt nó.', '_tat')),
 _tat=(None, 'Đó là câu đầu tiên hôm nay tôi thích nghe.\n\nĐoàn xe của họ đang rút về hướng Giếng Sâu. Đi bộ thì không kịp đâu. Lão Bram ngủ quên trong chuồng ngựa nên thoát, tôi vừa nghe ông ấy chửi con Đèn. Xuống Trạm Ngựa đi, tôi canh ở đây.', o('Tôi quay lại ngay.', act='next:sang')),
 e=('xe_den', 'Tôi đang nối lại các vệt sương trên bản đồ. Bạn lấy được ngựa chưa?'),
 f=('dau_bun:0|dau_bun:1', 'Đường bậc đá sau đền dẫn lên Đỉnh Hương Ấn. Đồi Bia Rêu ở bên trái, thấp hơn. Trên bản đồ tôi đánh dấu cả rồi.'),
 g=('dau_bun:4', 'Dấu bùn đi vào đây. Mười hai người vào, không ai ra.\n\nMà nhìn cái cửa này xem. Hầm mộ quý tộc thì phải có tên dòng họ. Ở đây chỉ có chỗ đục sẵn mà không ai khắc gì.', o('Mộ giả à?', '_gia')),
 _gia=(None, 'Nếu một vùng đất bị xóa khỏi bản đồ của nhà vua, điều đó chỉ có nghĩa là dưới lớp cỏ ở đó chắc chắn có thứ rất đáng để chúng ta đào lên.\n\nTôi ở trên này trông đường. Nếu có xe quay lại tôi sẽ thổi còi. Cầm thêm thuốc này.', o('Cảm ơn Lyra.', act='next:dau_bun give:willow_tonic*2')),
 h=('gieng_sau', 'Chưa thấy xe nào quay lại. Cẩn thận nhé, nước dưới đó đen lắm.'),
 i=('du_am:1', 'Tôi bắt mạch cho bác ấy ba lần rồi. Lại đây.\n\nHilda, Orin và những người kia, sợi Tĩnh Miên của họ nối về Giếng Sâu. Bạn xả giếng, sợi đứt, họ tỉnh. Còn của bác Garrick thì không. Nó chia làm bốn.', o('Bốn?', '_bon')),
 _bon=(None, 'Bốn Trụ Ấn của bốn vương quốc. Aurelia, Kazenori, Qasir, Skjold. Ai đó đã buộc bác ấy vào cả bốn.\n\nVà lá thư Vaelen đưa bạn có dấu triều đình. Câu trả lời đầu tiên nằm ở Bạch Thành, phía bắc thung lũng.', o('Vậy ta đi Bạch Thành.', '_di')),
 _di=(None, 'Ta đi Bạch Thành.\n\nTrước hết báo cho bà Maren đã. Bà ấy ghi tên từng người đang ngủ, để không ai bị quên. Hôm nay bà được gạch bớt vài dòng.', o('Tôi qua chỗ bà.', act='next:du_am')),
 j=('f:w1 !f:lyra_nghi', 'Bác ấy vẫn ấm. Tôi thay phiên ngồi đây với Hilda.\n\nSẵn sàng thì ta lên đường về phía bắc.'),
 idle=(None, 'Trên bản đồ của tôi có một chấm nhỏ là bạn. Đừng đi lạc khỏi giấy nhé.'))
talk('maren',
 a=('dem:6', 'Học việc của Garrick đây rồi. Lại gần để bà nhìn. Lớn quá.\n\nNăm mươi năm nay năm nào bà cũng thắp ngọn đầu tiên. Lửa giữ hương nhà thờ tổ, chuyền tay qua đây. Cháu đứng cạnh bà nhé?', o('Cháu sẵn sàng rồi ạ.', '_thap'), o('Cháu đi dạo thêm một vòng đã.')),
 _thap=(None, 'Người đi thì để dư âm bay lên trời, đừng vướng lại dưới giếng.\n\nNào. Giờ Tý.', o('Thắp đèn.', act='next:dem play:le')),
 b=('dem:0-5', 'Chưa tới giờ đâu cháu. Xong việc cho Garrick rồi hãy ra.'),
 le=('f:le_dang', 'Đẹp quá. Năm nào bà cũng tưởng mình sẽ quen.'),
 c=('f:morning !f:w1', 'Vào đi cháu. Bà ngồi giữ hương trong nhà thờ tổ nên chỉ ngấm một ít. Chân tay cứ như của ai.\n\nBà đang ghi Sổ Cư Dân. Ai ngủ, ngủ ở nhà nào. Ba mươi tám người. Áo tro họ xếp ngay ngắn lắm, bà chỉ việc đi đọc tên.', o('Kho chung của làng còn gì không ạ?', act='shop:kho_lang'), o('Bà nghỉ đi ạ.', '_nghi'), o('Cho cháu xem sổ.', act='doc:so_cu_dan')),
 _nghi=(None, 'Nghỉ thì bà cũng thành một dòng trong sổ này mất. Cháu cứ đi. Làng còn bà.'),
 d=('du_am:2', 'Bà nghe tiếng Hilda khóc từ tận đây. Lần đầu trong đời bà mừng vì nghe người ta khóc.\n\nĐể bà gạch. Hilda. Orin. Sáu người nữa ở xóm trên, xóm dưới. Còn Garrick…', o('Thầy cháu phải chờ thêm ạ.', '_cho')),
 _cho=(None, 'Vậy thì chờ. Tên nó bà viết ở dòng cuối, chữ to.\n\nHôm qua bà Hilda với thằng Orin mở rương sau lò. Bộ giáp này Garrick rèn cho cháu, định đưa sau đêm hội. Mặc vào đi. Đường lên Bạch Thành không hiền đâu.', o('Cháu sẽ mang câu trả lời về.', act='next:du_am set:lyra_san_sang play:het_hoi')),
 idle=(None, 'Ở Solbrook này đứa nào sinh ra bà cũng nhớ tên. Cháu thì Garrick đặt, nên bà nhớ hai lần.', o('Kho chung của làng', act='shop:kho_lang'), o('Xem Sổ Cư Dân', act='doc:so_cu_dan')))
talk('bram',
 le=('!f:morning', 'Ngắm đèn hả? Lão ở đây với chúng nó. Con Đèn hôm nay dở chứng, cứ dậm chân suốt.'),
 a=('xe_den:0', 'Ngựa khôn hơn người nhiều, nhóc ạ. Đêm qua sương vừa tràn xuống là cả chuồng nó dậm chân báo động — chỉ có con người mải ngửa cổ ngắm đèn nên chẳng ai nghe.', o('Lão thoát được nhờ ngủ trong chuồng?', '_ngu'), o('Cháu cần một con ngựa.', '_ngua')),
 _ngu=(None, 'Say rồi lăn ra ngủ thì có! Bờm chúng nó sáng lên, sương cứ dạt ra. Lão mở mắt thấy mình nằm giữa bốn cái bờm vàng, tưởng chết rồi cơ.', o('Cháu cần một con ngựa.', '_ngua')),
 _ngua=(None, 'Con Đèn chỉ chịu người nào nó tin. Mà nó tin người biết làm việc.\n\nXe Đèn kia gãy trục. Trục sắt mới thì bị bọn đào ngũ cuỗm mất hôm kia, chúng dựng lều trên sườn đồi phía đông. Lấy trục về, qua lò lấy thanh sắt nẹp Garrick chừa sẵn cho lão, rồi sửa cái xe. Xong thì ta nói chuyện ngựa.', o('Cháu đi lấy.', act='next:xe_den')),
 b=('xe_den:1|xe_den:2', 'Sườn đồi phía đông, thấy khói là tới. Chuột phải để đỡ, đúng lúc lưỡi nó lóe trắng. Còn nếu người nó đỏ lên thì né, đừng cãi.'),
 c=('xe_den:3|xe_den:4', 'Thanh sắt ở cạnh máng nước trong lò, Garrick để riêng ra đó. Xe thì ngay trước chuồng.'),
 d=('xe_den:5', 'Để lão đẩy thử. …Êm. Đường búa này nhìn là biết học trò ai.\n\nLại đây. Đứng yên cho nó ngửi. Đấy, nó gật đầu rồi, thấy chưa? Cầm lấy cái còi. Bấm V là nó tới, xa mấy cũng tới.', o('Chào Đèn. Đi với tôi nhé.', act='horse:0 next:xe_den')),
 w=('f:w1', 'Con Đèn sáng nay ăn hết hai máng cỏ. Nó biết trước cả lão là có người tỉnh.', o('Kể cháu nghe hồi trẻ đi.', '_tre')),
 _tre=(None, 'Chở sắt lên Bạch Thành, mười hai chuyến. Chuyến cuối lật xe, gãy cái chân này. Con ngựa đứng canh lão suốt đêm.\n\nTừ đó lão không cãi nhau với ngựa nữa.'),
 idle=(None, 'Đi vòng ra trước nó. Đừng đứng sau lưng ngựa, kể cả khi nó quý cháu.'))
talk('vaelen',
 a=('gieng_sau:5', 'Vaelen tháo mũ trụ, đặt xuống phiến đá. Hai vết sẹo bỏng lạnh chạy dọc gò má.\n\n"Ta biết cậu là học trò của thợ rèn Garrick. Ta cũng từng có một đứa con gái nhỏ bằng tuổi cậu lúc nó mới tới làng."', o('Con gái ông…', '_con'), o('Ông đã làm gì thầy tôi?', '_thay')),
 _thay=(None, '"Ông ấy tự bước ra chắn cửa. Ta chưa từng thấy ai làm vậy. Ta đã bảo họ đắp áo cho ông."', o('Vì sao ông làm chuyện này?', '_con')),
 _con=(None, '"Nó chết ở Đầm Sậy năm 398 vì chứng Héo Mạch — hai tuần liền không thể uống nổi một ngụm nước vì đất dưới chân nhà đã chết. Ngài Cassian cho ta thấy: nếu ta không ru Solbrook ngủ đêm nay, mùa đông năm sau cả thung lũng này sẽ chết cạn như con gái ta."', o('Tôi phải đánh thức họ.', '_rut')),
 _rut=(None, '"Rút kiếm đi, cậu bé — nếu cậu thắng ta, ta sẽ đưa chìa khóa Đỉnh Hương cho cậu. Nhưng hãy nhớ: đánh thức họ dậy nghĩa là cậu phải tìm cách cứu họ thật sự."', o('Rút kiếm.', act='next:gieng_sau set:vaelen_fight heal:0'), o('Khoan đã.')),
 b=('gieng_sau:6 !f:vaelen_down', '"Còn đứng dậy được. Tốt. Garrick dạy cậu không uổng."', o('Rút kiếm lần nữa.', act='set:vaelen_fight heal:0'), o('Để tôi thở đã.')),
 c=('gieng_sau:7', 'Vaelen quỳ một gối, kiếm cắm xuống lớp băng đang tan. Ông tháo từ cổ một chiếc chìa khóa đồng và một phong thư dấu sáp đỏ.\n\n"Đem cái này tới Bạch Thành. Hỏi bọn chúng xem 300 năm nay bọn chúng đã chôn gì dưới Đồi Đá Trắng."', o('Khoan, Cassian là ai?', act='next:gieng_sau play:vaelen_di')),
 idle=(None, '"Lùi lại, cậu bé. Chuyện ở đây chưa phải của cậu."'))
talk('hilda',
 le=('!f:morning', 'Súp củ cải sắp chín rồi. Có thấy thằng nhỏ nhà cô đâu không? Bảo nó vào quàng khăn đã rồi hẵng đi thả đèn!'),
 a=('du_am:0', 'Nắng… có nắng này cháu. Nắng thật.\n\nHilda ngồi trên bậc thềm, hai tay úp mặt, khóc như trẻ con.', o('Cô ngủ một đêm và gần hết một ngày.', '_ngay')),
 _ngay=(None, 'Cô nhớ cô đang chạy ra gọi thằng nhỏ. Rồi… ấm lắm. Như ai đắp chăn cho.\n\nMà cháu từ dưới giếng lên đấy à? Người đầy bụi thế kia. Người đi đánh nhau dưới giếng về mà không có bát nóng là không được. Ngồi xuống!', o('Cháu ăn xong rồi đi ngay.', '_an')),
 _an=(None, 'Ăn từ từ. Con bé Lyra đang ở lò rèn với Garrick. Nó bảo cô đừng vào vội, nên chắc là… ông ấy chưa dậy.\n\nCầm thêm bánh. Vỏ tro, nướng bằng than lò nhà cháu đấy.', o('Cháu qua đó.', act='next:du_am give:hunter_stew*2 heal:0')),
 idle=(None, 'Vào đi, còn bàn cạnh lò sưởi. Bát nào ở đây cũng nóng.', o('Mua bán', act='shop:hilda'), o('Thuê phòng tới sáng (10 đồng)', act='rest:10', when='gold:10'), o('Dạo này có tin gì không cô?', '_tin')),
 _tin=(None, 'Khách từ Đồng Vàng kể mấy tay lính đào ngũ lạ lắm: không cướp lương dân thường, chỉ chặn xe chở gạch xây giếng của triều đình.\n\nCòn khách Bạch Thành thì chẳng kể gì. Hỏi tới giếng là họ gọi thêm rượu.', o('Mua bán', act='shop:hilda')))
talk('orin', le=('!f:morning', 'Chẻ nốt đống này cho lò của Garrick rồi ra. Tôi nợ ông ấy một mạng, trả bằng củi cả đời chưa hết.'), idle=(None, 'Tôi tỉnh rồi. Garrick thì chưa. Vậy thì tôi chẻ sẵn củi, ông ấy mở mắt là có lửa.', o('Mua củi, tên', act='shop:orin'), o('Trong rừng có gì lạ không?', '_rung')), _rung=(None, 'Rừng Phong Lâm phía tây. Có con hươu, gạc mọc gai đỏ như máu. Thấy lá rung mà không có gió thì đứng im.\n\nHồi trẻ tôi lạc trong đó ba ngày. Garrick vác tôi về, vừa đi vừa mắng.'))
talk('elara', le=('!f:morning', 'Trà lá sậy đây, uống cho ấm bụng rồi đi xem đèn. Hôm nay miễn phí, hôm nay ngày hội.'), idle=(None, 'Đưa tay tôi xem mạch. Ừ, chảy đều.', BUY('elara')))
talk('tomas', le=('!f:morning', 'Ba cái cối quay từ sáng, bột đủ cho cả làng làm bánh hội. Anh có thấy hai đứa song sinh nhà tôi không? Nghe tiếng cười thì đi về hướng đó.'), idle=(None, 'Nước đập vào guồng nghe đã tai thật. Cả đời tôi chưa bao giờ thèm nghe nó tới vậy.'))
talk('milo', le=('!f:morning', 'Đèn tụi em vẽ hai con cá! Con to là em!'), idle=(None, 'Anh ơi, đèn giấy đêm qua bay cao đến đâu rồi ạ?')); talk('mina', le=('!f:morning', 'Con to là em chứ. Milo là con cá nhỏ đang khóc.'), idle=(None, 'Tối nào tụi em cũng treo một cái đèn trước lò rèn. Để chú Garrick dậy là thấy liền.'))
talk('kaito', le=('!f:morning', 'Ở quê tôi, đèn thả xuôi sông chứ không thả lên trời. Kiểu nào thì cũng là tiễn người.'), idle=(None, 'Nước suối này hiền. Sông quê tôi thì không.')); talk('fenn', le=('!f:morning', 'Thả một ngọn đèn qua suối sâu, gió thu mang lửa đi về đâu… Bạn hát được không? Không sao, hát dở mới vui.', o('Cho tôi xem lời bài hát.', act='doc:khuc_tha_den')), idle=(None, 'Tôi vẫn còn nhớ mình đang hát dở câu nào.', o('Cho tôi xem lời bài hát.', act='doc:khuc_tha_den')))
talk('lin', le=('!f:morning', 'Sắt Solbrook đổi gia vị Qasir, gia vị Qasir đổi trà Kazenori, trà Kazenori đổi lấy một đêm ngủ ngon ở đây. Buôn bán là vậy.'), idle=(None, 'Hàng của tôi đi xa hơn tôi.'))
for id, le, sau in (('dan_banh', 'Bánh vỏ tro phải nướng cạnh than lò rèn mới đúng vị. Nên cả làng này nợ Garrick tiền than.', 'Mẻ bánh tôi ủ đêm đó nở tràn cả khay.'), ('dan_det', 'Giấy đèn năm nay tôi hồ hai lớp. Bay cao hơn, lâu cháy hơn.', 'Sợi vải dệt dở vẫn nằm nguyên trên khung.'), ('dan_ong', 'Ba hôm nay ong không bay về phía đồi. Chắc trở trời.', 'Ong lại bay về phía đồi rồi.'), ('dan_san', 'Thú trong rừng dạt cả xuống đồng. Có gì đó đuổi chúng.', 'Tôi mơ thấy mình đi săn, đi mãi không thấy con nào.'), ('dan_da', 'Nắp Giếng Cổ ấy, ba tấc đá, một khối liền. Ai lại bảo nó rên được.', 'Ba tấc đá mà họ nhấc như không. Tôi nghĩ mãi không ra.'),
  ('dan_ruong', 'Bắp cải năm nay ngọt. Chỉ có luống sát đồi là vàng hết lá.', 'Tôi tỉnh dậy, việc đầu tiên là chạy ra xem bắp cải. Vợ tôi giận tới giờ.'), ('dan_ba', 'Đèn này bà viết tên ông nhà bà. Chữ bà xấu, mà ông ấy đọc quen rồi.', 'Bà mơ thấy ông nhà bà. Ông không nói gì, chỉ ngồi đan rổ. Dậy thấy nhớ.'), ('dan_cu', 'Ngồi đây từ chiều để giữ chỗ. Năm ngoái bị thằng Tomas đứng chắn mất.', 'Cả làng ngủ một giấc mà lưng ta vẫn đau. Bất công.'), ('dan_co', 'Giặt nốt chậu này rồi thay váy đi hội. Nước hôm nay lạnh hơn mọi hôm.', 'Chậu đồ hôm đó khô cong trên đá. Ít ra không ai lấy.'), ('dan_anh', 'Mười hai gánh rồi. Nước giếng làng vơi đi một gang so với hè.', 'Nước giếng lên lại rồi. Một đốt ngón tay thôi, nhưng lên.'), ('dan_nho_a', 'Em chém hình nhân được bảy nhát! Bác Garrick bảo em cầm ngược kiếm.', 'Em ngủ lâu nhất xóm! Em thắng!'), ('dan_nho_b', 'Đèn em vẽ con ngựa nuốt đèn lồng. Anh biết chuyện đó không?', 'Mẹ em ôm em chặt quá, em không thở được.')):
    talk(id, le=('!f:morning', le), idle=(None, sau))
for i in range(6): talk(f'ao_tro_{i}', idle=(None, ('Người áo tro khẽ lắc đầu, đặt một ngón tay lên môi, rồi kéo chăn đắp cho người đang ngủ.', 'Người áo tro nhìn chiếc búa trong tay bạn. "Về chỗ có lửa đi," họ nói nhỏ. "Đêm nay lạnh."')[i % 2]))

# ---- người ở các địa danh ngoài làng
talk('cuu_binh', idle=(None, 'Người lính ngẩng lên khỏi tấm bản đồ. Trên ngực áo còn vết chỉ của một phù hiệu đã tháo.\n\n"Không phải lính đi bắt chúng tôi. Lính thật thì đã hô từ ngoài cổng. Ngồi đi."', o('Vì sao các ông bỏ ngũ?', '_vi'), o('Mấy cái trục sắt kia là của cối xay Đồng Vàng?', '_truc'), o('Ông biết Vaelen không?', '_vaelen', when='gieng_sau+'), o('Tôi chỉ đi ngang.')),
 _vi=(None, '"Triều đình bảo chúng tôi đất khô là do trời hạn, nhưng tại sao cứ chỗ nào có cột đá trắng mới dựng là giếng cạn trước?"\n\nAnh hất cằm về phía mấy viên gạch vứt cạnh giếng. "Lệnh cuối cùng của tôi là xây tường bịt giếng làng Đồng Vàng. Tôi đọc lệnh, gấp lại, rồi đi."', o('Vậy sao không theo áo tro?', '_ao')),
 _ao=(None, '"Họ có tới hỏi. Tôi nói tôi không muốn đánh đổi tội ác này lấy một tội ác khác."', o('Tôi hiểu.')),
 _truc=(None, '"Phải. Xe gạch xây giếng đi bằng bột của làng ấy. Cối dừng thì xe dừng."\n\nAnh im một lúc. "Tôi biết dân làng cũng đói theo. Khi nào có người tới nói chuyện cho ra nhẽ, tôi sẽ trả."', o('Tôi sẽ nhớ câu này.')),
 _vaelen=(None, '"Tôi từng đi sau lưng ông ấy hai bước, suốt nhiều năm. Ông ấy không bao giờ ăn trước lính."\n\nAnh nhìn xuống tay mình. "Nếu cậu đã gặp ông ấy mà còn đứng đây, thì ông ấy muốn vậy."', o('Có lẽ thế.')))
talk('linh_a', idle=(None, 'Từ trên này thấy được khói lò Solbrook. Hôm nào không thấy là tôi mất ngủ.')); talk('linh_b', idle=(None, 'Củ cải của dân cho đấy, không phải cướp. Tôi có ghi sổ, có cả chữ ký.')); talk('linh_c', idle=(None, 'Cái giếng này tôi xây bịt lại tháng trước. Tháng này tôi đục ra. Lần đầu tiên trong đời tôi thấy mình làm việc có ích.'))
talk('harek', idle=(None, 'Ông lão hói đầu ngồi thẳng lưng, cần câu không có dây.\n\n"Áp suất bên trái hai bầu rưỡi. Bên phải ba. Ở giữa kẹt. Cá không cắn, vì cá biết đọc đồng hồ."', o('Ông câu gì vậy?', '_ca'), o('Cửa giữa kẹt lâu chưa ông?', '_ket'), o('Ông có biết cha mẹ Lyra không?', '_lyra', when='sang+')),
 _ca=(None, '"Câu nước. Nước nhiều lắm, mà chẳng con nào chịu lên."\n\nÔng cười khanh khách, rồi liếc rất nhanh về phía con dấu triều đình trên hầm đập.', o('Chúc ông may mắn.')),
 _ket=(None, '"Kẹt? Ai bảo kẹt? Nó đang nín thở thôi. Ai nín thở lâu cũng tím mặt cả."\n\nCây thước đồng trong tay ông chỉ đúng vào ổ khóa thứ hai, rồi quay đi chỗ khác.', o('…Vâng.')),
 _lyra=(None, 'Tiếng cười tắt ngang.\n\n"Không biết. Không quen. Lão chỉ là lão điên câu suông thôi." Bàn tay ông siết chặt ống cần câu. "Con bé… có còn vẽ không?"', o('Còn. Vẽ đẹp lắm.', '_ve')), _ve=(None, 'Ông gật đầu mãi, quay mặt ra sông.\n\n"Ừ. Thế thì nước còn chảy đúng chiều."'))
talk('tho_da_a', idle=(None, 'Đá trắng này xây được mọi thứ trừ cái nhà của thợ đá. Nhà tôi lợp rơm.')); talk('tho_da_b', idle=(None, 'Cột này đặt cho một cái giếng nào đó dưới đồng. Giếng mà cần cột cao hai trượng, bạn thấy lạ không? Tôi thì tôi đẽo thôi.', o('Còn mỏ sắt kia?', '_mo')), _mo=(None, 'Đóng rồi. Thợ xuống nghe tiếng cánh đập trên nóc hầm, rồi đất nứt. Bên kia khe còn nguyên đồ nghề của họ, mà không ai nhảy qua nổi.'))

# ---------------------------------------------------------------- đoạn diễn
def play(id, *beats): PLAYS[id] = [{k: v for k, v in dict(t=b[0], act=b[1], **b[2]).items() if v is not None} for b in beats]
B_ = lambda t, act, **k: (t, act, k); sub = lambda t, who, text, value=None: (t, 'sub', dict(who=who, text=text, value=value))
play('le', B_(0, 'set', text='le_dang den_bay'), B_(0, 'time', value=17800), B_(0, 'title', who='Giờ Tý, ngày 15 tháng Chín năm 402', text='Đêm Thả Đèn'),
 sub(2, 'Bà Maren', 'Người đi thì để dư âm bay lên trời, đừng vướng lại dưới giếng.'), B_(5, 'say', who='milo', text='Bay rồi! Đèn hai con cá của em bay rồi!'), B_(8, 'say', who='mina', text='Cao hơn ống khói bác Garrick rồi kìa!'),
 sub(9, 'Fenn', 'Thả một ngọn đèn qua suối sâu, gió thu mang lửa đi về đâu?'), sub(13.5, 'Fenn', 'Đừng rơi xuống giếng, giếng sâu lắm, đá lạnh trăm năm chẳng thấy màu.'), B_(15, 'say', who='dan_ba', text='Ông nó ơi, bay cho cao nhé.'),
 sub(18.5, 'Fenn', 'Giữ lấy than hồng bên bệ sắt, sáng mai cối nước lại quay đều.'), B_(20, 'say', who='garrick', text='Hừm. Tạm được.'), B_(23, 'say', who='hilda', text='Con ơi! Vào quàng khăn đã!'),
 B_(27, 'sound', text='vaeloria:event.bell', at='fx_bell', value=400), B_(27, 'cue', text='shake', value=50), B_(27, 'cue', text='hush'), sub(29, '', 'Từ Đỉnh Hương Ấn, chuông đồng ngân lên một hồi trầm đục. Không ai gióng.', 90), B_(31, 'say', who='maren', text='Chuông đó… có ai kéo đâu.'),
 B_(34, 'sound', text='vaeloria:event.bell', at='fx_bell', value=300), B_(35, 'clear', text='den_bay'), B_(35, 'set', text='den_roi'), B_(35.5, 'sound', text='vaeloria:event.hush'), sub(37, '', 'Đèn trên trời đồng loạt tắt, rơi xuống như tuyết đen.', 80),
 B_(39, 'set', text='mist'), B_(39, 'clear', text='le_dang'), sub(42, '', 'Sương xám bạc tràn xuống theo lòng suối. Không lạnh. Êm như tiếng ru.', 80), sub(47, 'Garrick', 'HỌC VIỆC! Vào đây! Vào chỗ có lửa!', 90), B_(49, 'set', text='ao_tro'),
 sub(54, 'Vaelen', 'Không làm ai bị thương. Đưa người ngủ vào trong nhà, đắp chăn cho trẻ nhỏ. Đừng để ai chết cóng.', 130))
play('chan_cua', B_(0, 'cue', text='hush'), sub(.5, 'Garrick', 'Sương sợ lửa. Hai bước chân, không hơn. Ra sau bệ than, mau!', 80), B_(4.5, 'sound', text='minecraft:block.anvil.land', at='garrick', value=60), sub(5, '', 'Ông đẩy mạnh bạn ngã ra sau bệ than, ném chiếc búa rèn cũ vào tay bạn.', 80),
 sub(9.5, 'Garrick', 'Học việc, nghe cho rõ: sắt muốn cứng phải qua lửa, nhưng người muốn sống thì đừng bao giờ ngoái lại nhìn tro lạnh.', 130), sub(16.2, 'Garrick', 'Cầm lấy búa — và chạy!', 60), B_(19.5, 'sound', text='minecraft:block.wooden_door.close', at='garrick_chan', value=200), B_(20, 'set', text='garrick_ngu'), sub(20.2, '', 'Nhưng ông không chạy. Ông bước ra, lấy thân mình chắn khung cửa để gió khỏi lùa tắt lửa.', 100),
 B_(25, 'cue', text='fade', value=150), B_(27.5, 'tp', at='sau_be_than'), B_(27.5, 'clear', text='mist ao_tro den_roi'), B_(27.5, 'set', text='morning le_xong'), B_(27.6, 'time', value=700), B_(28, 'heal'), B_(31.5, 'title', who='Sáng 16 tháng Chín', text='Solbrook không tiếng gà'))
play('xem_bia', B_(0, 'sound', text='minecraft:block.moss.break', at='bia_reu_1', value=120), sub(.3, '', 'Rêu bong ra từng mảng. Chữ cổ bên dưới đã mòn gần hết, chỉ còn một vệt bùn đen in ngang mặt đá, vẫn ướt.', 110), sub(6, '', 'Dấu giày vòng qua chân bia rồi đi ngược lên Đỉnh Hương Ấn.', 90))
play('xem_huong', B_(0, 'sound', text='minecraft:block.fire.extinguish', at='huong_ban', value=60), sub(.3, '', 'Tro trong lư còn ấm. Dây kéo chuông không có. Đêm qua chẳng ai gióng nó cả.', 90), sub(5.2, '', 'Dưới chân chuông, một ống đồng cắm thẳng xuống sườn đồi, về phía Giếng Cổ.', 100))
play('xem_gieng', B_(0, 'sound', text='vaeloria:event.hush', at='fx_well', value=70), sub(.3, '', 'Hơi lạnh phả lên từng nhịp, đều như có ai đang thở. Rất sâu bên dưới, đồng rền lên khe khẽ.', 100), sub(5.8, '', 'Dấu bùn từ thành giếng đi về phía nghĩa trang. Lyra đang vẫy bạn ở cửa hầm mộ.', 90))
play('sua_xe', B_(0, 'sound', text='minecraft:block.anvil.use', at='lantern_cart', value=120), sub(.4, '', 'Trục vào khớp. Thanh sắt nẹp vừa khít, như thể Garrick đã đo sẵn cho đôi tay bạn.', 90), B_(1, 'set', text='xe_xong'))
play('gieng_day', sub(7.0, 'Vaelen', 'Cả làng ngủ. Chỉ mình cậu xuống được tới đây.', 70), sub(12.6, 'Vaelen', 'Cất kiếm đã. Ta muốn nói chuyện trước.', 70))
play('vaelen_2', B_(0, 'cue', text='shake', value=30), B_(0, 'sound', text='minecraft:block.glass.break', at='vaelen', value=150), sub(.2, '', 'Vaelen cắm kiếm xuống mạch băng dưới đáy giếng. Lưỡi kiếm phủ sương Buốt.', 70), sub(4, '', 'Viền đỏ là sóng băng: né bằng Alt trái, đừng đỡ.', 80))
play('vaelen_di', B_(.5, 'sub', who='Vaelen', text='Cassian… không phải kẻ ác, cậu bé. Đó mới là điều—', value=70), B_(3.6, 'puff', at='vaelen', value=70), B_(3.7, 'sound', text='vaeloria:event.hush', at='vaelen'), B_(4, 'set', text='vaelen_di'), sub(4.4, '', 'Một luồng sương dịch chuyển kéo Vaelen biến mất khỏi đáy giếng.', 80))
play('van_xong', B_(0, 'cue', text='shake', value=40), sub(.2, '', 'Ba khoanh đồng rền lên cùng lúc. Nước đen rút khỏi cầu thang.', 80), B_(1.5, 'set', text='van_xong'), B_(1.5, 'sound', text='minecraft:entity.generic.splash', at='buong_xa', value=200))
play('xa_mach', B_(0, 'cue', text='shake', value=80), B_(0, 'sound', text='vaeloria:event.bell', at='fx_vein', value=120), sub(.5, '', 'Van Xả quay hết vòng. Sợi Vân Mạch xanh lam sáng dần lên, và một luồng khí ấm yếu ớt dâng về phía mặt đất.', 110), B_(4, 'set', text='w1'), sub(7, '', 'Đâu đó trên cao, rất xa, có tiếng gà gáy.', 80), B_(12, 'cue', text='fade', value=110), B_(13.8, 'tp', at='crypt_door'), B_(13.8, 'time', value=6500), B_(17, 'title', who='Nhóm đầu tiên tỉnh lại', text='Solbrook'))
play('het_hoi', B_(3, 'title', who='Hết Hồi 1', text='Đêm Thả Đèn và Bóng Tối Dưới Giếng Sâu', value=120), sub(9.5, 'Lyra', 'Bạch Thành ở phía bắc, qua Đồng Vàng và Bến Liễu. Khi nào sẵn sàng thì ta đi.', 120))

# ---------------------------------------------------------------- văn bản
def doc(id, title, kind, place, *pages): DOCS[id] = {k: v for k, v in dict(title=title, kind=kind, place=place, pages=list(pages)).items() if v}
doc('nhiet_do', 'Báo Cáo Theo Dõi Nhiệt Độ Solbrook', 'thu', 'Hầm Mộ Giếng Sâu, tầng một', 'Đêm 15/9/402 ĐT. Tổng số cư dân vào Tĩnh Miên: 38 người. Không có thương vong vật lý.\n\nLưu ý đặc biệt: đối tượng #14 (Thợ rèn Garrick, 54 tuổi) chủ động hứng trực tiếp luồng sương đậm đặc tại cửa lò rèn để bảo vệ người học việc.\n\nMức mạch tiêu thụ gấp 3 lần bình thường — đề xuất chuyển thẳng mạch giữ ấm của ông ấy vào đường truyền phụ của Đại Pháp Sư.')
doc('lieu_luong', 'Mảnh ghi chép ghim trên tường', 'ghichep', 'Hầm Mộ Giếng Sâu, tầng một', 'Liều lượng tại Solbrook nhẹ hơn dự tính 12%.\n\nCó một thợ rèn tự nguyện đón luồng sương để che cho đệ tử — ghi tên ông vào danh sách theo dõi nhiệt độ hằng tuần.')
doc('khuc_tha_den', 'Khúc Thả Đèn Solbrook', 'thu', 'Dân ca Aurelia, Fenn chép lại', 'Thả một ngọn đèn qua suối sâu,\nGió thu mang lửa đi về đâu?\nĐừng rơi xuống giếng, giếng sâu lắm,\nĐá lạnh trăm năm chẳng thấy màu.\nGiữ lấy than hồng bên bệ sắt,\nSáng mai cối nước lại quay đều.')
doc('ngua_nuot_den', 'Chuyện Con Ngựa Nuốt Đèn Lồng', 'so', 'Sách của Milo và Mina', 'Thuở xưa có chú ngựa trắng thấy một ngôi làng bị tắt hết lửa.\n\nChú nuốt một đốm than vàng vào bờm rồi chạy đi, soi đường cho dân làng về nhà.\n\n(Bên lề, nét bút chì của trẻ con: hai con cá, một con to, một con nhỏ.)')
doc('so_cu_dan', 'Sổ Cư Dân Solbrook', 'so', 'Bà Maren giữ', 'Đêm 15 tháng Chín năm 402. Người ngủ, ngủ ở nhà nào.\n\nHilda, quán trọ.\nOrin tiều phu, nhà đầu xóm trên.\nElara dược sư, nhà thuốc.\nTomas, cối lớn.\nMilo và Mina con Tomas, lò bánh.\nKaito, nhà ven suối.', 'Fenn, khách đàn hát, quán trọ.\nLin, khách buôn, quán trọ.\n\nCòn lại ghi ở trang sau, đủ ba mươi tám người. Không ai bị thương. Ai cũng có chăn.\n\nGarrick.\nĐứng ở lò rèn. Không ai dám dời ông ấy đi.')
doc('garrick_day', 'Dòng chữ khắc trên cột lò rèn', 'bia', 'Lò rèn Garrick', 'Kiếm rèn từ sắt chết chỉ cắt được thịt.\n\nMuốn cắt được lời nói dối bốn trăm năm, thép phải nhớ được vùng đất đã sinh ra nó.')

doc('don_bo_ngu', 'Đơn Xin Bỏ Ngũ', 'ghichep', 'Trại Lính Đào Ngũ, viết trên vỏ bao gạo', 'Thưa chỉ huy, tôi cầm giáo để đánh cướp bảo vệ ruộng lúa, không phải để cầm búa xây tường bịt giếng nước của chính cha mẹ mình.\n\nTôi để lại áo giáp ở cổng làng.')
doc('thu_vaelen', 'Lá thư bỏ lại trong giáp hoàng gia', 'thu', 'Mộ Cổ Kỵ Sĩ, Rừng Phong Lâm', 'Ta trả lại áo choàng trắng cho Sảnh Trắng.\n\nChiếc áo này quá sạch để chôn con gái ta.')
doc('bia_phong', 'Phiến bia dưới gốc phong trắng', 'bia', 'Rừng Phong Lâm', '(Không có tên. Chỉ khắc một chiếc búa rèn nhỏ.)\n\nNơi ta học cách không sợ bóng tối.')
# ---------------------------------------------------------------- vật chạm được
def cham(id, at, prompt, act, when=None, sound=None, once=False, spark=False): USE[id] = {k: v for k, v in dict(at=at, prompt=prompt, act=act, when=when, sound=sound, once=once, spark=spark).items() if v}
cham('doc_nhietdo', 'doc_nhietdo', 'Đọc bản báo cáo', 'doc:nhiet_do', sound='minecraft:item.book.page_turn', spark=True); cham('doc_lieu', 'ghi_tuong', 'Đọc mảnh giấy ghim trên tường', 'doc:lieu_luong', sound='minecraft:item.book.page_turn')
for i in (1, 2, 3): cham(f'van_{i}', f'van_{i}', f'Xoay van ({i} khoanh đồng)', f'valve:{i}', when=f'!f:van_{i} !f:van_xong')
GIAY = 'minecraft:item.book.page_turn'
cham('don_bo_ngu', 'don_bo_ngu', 'Đọc tờ đơn viết trên vỏ bao gạo', 'doc:don_bo_ngu', sound=GIAY, spark=True); cham('truc_coi', 'truc_coi', 'Xem đống trục sắt', 'sub:Trục_cối_xay_gió,_ba_cái,_lau_dầu_cẩn_thận._Không_ai_định_bán_chúng.'); cham('gieng_duc', 'gieng_duc', 'Nhìn xuống giếng', 'sub:Nước_trong_vắt._Quanh_thành_giếng_còn_vết_vữa_mới_bị_đục_ra.'); cham('xe_gach', 'xe_gach', 'Xem xe gạch', 'sub:Gạch_đá_trắng_đóng_dấu_Bạch_Thành._Vận_đơn_ghi:_xây_bịt_giếng,_làng_Đồng_Vàng.')
cham('hop_dap', 'hop_dap', 'Xem hầm đập bị khóa', 'sub:Nắp_sắt_quấn_xích,_có_con_dấu_triều_đình_năm_389._Ổ_khóa_có_ba_lỗ_chìa.'); cham('truc_dap', 'truc_dap', 'Xem trục đập', 'sub:Dưới_lớp_gỉ_đồng_là_dấu_của_thợ_đúc._Cùng_một_dấu_với_những_cái_van_dưới_Giếng_Sâu.', when='gieng_sau+'); cham('den_chim', 'den_chim', 'Nhìn xuống đáy sông', 'sub:Dưới_đáy_vực_có_một_mái_ngói_và_một_đốm_sáng._Sâu_quá,_chưa_lặn_tới_được.')
cham('giap_vaelen', 'giap_vaelen', 'Đọc lá thư nhét trong giáp', 'doc:thu_vaelen', sound=GIAY, spark=True); cham('bia_phong', 'bia_phong', 'Đọc phiến bia không tên', 'doc:bia_phong', spark=True)
cham('ban_co', 'ban_co', 'Xem bàn cờ', 'sub:Chín_quân_còn_trên_bàn._Bên_đen_đi_thêm_một_nước_là_thắng,_nhưng_không_ai_đi_nước_đó.'); cham('hai_kiem', 'hai_kiem', 'Xem hai thanh kiếm gỉ', 'sub:Hai_thanh_kiếm_cắm_chéo_vào_nhau._Trên_chuôi_khắc_năm_388_và_vết_răng_sói.'); cham('coi_hong', 'coi_hong', 'Xem cánh cối bị cào', 'sub:Vết_cào_sâu_như_đục_vào_sắt._Dưới_đất_có_mấy_chiếc_lông_ánh_kim.')
cham('cua_cong', 'cua_cong', 'Đẩy cửa cống gỉ', 'sub:Cửa_không_nhúc_nhích._Hai_chậu_dầu_hai_bên_đã_tắt_từ_lâu,_khí_trong_này_hăng_và_nặng.'); cham('gio_tre', 'gio_tre', 'Nhặt chiếc giỏ tre', 'sub:Một_chiếc_giỏ_tre_đủ_cho_một_đứa_trẻ_nằm._Bên_trong_còn_mảnh_chăn_có_vết_muội_than.')
cham('mo_dong', 'mo_dong', 'Đọc biển cấm', 'sub:Mỏ_sắt_đã_đóng._Có_người_dùng_than_vẽ_thêm_một_đôi_cánh_lên_góc_biển.'); cham('khe_nut', 'khe_nut', 'Nhìn qua khe nứt', 'sub:Khe_rộng_chín_bước,_không_thấy_đáy._Bên_kia_có_ánh_đèn_và_một_cái_rương.')
cham('cot_ren', 'cot_ren', 'Đọc dòng chữ khắc', 'doc:garrick_day'); cham('sach_nho', 'sach_nho', 'Xem cuốn sách tranh', 'doc:ngua_nuot_den', sound='minecraft:item.book.page_turn')
cham('chuong_cam', 'chuong_cam', 'Lắc thử quả chuông nhỏ', 'sub:Chuông_không_kêu._Lưỡi_chuông_đã_bị_tháo,_quấn_vải_cẩn_thận_rồi_đặt_bên_cạnh.')
cham('bia_reu', 'bia_reu_1', 'Chạm vào bia rêu', 'buff:0', when='!dau_bun:0', sound='minecraft:block.amethyst_block.chime'); cham('den_nghi', 'shrine', 'Ngồi nghỉ bên đèn tới sáng', 'rest:0', when='f:morning !gieng_sau')

# ---------------------------------------------------------------- nhóm quái
def nhom(id, level, *mobs, at=None, spread=6, days=3, when=None, flag=None, near=24): ENC[id] = {k: v for k, v in dict(at=at or id, spread=spread, level=level, mobs=list(mobs), days=days, when=when, flag=flag, near=near).items() if v is not None}
nhom('enc_truc', 1, 'deserter*2', spread=5, days=5, when='morning', near=40); nhom('enc_huong', 2, 'cultist*4', spread=8, days=4, when='morning', near=36)
for k in 'abc': nhom(f'enc_ham1{k}', 2, *(('tomb_husk*3',) if k != 'b' else ('cultist*2', 'tomb_husk*1')), spread=5, when='morning'); nhom(f'enc_ham2{k}', 3, *(('cultist*2', 'tomb_husk*1') if k == 'a' else ('tomb_husk*3',) if k == 'b' else ('cultist*3',)), spread=5, when='morning')
nhom('enc_vachda', 7, 'deserter*3', 'deserter_archer*2', spread=6, days=3, near=40); nhom('enc_dam', 8, 'crawler*3', spread=6, days=2, near=36)
nhom('enc_vaelen', 4, 'vaelen*1', at='vaelen', spread=0, days=0, when='vaelen_fight', flag='vaelen_down', near=30)
