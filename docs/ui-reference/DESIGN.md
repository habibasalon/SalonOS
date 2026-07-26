---
name: Habiba Salon OS
colors:
  surface: '#fff7fa'
  surface-dim: '#e0d8dc'
  surface-bright: '#fff7fa'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#faf1f5'
  surface-container: '#f4ecef'
  surface-container-high: '#efe6ea'
  surface-container-highest: '#e9e0e4'
  on-surface: '#1e1a1d'
  on-surface-variant: '#4e4447'
  inverse-surface: '#332f32'
  inverse-on-surface: '#f7eef2'
  outline: '#807478'
  outline-variant: '#d2c3c7'
  surface-tint: '#745662'
  primary: '#321b25'
  on-primary: '#ffffff'
  primary-container: '#4a303b'
  on-primary-container: '#bb97a5'
  inverse-primary: '#e2bcca'
  secondary: '#874d5c'
  on-secondary: '#ffffff'
  secondary-container: '#ffb5c6'
  on-secondary-container: '#7b4352'
  tertiary: '#3b1523'
  on-tertiary: '#ffffff'
  tertiary-container: '#552a39'
  on-tertiary-container: '#cb91a2'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#ffd8e6'
  primary-fixed-dim: '#e2bcca'
  on-primary-fixed: '#2b151f'
  on-primary-fixed-variant: '#5b3f4a'
  secondary-fixed: '#ffd9e0'
  secondary-fixed-dim: '#fcb3c3'
  on-secondary-fixed: '#370c1a'
  on-secondary-fixed-variant: '#6b3645'
  tertiary-fixed: '#ffd9e2'
  tertiary-fixed-dim: '#f4b6c7'
  on-tertiary-fixed: '#330f1d'
  on-tertiary-fixed-variant: '#663948'
  background: '#fff7fa'
  on-background: '#1e1a1d'
  surface-variant: '#e9e0e4'
typography:
  display-lg:
    fontFamily: Roboto
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: Roboto
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
  headline-sm:
    fontFamily: Roboto
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
  title-lg:
    fontFamily: Roboto
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
  body-lg:
    fontFamily: Roboto
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Roboto
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-lg:
    fontFamily: Roboto
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: Roboto
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
    letterSpacing: 0.5px
  headline-md-mobile:
    fontFamily: Roboto
    fontSize: 22px
    fontWeight: '600'
    lineHeight: 28px
rounded:
  sm: 0.125rem
  DEFAULT: 0.25rem
  md: 0.375rem
  lg: 0.5rem
  xl: 0.75rem
  full: 9999px
spacing:
  base: 8px
  xs: 4px
  sm: 8px
  md: 16px
  lg: 24px
  xl: 32px
  margin-mobile: 16px
  margin-tablet: 24px
  touch-target-min: 48dp
---

## Brand & Style
The design system is engineered for high-efficiency internal salon operations. The brand personality is professional, dependable, and utilitarian, prioritizing data density and clarity over aesthetic flair. 

The style adheres to **Modern Corporate** principles with a heavy emphasis on Material 3 logic. It avoids the typical "beauty" industry tropes—such as high-fashion imagery or script fonts—in favor of a structured, tool-like interface that minimizes cognitive load for salon staff during high-traffic hours. The emotional response should be one of calm control and operational precision.

## Colors
The palette uses high-contrast, sophisticated earth and berry tones to distinguish operational zones. 
- **Primary (Deep Cocoa Plum):** Used for key actions, active navigation states, and primary branding.
- **Secondary (Dusty Rose):** Reserved for accents and subtle highlights.
- **Surface Strategy:** The UI utilizes `Warm Porcelain` for main cards and surfaces to reduce eye strain, while `Blush Mist` provides subtle depth for background containers.
- **Semantic Colors:** Strict adherence to Green (Paid), Amber (Pending), and Red (Low stock/Error) ensures staff can scan lists and dashboards instantly for blockers.

## Typography
The system utilizes **Roboto** to maintain a native Android feel that is clean and highly legible. 
- **Hierarchy:** Use `Headline MD` for screen titles and `Title LG` for card headers. 
- **Data Clarity:** `Body MD` is the workhorse for client details and invoice line items.
- **Labels:** All-caps should be avoided except for very small `Label MD` tags (e.g., "PAID", "PENDING") to ensure maximum readability for staff moving quickly.
- **Weights:** Use Medium (500) for interactive labels and Bold (700) sparingly for critical financial totals.

## Layout & Spacing
This design system follows an **8dp grid system**. All dimensions, padding, and margins must be multiples of 8 (with 4dp used only for tight icon-to-text relationships).

- **Touch Targets:** A strict minimum of 48dp height/width for all interactive elements (buttons, list items, checkboxes) to accommodate fast-paced salon environments.
- **Grid:** Use a fluid column system (4 columns on mobile, 8-12 on tablet/admin dashboards).
- **Margins:** Standard 16dp horizontal margins for mobile views.
- **Reflow:** In Admin views, use a split-pane layout on tablets (e.g., List on left, Client Details/Invoice on right).

## Elevation & Depth
In alignment with Material 3, depth is communicated through **Tonal Layers** rather than heavy shadows.

- **Level 0 (Background):** `Blush Mist` (#F8ECEE).
- **Level 1 (Cards/Surface):** `Warm Porcelain` (#FAF7F3).
- **Level 2 (Interactive/Floating):** Use a subtle 1dp border in `Muted Mauve` at 20% opacity or a very soft, diffused shadow (Blur 4dp, Y 2dp, 10% opacity of Deep Charcoal).
- **Overlays:** Bottom Sheets and Dialogs use a scrim of `Deep Charcoal` at 40% opacity to focus the user on the task at hand.

## Shapes
The design system uses **Soft (0.25rem/4px)** corners for a precise, professional look. 
- **Buttons & Inputs:** 8px (rounded-lg) to provide enough softness to be modern but enough structure to look like an enterprise tool.
- **Cards:** 12px (rounded-xl) to clearly containerize different data groups (e.g., individual appointments).
- **Chips:** Fully pill-shaped (16px+) for status indicators to distinguish them from actionable buttons.

## Components
- **Buttons:** Primary buttons use `Deep Cocoa Plum` with white text. Outlined buttons use `Muted Mauve` borders for secondary actions. Minimum height 48dp.
- **Input Fields:** Filled style with a 1px bottom stroke in `Muted Mauve`. Active state uses `Deep Cocoa Plum` stroke (2px).
- **Bottom Sheets:** Use for all quick selections (Stylist selection, Service type). Includes a 4dp thick grab handle at the top center.
- **Chips/Badges:** Use semantic colors for operational states. "Paid" status uses a Green background at 15% opacity with dark green text.
- **Lists:** Each list item must be at least 56dp high. Use `Muted Mauve` for 1dp dividers.
- **Cards:** Use for Dashboard summaries. Title at top-left, semantic "Trend" indicator (Up/Down arrow) at top-right.
- **Navigation:** 
    - **Reception:** Bottom Navigation with labels. Icons: Receipt (Billing), FileText (Invoices), Users (Clients), Grid (More).
    - **Admin:** Navigation Rail (Tablet) or Drawer (Mobile) to separate management functions from daily operations.