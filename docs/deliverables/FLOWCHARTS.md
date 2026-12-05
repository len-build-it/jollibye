# Flowcharts: Jollibye architecture and user flow

Created: 2026-12-02T08:40:00+08:00
Status: Reference, drawn from the code on `main` at commit `65116a4`

These flowcharts map how Jollibye is built and how people move through it.
They follow the approved `ARCHITECTURE.md` r5 and the code as it stands, including the five-step POS ordering flow.
Every diagram is Mermaid, so it renders on GitHub, in IntelliJ with the Mermaid plugin, and at mermaid.live for export to PNG or SVG.

Contents:

1. Layered architecture
2. Data structures inside `CemeteryState`
3. Startup, load, and save
4. Customer kiosk flow
5. Staff back-office flow
6. Placing an order across the layers
7. Booking and plot status lifecycle
8. Undo last action

## 1. Layered architecture

Source dependencies point inward only: UI calls feature services, services use the domain, algorithms, and the `DataStore` port, and persistence implements that port.
`Launcher` and `App` are the composition root that builds and wires everything.
The check runner's boundary check fails the build if JavaFX or file I/O leaks into the wrong layer.

```mermaid
flowchart TB
    root["<b>Composition root</b><br/>Launcher.main → App.start<br/>builds the store, services, Navigator, and full-screen stage"]

    ui["<b>UI layer</b> · jollibye.ui · the only JavaFX code<br/>Kiosk: Attract, Home, PlotMenu, PlotMap, CustomizeOrder, OrderConfirm, Receipt, FamilyDeal, Waitlist, About<br/>Staff: StaffLogin, StaffShell, Dashboard, Bookings, Plots, PendingApprovals, Waitlists, ActivityLog, StaffBookingForm<br/>Shared: Navigator, Notifier, IdleTimer, SecretClickTracker, UiControls, Copy"]

    feat["<b>Feature services</b> · one per capability, plain facts out, no JavaFX, no file I/O<br/>BookingService · ApprovalService · WaitlistService · RecordsService<br/>ActivityService · AnalyticsService · AuthService"]

    domain["<b>Domain</b> · jollibye.domain<br/>Section, Plot, Booking, WaitlistEntry, ActivityEntry<br/>Money in centavos, Catalog, Validator, FamilyBundle"]
    algo["<b>Algorithms</b> · jollibye.algorithms<br/>hand-written, generic over Comparator<br/>LinearSearch, BinarySearch, MergeSort, InsertionSort"]
    store["<b>Store port</b> · jollibye.store<br/>CemeteryState, the single in-memory source of truth<br/>DataStore interface: load and save"]

    persist["<b>Persistence</b> · jollibye.persistence<br/>TextFileDataStore implements DataStore<br/>Section, Plot, Booking, Waitlist, Activity codecs + SeedData"]
    files[("<b>data/ folder</b><br/>sections.txt · plots.txt · bookings.txt<br/>waitlist.txt · activity.txt")]

    root ==>|"builds and wires"| ui
    ui ==>|"one service call per user action"| feat
    feat ==> domain
    feat ==> algo
    feat ==>|"save after every change"| store
    store -.-|"implemented by"| persist
    persist <==>|"one record per line, fields split by |"| files

    classDef ui fill:#FDE3E6,stroke:#C7253E,color:#2B1A12
    classDef feat fill:#FFF1C2,stroke:#B07A00,color:#2B1A12
    classDef core fill:#E1EDF6,stroke:#1F5F8B,color:#2B1A12
    classDef store fill:#F1E6DA,stroke:#6B4A35,color:#2B1A12
    classDef boot fill:#2B1A12,stroke:#2B1A12,color:#FFF8EC
    class ui ui
    class feat feat
    class domain,algo core
    class store,persist,files store
    class root boot
```

## 2. Data structures inside `CemeteryState`

Each required data structure has one visible job.

