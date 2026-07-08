

# SalonOS Design System v2.0

## Philosophy

SalonOS is built on **Material Design 3 (M3)** using **Jetpack Compose**, with a premium salon aesthetic that prioritizes elegance, warmth, clarity, and usability.

The design should feel:

* Premium
* Minimal
* Modern
* Warm
* Professional
* Timeless

Avoid decorative UI that distracts from workflow. Every element should improve usability.

---

# Typography

## Primary Typeface

**Inter**

Inter is used throughout the entire application.

Reasons:

* Excellent readability
* Native feel on Android
* Perfect for dashboards
* Great numeric alignment
* Excellent multilingual support
* Modern without being trendy

---

## Font Weights

| Weight | Usage             |
| ------ | ----------------- |
| 400    | Body              |
| 500    | Labels            |
| 600    | Section Titles    |
| 700    | Important Numbers |

---

## Type Scale (Material 3)

| Role            | Size |
| --------------- | ---- |
| Display Large   | 57sp |
| Display Medium  | 45sp |
| Display Small   | 36sp |
| Headline Large  | 32sp |
| Headline Medium | 28sp |
| Headline Small  | 24sp |
| Title Large     | 22sp |
| Title Medium    | 16sp |
| Title Small     | 14sp |
| Body Large      | 16sp |
| Body Medium     | 14sp |
| Body Small      | 12sp |
| Label Large     | 14sp |
| Label Medium    | 12sp |
| Label Small     | 11sp |

---

# Color System

## Primary

```
#351E1D
```

Used for:

* Primary Buttons
* Active Navigation
* FAB
* Primary Actions

---

## On Primary

```
#FDF6F0
```

---

## Secondary

```
#AD635A
```

Used for:

* Secondary Buttons
* Links
* Selected Chips
* Badges

---

## Tertiary

```
#D7BAB4
```

Used **ONLY** as:

* Soft backgrounds
* Selected filters
* Info containers

Never use as body text.

---

## Surface

```
#FDF6F0
```

Main application background.

---

## Surface Variant

```
#ECE6DF
```

Cards

Forms

Sections

---

## Surface Dim

```
#F7F7F5
```

Hover

Pressed

Disabled backgrounds

---

## On Surface

```
#351E1D
```

Primary Text

---

## On Surface Variant

```
#3E3E3E
```

Secondary Text

---

## Success

```
#2E7D32
```

---

## Warning

```
#ED6C02
```

---

## Error

Material 3 Default Error

---

## Info

```
#0288D1
```

---

# Dark Theme

Background

```
#1E1210
```

Surface

```
#2A1B18
```

Card

```
#342321
```

Primary

```
#D7BAB4
```

Text

```
#F7F7F5
```

Secondary Text

```
#D7CFCB
```

---

# Spacing System

Base unit

```
4dp
```

Available spacing

```
4
8
12
16
20
24
32
40
48
64
80
96
```

Default screen padding

```
16dp
```

Large tablet padding

```
24dp
```

---

# Corner Radius

| Component     | Radius   |
| ------------- | -------- |
| Hero Cards    | 24dp     |
| Bottom Sheets | 24dp     |
| Cards         | 20dp     |
| Dialogs       | 20dp     |
| Text Fields   | 16dp     |
| Buttons       | 12dp     |
| Chips         | 12dp     |
| Badges        | 8dp      |
| Avatars       | Circular |

---

# Elevation

Use Material 3 Tonal Elevation only.

Avoid heavy shadows.

| Level | Usage        |
| ----- | ------------ |
| 0     | Background   |
| 1     | Cards        |
| 2     | Dialogs      |
| 3     | FAB          |
| 4     | Bottom Sheet |

---

# Iconography

Material Symbols Rounded

Sizes

```
16
20
24
32
40
```

Stroke

Default Material weight.

---

# Buttons

## Filled

Primary CTA

Height

```
48dp
```

Radius

```
12dp
```

---

## Tonal

Secondary actions

---

## Outlined

Low emphasis

---

## Text

Navigation

Inline actions

---

# Text Fields

Height

```
56dp
```

Radius

```
16dp
```

Filled style

Supporting text below field

Leading icons preferred over trailing icons.

---

# Cards

Four standard card types.

## Analytics Card

Revenue

Sales

Appointments

---

## Customer Card

Profile

History

Balance

---

## Appointment Card

Time

Service

Stylist

Status

---

## Product Card

Inventory

Stock

Pricing

---

# Navigation

## Mobile

Bottom Navigation

```
Dashboard
Calendar
POS
Customers
Settings
```

---

## Tablet

Navigation Rail

---

## Desktop

Permanent Navigation Drawer

---

# Dashboard

Large KPI cards

Quick Actions

Today's Appointments

Revenue Chart

Recent Activity

The most important metric should be emphasized using **size and weight**, not decorative highlight effects.

---

# Forms

Use one-column layouts on phones.

Two-column layouts on tablets.

Validate fields in real time where appropriate.

Show errors below the relevant field.

---

# Tables

Desktop only.

Compact rows.

Sticky headers.

Sorting.

Filtering.

Pagination.

---

# Dialogs

Maximum width

```
560dp
```

Primary action on the right.

Destructive actions colored using Error.

---

# Bottom Sheets

Use for

* Service selection
* Payment methods
* Customer selection
* Filters

Use full-height sheets only when necessary.

---

# Motion

Animation duration

| Action       | Duration |
| ------------ | -------- |
| Button       | 120ms    |
| Card         | 180ms    |
| Navigation   | 300ms    |
| Dialog       | 220ms    |
| Bottom Sheet | 300ms    |
| FAB          | 200ms    |

Use easing from Material Motion.

Avoid unnecessary animations.

---

# Accessibility

* Minimum touch target: **48×48dp**
* WCAG AA minimum; aim for AAA where practical
* Dynamic font scaling
* Screen reader support
* High contrast mode compatibility
* Visible focus indicators
* Avoid conveying information by color alone

---

# Responsive Design

### Phone

Single-column layouts.

### Foldables

Adaptive panes.

### Tablet

Master-detail layouts.

### Desktop

Multi-pane workspace.

Resizable windows.

---

# Component Principles

Every component should be:

* Consistent
* Predictable
* Touch-friendly
* Keyboard accessible
* Responsive
* Theme aware
* Reusable

---

# Design Principles

1. Simplicity over decoration.
2. Consistency over creativity.
3. Content over chrome.
4. Warmth through color, not ornament.
5. Motion should communicate state, not entertain.
6. Use whitespace generously to improve focus.
7. Maintain a premium salon identity while staying unmistakably Material 3.

---

