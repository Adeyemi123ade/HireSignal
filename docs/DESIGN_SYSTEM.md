# HireSignal Design System

## 1. Brand Identity
HireSignal is a "High-Trust Technical Professionalism" platform. The design language is engineering-focused, minimal, and premium. It uses deep backgrounds to reduce visual noise and electric accent colors to guide the user toward critical verification actions.

## 2. Color Palette

### Base Colors
- **Background**: `#0c1324` (Deep Navy - The base canvas)
- **Surface**: `#0F172A` (Slate - Card and widget backgrounds)
- **Foreground**: `#dce1fb` (Light Blue/Grey - Primary text)
- **Muted**: `#191f31` (Darker Slate - Secondary surfaces)
- **Border**: `#1E293B` (Sharp structural borders)

### Primary & Accents
- **Primary**: `#6366f1` (Indigo - Primary CTAs and "Skill Passport" identity)
- **Primary Dim**: `#c0c1ff` (Light Indigo - Highlights and containers)
- **Secondary**: `#38bdf8` (Sky Blue - Technical data and AI Assistant)
- **Secondary Dim**: `#7bd0ff` (Light Sky Blue - Data visualizations)
- **Tertiary**: `#10b981` (Emerald - Success states and verification signals)
- **Tertiary Dim**: `#4edea3` (Mint - Verification glows)

### Functional Colors
- **Success**: `#10B981`
- **Warning**: `#F59E0B`
- **Error**: `#EF4444`
- **Info**: `#3B82F6`

## 3. Typography

- **Headlines**: **Geist** (Technical, condensed geometry. Signals "Engineered Quality")
- **Body**: **Inter** (Maximum legibility for reports and long-form content)
- **Data/Mono**: **JetBrains Mono** (Signals "Raw Data" and "Integrity")

### Scale
- **Display LG**: 48px / Bold / -0.02em tracking
- **Headline MD**: 24px / Semi-Bold
- **Title SM**: 18px / Semi-Bold
- **Body Base**: 16px / Regular
- **Body SM**: 14px / Regular
- **Label Caps**: 12px / Bold / 0.05em tracking

## 4. Spacing & Grid
- **Unit**: 4px
- **Gutter**: 24px
- **Margin (Desktop)**: 40px
- **Margin (Mobile)**: 16px
- **Sidebar Width**: 280px

## 5. Shape & Elevation
- **Radius**:
  - `sm`: 2px (0.125rem)
  - `default`: 4px (0.25rem)
  - `md`: 6px (0.375rem)
  - `lg`: 8px (0.5rem)
  - `xl`: 12px (0.75rem) - Used for the "Skill Passport"
- **Elevation**: Tonal layering instead of shadows.
  - Level 0: `#020617` (Background)
  - Level 1: `#0F172A` (Cards) with 1px border
  - Level 2: `#1E293B` (Popovers/Modals)

## 6. Component Language
- **Buttons**:
  - Primary: Solid Indigo, high contrast.
  - Secondary: Ghost style, transparent with Indigo border.
  - Verification: Glow/Pulse effects for critical actions.
- **Cards**: Widgetized appearance, 1px solid border, icons in top-left.
- **AI Assistant**: Persistent floating orb, glassmorphism blur (`backdrop-filter: blur(12px)`).
