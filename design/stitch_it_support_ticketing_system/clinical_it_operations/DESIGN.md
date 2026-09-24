---
name: Clinical IT Operations
colors:
  surface: '#f8f9ff'
  surface-dim: '#cbdbf5'
  surface-bright: '#f8f9ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#eff4ff'
  surface-container: '#e5eeff'
  surface-container-high: '#dce9ff'
  surface-container-highest: '#d3e4fe'
  on-surface: '#0b1c30'
  on-surface-variant: '#444651'
  inverse-surface: '#213145'
  inverse-on-surface: '#eaf1ff'
  outline: '#757682'
  outline-variant: '#c5c5d3'
  surface-tint: '#4059aa'
  primary: '#00236f'
  on-primary: '#ffffff'
  primary-container: '#1e3a8a'
  on-primary-container: '#90a8ff'
  inverse-primary: '#b6c4ff'
  secondary: '#0051d5'
  on-secondary: '#ffffff'
  secondary-container: '#316bf3'
  on-secondary-container: '#fefcff'
  tertiary: '#00312c'
  on-tertiary: '#ffffff'
  tertiary-container: '#004942'
  on-tertiary-container: '#4ebdb0'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#dce1ff'
  primary-fixed-dim: '#b6c4ff'
  on-primary-fixed: '#00164e'
  on-primary-fixed-variant: '#264191'
  secondary-fixed: '#dbe1ff'
  secondary-fixed-dim: '#b4c5ff'
  on-secondary-fixed: '#00174b'
  on-secondary-fixed-variant: '#003ea8'
  tertiary-fixed: '#89f5e7'
  tertiary-fixed-dim: '#6bd8cb'
  on-tertiary-fixed: '#00201d'
  on-tertiary-fixed-variant: '#005049'
  background: '#f8f9ff'
  on-background: '#0b1c30'
  surface-variant: '#d3e4fe'
typography:
  headline-lg:
    fontFamily: Inter
    fontSize: 30px
    fontWeight: '700'
    lineHeight: 38px
    letterSpacing: -0.02em
  headline-lg-mobile:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '700'
    lineHeight: 32px
    letterSpacing: -0.015em
  headline-md:
    fontFamily: Inter
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
    letterSpacing: 0em
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
    letterSpacing: 0em
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
    letterSpacing: 0em
  body-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
    letterSpacing: 0.01em
  label-lg:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
    letterSpacing: 0.01em
  label-md:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
    letterSpacing: 0.02em
  label-sm:
    fontFamily: Inter
    fontSize: 11px
    fontWeight: '700'
    lineHeight: 14px
    letterSpacing: 0.04em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  gutter: 1rem
  gutter-compact: 0.75rem
  margin: 1rem
  margin-tablet: 1.5rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2rem
---

## Brand & Style

This design system establishes a high-reliability, clinical-grade interface engineered for enterprise hospital environments, triage technicians, and IT support personnel. Operating within high-stress clinical wards—such as the ICU, ER/UGD, and operating suites—demands zero ambiguity, rapid comprehension, and fail-safe interaction targets.

The visual direction combines **Corporate / Modern** precision with functional **Minimalism**:
- **Clarity & Urgency Balance:** High-contrast typographic hierarchy and distinct semantic alerting allow technicians to parse 4-hour SLA emergencies instantly while maintaining composure.
- **Trustworthy & Clinical:** Clean, clinical white and neutral slate surfaces replace decorative noise, delivering an aura of institutional dependability, sanitary calm, and precision execution.
- **Tactile Ergonomics:** Designed specifically for handheld Android devices operated single-handedly by staff in motion, using thumb-zone prioritization and haptic visual feedback.

## Colors

The palette is engineered for rapid visual triaging in varying hospital lighting conditions (direct fluorescent overheads to darkened triage bays).

