# Fikr-mulohaza kanalini sozlash

Ilovadagi "Fikr va takliflar" ekrani ikkita kanal bilan ishlaydi:

| Kanal | Qanday ishlaydi | Sozlanmasa |
|---|---|---|
| Telegram bot | Xabar to'g'ridan-to'g'ri Bot API orqali sizning chatingizga tushadi | "YUBORISH" tugmasi umuman ko'rinmaydi |
| E-mail | Qurilmadagi pochta ilovasi tayyor xat bilan ochiladi | "E-mail orqali yuborish" tugmasi ko'rinmaydi |

Ikkala sozlama ham `local.properties` faylida turadi. Bu fayl `.gitignore` da,
shuning uchun bot tokeni git ga tushmaydi.

```properties
telegram.botToken=1234567890:AAE...
telegram.chatId=-1002345678901
support.email=sizning@pochtangiz.com
```

O'zgartirgandan keyin Gradle sync (yoki `gradlew :app:assembleDebug`) qiling —
qiymatlar `BuildConfig` ga qayta yoziladi.

---

## 1. Telegram botni yaratish

1. Telegram da **@BotFather** ni oching va `/newbot` deb yozing.
2. Bot nomini so'raydi — masalan `Photon Feedback`.
3. Username so'raydi — `bot` bilan tugashi shart, masalan `photon_feedback_bot`.
4. BotFather token beradi:
   `1234567890:AAEhBOweik6ad9r_QXCUMcAsdfghjkl` — shuni `telegram.botToken` ga qo'ying.

Token — parol bilan teng. Uni hech qayerga (GitHub, skrinshot, chat) chiqarmang.
Sizib ketsa BotFather da `/revoke` qilib yangisini oling.

## 2. Chat ID ni topish

Xabarlar qayerga tushishini tanlang.

### A variant — shaxsiy chat (eng oson)

1. Botingizni oching va **Start** bosing (yoki `/start` yozing).
   Bu majburiy: bot o'zi birinchi bo'lib yoza olmaydi.
2. Brauzerda oching:
   `https://api.telegram.org/bot<TOKEN>/getUpdates`
3. Javobdagi `"chat":{"id":123456789,...}` — shu raqam sizning chat id ingiz.

### B variant — yopiq guruh (jamoa bilan o'qish uchun, tavsiya qilinadi)

1. Yangi guruh oching, botni a'zo qilib qo'shing.
2. Guruhga ixtiyoriy xabar yozing.
3. Yana `https://api.telegram.org/bot<TOKEN>/getUpdates` ni oching.
4. `"chat":{"id":-1001234567890,"type":"supergroup"}` — minus bilan boshlangan
   raqamni to'liq (minusi bilan) `telegram.chatId` ga yozing.

> `getUpdates` bo'sh `{"ok":true,"result":[]}` qaytarsa — bot hali hech qanday
> xabar ko'rmagan. Chatga bir marta yozing va sahifani yangilang.

## 3. Tekshirish

Ilovada: **ILOVA HAQIDA → BIZGA YOZING** → mavzuni tanlang, kamida 10 ta belgi
yozing → **YUBORISH**. Telegram ga shunday xabar tushadi:

```
📮 Photon · fikr-mulohaza
09.09.2026 · 2 ta xabar

#1 💡 Taklif · 10:32
Bosqichlar orasida animatsiya sekinroq bo'lsa yaxshi bo'lardi.
Aloqa: @username
uz · v1.0 · samsung SM-S911B / Android 15

#2 🐞 Muammo · 11:05
7-bosqichda taymer to'xtab qolyapti.
uz · v1.0 · Xiaomi 23021RAA2Y / Android 14
```

## Kunlik dayjest

Chat toshib ketmasligi uchun **bir kunlik murojaatlar bitta xabarga yig'iladi**:

1. Yangi murojaat kelganda ilova to'plangan matn + yangisini bitta xabar qilib yuboradi.
2. So'ng oldingi xabarni `deleteMessage` bilan o'chiradi.

Natijada chatda kuniga bitta (eng oxirgi, to'liq) xabar qoladi, lekin har safar
yangi bildirishnoma keladi. Yig'ma matn qurilmadagi `SharedPreferences` da
saqlanadi (`FeedbackStorage`).

Ikkita holatda eskisi **o'chirilmaydi** va yangi dayjest boshlanadi:

- Kun almashganda — kechagi xabar chatda saqlanib qoladi.
- Matn Telegram chegarasiga (4096 belgi) yaqinlashganda.

> Telegram boti o'z xabarini faqat **48 soat** ichida o'chira oladi va guruhda
> bunga "Delete messages" huquqi kerak (admin qilib qo'ysangiz bemalol).
> O'chirish bajarilmasa ham xabar baribir yuboriladi — shunchaki chatda ikkita
> nusxa qoladi.

## Spamdan himoya

Bitta qurilmadan ketma-ket yuborish orasida **60 soniya** tanaffus bor
(`FeedbackReport.COOLDOWN_SECONDS`). Tugmada qolgan vaqt sanab turadi
("KUTING · 42 s"), ekran yopib ochilsa ham hisob davom etadi. Yuborish
muvaffaqiyatsiz bo'lsa tanaffus boshlanmaydi — foydalanuvchi darhol qayta
urinishi mumkin.

## Xatolar

| Ilovadagi xabar | Sababi |
|---|---|
| "Aloqa yo'q..." | Internet yo'q yoki `api.telegram.org` ga ulanib bo'lmadi |
| "Yuborib bo'lmadi..." | Token yoki chat id noto'g'ri (Telegram 400/401 qaytardi) |
| "To'g'ridan-to'g'ri yuborish ishlamayapti..." | `local.properties` da token/chat id bo'sh |

## Kod qayerda

| Fayl | Vazifasi |
|---|---|
| `domain/model/Feedback.kt` | `FeedbackTopic`, `FeedbackReport`, `FeedbackResult` |
| `domain/repository/FeedbackGateway.kt` | Kanal interfeysi |
| `domain/repository/FeedbackStore.kt` | Oxirgi yuborish vaqti (tanaffus) |
| `data/local/FeedbackStorage.kt` | Tanaffus va kunlik dayjest holati |
| `domain/usecase/SendFeedbackUseCase.kt` | Murojaatni yig'ib kanalga uzatadi |
| `data/remote/TelegramFeedbackGateway.kt` | Bot API ga HTTP so'rov, dayjest va eskisini o'chirish |
| `presentation/feedback/FeedbackViewModel.kt` | Forma holati va validatsiya |
| `presentation/feedback/FeedbackScreen.kt` | Ekran va e-mail intent |

Yangi kanal (masalan, o'z serveringiz) qo'shish uchun `FeedbackGateway` ni
implement qilib, `AppContainer` da almashtirish kifoya — qolgan kod tegilmaydi.
