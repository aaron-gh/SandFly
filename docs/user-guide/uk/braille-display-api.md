# Надання брайлівського дисплея з іншого додатка

Додаток може надати SandFly брайлівський дисплей, до якого SandFly не може підключитися сам, як-от вбудовані клавіші й клітинки брайлівського нотатника або дисплей, доступний лише через програмне забезпечення його виробника. Тоді SandFly працює з ним так само, як із дисплеєм, підключеним через Bluetooth чи USB: клавіші виконують навігацію й вводять текст, а клітинки показують те, що показує SandFly.

## Чим керує користувач {#what-the-user-controls}

Дисплей може читати все, що показує SandFly, тобто будь-що на екрані, а його клавіші можуть робити все, що можуть клавіші брайлівського дисплея, тож він може керувати пристроєм. SandFly використовує лише дисплеї з додатків, які користувач дозволив у SandFly після попередження про це:

- Коли SandFly знаходить додаток, який може бути дисплеєм, а користувач ще не відповів щодо нього, SandFly запитує сповіщенням, яке відкриває попередження.
- Додаток також може сам відкрити попередження (див. нижче).
- Пункт **Дисплеї з інших додатків** у налаштуваннях брайлівського дисплея SandFly містить список усіх додатків, які можуть бути дисплеєм, і там користувач може дозволити чи заборонити кожен. Дозвіл там теж показує попередження.

Якщо сертифікат підпису вашого додатка зміниться, користувачу доведеться дозволити додаток знову.

Поки використовується дисплей із додатка, SandFly показує сповіщення, у якому сказано, який це додаток. SandFly не обмежує, що надсилає дозволений дисплей і як часто.

## Маніфест вашого додатка {#your-apps-manifest}

Оголосіть дозвіл, який лише дає вашому додатку змогу просити стати дисплеєм, і надайте сервіс, до якого може прив’язатися лише SandFly:

```xml
<uses-permission android:name="io.github.aaron_gh.sandfly.permission.BRAILLE_DISPLAY" />

<application>
    <service
        android:name=".DisplayService"
        android:exported="true"
        android:permission="io.github.aaron_gh.sandfly.permission.BIND_BRAILLE_DISPLAY">
        <intent-filter>
            <action android:name="io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAY" />
        </intent-filter>
    </service>
</application>
```

SandFly використовує лише сервіси, які вимагають `BIND_BRAILLE_DISPLAY`, з додатків, маніфест яких оголошує `BRAILLE_DISPLAY`. Він перевіряє маніфест, а не те, чи Android надав дозвіл: Android надає його, лише якщо SandFly установлено раніше, ніж ваш додаток було встановлено чи востаннє оновлено.

В Android 11 і новіших версіях також зробіть SandFly видимим для вашого додатка, щоб ви могли до нього звертатися:

```xml
<queries>
    <package android:name="io.github.aaron_gh.sandfly" />
</queries>
```

SandFly прив’язується до вашого сервісу, щойно користувач дозволить ваш додаток, і тримає прив’язку, поки працює, тож ваш додаток працює, поки працює SandFly; якщо сервіс зупиниться, SandFly прив’яжеться до нього знову. SandFly шукає дисплеї, коли запускається, коли встановлюється чи оновлюється додаток і коли користувач дозволяє чи забороняє дисплей.

Щоб запитати користувача одразу, а не чекати сповіщення від SandFly, відкрийте попередження:

```kotlin
context.startActivity(
  Intent("io.github.aaron_gh.sandfly.action.ASK_BRAILLE_DISPLAY")
    .setPackage("io.github.aaron_gh.sandfly")
    .putExtra("io.github.aaron_gh.sandfly.extra.PACKAGE", context.packageName)
    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
```

Якщо ваш додаток уже дозволено, це нічого не робить. Щоб SandFly знову пошукав дисплеї, наприклад коли з’явилося обладнання вашого додатка, надішліть:

```kotlin
context.sendBroadcast(
  Intent("io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAYS_CHANGED").setPackage("io.github.aaron_gh.sandfly"))
```

## Інтерфейс {#the-interface}

Скопіюйте `braille/brailledisplay/src/phone/aidl/io/github/aaron_gh/sandfly/braille/IBrailleDisplay.aidl` і `IBrailleDisplayHost.aidl` у свій додаток, зберігши пакет `io.github.aaron_gh.sandfly.braille`. Ваш сервіс повертає `IBrailleDisplay`, а SandFly передає йому `IBrailleDisplayHost` для викликів:

