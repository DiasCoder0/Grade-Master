# Arsitektur GradeMaster

## 🏛️ Pola MVC (Model-View-Controller)

```
┌─────────────────────────────────────────────────────────────┐
│                        BROWSER                               │
│                                                              │
│  ┌────────────────────────────────────────────────────┐    │
│  │                   index.html                        │    │
│  │                   <div id="app">                    │    │
│  └────────────────────────────────────────────────────┘    │
│                           │                                  │
│                           ▼                                  │
│  ┌────────────────────────────────────────────────────┐    │
│  │               CONTROLLER LAYER                      │    │
│  │                                                      │    │
│  │  ┌──────────────┐      ┌──────────────┐           │    │
│  │  │  Main.scala  │─────▶│  App.scala   │           │    │
│  │  │  (Entry pt)  │      │  (Router)    │           │    │
│  │  └──────────────┘      └──────┬───────┘           │    │
│  │                               │                     │    │
│  └───────────────────────────────┼─────────────────────┘    │
│                                  │                           │
│                                  ▼                           │
│  ┌────────────────────────────────────────────────────┐    │
│  │                   VIEW LAYER                        │    │
│  │                                                      │    │
│  │  ┌────────────────┐    ┌──────────────────────┐   │    │
│  │  │ Components     │◀───│  PageDashboard       │   │    │
│  │  │ • sidebar      │    │  PageSampelBaru      │   │    │
│  │  │ • pageHeader   │    │  PageCacat           │   │    │
│  │  │ • searchBar    │    │  PageCupping         │   │    │
│  │  │ • gradeBadge   │    │  PageLaporan         │   │    │
│  │  │ • statusBadge  │    │  PageLogin           │   │    │
│  │  └────────┬───────┘    └──────────┬───────────┘   │    │
│  │           │                       │                │    │
│  └───────────┼───────────────────────┼────────────────┘    │
│              │                       │                      │
│              ▼                       ▼                      │
│  ┌────────────────────────────────────────────────────┐    │
│  │                   MODEL LAYER                       │    │
│  │                                                      │    │
│  │  ┌─────────────────────────────────────────────┐   │    │
│  │  │  Model.scala                                │   │    │
│  │  │  • Grade (enum)                            │   │    │
│  │  │  • SampleStatus (enum)                     │   │    │
│  │  │  • BatchSample (case class)                │   │    │
│  │  │  • DefectEntry (case class)                │   │    │
│  │  │  • CuppingAttribute (case class)           │   │    │
│  │  │  • ScoreCalc (pure functions)              │   │    │
│  │  └─────────────────────────────────────────────┘   │    │
│  │                                                      │    │
│  │  ┌─────────────────────────────────────────────┐   │    │
│  │  │  AppState.scala                             │   │    │
│  │  │  • currentPage: Page                       │   │    │
│  │  │  • selectedBatchId: Option[String]         │   │    │
│  │  │  • filterTab, searchQuery                  │   │    │
│  │  │  • fullDefects, partialDefects             │   │    │
│  │  │  • cuppingAttrs                            │   │    │
│  │  │  • flavorNotesActive, cuppingNotes         │   │    │
│  │  └─────────────────────────────────────────────┘   │    │
│  │                                                      │    │
│  │  ┌─────────────────────────────────────────────┐   │    │
│  │  │  AuthState.scala                            │   │    │
│  │  │  • isLoggedIn: Boolean                     │   │    │
│  │  │  • currentUser: Option[UserProfile]        │   │    │
│  │  │  • login(), logout()                       │   │    │
│  │  └─────────────────────────────────────────────┘   │    │
│  │                                                      │    │
│  └──────────────────────────────────────────────────────┘    │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

## 🔄 Data Flow

```
┌──────────────────────────────────────────────────────────────┐
│                      USER INTERACTION                         │
└───────────────────────┬──────────────────────────────────────┘
                        │
                        ▼
         ┌──────────────────────────────┐
         │   VIEW: Event Handler         │
         │   (click, input, change)      │
         └──────────────┬────────────────┘
                        │
                        ▼
         ┌──────────────────────────────┐
         │   MODEL: Update State         │
         │   AppState.xxx = newValue     │
         └──────────────┬────────────────┘
                        │
                        ▼
         ┌──────────────────────────────┐
         │   CONTROLLER: Navigate        │
         │   onNavigate(Page.XXX)        │
         └──────────────┬────────────────┘
                        │
                        ▼
         ┌──────────────────────────────┐
         │   VIEW: Re-render             │
         │   renderContent()             │
         └──────────────┬────────────────┘
                        │
                        ▼
         ┌──────────────────────────────┐
         │   DISPLAY: Updated UI         │
         └──────────────────────────────┘