### Core Brand & Surfaces
- **Primary Navy (`#1E3A8A`)**: Represents structural institutional authority; used for top app bars, primary action buttons, and dominant active states.
- **Secondary Blue (`#2563EB`)**: Interactive affordance color, used for links, focus indicators, secondary callouts, and icon highlights.
- **Canvas & Backgrounds**: Base background is pure Slate 50 (`#F8FAFC`), elevated surfaces use Pure White (`#FFFFFF`), with inset zones rendered in Slate 100 (`#F1F5F9`).
- **Neutral Typography**: Primary text uses Slate 900 (`#0F172A`) for strict WCAG AAA contrast, secondary text uses Slate 600 (`#475569`), and disabled/muted text uses Slate 400 (`#94A3B8`).

### Priority Semantic Status Scale (Strict SLAs)
- **Critical (4h SLA / SIMRS Down / ICU / UGD)**: Ruby Red (`#DC2626` base, `#EF4444` surface accent, `#FEF2F2` background tint). Reserved strictly for life-critical clinical downtime.
- **High (1 Day SLA)**: Vivid Amber/Orange (`#EA580C` base, `#F97316` surface accent, `#FFF7ED` background tint).
- **Medium (2 Days SLA)**: Professional Blue (`#2563EB` base, `#3B82F6` surface accent, `#EFF6FF` background tint).
- **Low (3 Days SLA)**: Emerald Green (`#16A34A` base, `#22C55E` surface accent, `#F0FDF4` background tint).

### Ticket Lifecycle States
- **Open**: Sky Blue (`#0284C7` text/icon, `#E0F2FE` tint)
- **Assigned**: Deep Indigo (`#4338CA` text/icon, `#EEF2FF` tint)
- **In Progress**: Warm Amber (`#D97706` text/icon, `#FEF3C7` tint)
- **Waiting User**: Hospital Purple (`#7E22CE` text/icon, `#F3E8FF` tint)
- **Resolved**: Clinical Teal (`#0F766E` text/icon, `#CCFBF1` tint)
- **Closed**: Neutral Slate (`#475569` text/icon, `#F1F5F9` tint)

## Typography

Inter provides geometric neutrality, open counters, and high x-height, guaranteeing exceptional legibility on Android OLED/LCD panels under harsh hospital lighting.

- **Monospaced Numerics**: Enable tabular lining figures (`cv01`, `tnum`) for countdown timers, ticket IDs (`#TK-8821`), and SLA deadlines to prevent jitter during real-time status shifts.
- **Hierarchy Rules**:
  - `headline-lg` / `headline-lg-mobile`: Screen titles and queue dashboards.
  - `headline-md` & `headline-sm`: Ticket card titles and section headers.
  - `label-md` & `label-sm`: SLA countdowns, metadata key pairs, and pill badges (rendered in uppercase or semi-bold title case).
  - `body-md`: Ticket descriptions, incident notes, and system logs.

## Layout & Spacing

The Android client employs a fluid 4-column layout on handheld mobile screens (switching to an 8-column layout on clinical enterprise tablets):
- **Base Grid Unit**: Strict 4px/8px base rhythm.
- **Horizontal Screen Padding**: `1rem` (16px) outer edge margins ensure ticket cards sit flush without clipping on edge-to-edge curved screen hardware.
- **Touch Targets**: All touch interactives adhere strictly to a minimum target bounding box of 48px × 48px, preventing misclicks when technicians are wearing surgical or examination gloves.
- **Bottom Navigation Clearance**: All scrollable lists include a minimum padding bottom of `5rem` (80px) to clear floating action buttons (FAB) and system gesture navigation bars.

## Elevation & Depth

Visual depth is achieved through crisp ambient shadows combined with structural low-contrast borders (`#E2E8F0`), maintaining separation without visual murkiness:

- **Level 0 (Flat Base)**: Canvas level (`#F8FAFC`). No elevation.
- **Level 1 (Ticket Cards, List Containers)**:
  - Surface: `#FFFFFF`
  - Border: 1px solid `#E2E8F0`
  - Shadow: `0 1px 3px 0 rgba(15, 23, 42, 0.06), 0 1px 2px -1px rgba(15, 23, 42, 0.04)`
