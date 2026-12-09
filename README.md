# SimpleChat

A two-person chat screen for Android, built as a take-home exercise. Messages are stored locally, there is no
network and no login: one activity between two fixed users (you and Sarah).

## Features

- Message list with the newest message at the bottom and a text entry box with a send button.
- Sent and received messages in aligned bubbles, with a small gap between quick consecutive messages from the same
  sender (less than 20 seconds apart).
- Section headers (`{day} {time}`, for example "Thursday 11:59") when the previous message is more than an hour older
  or there is none.
- "Change sender" option in a bottom sheet (opened from the three dots in the top bar) to write as the other user.
- Persistent storage with Room and Paging 3: the UI observes the database and always shows the latest data, even
  with thousands of messages.
- Scroll-to-latest button, right-to-left (Arabic) layout support.

## Tech stack

Kotlin, Jetpack Compose (Material 3), Hilt, Room, Paging 3, Kotlin Flow, detekt. Versions are in
[`gradle/libs.versions.toml`](gradle/libs.versions.toml). minSdk is 26, so `java.time` works without desugaring.

## Architecture and decisions

Single module, MVVM with a unidirectional data flow:

```
data/    database/ (Room entity, DAO, database), repository/, demo/ (sample and debug messages)
domain/  model/ (Sender, Message, chat items), rules/ (pure separator and grouping rules)
di/      Hilt modules
ui/      chat/ (contract, ViewModel, screen) with components/ and model/, theme/
```

- **Room is the single source of truth.** The UI never keeps its own message list; it observes the database through
  Paging 3, so every insert shows up automatically.
- **Pagination from the start**, because the database may hold thousands of messages. The DAO returns a
  `PagingSource` ordered newest first, shown in a reversed `LazyColumn` so the latest message is at the bottom.
- **Rules live in the domain layer** as pure functions (20-second spacing rule, 1-hour section rule), so they are
  covered by plain unit tests. The ViewModel only wires the repository to the UI model; the paging transform that
  applies the rules (`PagingData<Message>.toChatItemsUi`, built on `insertSeparators`) lives next to the UI model.
- **One contract per screen** (`ChatContract.kt`): `ChatState` is the whole screen state, `ChatEvent` is everything
  the UI can tell the ViewModel, `ChatAction` is a one-off effect the ViewModel asks the UI to perform (for example
  scrolling to the newest message after a send).
- **A single input method**: the ViewModel exposes `onEvent(event)` handled by one `when`, plus `state`, `actions`
  and the paging flow `messages`. The UI is a stateful `ChatRoute` and a stateless `ChatScreen(state, items,
  listState, onEvent)` that previews can call with fake data. `ChatRoute` also performs the one-off actions, such as
  scrolling to the newest message once the new row has reached the list.
- **Domain model and UI model are separate.** The domain decides what goes between messages (gap size, section break
  with an `Instant`) and knows nothing about strings; the UI model (`ChatItemUi`) owns presentation, including the
  locale-aware `{day} {time}` text.
- **Mappers live next to the model they produce**: `MessageEntity.toDomain()` in the entity file,
  `ChatItem.toUi(formatter)` and `Message.toUi()` in `ChatItemUi.kt`. No mapper classes.
- **Scrolling to the newest message after a send** restarts the paging stream. When the list is scrolled far up, a
  refresh after the insert is anchored around the viewport, so the new message is not loaded and `scrollToItem(0)`
  would not reach it. A fresh generation starts at the head instead, and a separate effect in `ChatRoute` scrolls to
  the sent message as soon as it is loaded (it does not block other actions). Scrolling to the top before the insert
  was tried and does not work. The message is looked up by id among the newest loaded items (about a hundred), so the usual
  order, where a new message is the newest, is all that is needed; a message that sorts outside that window (a device
  clock moved far back) is simply not scrolled to.
- **Hilt** for dependency injection; no manual factories.
- **Two users:** "Change sender" in the bottom sheet switches who sends the next message. The perspective is always
  "me" on the right.
