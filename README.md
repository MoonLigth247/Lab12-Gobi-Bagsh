# Лаборатори №12: Загварт суурилсан тест ба мини model checker

**Оюутан:** Н.Мөнхбаяр
**Оюутны код:** B242270058

## Орчны мэдээлэл

### 'java -version'

debain13@debian:~/Lab12-Gobi-Bagsh/starter/lab12-fsm$ java -version 2>&1

openjdk version "21.0.13.1" 2026-11-17

OpenJDK Runtime Environment (build 21.0.13.1+2-1-deb13u1-Debian)

OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-deb13u1-Debian, mixed mode, sharing)

### 'mvn -version'

debain13@debian:~/Lab12-Gobi-Bagsh/starter/lab12-fsm$ mvn -version 2>&1

Apache Maven 3.9.9

Maven home: /usr/share/maven

Java version: 17.0.21.1, vendor: Eclipse Adoptium, runtime: /usr/lib/jvm/temurin-17-jdk-amd64

Default locale: en_US, platform encoding: UTF-8

OS name: "linux", version: "6.12.118+deb13-amd64", arch: "amd64", family: "unix"

 

## Хэсэг A: FSM (Mermaid)

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin (false)
    IDLE --> IDLE : turnCrank (false)
    IDLE --> IDLE : refill(n>0) / gumballs+=n (true)
    IDLE --> IDLE : refill(n<=0) (false)

    READY --> READY : insertCoin / илүү зоос буцаана (false)
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / gumballs--, dispensed++, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / gumballs--, dispensed++ (true)
    READY --> READY : refill(n>0) / gumballs+=n (true)
    READY --> READY : refill(n<=0) (false)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоос буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin (false)
    SOLD_OUT --> SOLD_OUT : turnCrank (false)
    SOLD_OUT --> IDLE : refill(n>0) / gumballs+=n (true)
    SOLD_OUT --> SOLD_OUT : refill(n<=0) (false)
```

**Шилжилтийн тоо:** 13 үндсэн шилжилт (IDLE 4, READY 5, SOLD_OUT 4) + 2 эхлэлийн шилжилт. Үл тоомсорлогдох (өөр рүүгээ буцах) шилжилтүүд бүгд тэмдэглэгдсэн. `refill(n<=0)` нь нэг мөрөөр тэмдэглэгдсэн.

---

## Хэсэг B: Шилжилтийн хүснэгт

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|----------|-------|-------|-----------|-------------|
| 1 | IDLE | insertCoin | — | READY | `idle_insertCoin_to_READY` |
| 2 | IDLE | ejectCoin | — | IDLE | `idle_ejectCoin_ignored` |
| 3 | IDLE | turnCrank | — | IDLE | `idle_turnCrank_ignored` |
| 4 | IDLE | refill(2) | n>0 | IDLE | `idle_refill_positive` |
| 5 | IDLE | refill(0) | n<=0 | IDLE | `idle_refill_nonPositive_ignored` |
| 6 | READY | insertCoin | — | READY | `ready_insertCoin_ignored` |
| 7 | READY | ejectCoin | — | IDLE | `ready_ejectCoin_to_IDLE` |
| 8 | READY | turnCrank | gumballs>1 | IDLE | `ready_turnCrank_moreThanOne_to_IDLE` |
| 9 | READY | turnCrank | gumballs==1 | SOLD_OUT | `ready_turnCrank_lastGumball_to_SOLD_OUT` |
| 10 | READY | refill(2) | n>0 | READY | `ready_refill_positive` |
| 11 | READY | refill(-1) | n<=0 | READY | `ready_refill_nonPositive_ignored` |
| 12 | SOLD_OUT | insertCoin | — | SOLD_OUT | `soldOut_insertCoin_ignored` |
| 13 | SOLD_OUT | ejectCoin | — | SOLD_OUT | `soldOut_ejectCoin_ignored` |
| 14 | SOLD_OUT | turnCrank | — | SOLD_OUT | `soldOut_turnCrank_ignored` |
| 15 | SOLD_OUT | refill(3) | n>0 | IDLE | `soldOut_refill_positive_to_IDLE` |
| 16 | SOLD_OUT | refill(0) | n<=0 | SOLD_OUT | `soldOut_refill_nonPositive_ignored` |
| — | [*] | new(n>0) | — | IDLE | `constructor_positive_to_IDLE` |
| — | [*] | new(0) | — | SOLD_OUT | `constructor_zero_to_SOLD_OUT` |

### Хэсэг B: Юу батлав / юу батлаж чадсангүй

`results/mvn-test-B.txt`-д **Tests run: 18, Failures: 0, Errors: 0** — бүх тест ногоон.

**Батлагдсан:** Шилжилт бүр зөв төлөв рүү шилжиж, буцаах утга, үлдэгдэл, `dispensed` зөв байна. Шилжилтийн 100% хамралт биелэв.

**Батлагдаагүй:** SOLD_OUT төлөвт `hasCoin == false` байх ёстой гэсэн **I3 инвариантыг** тестүүд шалгаагүй. Сүүлийн бохь гаргах үед `hasCoin` үлдэгдэж болзошгүй алдааг эдгээр тестүүд барьж чадахгүй — учир нь бид зөвхөн шилжилтийн шууд үр дүнг шалгасан, төлөвийн инвариантыг биш.

---

## Хэсэг C: Checker-ийн үр дүн

`results/checker-bug.txt`:
- Нийт гүйцэтгэсэн дараалал: **4095** (3 эхлэл × 1365)
- Зөрчилтэй дараалал: **196**
- Хамгийн богино сөрөг жишээ: `initial=1`, `[INSERT_COIN, TURN_CRANK]`
- Зөрчсөн инвариант: **I3** (`hasCoin == true <=> state == READY`)

**Хэсэг B яагаад алдсан бэ?** `ready_turnCrank_lastGumball_to_SOLD_OUT` тест зөвхөн `state`, `gumballs`, `dispensed`-ийг шалгасан боловч `hasCoin`-ийг шалгаагүй. Шилжилтийн тест нь зөвхөн "нэг алхамын дараах хүлээгдэж буй утга"-ыг шалгадаг тул олон алхмын дараах инвариантын зөрчлийг барьж чадахгүй. Харин checker нь бүх богино дарааллыг бүрэн хайж, төлөвийн инвариантыг алхам бүрд шалгадаг тул алдааг олдог.

---

## Хэсэг D: Засвар ба дахин баталгаажуулалт

**Алдаа:** `turnCrank()`-д `gumballs == 0` болох үед `hasCoin = false` хийхгүй байсан. Ингэснээр SOLD_OUT төлөвт `hasCoin == true` үлдэж, I3 зөрчигдөнө.

**Diff (D2):**
```diff
     } else {
+        hasCoin = false;
         state = State.SOLD_OUT;
     }
