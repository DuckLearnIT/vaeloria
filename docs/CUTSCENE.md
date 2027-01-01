# Làm cutscene cho Vaeloria

File này viết cho một AI chưa biết gì về phần cutscene. Đọc `AGENTS.md` trước, rồi đọc hết file này. Mọi lệnh chạy từ thư mục gốc của repo. Windows dùng PowerShell, `python` thay cho `python3`, `gradlew.bat` thay cho `./gradlew`. Trên Windows gõ `$env:PYTHONUTF8=1` một lần trước khi chạy script Python, nếu không chữ tiếng Việt sẽ báo lỗi. Cần `pip install numpy pillow`.

## 1. Việc cần làm

Hoa muốn lâu lâu cốt truyện có cutscene để người chơi hiểu rõ chuyện gì đang xảy ra. Cảnh 1, Đêm Thả Đèn, đã xong, Hoa xem video và khen. Giữ nhịp và góc máy như cảnh đó cho 10 cảnh còn lại.

10 cảnh ấy **đã có bản nháp chạy được** trong `tools/story/canh.py`. Việc của bạn là chỉnh tới khi đẹp, xem chạy thật, kiểm bỏ qua, rồi báo Hoa. Không phải viết lại từ đầu.

Luật của Hoa cho phần này:

- Ít và ngắn. Chỉ ở chỗ ngoặt của truyện, 10 tới 35 giây. Cảnh thường vẫn là hội thoại.
- Quay trong thế giới thật, người thật đi lại và diễn. Không dùng màn hình đen đầy chữ.
- Giữ F là bỏ qua. Không bao giờ bắt bấm phím mới đi tiếp. Không gán phím K.
- Xem hết hay bỏ qua thì thế giới phải như nhau: cờ, giờ trong ngày, chỗ đứng, bước nhiệm vụ.
- Người chơi không bị đánh, không bị kẹt khi đang xem.
- Câu mới phải ngắn, như người thật nói. Không sến, không kể chuyện kiểu tiểu thuyết. Không dán chữ tả lại thứ máy quay đã cho thấy.
- Không dùng hạt của game gốc. Đã có sương, tia và đá vụn riêng.
- Máy đích có 8 GB RAM và RTX 2050.
- Không gộp vào `main` khi Hoa chưa đồng ý. Không tăng `mod_version`.

## 2. Nó chạy thế nào

Một cảnh gồm hai nửa trùng tên:

- **Đoạn diễn** trong `plays.json`: lời thoại, tiếng động và mọi việc làm thế giới đổi. Máy chủ chạy, lớp `story/Director`.
- **Phim** trong `films.json`: máy quay, diễn viên, sương, tia, tiếng riêng. Chỉ có hình, máy khách chạy, lớp `client/Film`.

Đoạn diễn nào có phim cùng tên thì tự được quay. Nhiệm vụ gọi đoạn diễn bằng `play='tên'`, hội thoại gọi bằng `act='play:tên'`.

Máy chủ giữ đồng hồ. Ai ở trong bán kính `radius` của điểm `at` thì cùng xem. Nhiều người xem thì mọi người cùng giữ F mới bỏ qua. Bỏ qua, thoát giữa chừng hay văng game thì `Director.finish` làm nốt những việc để lại dấu (`set`, `clear`, `time`, `weather`, `tp`, `heal`, `accept`, `give`, `horse`) theo đúng thứ tự rồi nhảy tới hết phim. Đoạn diễn được dài hơn phim: phần sau diễn tiếp trong lúc chơi.

Mọi thứ trên hình tính thẳng từ số giây, không nhớ trạng thái. Vì vậy đứng hình ở giây nào cũng đúng như lúc chạy, trừ tia, tiếng và cờ của thế giới.