```mermaid
flowchart LR
    subgraph CS["CemeteryState"]
        direction TB
        al["ArrayList master lists<br/>sections · plots · bookings · waitlistEntries"]
        ll["LinkedList&lt;Plot&gt; per row<br/>plots in physical order"]
        pq["Queue&lt;Booking&gt; pending approvals<br/>FIFO by createdAt"]
        wq["Queue&lt;WaitlistEntry&gt; per section<br/>FIFO by joinedAt"]
        st["Deque&lt;ActivityEntry&gt; as a stack<br/>push · pop · peek, newest on top"]
    end

    al -->|"rebuilt at load"| ll
    al -->|"Pending bookings at load"| pq
    al -->|"entries at load"| wq

    ll --> map["Kiosk plot map<br/>Family Meal Deal adjacent runs"]
    pq --> appr["Pending Approvals<br/>Approve Next / Cancel Next"]
    wq --> wl["Waitlists<br/>Offer Freed Plot"]
    st --> undo["Activity Log<br/>Undo Last Action"]
    al --> rec["Bookings and Plots tables"]

    rec --> ls["LinearSearch<br/>search by name or text"]
    rec --> bs["BinarySearch<br/>find by ID in an ID-sorted copy"]
    rec --> srt["MergeSort (recursive)<br/>InsertionSort"]
    bundle["FamilyBundle tree<br/>recursive totalPrice() and plotCount()"] --> map

    classDef ds fill:#F1E6DA,stroke:#6B4A35,color:#2B1A12
    classDef use fill:#FDE3E6,stroke:#C7253E,color:#2B1A12
    classDef algo fill:#E1EDF6,stroke:#1F5F8B,color:#2B1A12
    class al,ll,pq,wq,st ds
    class map,appr,wl,undo,rec use
    class ls,bs,srt,bundle algo
```

## 3. Startup, load, and save

Seed data is used only when a file is missing, bad lines are skipped and reported, and every save writes a temporary file and then moves it over the old one.

```mermaid
flowchart TB
    start(["java -jar jollibye.jar"]) --> launcher["Launcher.main"]
    launcher --> app["App.start"]
    app --> load["TextFileDataStore.load(state)"]
    load --> exists{"Data file exists?"}
    exists -- No --> seed["Use SeedData<br/>never overwrite existing files"]
    exists -- Yes --> parse["Read each line with its codec"]
    parse --> bad{"Malformed line or<br/>booking to a missing plot?"}
    bad -- Yes --> skip["Skip it and add to LoadReport"]
    bad -- No --> keep["Keep record"]
    seed --> reset
    skip --> reset
    keep --> reset["CemeteryState.reset"]
    reset --> derive["Rebuild derived structures<br/>row linked lists · pending queue · waitlist queues"]
    derive --> wire["Build services, Navigator, Notifier"]
    wire --> guards["Full screen, close request consumed,<br/>Ctrl+Shift+A trigger, 60 s IdleTimer"]
    guards --> attract(["Attract screen"])

    change["Any change in a service"] --> save["DataStore.save(state)"]
    save --> tmp["Write each file to name.tmp"]
    tmp --> mv["Atomic move over the old file<br/>data files first, activity.txt last"]
    mv --> ok{"Save succeeded?"}
    ok -- Yes --> done(["Change is durable"])
    ok -- No --> err["Change stays in memory<br/>error tells the user it was not saved"]

    classDef step fill:#FFF8EC,stroke:#6B4A35,color:#2B1A12
    classDef q fill:#FFF1C2,stroke:#B07A00,color:#2B1A12
    classDef bad fill:#FDE3E6,stroke:#C7253E,color:#2B1A12
    class launcher,app,load,seed,parse,keep,reset,derive,wire,guards,change,save,tmp,mv step
    class exists,bad,ok q
    class skip,err bad
```

## 4. Customer kiosk flow

The kiosk works like a fast-food ordering screen with a five-step stepper: Choose Neighborhood, Pick Plot, Build Combo, Guest Details, and Review.
After 60 seconds without input, any screen returns to the attract screen and ends a staff session.

```mermaid
flowchart TB
    attract(["Attract screen<br/>Dying to see you! Tap to start."]) -->|tap| home["Home<br/>four menu tiles"]

    home -->|"Browse Plots"| menu["Step 1 · Choose Neighborhood<br/>menu board of sections"]
    home -->|"Family Meal Deal"| fam["Family Meal Deal builder<br/>section + 2 to 6 plots"]
    home -->|"Join Waitlist"| wlform
    home -->|"About"| about["About and credits<br/>student-parody disclaimer"]
    about -->|Back| endA(["Back to Home"])

    menu --> sold{"Section has an<br/>Available plot?"}
    sold -- "No, Sold out" --> wlform["Waitlist form<br/>name + contact number"]
    sold -- Yes --> map["Step 2 · Pick Plot<br/>plot map drawn row by row"]
    map -->|"pick an Available plot"| combo["Step 3 · Build Combo<br/>headstone, epitaph, add-ons,<br/>live preview and running total"]
    combo --> details["Step 4 · Guest Details<br/>buyer, contact, occupant"]
    details --> valid{"Fields valid?"}
    valid -- No --> fix["Fields highlighted<br/>error banner names what to fix"]
    fix --> details
    valid -- Yes --> review["Step 5 · Review<br/>OrderConfirmScreen"]
    review -->|"Place Order"| place["BookingService.placeOrder"]
    place --> placed{"Saved?"}
    placed -- No --> perr["Error dialog<br/>order not placed or saved in memory only"]
    perr --> review
    placed -- Yes --> receipt["Receipt<br/>Order up! B-0042<br/>Please pay at the front counter."]

    fam --> runs["Pick a run of adjacent Available plots<br/>found by walking the row linked list"]
    runs --> famdetails["Build combo + guest details"]
    famdetails --> review2["Review family order<br/>recursive total and plot count"]
    review2 -->|"Place Order"| placefam["BookingService.placeFamilyDeal"]
    placefam --> receipt

    wlform --> wljoin["WaitlistService.join"]
    wljoin --> wlticket["Waitlist ticket<br/>W-0007 and place in line"]
    wlticket --> endW(["Back to Home"])

    receipt --> endR(["Done: back to Home<br/>or Browse More Plots: back to Step 1"])

    home -.->|"Staff Login link,<br/>5 logo clicks, or Ctrl+Shift+A"| login(["Staff Login<br/>see the staff flow"])
    idle(["60 s idle on any screen"]) -.-> attract

    classDef scr fill:#FDE3E6,stroke:#C7253E,color:#2B1A12
    classDef q fill:#FFF1C2,stroke:#B07A00,color:#2B1A12
    classDef svc fill:#E1EDF6,stroke:#1F5F8B,color:#2B1A12
    classDef bad fill:#FFF8EC,stroke:#C7253E,color:#2B1A12,stroke-dasharray:4 3
    class home,menu,fam,about,map,combo,details,review,receipt,runs,famdetails,review2,wlform,wlticket scr
    class sold,valid,placed q
    class place,placefam,wljoin svc
    class fix,perr bad
```

