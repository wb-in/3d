# Engineering: Multiplayer, Netcode, Social Safety & Fair Play

Server-authoritative networking, prediction/reconciliation, lag handling, anti-cheat and safe social features.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Multiplayer, Netcode & Social Safety
*Technology · Use when: Co-op, PvP, shared worlds, parties, matchmaking, chat, or user-generated social spaces.*

**Core instruction:** Never simulate networking with local flags. Implement real transport or clearly ship local-only play. Validate all client input on authority, version messages, handle disconnect/reconnect, rate-limit requests, and test real latency and packet loss.

**Procedure**
1. Choose server-authoritative, lockstep, or peer models based on game needs; document trust boundaries.
2. Define snapshots, interpolation, prediction, reconciliation, lag compensation, and ownership rules.
3. Handle join-in-progress, host loss, timeouts, duplicate messages, version mismatch, and reconnects.
4. Add rate limits, validation, block/report tools, text filtering options, and minimal data collection.

**Deliverables**
- Network authority diagram
- Message and state schema
- Disconnection and abuse test plan

**Quality gates**
- [ ] Clients cannot grant authority
- [ ] Reconnect is tested
- [ ] No secrets ship in client code

---

## Multiplayer & Networking

### Pick the cheapest model that satisfies the design
| Model | Complexity | Examples |
|---|---|---|
| Local couch co-op / hot-seat | ★ | Shared screen, multiple gamepads |
| Async (ghosts, daily seeds, leaderboards) | ★★ | Plain HTTP API + DB |
| Turn-based online | ★★ | Server validates moves, REST/WebSocket |
| Real-time co-op (2–4 players) | ★★★ | Host-authoritative, relay |
| Competitive real-time | ★★★★ | Dedicated authoritative server, prediction, rollback |

**Default for AI builds:** local co-op or async leaderboards first. Only add real-time if explicitly requested.

### Real-time basics
- **Server authoritative**: clients send inputs, server simulates and sends snapshots (10–30 Hz)
- **Client-side prediction + reconciliation** for the local player; **interpolation** (~100 ms buffer) for remote entities
- **Lockstep/rollback** for fighting games and RTS (needs determinism: fixed timestep, seeded RNG, no floats drift across platforms)
- Send deltas, quantize floats, bit-pack, compress

### Tech options
| Stack | Notes |
|---|---|
| Godot High-level Multiplayer (ENet/WebSocket/WebRTC) | RPCs + MultiplayerSynchronizer |
| Unity Netcode for GameObjects / Mirror / Fishnet / Photon | Pick Mirror/Fishnet for free self-hosting |
| Node.js + ws / Colyseus | Great for browser games (Phaser) |
| Nakama / PlayFab / Firebase | Accounts, matchmaking, leaderboards |
| Steam Networking / Epic Online Services | Relay + lobbies on PC |

### Minimal Node WebSocket room server (concept)
~~~
npm i ws
rooms = Map<roomId, Set<socket>>
on message {type:"input", ...} -> validate -> apply to room state
setInterval(() => broadcast(room, snapshot(state)), 50)   // 20 Hz
~~~

### Leaderboards (async, easy win)
POST /api/scores {name, score, seed, proof} · GET /api/scores?period=daily. Validate server-side: reject impossible scores, rate-limit, store replay inputs if possible for cheat checks.

### Security & safety
Never trust the client. Rate-limit, validate ranges, sanitize names, no raw personal data. For kids' games, avoid free chat.

### Testing
Simulate latency/loss: Linux tc netem (add 100ms delay, 5% loss), or Clumsy on Windows. Test with 3+ clients and a bot.

---

## Multiplayer & Networking
*Engineering · Build responsive play around authority and latency.*

Defines replication, prediction, reconciliation, matchmaking and disconnect behavior for real network conditions.

**Procedure**
1. Choose server authority for competitive state and document which client predictions are safe.
2. Send compact sequenced inputs or snapshots; reconcile client state without duplicating one-shot events.
3. Simulate 50–250 ms latency, jitter, packet loss and reordering from the first playable build.
4. Version protocol messages and define host migration, disconnect, timeout and idempotent reconnect semantics.

**Outputs**
- Authority model
- Replication contract
- Latency test plan
- Reconnect flow

**Checks**
- [ ] Two clients cannot award the same unique reward twice.
- [ ] Remote movement remains understandable under packet loss.
- [ ] No client-supplied score, currency or damage is trusted without validation.

**Useful tools / techniques:** Netcode for GameObjects, Godot Multiplayer, Unreal Replication, Colyseus

---

## Game Security & Fair Play
*Engineering · Protect players, economies and competitive outcomes.*

Addresses untrusted input, tamper resistance, secure services and moderation without invasive shortcuts.

**Procedure**
1. Treat all client input, scores, prices and inventory claims as untrusted; validate authoritative actions on a server where stakes exist.
2. Rate-limit expensive or abusive operations and use short-lived scoped credentials rather than shipping service secrets.
3. Design reports, blocks, chat filtering and appeals appropriate to the audience and social features.
4. Obfuscate only as friction; rely on authority, validation and monitoring rather than assuming client code cannot be modified.

**Outputs**
- Threat model
- Server validation rules
- Abuse response plan
- Privacy data map

**Checks**
- [ ] Modified clients cannot grant currency, unlocks or impossible competitive results.
- [ ] Logs exclude authentication tokens and unnecessary personal data.
- [ ] Anti-cheat failure does not crash or soft-lock legitimate offline play.

**Useful tools / techniques:** Threat modeling, Server validation, Rate limiting