| File | Việc |
|---|---|
| `tools/story/canh.py` | **Nơi viết cảnh.** Hầu hết công việc nằm ở đây |
| `tools/story/films.py` | Các hàm `shot`, `key`, `cast`... và mọi dáng người. Ra `films.json` |
| `tools/story/khoi.py` | Nhìn khối của bản đồ mà không mở game, soi máy quay có bị chắn không |
| `tools/story/act1.py`, `act2.py` | Đoạn diễn gốc (`play(...)`) và nhiệm vụ |
| `story/Films.java` | Định dạng phim, ai đang xem, bỏ phiếu bỏ qua, che chở người xem |
| `story/Director.java` | Chạy đoạn diễn, làm nốt việc khi bỏ qua |
| `client/Film.java` | Máy quay, giấu người thật, tối sáng, tiếng, bước chân |
| `client/FilmScreen.java` | Hai dải đen, phụ đề, nhắc giữ F |
| `client/FilmRole.java`, `FilmPose`, `FilmModel`, `FilmActorRenderer` | Chỗ đứng, bước đi, mắt nhìn, khớp khuỷu và gối, cách vẽ |
| `client/FilmMist.java` | Sương trôi |
| `client/Curtain.java` | `Curtain.down` là đang quay. Giao diện của nhánh khác đọc biến này để ẩn đi, đừng đổi tên |

## 3. Định dạng một cảnh

```python
moc('ham3', 565.5, 18, 1112.5); V = (565.5, 18, 1109.5)
film('gieng_day', 'ham3', 17, [            # tên, điểm trong anchors.json, số giây
 shot(0, [(566.4, 54, 1113.6), (566.2, 36, 1114.6)], [(565.4, 18, 1112.0)], (74, 56)),
 shot(6.6, [(567.6, 18.9, 1113.0), (566.8, 19.1, 1112.3)], [(565.4, 19.5, 1109.5)], (48, 40))],
 dict(vaelen=cast('npc:vaelen', key(0, V, 'chong_kiem', 0, hand='vaeloria:oathbreaker'), key(8, V, 'tay_kiem', 0, who='ban'), scale=1.08),
      ban=cast('hero', key(0, V, hide=True), key(11, (565, 18, 1119.6), cut=True), key(13, (565, 18, 1115.6), 'thu_the', 180))),
 hide=('vaelen',), music='none')
gio('gieng_day', _0=7.0, _1=12.6)
```

**`moc(tên, x, y, z)`** phải đứng đầu mỗi cảnh. Nó nói: lúc viết cảnh này, điểm `tên` trong `anchors.json` nằm ở x, y, z. Các số phía sau cứ viết theo bản đồ lúc đó. Bản đồ dời đi thì cả cảnh tự dời theo điểm mốc. **Bản đồ sắp giãn từ 3072 lên khoảng 4608, mọi tọa độ sẽ đổi, bố cục trong từng làng thì giữ nguyên.** Vì vậy:

- Mốc phải là điểm thuộc chính công trình đang quay. Lấy số từ `anchors.json` hiện tại.
- Cảnh quay hai nơi thì nơi thứ hai đổi qua mốc riêng, xem `LANG(...)` trong `xa_mach`.
- Viết `P('tên điểm', dx, dy, dz)` khi cần đúng chỗ đứng có sẵn.
- Sau khi bản đồ đổi: chạy lại `story.py`, rồi `khoi.py do`, rồi xem lại các cảnh thấy địa hình rộng. Đó là `le` (máy 3), `dap_xong` (máy 3), `toi_bach_thanh` (máy 2), `mo_deo` (máy 3).

**`shot(giây, đường đi, đường nhìn, fov, ease, hand)`** là một cú máy, kéo dài tới cú sau. Đường là danh sách điểm, được làm cong mượt. `fov` một số, hoặc hai số để đi từ số đầu tới số sau. `ease`: `inout` (mặc định), `in`, `out`, `None` là đều. `hand` là độ rung tay, mặc định .5, cảnh căng dùng .8.

**`cast(vẻ ngoài, key, key...)`** là một diễn viên. Vẻ ngoài: `hero` (chính người chơi, đúng skin và giáp đang mặc), `npc:<skin>`, `mob:<quái>`, `item:<vật>`, `block:<khối>`, hoặc `mang:` kèm `blocks=mang(nhóm, gốc, chọn)` để lấy nguyên các khối của một nhóm đổi trạng thái trong `variants.json` làm cửa, sàn chuyển động. Key của mảng phải có `yaw` 180. Tỉ lệ người lấy theo `scale` trong `npcs.json`, trẻ con khoảng .7.

**`key(giây, chỗ, dáng, yaw, ...)`** là một mốc:

- Hai mốc khác chỗ thì người đi bộ từ mốc này sang mốc kia, chân tự bước, tự chạy khi nhanh, tự bám mặt đất. Đi bộ khoảng 1,5 tới 2 khối một giây, chạy 4 tới 5.
- `cut=True`: nhảy tới chỗ mới, dùng khi đổi cú máy.
- `hide=True`: không lên hình.
- `look=(x,y,z)` hay `who='tên vai'`: mắt nhìn đâu. Luôn cho diễn viên nhìn vào cái gì đó.
- `hand`, `off`: vật trên tay. `main` là thứ người chơi đang cầm.
- `yaw`: 0 nhìn về z tăng (nam), 90 nhìn về x giảm (tây), 180 bắc, -90 đông. `yaw(a, b)` tính hướng từ a sang b.

**Dáng** nằm trong `films.py`: `pose(tên, khớp...)` là dáng đứng yên, `act(tên, (giây, khớp), ...)` là động tác. Khớp tính bằng độ: `rax ray raz` vai phải, `re` khuỷu phải, `la_`/`le` bên trái, `rlx rlz rk` hông và gối phải, `ll_`/`lk` bên trái, `hx hy hz` đầu, `lean twist tilt` thân, `down` hạ người (16 là một khối), `fwd`, `side`. Tay đưa ra trước là `rax` âm, đưa qua giữa người thì `ray` âm với tay phải, `lay` dương với tay trái.

Muốn xem mọi dáng cùng lúc, chọn một bãi trống rồi chạy, sau đó gõ `/rpgdebug phim mau`:

```
MAU=x,y,z python3 tools/story/films.py                      # Linux
$env:MAU="x,y,z"; python tools/story/films.py; $env:MAU=""   # PowerShell
```

Xem xong nhớ chạy lại `films.py` không có `MAU`.

Tham số khác của `film`: `hide` là mã người dân thật phải giấu vì đã có diễn viên đóng thay; `music` là `village`, `city`, `wild` hoặc `none`; `fades=[(lúc, giây tối dần, giữ đen, sáng dần)]`; `mists=[mist(từ, tới, tâm, cỡ, trôi, màu, alpha, count)]`; `sparks=[spark(giây, kiểu, hệ, chỗ, cỡ, tới, tick)]`, kiểu xem `magic/Fx.java`; `noises=[noise(giây, tiếng, to, cao độ)]`, `noise(t, 'nhac_tat')` là tắt nhạc.

## 4. Gắn vào đoạn diễn, và luật mã câu

Mỗi câu thoại có mã `CC.<đoạn diễn>.<số thứ tự trong danh sách>`. Một AI khác đang viết lại thoại theo các mã này. Vì vậy trong một `play(...)` đã có:

- **Không xóa, không chèn vào giữa, không đổi thứ tự.** Chỉ nối thêm vào cuối.
- **Không sửa chữ** của câu cũ. Được đổi giờ, thời lượng, và đổi `say` thành `sub`.

Dùng `gio` trong `canh.py`:

```python
gio('vaelen_di', [loi(8.0, 'Lyra', 'Ông ấy đâu rồi?', 50)],   # câu mới, tự nối vào cuối
    _0=(.9, dict(value=78)),   # việc số 0 chạy ở giây 0,9 và hiện 78 tick
    _1=-1,                     # việc số 1 không dùng nữa
    _3=6.5)                    # việc số 3 chạy ở giây 6,5
```

Việc nào không nhắc tới thì giữ giờ cũ, nên hãy viết đủ mọi số thứ tự. `value` của phụ đề là số tick hiện chữ, 20 tick một giây. Câu dài cần khoảng 15 chữ cái mỗi giây để đọc kịp, thêm một giây. Hai câu không được chồng nhau.

Đoạn diễn mới hoàn toàn thì thêm `play(...)` vào `act1.py` hoặc `act2.py`, và phải có dòng `gio(...)` hoặc `GIO['tên'] = ({}, [])`.

## 5. Cảnh mẫu: Đêm Thả Đèn

Cảnh `le`, 33 giây, 6 cú máy. Đọc nó trong `canh.py` trước khi làm gì.