- **Level 2 (Active/Critical Cards & Dropdowns)**:
  - Surface: `#FFFFFF`
  - Shadow: `0 4px 6px -1px rgba(15, 23, 42, 0.08), 0 2px 4px -2px rgba(15, 23, 42, 0.04)`
- **Level 3 (Modals, Bottom Sheets, Floating Action Buttons)**:
  - Surface: `#FFFFFF`
  - Shadow: `0 10px 15px -3px rgba(15, 23, 42, 0.1), 0 4px 6px -4px rgba(15, 23, 42, 0.05)`
  - Backdrop: `#0F172A` at 40% opacity.

**Critical Incident Elevation**: Cards flagged with `Critical` priority substitute the neutral border with a prominent 3px left border accent in `#DC2626` paired with a faint ambient glow shadow: `0 4px 12px rgba(220, 38, 38, 0.12)`.

## Shapes

The design system standardizes on a calibrated `Rounded` profile (Level 2) with explicit exceptions for cards and status tags:

- **Cards & Surface Modules**: Strictly set to `16px` (`rounded-xl` / 1rem) to create an inviting, human-centered feel while preventing clipping of dense diagnostic content.
- **Pills & Status Badges**: Fully circular / pill-shaped (`9999px`) to immediately distinguish semantic metadata from actionable cards or inputs.
- **Buttons**: `10px` radius for primary and secondary tap targets, providing a stable, geometric surface.
- **Inputs & Text Areas**: `10px` radius with a structural 1.5px border.

## Components

### 1. Ticket Cards
- **Container**: `16px` border-radius, pure white background, 1px border `#E2E8F0`. Level 1 shadow.
- **Layout**:
  - Header Row: Ticket ID (`#TK-1042`) in `label-sm` Slate 500, side-by-side with SLA countdown timer pill.
  - Body: Department location (e.g., "[ICU Bed 04] Patient Monitor Network Offline") in `headline-sm` Slate 900.
  - Priority Indicator: Left structural edge border (3px solid) colored by priority scale (Ruby Red for Critical, Amber for High, etc.).
  - Footer Row: Assignee avatar (28px circle), assigned tech name in `body-sm`, lifecycle badge floated to right.

### 2. Status & Priority Badges (Pills)
- **Shape**: Pill-shaped (`border-radius: 9999px`).
- **Padding**: Vertical 4px, Horizontal 10px.
- **Styling**: Light background tint with high-contrast text.
  - *Critical*: `#FEF2F2` background, `#DC2626` text, with an optional pulsing dot icon for active countdown.
  - *In Progress*: `#FEF3C7` background, `#B45309` text.
  - *Resolved*: `#CCFBF1` background, `#0F766E` text.

### 3. Buttons
- **Primary**: Background `#1E3A8A` (Deep Indigo), text `#FFFFFF`, height 48px, radius 10px, typography `label-lg`. Active state shifts to `#172554`.
- **Secondary / Outlined**: Background `#FFFFFF`, border 1.5px solid `#CBD5E1`, text `#1E3A8A`.
- **Emergency Action**: Background `#DC2626`, text `#FFFFFF`, used strictly for "Escalate to Code Blue IT" or "Reassign to On-Call Physician Tech".

### 4. SLA Countdown Indicators
- **Normal (> 2h remaining)**: Neutral slate background, clock icon, monospaced digits.
- **Imminent Breach (< 1h)**: `#FFF7ED` background, `#C2410C` text, warning triangle icon.
- **Breached**: `#FEF2F2` background, `#991B1B` bold text.

### 5. Input Fields & Search Bars
- **Height**: 48px for one-line inputs.
- **Styling**: `#F8FAFC` fill, border 1px solid `#CBD5E1`, border-radius 10px.
- **Focus**: Pure white fill, border 2px solid `#2563EB`, subtle focus ring shadow (`0 0 0 3px rgba(37, 99, 235, 0.15)`).

### 6. Hospital Department Selector Chips
- Filter chips with `border-radius: 9999px`, padding 6px 14px. Unselected: `#F1F5F9` background with `#475569` text. Selected: `#1E3A8A` background with `#FFFFFF` text.