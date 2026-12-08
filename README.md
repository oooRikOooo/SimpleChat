# SimpleChat

A two-person chat screen for Android, built as a take-home exercise. Messages are stored locally, there is no
network and no login: one activity between two fixed users (you and Sarah).

> Work in progress. The commit history shows how the app is built step by step.

## Features (planned)

- Message list with the newest message at the bottom and a text entry box with a send button.
- Sent and received messages in aligned bubbles, with a small gap between quick consecutive messages from the same
  sender (less than 20 seconds apart).
- Section headers (`{day} {time}`, for example "Thursday 11:59") when the previous message is more than an hour older
  or there is none.
- "Change sender" option in the top bar menu to write as the other user.
- Persistent storage with Room and Paging 3: the UI observes the database and always shows the latest data, even
  with thousands of messages.
- Scroll-to-latest button, right-to-left (Arabic) layout support.

## Tech stack

Kotlin, Jetpack Compose (Material 3), Hilt, Room, Paging 3, Kotlin Flow, detekt. Versions are in
[`gradle/libs.versions.toml`](gradle/libs.versions.toml). minSdk is 26, so `java.time` works without desugaring.

## Architecture and decisions

Single module, MVVM with a unidirectional data flow:

```
data/    Room entity, DAO (PagingSource), database, repository
domain/  Sender, message and chat item models, pure separator/grouping rules
di/      Hilt modules
ui/      ViewModel, chat screen and its composables, theme
```

- **Room is the single source of truth.** The UI never keeps its own message list; it observes the database through
  Paging 3, so every insert shows up automatically.
- **Pagination from the start**, because the database may hold thousands of messages. The DAO returns a
  `PagingSource` ordered newest first, shown in a reversed `LazyColumn` so the latest message is at the bottom.
- **Rules live in the domain layer** as pure functions with an injected clock and time zone (20-second spacing rule,
  1-hour section rule, `{day} {time}` formatting), so they are covered by plain unit tests. The ViewModel only wires
  the repository to these rules (`PagingData.insertSeparators`).
- **Hilt** for dependency injection; no manual factories.
- **Two users:** "Change sender" in the top bar menu switches who sends the next message. The perspective is always
  "me" on the right.
- **Message status** (the read receipts visible in the reference screenshot) is not part of the requirements, so
  sent bubbles show a single neutral double tick.
- **RTL:** layouts use start/end. Message sides do not mirror (sent stays on the right, like in common messengers);
  the rest of the screen does. Direction icons use their auto-mirrored variants, message ticks are not mirrored.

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

AI (Claude) is used in this project, as allowed by the exercise rules. The architecture and every technical decision
are made by the author; the AI writes code from those decisions, and all of it is reviewed and can be defended by
the author. AI was also used to draft the UI design from the provided screenshots and to research platform
conventions (for example right-to-left behaviour).

## Assumptions and limitations

To be filled in as the implementation progresses.