- **Message status** (the read receipts visible in the reference screenshot) is not part of the requirements, so
  sent bubbles show a single neutral double tick.
- **RTL:** layouts use start/end. Message sides do not mirror (sent stays on the right, like in common messengers);
  the rest of the screen does. Arabic is supported because a large part of the audience speaks it. Direction icons use their auto-mirrored variants, message ticks are not mirrored.

## Build and run

Open the project in a recent Android Studio, or run from the command line (JDK required):

```
./gradlew :app:assembleDebug        # build
./gradlew :app:testDebugUnitTest    # unit tests
./gradlew detekt                    # static analysis
```

### Git hooks (optional, manual)

The pre-commit hook runs detekt. It is never installed automatically; to enable it run once, by hand:

```
./gradlew installGitHooks
```

## AI usage disclosure

AI (Claude) is used in this project, as allowed by the exercise rules:

- **Design.** A design artifact was first generated from the provided screenshots, and the UI was implemented from
  it.
- **Architecture and decisions.** The author is responsible for the architecture and every technical decision.
- **Code.** The AI only wrote the code, following those decisions; the author reviewed and validated all of it.
- **Documentation.** The author decided what the README and the accompanying PDF say; the AI drafted and formatted
  the text, and the author reviewed it.
- **Testing.** The AI ran the app on an emulator to check its own changes, and the author tested the final result.
- **Research.** The author compared by hand how Telegram and WhatsApp behave when switched to Arabic to decide the
  right-to-left behaviour; the AI also looked up platform conventions for right-to-left layouts.

## Assumptions and limitations

- The bubble side is tied to the sender (me on the right, Sarah on the left), not to the layout direction, so it does
  not mirror in Arabic.
- The chat starts empty. The demo conversation is optional: open the three dots menu and choose "Load demo
  conversation". Its dates are relative to the moment it is loaded, so the weekday names in the section headers
  depend on the day it is used; loading it twice adds it twice.
- The section header shows only the weekday name, as specified, which is ambiguous for messages older than a week.
- Within an hour only the section header carries a time, as specified, so the exact time of a single message in a
  burst is not shown. The reference screenshots show no per-message time either, so the design was kept as is.
- The debug "Add 10,000 messages" action inserts messages older than the oldest stored one.
- The selected sender is kept in the ViewModel state only: it resets to "me" when the process restarts.
- Section headers are formatted when a page is mapped and then cached with the paging stream. After a language
  change they keep the old language until the next database write, and the time zone is only read at process start.
- The draft text round-trips through the ViewModel state (a pattern that can be sensitive with some keyboards),
  which is kept to follow the one-state contract.
- The two participants are a fixed `Sender` enum (`ME`, `OTHER`), not a user model. A `User(id, name, avatar)` with a
  `senderId` on the message looks more flexible, but for two fixed participants without network or login it is an
  extra layer: it needs a users table or constants, and "me" still has to be a special id. The name and avatar of the
  other person live in the UI resources only.
- The contact avatar is a small (74 px) crop taken from the exercise screenshot; it is blurry when enlarged and
  would be replaced by a proper asset in a real app.
- No message status or read receipts, and no unread counter on the scroll-to-latest button.
- Light theme only.

## What I would do with more time

- Instrumented tests for Room and the screen. Today `RoomChatRepository` (the "older than the oldest" rule for debug
  messages, demo insertion) and the empty-state condition have no tests.
- A full date in the section header for messages older than a week, and a per-message time (for example revealed on
  tap).
- A real user model (`User(id, name, avatar)` and a sender id on the message) if more than two participants or
  accounts were needed.
- Message status and read receipts.
- A short animation for newly sent and received messages, for example a fade and slide in on insert.
- A dark theme.
- Screenshot tests for the bubbles and headers, including Arabic.
- Localized time formats instead of the fixed `HH:mm`.