## 5. Staff back-office flow

Every staff route goes through `Navigator.openStaff`, which sends the user back to Staff Login when there is no `StaffSession`.
The first chart covers signing in, the side menu, and leaving.
The second shows what each menu item does, one lane per screen.

```mermaid
flowchart TB
    login(["Staff Login"]) --> cred{"AuthService.login<br/>SHA-256 hash matches?"}
    cred -- No --> lerr["Login Failed dialog"] --> login
    cred -- Yes --> dash["Dashboard<br/>revenue, occupancy, sales by section,<br/>popular add-ons, joke metrics"]
    dash -.->|"if the load had problems"| lrep["Startup Load Report dialog"]
    dash --> nav["Staff side menu"]

    nav --> tasks["Bookings · Plots · Pending Approvals<br/>Waitlists · Activity Log<br/>see the staff tasks chart"]
    nav --> lo["Logout"]
    nav --> ex["Exit System"]

    lo --> lconf{"Confirm logout?"}
    lconf -- Yes --> khome(["Kiosk Home<br/>session ended"])
    ex --> xconf{"Confirm exit?"}
    xconf -- Yes --> xsave["Save all files"]
    xsave --> xok{"Saved?"}
    xok -- Yes --> quit(["Platform.exit"])
    xok -- No --> xerr["Save Failed Before Exit<br/>app stays open"]

    idle(["60 s idle on any staff screen"]) -.-> attract(["Attract screen<br/>session ended"])

    classDef scr fill:#FDE3E6,stroke:#C7253E,color:#2B1A12
    classDef q fill:#FFF1C2,stroke:#B07A00,color:#2B1A12
    classDef svc fill:#E1EDF6,stroke:#1F5F8B,color:#2B1A12
    classDef bad fill:#FFF8EC,stroke:#C7253E,color:#2B1A12,stroke-dasharray:4 3
    class dash,nav,tasks,lo,ex scr
    class cred,lconf,xconf,xok q
    class xsave svc
    class lerr,lrep,xerr bad
```

```mermaid
flowchart LR
    subgraph AC["Activity Log"]
        direction LR
        ac1["Entries newest first"] --> ac2["Undo Last Action<br/>see the undo chart"]
    end
    subgraph WL["Waitlists"]
        direction LR
        wl1["Each section's queue<br/>in arrival order"] --> wl2["Offer Freed Plot<br/>poll the front guest"]
        wl2 --> wl3["StaffBookingForm prefilled<br/>with guest and plot"]
        wl3 --> wl4["New Pending booking"]
    end
    subgraph PA["Pending Approvals"]
        direction LR
        pa1["Queue in arrival order<br/>next booking highlighted"]
        pa1 -->|"Approve Next"| pa2["Booking → Approved<br/>payment confirmed at counter"]
        pa1 -->|"Cancel Next"| pa3["Booking → Cancelled<br/>plot → Available"]
    end
    subgraph PL["Plots"]
        direction LR
        pl1["Search and sort plots"] --> pl2["Edit status"]
        pl2 --> pl3{"Plot has an<br/>active booking?"}
        pl3 -- Yes --> pl4["Cannot set Available<br/>cancel the booking first"]
        pl3 -- No --> pl5["Status saved"]
    end
    subgraph BK["Bookings"]
        direction LR
        bk1["Search · LinearSearch<br/>Find by ID · BinarySearch<br/>Sort · MergeSort or InsertionSort"]
        bk1 --> bk2["Add · View · Update · Clear Fields<br/>StaffBookingForm"]
        bk2 --> bk3{"Cancel or Delete?<br/>confirm first"}
        bk3 -- Yes --> bk4["Plot → Available<br/>if the section waitlist has someone,<br/>staff offers it from Waitlists"]
    end

    classDef scr fill:#FDE3E6,stroke:#C7253E,color:#2B1A12
    classDef q fill:#FFF1C2,stroke:#B07A00,color:#2B1A12
    classDef svc fill:#E1EDF6,stroke:#1F5F8B,color:#2B1A12
    classDef bad fill:#FFF8EC,stroke:#C7253E,color:#2B1A12,stroke-dasharray:4 3
    class bk1,bk2,pl1,pl2,pa1,wl1,wl2,wl3,ac1,ac2 scr
    class bk3,pl3 q
    class bk4,pa2,pa3,wl4,pl5 svc
    class pl4 bad
```

