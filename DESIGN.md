# PuntoVenta POS - Design System

## Brand Vision
A futuristic, cyberpunk-inspired Point of Sale system. Dark solid backgrounds with NEON CRYSTAL BORDERS on every element — buttons, cards, panels, nav bars. The glass effect is ONLY on the edges: each element has a thin neon border (1-2px) with crystal sparkle and glow, while the interior remains dark/solid. Think a dark terminal screen with neon-lit glass edges framing each component. No full-element glass fill — borders only.

## Design Tokens

### Colors
- **Background**: `#0A0A0F` (very dark blue-black)
- **Surface**: `#14141F` (dark surface)
- **Surface Elevated**: `#1E1E2E` (elevated cards)
- **Primary**: `#00F0FF` (cyan neon)
- **Primary Variant**: `#00B4D8` (darker cyan)
- **Secondary**: `#B537F2` (purple neon)
- **Accent**: `#FF6B6B` (warm coral for alerts)
- **Success**: `#00E676` (green neon)
- **Warning**: `#FFD700` (gold amber)
- **Text Primary**: `#FFFFFF`
- **Text Secondary**: `#A0A0B8`
- **Text Muted**: `#6B6B80`
- **Glass**: `rgba(255, 255, 255, 0.05)`
- **Glass Border**: `rgba(255, 255, 255, 0.1)`

### Typography
- **Display/Logo**: `Space Grotesk` - Bold, futuristic
- **Headings**: `Inter` - Clean, readable
- **Body**: `Inter` - Standard readability
- **Numbers/Prices**: `JetBrains Mono` - Monospace for alignment
- **Small/Badges**: `DM Sans` - Compact

### Effects
- **BORDER GLOW ONLY (CRITICAL)**: The glass effect is STRICTLY limited to borders. Elements have a solid dark interior (`#0A0A0F` or `#14141F`). Only the border (1-2px) has the crystal neon effect with glow. NEVER apply frosted glass to the full background of any element.
- **Neon Crystal Borders**: Every button, card, and container gets a 1-2px border with the element's assigned neon color. The border has a subtle glow/sparkle effect.
- **Border Glow**: `box-shadow` on the border only, using the neon accent color at 30-50% opacity. The glow should extend OUTWARD from the edge, not inward.
- **Category colors for borders**: Comida = orange-coral (`#FF6B35`), Bebidas = cyan (`#00F0FF`), Postres = purple (`#B537F2`), Extras = green (`#00E676`). Default = cyan (`#00F0FF`).
- **No full-element glass**: NO backdrop blur, NO semi-transparent fill, NO frosted background on the element body. Solid dark backgrounds only. Glass effect = edges/borders only.
- **Button Press**: Scale down 0.95 with border glow intensifying
- **Neon Text**: Text shadow with primary color

### Spacing (4px base)
- xs: 4px
- sm: 8px
- md: 16px
- lg: 24px
- xl: 32px
- 2xl: 48px

### Border Radius
- sm: 8px
- md: 12px
- lg: 16px
- xl: 24px
- full: 9999px

## Animation Principles
- **Micro-interactions**: All touchable elements have 200ms ease-out feedback
- **Page Transitions**: Slide-left/right with 300ms cubic-bezier
- **Glow animations**: Breathing effect on primary elements (2s cycle)
- **Loading**: Animated shimmer with neon gradient
- **Floating particles**: Subtle background animations
- **Button press**: Haptic-like visual feedback (shrink + glow)
- **Card entrance**: Fade-in + slide-up staggered

## UI Components

### Main Menu Button (Neon Border Only)
- Full-width or large grid buttons with solid dark background (`#14141F`)
- NEON CRYSTAL BORDER ONLY around the button edge (1-2px thick)
- Border color matches category: orange-coral (Comida), cyan (Bebidas), purple (Postres), green (Extras)
- Border has outer glow using the category's neon color at 30% opacity
- Icon + text stacked inside, solid background
- On press: border glow intensifies

### Product Card (Neon Border Grid)
- Square/tall aspect ratio, solid dark background (`#14141F`)
- NEON CYAN BORDER ONLY (1px) around the card edge
- Subtle outer glow on the border
- Product image area at top, solid background
- Price in monospace at bottom in neon cyan text
- Quick-add by tap pattern
- Animated selection counter badge

### Subproduct Selector
- Horizontal scrollable chips
- Selected chip has glow border
- Each option with +/- price modifier

### Cart Sidebar
- Slides in from right, solid dark background (`#0A0A0F`)
- Neon cyan border ONLY on the left edge (1px)
- Item cards inside have solid dark bg with neon cyan border only
- Quantity +/- buttons: solid dark bg with neon cyan border only
- Real-time total at bottom in glass-bordered panel

### Configuration Panel
- Solid dark background, no glass fill
- Config items in solid dark cards with neon cyan border only
- Each config row has a neon cyan icon and chevron
- Tab-based layout with neon underline for active tab

## Screen Flows
1. Main Menu → Category Selection → Product Grid
2. Product Grid → Tap → Add to Cart (with counter animation)
3. Product Grid → Long Press → Subproduct Configuration
4. Cart → Checkout → Payment Summary
5. Settings → Menu Config → Product Config → Subproduct Config
6. Dashboard → Sales Reports → Inventory → Expenses
