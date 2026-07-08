---
name: Precision POS
colors:
  surface: '#f7f9fc'
  surface-dim: '#d8dadd'
  surface-bright: '#f7f9fc'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f2f4f7'
  surface-container: '#eceef1'
  surface-container-high: '#e6e8eb'
  surface-container-highest: '#e0e3e6'
  on-surface: '#191c1e'
  on-surface-variant: '#424654'
  inverse-surface: '#2d3133'
  inverse-on-surface: '#eff1f4'
  outline: '#737785'
  outline-variant: '#c3c6d6'
  surface-tint: '#0257ce'
  primary: '#0054ca'
  on-primary: '#ffffff'
  primary-container: '#316ee6'
  on-primary-container: '#fefcff'
  inverse-primary: '#b1c5ff'
  secondary: '#5b5e68'
  on-secondary: '#ffffff'
  secondary-container: '#dcdfea'
  on-secondary-container: '#5f636c'
  tertiary: '#795600'
  on-tertiary: '#ffffff'
  tertiary-container: '#986d00'
  on-tertiary-container: '#fffbff'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#dae2ff'
  primary-fixed-dim: '#b1c5ff'
  on-primary-fixed: '#001946'
  on-primary-fixed-variant: '#00419e'
  secondary-fixed: '#dfe2ed'
  secondary-fixed-dim: '#c3c6d1'
  on-secondary-fixed: '#181c23'
  on-secondary-fixed-variant: '#434750'
  tertiary-fixed: '#ffdea8'
  tertiary-fixed-dim: '#ffba20'
  on-tertiary-fixed: '#271900'
  on-tertiary-fixed-variant: '#5e4200'
  background: '#f7f9fc'
  on-background: '#191c1e'
  surface-variant: '#e0e3e6'
typography:
  display-lg:
    fontFamily: Inter
    fontSize: 44px
    fontWeight: '700'
    lineHeight: 52px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '600'
    lineHeight: 36px
  headline-sm:
    fontFamily: Inter
    fontSize: 22px
    fontWeight: '600'
    lineHeight: 28px
  title-lg:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-md:
    fontFamily: JetBrains Mono
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
    letterSpacing: 0.05em
  label-sm:
    fontFamily: JetBrains Mono
    fontSize: 11px
    fontWeight: '500'
    lineHeight: 14px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  unit: 8px
  container-padding: 24px
  gutter: 16px
  touch-target-min: 48px
  stack-gap: 12px
---

## Brand & Style
The design system is engineered for high-frequency retail and hospitality environments, prioritizing speed of recognition and ergonomic touch interaction. The brand personality is **reliable, professional, and utilitarian**, functioning as a high-performance tool rather than a lifestyle app.

The style adheres to **Modern Minimalism** with a **POS Terminal Aesthetic**. It utilizes a clean "white-label" approach where the interface recedes to highlight transaction data and status indicators. Key characteristics include high-contrast information density, generous touch targets for rapid-fire input, and a strict adherence to a logic-driven layout that reduces cognitive load for operators under pressure.

## Colors
The palette is centered around a high-visibility **Primary Blue (#467FF7)**, used for primary actions and critical path navigation. 

- **Primary**: Used for "Print", "Charge", and "Confirm" actions.
- **Secondary/Neutral**: A deep charcoal for primary text and off-white grays for background surfaces to prevent screen glare.
- **Tertiary**: An amber accent reserved specifically for "Warning" or "Pending" states, such as low paper alerts.
- **Functional**: High-saturation greens and reds are used for transaction success or hardware errors, ensuring clear communication in peripheral vision.

## Typography
The system uses **Inter** for all UI elements to ensure maximum legibility at various viewing angles common in POS hardware setups. 

**JetBrains Mono** is introduced as a secondary functional font for receipt previews, transaction IDs, and technical data, mimicking the monospaced output of thermal printers. This provides a clear visual distinction between "System UI" and "Printed Data." Scale is intentionally larger than standard mobile apps to accommodate rapid reading at arm's length.

## Layout & Spacing
This design system follows a **Fixed-Fluid Hybrid** model optimized for Android handheld POS terminals. 

- **Grid**: A 4-column grid for portrait mobile views. 
- **Margins**: Consistent 24px outer margins to ensure content is not obscured by physical device bezels or protective cases.
- **Touch Targets**: All interactive elements maintain a minimum 48x48dp footprint, with primary action buttons often spanning 56dp to 64dp in height for industrial ease of use.
- **Rhythm**: Uses an 8px base unit. Spacing between cards and list items is strictly controlled at 12px or 16px to maintain high information density without sacrificing clarity.

## Elevation & Depth
In accordance with Material 3, the system uses **Tonal Elevation** rather than heavy shadows. 

- **Level 0**: Background surface (#F2F4F7).
- **Level 1**: Primary Cards and Input fields (#FFFFFF) with a subtle 1px border (#E2E8F0).
- **Level 2**: Modals and floating action buttons, using a soft, diffused 15% opacity shadow with a 12px blur, tinted with the primary blue to signify interactivity.
- **Interaction**: On-press states use a 4% black overlay (Scrim) to provide tactile feedback on the digital surface.

## Shapes
The design system utilizes **Rounded** geometry to soften the industrial feel of the application and align with modern hardware aesthetics. 

Standard components use a 12px (0.5rem) radius. Large containers, such as receipt previews and main action cards, use **24px or 28px** corner radii as specified, creating a friendly yet professional silhouette that feels native to modern Android environments.

## Components

### Buttons
- **Primary (Filled)**: #467FF7 background with white text. Used for "Print" and "Pay".
- **Secondary (Outlined)**: 1px border (#D0D5DD). Used for "Cancel" or "Settings".
- **Large Targets**: Main action buttons should be 56dp tall with 18px semibold text.

### Cards
- Container for all transaction data. 24dp corner radius, white background, and a subtle light-gray stroke. Use internal padding of 20px.

### Inputs
- **Filled Style**: Light gray background (#F9FAFB) with a bottom-only 2px focus border in primary blue. This helps differentiate input areas from static data cards.

### Status Indicators
- **Printer Status**: A persistent chip in the header. Green "Online", Amber "Low Paper", Red "Offline".
- **Transaction Badges**: Small, high-contrast pills used in list views to indicate payment status.

### List Items
- 72dp height for history items, allowing for 2 lines of text and a right-aligned price or status indicator. Separated by 1px dividers.