| Giây | Cú máy | Chuyện | Vì sao |
|---|---|---|---|
| 0 tới 5,9 | Ngang mắt, lùi chậm và nhấc lên, fov 46 ra 58 | Bà Maren và bạn thả đèn. Tên cảnh hiện góc trái | Vào bằng người, rồi mới mở ra nơi chốn |
| 5,9 tới 10,6 | Thấp ngang mặt trẻ con, gần như đứng yên | Milo và Mina chỉ trỏ, nhảy | Cho vui trước khi chuyện xấu tới |
| 10,6 tới 17,5 | Cần cẩu rất cao, trôi chậm trên mái | Hàng trăm đèn bay. Tiếng hát của Fenn nằm đè lên | Cú rộng duy nhất, để nhớ |
| 17,5 tới 22,4 | Cắt về cận, máy đẩy vào, fov 48 xuống 38 | Chuông ngân đúng lúc cắt, nhạc tắt. Bà Maren sợ | Cắt đúng tiếng chuông |
| 22,4 tới 26,5 | Thấp sau lưng bạn, máy cúi dần theo đèn rơi | Đèn tắt và rơi xuống làng | Người chơi nhìn cùng nhân vật |
| 26,5 tới 33 | Ngang hông, đẩy tới, fov 60 xuống 46 | Sương tràn vào, dân gục. Garrick gọi, bạn chạy tới | Kết ở hướng người chơi phải đi |

Nhịp rút ra được:

- Mỗi cú 4 tới 7 giây. Máy luôn nhích nhưng chậm, mỗi cú chỉ một ý.
- Cận và trung là chính, mỗi cảnh nhiều nhất một cú rất rộng.
- Mỗi cảnh một tới bốn câu. Có khoảng lặng nửa giây trước và sau câu quan trọng.
- Cú cuối để người chơi biết phải đi đâu, và máy dừng gần chỗ người chơi sẽ đứng.
- Có lớp trước, lớp sau: vai người, cột, sương ở gần ống kính.

## 6. Quy trình làm một cảnh

1. Đọc đoạn diễn trong `act1.py` hay `act2.py`, hội thoại ngay trước và sau, và lore nếu cần.
2. Viết ra giấy: 2 tới 5 cú máy, mỗi cú cho thấy điều gì.
3. Xem chỗ quay bằng `khoi.py`. Lát cắt ngang mức chân và mức đầu, rồi tên khối quanh nhân vật:
   ```
   python3 tools/story/khoi.py cat 540 1085 592 1130 18 20
   python3 tools/story/khoi.py ten 562 18 1094 568 21 1099
   ```
4. Viết hoặc sửa cảnh trong `canh.py`.
5. Chạy `story.py` nếu có đổi giờ hay lời, chỉ `films.py` nếu chỉ đổi hình. Rồi soi máy quay:
   ```
   cd tools/story
   python3 story.py            # dòng cuối phải là: tham chiếu đều đúng
   python3 khoi.py do          # mọi cảnh phải là: thông
   ```
   Nếu `khoi.py` báo cửa sắp mở chắn máy thì bỏ qua được, vì nó đọc trạng thái lúc cửa còn đóng. Nó cũng không biết cây, người và tán lá.
6. Trong game, tới gần đó bằng `/rpgdebug tp <điểm>`, rồi đứng hình ở 2 tới 3 giây của mỗi cú: `/rpgdebug phim <cảnh> <tick>`. Bấm phím bất kỳ để thoát. **Nhìn từng ảnh**: có thấy mặt người không, có gì chắn không, chân có chạm đất không, vật trên tay có đúng không.
7. Xem chạy thật: `/rpgdebug phim <cảnh>`. Nghe tiếng, đọc thử phụ đề.
8. Kiểm bỏ qua, xem mục 9.
9. Commit, một cảnh một commit. Đẩy nhánh, đợi GitHub Actions xanh.

Đứng hình không chạy đoạn diễn, nên cờ của thế giới phải tự bật. Ví dụ cảnh đêm hội cần `/rpgdebug flag le_dang true`, `/rpgdebug flag den_bay true`, `/time set 17800`. Tia và tiếng cũng chỉ có khi chạy thật.

## 7. Build, chạy, quay video

**Windows**

```
gradlew.bat build
gradlew.bat runClient
```

`runClient` đã đọc thẳng `films.json` trong mã nguồn. Sửa hình thì chạy lại `films.py` rồi gõ lại lệnh `phim`, không cần mở lại game. Đổi giờ, lời hay Java thì phải mở lại. Quay video bằng OBS hoặc Win+Alt+R.

