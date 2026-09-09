# Setting up the feedback channel

The "Feedback" screen in the app works with two channels:

| Channel | How it works | If not configured |
|---|---|---|
| Telegram bot | The message goes straight to your chat through the Bot API | The "SEND" button is not shown at all |
| E-mail | The mail app on the device opens with the message ready | The "Send by e-mail" button is not shown |

Both settings live in `local.properties`. That file is in `.gitignore`, so the
bot token never ends up in git.

```properties
telegram.botToken=1234567890:AAE...
telegram.chatId=-1002345678901
support.email=your@mail.com
```

After changing it, run a Gradle sync (or `gradlew :app:assembleDebug`) — the
values are written into `BuildConfig` again.

---

## 1. Creating the Telegram bot

1. Open **@BotFather** in Telegram and send `/newbot`.
2. It asks for a name — `Photon Feedback`, for example.
3. Then a username — it must end in `bot`, e.g. `photon_feedback_bot`.
4. BotFather hands you a token:
   `1234567890:AAEhBOweik6ad9r_QXCUMcAsdfghjkl` — put it in `telegram.botToken`.

The token is as good as a password. Keep it out of GitHub, screenshots and
chats. If it leaks, run `/revoke` in BotFather and take a new one.

## 2. Finding the chat id

Decide where the messages should land.

### Option A — a direct chat (simplest)

1. Open your bot and press **Start** (or send `/start`).
   This is required: a bot cannot write to you first.
2. Open this in a browser:
   `https://api.telegram.org/bot<TOKEN>/getUpdates`
3. In the response, `"chat":{"id":123456789,...}` — that number is your chat id.

### Option B — a private group (recommended for reading as a team)

1. Create a group and add the bot as a member.
2. Post any message in the group.
3. Open `https://api.telegram.org/bot<TOKEN>/getUpdates` again.
4. `"chat":{"id":-1001234567890,"type":"supergroup"}` — copy the number in full,
   minus sign included, into `telegram.chatId`.

> If `getUpdates` returns an empty `{"ok":true,"result":[]}`, the bot has not
> seen a single message yet. Write once in the chat and reload the page.

## 3. Trying it out

In the app: **ABOUT → WRITE TO US** → pick a topic, write at least 10
characters → **SEND**. This is what arrives in Telegram:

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

The message text itself is written in Uzbek in
`TelegramFeedbackGateway` — it is content for whoever reads the chat, so change
it there if you want it in another language.

## The daily digest

To keep the chat from filling up, **one day of reports is collected into a
single message**:

1. When a new report arrives, the app sends the collected text plus the new
   entry as one message.
2. It then deletes the previous message with `deleteMessage`.

That leaves one (always up to date) message per day in the chat, while every new
report still raises a notification. The collected text is kept in
`SharedPreferences` on the device (`FeedbackStorage`).

In two cases the old message is **not** deleted and a new digest is started:

- When the day rolls over — yesterday's message stays in the chat.
- When the text approaches the Telegram limit (4096 characters).

> A Telegram bot can only delete its own message within **48 hours**, and in a
> group it needs the "Delete messages" right (making it an admin is enough).
> If the delete fails the report is still sent — the chat simply keeps two copies.

Note that the digest is stored per device: "one message per day" holds for one
user, not globally. If a hundred people write, a hundred separate daily digests
arrive, each deleting only its own previous message. Merging them all would
require a server in between.

## Spam protection

Consecutive sends from one device must be **60 seconds** apart
(`FeedbackReport.COOLDOWN_SECONDS`). The button counts the remaining time down
("PLEASE WAIT 42 s") and the countdown survives leaving and re-entering the
screen. A failed send does not start the cooldown — the user can retry
immediately.

## Errors

| Message in the app | Cause |
|---|---|
| "No connection..." | No internet, or `api.telegram.org` could not be reached |
| "Could not send..." | Wrong token or chat id (Telegram returned 400/401) |
| "Direct sending is unavailable..." | The token or chat id in `local.properties` is empty |

## Where the code lives

| File | Role |
|---|---|
| `domain/model/Feedback.kt` | `FeedbackTopic`, `FeedbackReport`, `FeedbackResult` |
| `domain/repository/FeedbackGateway.kt` | Channel interface |
| `domain/repository/FeedbackStore.kt` | Last send time (the cooldown) |
| `data/local/FeedbackStorage.kt` | Cooldown and daily digest state |
| `domain/usecase/SendFeedbackUseCase.kt` | Builds the report and hands it to the channel |
| `data/remote/TelegramFeedbackGateway.kt` | HTTP call to the Bot API, digest, deleting the old message |
| `presentation/feedback/FeedbackViewModel.kt` | Form state and validation |
| `presentation/feedback/FeedbackScreen.kt` | The screen and the e-mail intent |

To add another channel (your own server, say), implement `FeedbackGateway` and
swap it in `AppContainer` — nothing else has to change.