```kotlin
class DisplayService : Service() {
  private var host: IBrailleDisplayHost? = null

  private val display =
    object : IBrailleDisplay.Stub() {
      override fun onHostConnected(host: IBrailleDisplayHost) {
        this@DisplayService.host = host
        // When your hardware is ready: its name and number of text cells.
        host.start("Example display", 40)
      }

      override fun showCells(cells: ByteArray) {
        // Show cells on the hardware.
      }
    }

  override fun onBind(intent: Intent): IBinder = display
}
```

| Метод `IBrailleDisplayHost` | Що робить |
| --- | --- |
| `start(name, cellCount)` | Дисплей готовий, із цією назвою й кількістю текстових клітинок, щонайбільше 1000. Для дисплея лише з клавішами передайте 0. Викличте знову, якщо щось із цього зміниться. |
| `stop()` | Дисплеєм більше не можна користуватися, наприклад бо його обладнання зникло. Викличте `start`, коли воно повернеться. |
| `brailleKeys(dots, space)` | Брайлівські клавіші, натиснуті разом: біт 0 для крапки 1 і так далі до біта 7 для крапки 8, а також чи була серед них клавіша пробілу. Вони виконують ту саму команду, що й на будь-якому іншому брайлівському дисплеї, а інакше вводять текст. Для самої клавіші пробілу надішліть `brailleKeys(0, true)`. |
| `command(name, argument)` | Виконує команду брайлівського дисплея для однієї з інших ваших клавіш. `name` — назва команди з `BrailleInputEvent` у SandFly без префікса `CMD_`, як-от `NAV_ITEM_NEXT`, `NAV_PAN_DOWN`, `ACTIVATE_CURRENT` чи `GLOBAL_BACK`. Для `ROUTE` `argument` — це клітинка, рахуючи від 0; інакше він дорівнює 0. |

`showCells(cells)` передає вашому дисплею те, що треба показати: по одному байту на клітинку, з тими самими бітами, що й у `brailleKeys`.

Усі ці виклики односторонні, тож одразу повертають керування.

## Один дисплей за раз {#one-display-at-a-time}

SandFly використовує один дисплей за раз. Першим іде дисплей, підключений через Bluetooth чи USB: поки його підключено, дисплеї з додатків чекають, а дисплей із додатка, який використовується, поступається, коли той підключається, і повертається, коли той відключається. Якщо кілька дозволених додатків запускають дисплей, SandFly використовує перший, а інші чекають, доки він не зупиниться.

## Застарілі назви {#deprecated-names}

Ці назви, успадковані від Backtalk, застаріли:

| Застаріла назва | Використовуйте |
| --- | --- |
| `fyi.quin.backtalk.action.BRAILLE_DISPLAY` | `io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAY` |
| `fyi.quin.backtalk.braille.IBrailleDisplay` | `io.github.aaron_gh.sandfly.braille.IBrailleDisplay` |
| `fyi.quin.backtalk.braille.IBrailleDisplayHost` | `io.github.aaron_gh.sandfly.braille.IBrailleDisplayHost` |
| `fyi.quin.backtalk.action.ASK_BRAILLE_DISPLAY` | `io.github.aaron_gh.sandfly.action.ASK_BRAILLE_DISPLAY` |
| `fyi.quin.backtalk.extra.PACKAGE` | `io.github.aaron_gh.sandfly.extra.PACKAGE` |
| `fyi.quin.backtalk.action.BRAILLE_DISPLAYS_CHANGED` | `io.github.aaron_gh.sandfly.action.BRAILLE_DISPLAYS_CHANGED` |

Сервіс із застарілою дією SandFly прив’язує через застарілі інтерфейси, тож змінюйте дію й обидва інтерфейси разом. Сервіс з обома діями прив’язується через нові інтерфейси. Для `BRAILLE_DISPLAYS_CHANGED` попередження називає ваш додаток лише в Android 14 і новіших версіях, коли трансляція повідомляє відправника.

SandFly 0.8.0 і новіші версії досі приймають ці назви від додатків, зібраних із ними, і записують у журнал попередження з тегом `SandFlyApi`, коли кожен додаток уперше використовує одну з них, поки працює SandFly. Щоб переглянути попередження:

```sh
adb logcat -s SandFlyApi
```

Якщо ваш додаток — налагоджувана збірка, SandFly також показує сповіщення зі списком застарілих назв, які використав ваш додаток.

Застарілі назви буде вилучено в одному з наступних випусків. SandFly 0.7.0 і старіші версії приймають лише застарілі назви. Щоб працювати також із ними, оголосіть обидві дії, а в `onBind` повертайте інтерфейс, який відповідає дії інтенту.
