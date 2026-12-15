# Engineering: Performance, Memory & Budgets

Budget first, profile before optimizing, test sustained thermals on target hardware.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Performance, Memory & Budgets
*Technology · Use when: Every production build, especially mobile, web, VR, large worlds, or effects-heavy scenes.*

**Core instruction:** Create a representative worst-case scene and profile before optimizing. Track frame time rather than average FPS, cap allocations and spawned objects, test sustained thermal behavior, and document measured before/after results on target hardware.

**Procedure**
1. Define target hardware, frame-time budget, memory ceiling, load-time target, and representative stress scene.
2. Capture CPU, GPU, memory, allocation, draw-call, overdraw, and loading profiles before changing code.
3. Fix the largest measured bottleneck with pooling, batching, LOD, culling, compression, async work, or simpler simulation.
4. Add repeatable stress tests and compare before/after captures on the same device and scene.

**Deliverables**
- Performance budget
- Stress scene and profile captures
- Regression checklist

**Quality gates**
- [ ] Targets are device-specific
- [ ] Optimizations have measured evidence
- [ ] Sustained—not only initial—performance passes

---

## Performance & Optimization
*Engineering · Hit real frame, memory and loading budgets early.*

Profiles CPU, GPU, memory, network and power with platform-specific budgets and repeatable scenes.

**Procedure**
1. Set frame-time, memory, draw-call, load-time and package-size budgets before content production.
2. Profile representative worst-case gameplay on minimum-spec physical hardware, not only the editor.
3. Fix measured bottlenecks using batching, pooling, LOD, atlases, async loading or algorithmic changes as appropriate.
4. Automate a repeatable benchmark and record median plus 95th/99th percentile frame time.

**Outputs**
- Performance budget
- Benchmark scenes
- LOD and pooling policy
- Regression gates

**Checks**
- [ ] No routine gameplay allocation causes recurring garbage-collection spikes.
- [ ] Background loading cannot block input or simulation.
- [ ] Thermal throttling is tested during a sustained mobile session.

**Useful tools / techniques:** Unity Profiler, Godot Monitor, Unreal Insights, Chrome Performance

---

## Reference performance budgets by platform

### Desktop
- **Frame time:** ≤ 16.6 ms for 60 fps at minimum spec; p95 within budget
- **Memory:** ≤ 4 GB working set at minimum spec; zero growth across ten scene reloads
- **Loading:** Cold start to interactive menu ≤ 8 s; gameplay transition ≤ 3 s with progress feedback
- **Simulation:** Fixed 60 Hz or explicitly chosen 30 Hz simulation; clamp accumulated time and remain stable after suspend
- **Effects:** Pool combat effects; LOD by measured GPU cost; cap simultaneous nonessential voices

### Mobile
- **Frame time:** ≤ 33.3 ms for 30 fps baseline, scalable 60 fps mode; p95 within budget
- **Memory:** ≤ 1.2 GB working set on baseline mobile; zero growth across ten scene reloads
- **Loading:** Cold start to interactive menu ≤ 8 s; gameplay transition ≤ 3 s with progress feedback
- **Simulation:** Fixed 60 Hz or explicitly chosen 30 Hz simulation; clamp accumulated time and remain stable after suspend
- **Effects:** Pool combat effects; cap transparent overdraw and dynamic lights on low tier

### Web
- **Frame time:** ≤ 16.6 ms for 60 fps at minimum spec; p95 within budget
- **Memory:** ≤ 4 GB working set at minimum spec; zero growth across ten scene reloads
- **Loading:** First interactive screen ≤ 5 s on throttled 4G; stream later content
- **Simulation:** Fixed 60 Hz or explicitly chosen 30 Hz simulation; clamp accumulated time and remain stable after suspend
- **Effects:** Pool combat effects; LOD by measured GPU cost; cap simultaneous nonessential voices

### XR / VR
- **Frame time:** ≤ 11.1 ms at 90 Hz on minimum XR hardware; no reprojection during normal play
- **Memory:** ≤ 4 GB working set at minimum spec; zero growth across ten scene reloads
- **Loading:** Cold start to interactive menu ≤ 8 s; gameplay transition ≤ 3 s with progress feedback
- **Simulation:** Fixed 60 Hz or explicitly chosen 30 Hz simulation; clamp accumulated time and remain stable after suspend
- **Effects:** Pool combat effects; LOD by measured GPU cost; cap simultaneous nonessential voices