Hoa chơi bằng modpack, không chơi mod lẻ. Cây, cỏ và nội thất trong modpack là khối của mod khác, nhánh `doi-khoi`. Chốt góc máy phải xem trong modpack: gộp thử `doi-khoi` vào một nhánh nháp, build, chép jar vào thư mục `mods` của modpack. Muốn modpack cũng đọc `films.json` từ mã nguồn thì thêm vào tham số Java của trình chạy game: `-Dvaeloria.films=<đường dẫn đầy đủ tới films.json>`.

**Linux không màn hình** (`tools/thu-game/README.md`)

```
bash tools/thu-game/canh-anh.sh le 1.5 4.3 7 9.6            # tờ ảnh /tmp/st.png
JVM_THEM=-Dvaeloria.slow=5 bash tools/thu-game/re.sh        # mở game chạy chậm 5 lần khi quay
bash tools/thu-game/canh-video.sh le 33 5                   # /tmp/quay/le.mp4, 30 hình một giây
python3 tools/thu-game/tieng.py le /tmp/quay/le.mp4 le.mp4  # ghép nhạc và tiếng đúng giây
```

## 8. Lỗi đã gặp

| Lỗi | Cách tránh |
|---|---|
| Máy quay nằm trong sạp hàng, trong gác mái | Chạy `khoi.py do` trước khi mở game |
| Dân thật đứng chắn ống kính | Đã tự giấu người đứng sát máy và trùng chỗ diễn viên. Ai vẫn chắn thì thêm vào `hide` |
| Diễn viên và người thật cùng lên hình | Thêm mã người đó vào `hide` |
| Nhìn lên trời thì mất mặt | Đặt `look` thấp hơn, máy thấp thì đừng bắt ngửa đầu. Game tự chặn ở 36 độ |
| Đồ ném bay sát ống kính thành khổng lồ | `scale` nhỏ, cắt cú trước khi đồ bay qua máy |
| Vật cầm bị lẫn vào người | Gập khuỷu ít lại, đưa tay ra trước |
| `films.py` bỏ mất số 0 | `clean()` so bằng `is`, đừng đổi thành `not v` |
| Cảnh hỏng làm sập game | Đã bọc lại: cảnh hỏng thì tự bỏ qua và ghi `Không quay được cảnh` trong log. Thấy dòng đó là phải sửa |
| Sương của thế giới che hết cảnh xa | Khi quay đã tự giảm. Muốn dày thì dùng `mist` |
| Chỗ quay xa người chơi quá 8 chunk thì trống trơn | Đừng quay xa. Cần đi xa thì `tp` lúc màn đen, như `xa_mach` |
| `story.py` ghi đè bản thoại đã sửa | Nhập lại bản thoại sau khi chạy, xem `AGENTS.md` mục 8 |

`Scenes.java` và `SceneScreen.java` là màn chữ trên nền đen kiểu cũ, `scenes.json` đang rỗng. Giữ lại cũng không sao, muốn bỏ thì bỏ sau khi xong mọi cảnh.

## 9. Một cảnh xong khi

- [ ] `story.py` báo `tham chiếu đều đúng`, `khoi.py do` báo `thông`, `gradlew build` qua.
- [ ] Xem đứng hình mọi cú máy trong modpack, không có gì che, thấy rõ ai làm gì.
- [ ] Xem chạy thật từ đầu tới cuối, một lần do nhiệm vụ gọi, không phải bằng lệnh.
- [ ] Phụ đề đọc kịp, không chồng nhau, tiếng khớp hình.
- [ ] Giữ F ở giữa cảnh: thoát êm, điều khiển được ngay.
- [ ] Xem hết và bỏ qua ra cùng kết quả: so `/rpgdebug flag list`, `/time query daytime`, `/rpgdebug where` và bước nhiệm vụ.
- [ ] Thoát ra màn hình chính giữa cảnh rồi vào lại: truyện đi tiếp, không kẹt.
- [ ] Quay video gửi Hoa. Ghi rõ phần nào chưa thử.

## 10. Trạng thái lúc bàn giao, 1/1/2027

Đã thử trong modpack, trên máy không có card và không có loa: cảnh `le` chạy trọn và quay được video; giữ F ở cảnh `le` thì thoát êm, cờ và giờ đúng. 10 cảnh kia chỉ mới xem ảnh đứng hình.