```

## 📦 Package Dependencies

```
┌──────────────┐
│  controller  │
└──────┬───────┘
       │ imports
       ▼
┌──────────────┐      ┌──────────────┐
│     view     │◀─────│    model     │
└──────────────┘      └──────────────┘
       │
       │ imports
       ▼
   org.scalajs.dom
```

**Aturan Import:**
- `controller` → dapat import `model` dan `view`
- `view` → dapat import `model` dan `controller` (hanya untuk `App.mount`)
- `model` → tidak import package lain (pure data/logic)

## 🎯 Tanggung Jawab Setiap Layer

### Model Layer
- ✅ Definisi tipe data (case classes, enums)
- ✅ State management (AppState, AuthState)
- ✅ Business logic (ScoreCalc pure functions)
- ✅ Data validation rules
- ❌ **TIDAK** boleh tahu tentang DOM atau UI
- ❌ **TIDAK** boleh render HTML

### View Layer
- ✅ Render UI components
- ✅ Handle user events (click, input)
- ✅ Read dari Model (AppState, AuthState)
- ✅ Call navigation callbacks
- ⚠️ **MINIMAL** logic - hanya presentation logic
- ❌ **TIDAK** boleh langsung manipulasi state kompleks

### Controller Layer
- ✅ Application initialization (Main)
- ✅ Routing & navigation (App)
- ✅ Decide halaman mana yang ditampilkan
- ✅ Mount/unmount views
- ⚠️ **ORCHESTRATION** - koordinasi antara Model dan View
- ❌ **TIDAK** boleh render detail UI

## 🧪 Testing Strategy

```
Model Layer (Easiest to Test)
├── Pure functions di ScoreCalc
│   ├── totalEquiv()
│   ├── scoreCut()
│   ├── finalScore()
│   └── isSpecialty()
└── State updates di AppState/AuthState

View Layer (UI Testing)
├── Component render output
├── Event handler behavior
└── Integration dengan Model

Controller Layer (E2E Testing)
├── Routing logic
├── Navigation flow
└── Full user journey
```

## 🔐 Security Considerations

1. **Authentication** (AuthState)
   - Credentials hardcoded untuk demo
   - Production: gunakan API backend

2. **State Management**
   - Semua state di client-side (browser)
   - Production: sync dengan backend

3. **Data Persistence**
   - Saat ini: in-memory saja (hilang saat refresh)
   - Production: localStorage atau backend API

## 📈 Scalability

Untuk menambah fitur baru:

1. **Model baru?** → Tambah case class di `model/Model.scala`
2. **State baru?** → Tambah property di `model/AppState.scala`
3. **Halaman baru?** → Buat `view/PageXXX.scala`
4. **Component baru?** → Tambah function di `view/Components.scala`
5. **Route baru?** → Update enum `Page` di `model/AppState.scala` dan switch case di `controller/App.scala`

## 🛠️ Development Workflow

```bash
# 1. Edit kode di src/main/scala/
# 2. Build
sbt fastLinkJS

# 3. Refresh browser untuk lihat perubahan
# 4. Repeat
```

## 📚 Tech Stack

- **Language**: Scala 3.3.3
- **Framework**: Scala.js (Scala → JavaScript compiler)
- **UI**: Vanilla DOM API (no React/Vue)
- **Build**: sbt (Scala Build Tool)
- **CSS**: Custom styles (`src/main/resource/style.css`)
- **Pattern**: MVC (Model-View-Controller)

## 🎨 Design Principles

1. **Pure Functions** - Semua kalkulasi di ScoreCalc adalah pure
2. **Immutability** - Case classes untuk data immutable
3. **Separation of Concerns** - MVC pattern
4. **Single Responsibility** - Setiap file punya 1 tanggung jawab
5. **Functional Composition** - `andThen` untuk compose functions
6. **Type Safety** - Enums untuk Grade dan SampleStatus

---

**Last Updated**: Dec 4, 2026  
**Version**: 1.0.0  
**Maintainer**: GradeMaster Team