## 6. Placing an order across the layers

This is the main use case traced through every layer, as the code does it today.

```mermaid
flowchart LR
    subgraph UIL["1 · UI"]
        direction TB
        u1["CustomizeOrderScreen<br/>fields checked with Validator"] --> u2["OrderConfirmScreen<br/>Place Order"]
    end
    subgraph SV["2 · BookingService.placeOrder"]
        direction TB
        s1["Plot must be Available"] --> s2["Catalog.calculateBookingTotal<br/>whole centavos, never typed"]
        s2 --> s3["new Booking B-NNNN<br/>status Pending"]
        s3 --> s4["plot.status = Reserved"]
        s4 --> s5["bookings.add<br/>pendingQueue.offer"]
        s5 --> s6["pushActivity ADD<br/>after-state snapshot"]
        s6 --> s7["store.save(state)"]
    end
    subgraph PS["3 · TextFileDataStore"]
        direction TB
        p1["Write each file to *.tmp"] --> p2["Atomic move over the old file<br/>activity.txt last"]
    end
    UIL ==> SV ==> PS
    PS ==>|"returns the Booking"| u9(["4 · ReceiptScreen<br/>Order up! B-0042"])
    SV -.->|"ValidationException or<br/>PersistenceException"| err["Error dialog on the Review step"]

    classDef ui fill:#FDE3E6,stroke:#C7253E,color:#2B1A12
    classDef feat fill:#FFF1C2,stroke:#B07A00,color:#2B1A12
    classDef store fill:#F1E6DA,stroke:#6B4A35,color:#2B1A12
    classDef bad fill:#FFF8EC,stroke:#C7253E,color:#2B1A12,stroke-dasharray:4 3
    class u1,u2,u9 ui
    class s1,s2,s3,s4,s5,s6,s7 feat
    class p1,p2 store
    class err bad
```

## 7. Booking and plot status lifecycle

Booking actions keep the plot status in step in the same operation.
Nothing leaves Cancelled or Occupied.
Staff Delete removes a booking in any status and frees its plot.

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Pending: Kiosk order or staff Add<br/>plot → Reserved
    Pending --> Approved: Approve Next<br/>plot stays Reserved
    Pending --> Cancelled: Cancel<br/>plot → Available
    Approved --> Occupied: Staff Update<br/>plot → Occupied
    Approved --> Cancelled: Cancel<br/>plot → Available
    Cancelled --> [*]
    Occupied --> [*]
```

## 8. Undo last action

Undo pops the newest activity entry only when the record still matches what that action saved, so a restored entry never overwrites newer data.

```mermaid
flowchart TB
    click(["Undo Last Action"]) --> peek["ActivityService.undoLast<br/>peek the top of the stack"]
    peek --> empty{"Stack empty?"}
    empty -- Yes --> none["Error: nothing to undo"]
    empty -- No --> match{"Record still matches<br/>the saved after-state?"}
    match -- No --> refused["Undo Refused<br/>record changed since then"]
    match -- Yes --> restore["Restore the before-state<br/>add back, revert, or remove the record"]
    restore --> plot["Reset plot status with the booking rule"]
    plot --> pop["Pop the entry off the stack"]
    pop --> rebuild["Rebuild derived structures"]
    rebuild --> save["Save all files"]
    save --> banner(["Success banner"])

    classDef step fill:#FFF8EC,stroke:#6B4A35,color:#2B1A12
    classDef q fill:#FFF1C2,stroke:#B07A00,color:#2B1A12
    classDef bad fill:#FDE3E6,stroke:#C7253E,color:#2B1A12
    class peek,restore,plot,pop,rebuild,save step
    class empty,match q
    class none,refused bad
```