**Chưa thử:** chạy thật 10 cảnh kia, nghe tiếng, thoát giữa cảnh, đang cưỡi ngựa, chết giữa cảnh, hai người chơi, độ mượt trên máy có card.

Thứ tự dưới đây cũng là thứ tự nên làm. Mỗi cảnh ghi cái đã có và cái còn phải chỉnh.

### 2. `chan_cua`, 34,5 giây, bản nháp gần xong

- **Lúc nào:** nhiệm vụ `dem`, chạy tới lò rèn khi sương tràn xuống. Mốc `garrick_chan`.
- **Ai:** Garrick, bạn, Vaelen.
- **Chuyện:** Garrick kéo bạn vào, xô bạn ngã ra sau bệ than, dặn một câu, ném búa. Ông ra dang tay chắn cửa cho tới khi khuỵu xuống. Vaelen tới, đỡ ông dựa vào cột. Sáng ra, làng vắng, đèn giấy rơi đầy đất.
- **Máy:** trong lò nhìn ra, sát lúc xô, góc thấp từ chỗ bạn ngã lên mặt Garrick, cận lúc bắt búa, thẳng sau lưng Garrick, Vaelen, toàn cảnh sáng.
- **Còn lại:** kiểm khớp búa bay với tay bắt ở giây 15. Cảnh sáng lúc chạy thật, khi cờ `mist` đã tắt. Cảnh hơi dài, rút được thì rút.

### 3. `gieng_day`, 17 giây, đoạn diễn mới

- **Lúc nào:** nhiệm vụ `gieng_sau`, bước xuống đáy giếng. Mốc `ham3`.
- **Ai:** Vaelen, bạn.
- **Chuyện:** lần đầu thấy Vaelen. Ông đứng một mình dưới đáy, chống kiếm đợi.
- **Máy:** rơi theo lòng giếng 36 khối xuống đáy, trung cảnh Vaelen ngẩng lên, qua vai Vaelen thấy bạn bước ra từ màn nước.
- **Còn lại:** xem người chơi kích hoạt khi còn trên cầu thang thì có êm không.

### 4. `vaelen_di`, 11 giây

- **Lúc nào:** sau khi nghe Vaelen nói, hội thoại gọi. Mốc `ham3`.
- **Ai:** Vaelen, bạn.
- **Chuyện:** Vaelen nói dở một câu về Cassian thì sương cuốn ông đi. Chỗ ông quỳ chỉ còn vệt băng.
- **Máy:** cận Vaelen, rồi sau vai bạn nhìn vào chỗ trống.
- **Còn lại:** sương phải kín người đúng lúc ông biến mất, giây 6,5. Ảnh ở giây 6,3 còn nhìn thấy ông, nên tăng `alpha` hoặc `count`.

### 5. `xa_mach`, 24 giây

- **Lúc nào:** mở Van Xả, cuối nhiệm vụ `gieng_sau`. Mốc `fx_vein`, phần làng theo `lantern_tree`.
- **Ai:** bạn, Hilda, Orin, một bà và đứa cháu.
- **Chuyện:** bạn xoay van, mạch nước sáng lên. Màn tối rồi sáng lại trên làng: Hilda tỉnh trên giường, Orin ra cửa che nắng, bà ôm cháu.
- **Máy:** sau vai bạn, ngửa theo mạch sáng, cận Hilda, trung cảnh trước quán trọ.
- **Còn lại:** lúc van mở mạch phải sáng hẳn lên, hiện sợi sáng hơi mảnh. Câu mới của Hilda là `Sáng rồi à? Sao người tôi lạnh thế này?`

### 6. `dap_xong`, 15 giây

- **Lúc nào:** ba bầu nước cân nhau, nhiệm vụ Ba Chìa Khóa Cửa Đập. Mốc `fx_dap`.
- **Ai:** bạn.
- **Chuyện:** vòng van cuối khớp, nước phun ra dưới chân đập, chảy về phía Bến Liễu.
- **Máy:** cận bạn xoay van, thấp dưới hạ lưu nhìn lên cửa đập, cần cẩu nhìn theo sông.
- **Còn lại:** cửa đập không có khối nào mở ra, chỉ có bọt nước che. Đẹp hơn thì làm cánh cửa giữa nhấc lên, hoặc đưa máy lại sát để không thấy cửa còn đóng. Bến Liễu ở xa, đừng quay tới đó.

