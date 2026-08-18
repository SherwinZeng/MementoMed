# Memento Med Admin Web Design QA

## Source and implementation

- Reported department table: `/Users/zengxiangrui/Desktop/截屏2026-08-18 18.59.18.png`
- Reported medical-term table: `/Users/zengxiangrui/Desktop/截屏2026-08-18 18.59.25.png`
- Reported canonical detail: `/Users/zengxiangrui/Desktop/截屏2026-08-18 19.01.45.png`
- Reported context detail: `/Users/zengxiangrui/Desktop/截屏2026-08-18 19.01.51.png`
- Final compact implementation: `/Users/zengxiangrui/DistributedProject/MementoMed/apps/admin-web/design-qa-implementation.png`
- Table comparison: `/Users/zengxiangrui/DistributedProject/MementoMed/apps/admin-web/design-qa-comparison.png`
- Drawer comparison: `/Users/zengxiangrui/DistributedProject/MementoMed/apps/admin-web/design-qa-drawer-comparison.png`
- Sidebar scroll state: `/Users/zengxiangrui/DistributedProject/MementoMed/apps/admin-web/design-qa-sidebar-scroll.png`
- Login state: `/Users/zengxiangrui/DistributedProject/MementoMed/apps/admin-web/design-qa-login.png`

## Capture conditions

- Verification viewport: 1280 × 720 CSS pixels at pixel density 1.
- Tested states: login, dashboard, medical-term table, department table, canonical detail, department context detail, and fully expanded sidebar navigation.
- The source screenshots document the reported defects at their native sizes. Focused comparison crops preserve aspect ratio; they are used as behavioral and typographic evidence rather than false pixel-perfect targets.
- Deterministic local catalogue data was used only during visual capture. The temporary preview adapter and query-string session bypass were removed before final verification.

## Measurements

- Medical-term table: all eight visible rows fill the available table body; compact row heights are 50–51 px.
- Department table: all eight visible rows fill the available table body; compact row heights are 51–52 px.
- Sidebar with all groups expanded: client height 568 px, scroll height 708 px, `overflow-y: auto`; lower navigation remains reachable.
- Compact canonical detail: visible pane client height and scroll height are both 553 px, so the pane has no hidden overflow.
- Detail typography: field values 15 px, labels 12 px, section titles 17 px; page and table typography follows the shared PC-scale tokens.
- Login and dashboard fit the compact desktop viewport without document-level overflow.

## Interaction checks

- Sidebar group expansion and scrolling work without moving the whole page.
- Keyword, department and state filters retain their existing behavior.
- Selecting a medical term opens the non-modal detail drawer and highlights the selected row.
- Canonical fields, speech profile, department contexts and context field groups remain reachable.
- Drawer close, pagination and reset controls remain operable.

## Findings and disposition

- P0: none.
- P1: none.
- Resolved P2: expanded sidebar previously hid lower menu items because its navigation area did not scroll.
- Resolved P2: PC typography was undersized across tables, detail panes, navigation, dashboard, login, feedback and pagination.
- Resolved P2: table rows retained fixed density and left a large unused region below the current page.
- Resolved P2: the compact detail drawer initially clipped lower fields after the font increase; compact four-column grouping and height-aware spacing now keep the complete canonical pane visible.

## Final result

passed