```

**Регресс тест:** `results/mvn-test-regression-red.txt` — `Tests run: 19, Failures: 1` (УЛААН).
- Унасан тест: `GumballMachineTest.regression_counterexample_insertCoin_turnCrank_leavesHasCoinTrue:153`
- Алдаа: `expected: <false> but was: <true>`

**Засварын дараа:** `results/mvn-test-final.txt` — `Tests run: 20, Failures: 0, Errors: 0` (НОГООН).
**Checker:** `results/checker-clean.txt` — 4095 дараалал, `Violations: 0`.

**«Гүн 5-д зөрчилгүй» = баталгаа мөн үү?** Үгүй. Bounded model checking нь зөвхөн **тодорхой хязгаарт** (гүн 5, эхлэл 0/1/3, event 4) зөрчил байхгүйг батална. Энэ нь «алдаагүй» гэсэн бүрэн баталгаа биш — гүн 6+ эсвэл өөр эхлэл/event-д зөрчил гарч болзошгүй. Бүрэн баталгаажуулалтад TLA+, SPIN зэрэг model checker эсвэл индуктив инвариант шаардлагатай.

---

## Дүгнэлт

Загвараас тест гаргах нь шилжилт бүрийн шууд үр дүнг баталгаажуулах боломж олгосон — 18 тестээр шилжилтийн 100% хамралтыг хийж, төлөв, буцаах утга, үлдэгдлийг шалгасан. Гэвч эдгээр тест нь төлөвийн инвариантыг (ялангуяа I3: `hasCoin <=> READY`) шалгаагүй тул `turnCrank()`-ийн `hasCoin` үлдээх алдааг барьж чадсангүй. Инвариант шалгалт (bounded model checker) нь бүх богино дарааллыг (4095) бүрэн хайж, `initial=1, [INSERT_COIN, TURN_CRANK]` гэсэн хамгийн богино сөрөг жишээг олсон. Ингэснээр тест ба баталгаажуулалтын ялгаа тод харагдав: тест нь «жишээ»-г шалгадаг, баталгаажуулалт нь «бүх боломжит зам»-ыг шалгадаг. TLA+ шиг багаж энэ лабын checker хэсгийг «том» болгоно — төлөвийн орон зайг бүрэн дүрслэх, темпораль логикийн томьёо (□, ◇) бичих, мөн бүх гүнд (хязгааргүй) шалгах боломж олгоно. Гэхдээ TLA+ нь Java кодтой шууд холбогдохгүй тул тусдаа загвар бичих шаардлагатай — энэ лабын «мини» checker нь Java код дээр шууд ажилладаг тул практикт илүү ойр. Хоёр арга нь хоорондоо нөхөж, хамтдаа илүү бат бөх чанарын баталгаа өгдөг.