### 7. `toi_bach_thanh`, 17 giây, đoạn diễn mới

- **Lúc nào:** nhiệm vụ `sanh_trang`, vừa tới quảng trường. Mốc `bt_plaza`.
- **Ai:** bạn, Lyra.
- **Chuyện:** hai người dừng lại nhìn kinh đô. Tên thành hiện lên. Lyra nói một câu.
- **Máy:** trước mặt hai người, cần cẩu lên cao lộ cung điện, cận Lyra.
- **Còn lại:** đầu cú 2 có sạp vải che bên phải và vài người đứng trước máy. Cú 3 tóc Lyra che mặt vì đang cúi, cho ngẩng lên. Đây là cảnh rộng, xem lại khi có bản đồ mới.

### 8. `mo_san`, 16 giây

- **Lúc nào:** đưa hiệp ước cho Aldric, cuối nhiệm vụ `sanh_trang`. Mốc `regent`.
- **Ai:** Aldric, Sybil, bạn, Lyra.
- **Chuyện:** Aldric bảo Sybil cho mọi người lui. Sàn trước ngai tách đôi, lộ cầu thang. Lyra buông một câu.
- **Máy:** trung cảnh Aldric, dọc thảm nhìn sàn mở, từ dưới cầu thang nhìn lên bạn và Lyra.
- **Còn lại:** chưa thấy sàn trượt lúc chạy thật, hai mảng `trai` và `phai`. Máy 3 nằm trong cầu thang nên `khoi.py` báo chắn, lúc chạy thật sàn đã mở. Phòng hơi tối.

### 9. `ve_day`, 15 giây

- **Lúc nào:** chạm Trụ Ấn, nhiệm vụ `duoi_dat`. Mốc `fx_tru`.
- **Ai:** bạn, Thạch Vệ.
- **Chuyện:** trụ rung, pho tượng quỳ phía sau đứng dậy, giáng một đòn xuống sàn. Hết cảnh là vào trận.
- **Máy:** cận tay chạm trụ, thấp nhìn lên pho tượng, rộng có cả bạn và Thạch Vệ.
- **Còn lại:** cú 3 trụ chiếm nửa hình và Thạch Vệ còn nhỏ, nên dời máy sang bên cho nó lớn và thoáng. Cờ `ve_fight` bật ở giây 7,45 để tượng đá biến mất đúng lúc cắt. Kiểm boss không đánh ngay khi cảnh vừa hết.

### 10. `lay_an`, 17,4 giây

- **Lúc nào:** tách mảnh ấn khỏi lõi trụ. Mốc `fx_tru`.
- **Ai:** bạn.
- **Chuyện:** mảnh ấn rời trụ, bay tới tay bạn. Trụ thôi rung. Cuối cảnh bạn được đưa lên sảnh.
- **Máy:** sau vai, cận bạn cầm mảnh ấn, rộng cả phòng trụ.
- **Còn lại:** cú 2 bạn cúi nên mất mặt, mảnh ấn nằm quá thấp trong hình. Nâng tay lên ngang ngực và cho máy thấp hơn.

### 11. `mo_deo`, 19 giây

- **Lúc nào:** đặt mảnh ấn vào ổ khóa Cổng Đèo Sương, gần cuối Hồi 2. Mốc `o_khoa`.
- **Ai:** bạn, Lyra.
- **Chuyện:** ổ khóa ngân lên, hai cánh cổng lớn mở vào trong, sương trắng tràn ra. Phía sau là cổng torii đầu tiên của Kazenori và tiếng sáo.
- **Máy:** cận ổ khóa, rộng sau lưng hai người, bay qua cổng ra phía bên kia.
- **Còn lại:** chưa thấy cánh cổng xoay lúc chạy thật, hai mảng `trai` và `phai`. Cú 3 hơi thấp và dính sương, nên nâng lên để thấy rõ torii. `khoi.py` báo cổng chắn là vì nó đọc lúc cổng còn đóng. Đây là cảnh rộng, xem lại khi có bản đồ mới.

Một số câu cũ giờ không hiện nữa vì hình đã nói thay (giờ là `-1` trong `gio`). Đừng xóa chúng khỏi `play`, sẽ lệch mã câu.
