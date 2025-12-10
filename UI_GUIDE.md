# UI Guide - Visual Workflow Builder

This guide describes the user interface and how to use each screen.

## 🏠 Main Pages

### 1. Workflow List Page (`/workflows`)

**URL**: `http://localhost:8080/workflows`

**Layout**:
```
┌─────────────────────────────────────────────────────────┐
│  FlowForge                    Workflows  New Workflow   │
├─────────────────────────────────────────────────────────┤
│                                                          │
│  My Workflows                    [+ Create New Workflow]│
│                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │ Document     │  │ Question     │  │ Chat         │ │
│  │ Ingestion    │  │ Answering    │  │ Assistant    │ │
│  │              │  │              │  │              │ │
│  │ Store docs   │  │ Answer Q&A   │  │ Conversational│ │
│  │              │  │              │  │              │ │
│  │ [ingestion]  │  │ [query]      │  │ [query]      │ │
│  │ 3 nodes      │  │ 5 nodes      │  │ 4 nodes      │ │
│  │              │  │              │  │              │ │
│  │ [Edit] [Run] │  │ [Edit] [Run] │  │ [Edit] [Run] │ │
│  │ [History] [×]│  │ [History] [×]│  │ [History] [×]│ │
│  └──────────────┘  └──────────────┘  └──────────────┘ │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

**Features**:
- Grid of workflow cards
- Each card shows:
  - Workflow name
  - Description
  - Type badge (ingestion/query)
  - Node count
  - Action buttons (Edit, Run, History, Delete)
- Create new workflow button
- Responsive grid layout

**Actions**:
- Click **Edit** → Opens workflow editor
- Click **Run** → Opens execution page
- Click **History** → Shows execution history
- Click **×** → Deletes workflow (with confirmation)
- Click **+ Create New Workflow** → Opens creation form

---

### 2. Workflow Form (`/workflows/new`)

**URL**: `http://localhost:8080/workflows/new`

**Layout**:
```
┌─────────────────────────────────────────────────────────┐
│  FlowForge                                               │
├─────────────────────────────────────────────────────────┤
│                                                          │
│  Create New Workflow                                     │
│                                                          │
│  Workflow Name                                           │
│  ┌────────────────────────────────────────────────────┐ │
│  │ My Awesome Workflow                                │ │
│  └────────────────────────────────────────────────────┘ │
│                                                          │
│  Description                                             │
│  ┌────────────────────────────────────────────────────┐ │
│  │ This workflow does amazing things...               │ │
│  │                                                    │ │
│  └────────────────────────────────────────────────────┘ │
│                                                          │
│  Workflow Type                                           │
│  ┌────────────────────────────────────────────────────┐ │
│  │ ▼ Ingestion Workflow                               │ │
│  └────────────────────────────────────────────────────┘ │
│                                                          │
│  [💾 Save]  [× Cancel]                                  │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

**Fields**:
- **Workflow Name**: Required, text input
- **Description**: Optional, textarea
- **Workflow Type**: Required, dropdown
  - Ingestion Workflow
  - Query Workflow

**Actions**:
- Click **Save** → Creates workflow and redirects to editor
- Click **Cancel** → Returns to workflow list

---

### 3. Workflow Editor (`/workflows/{id}/editor`)

**URL**: `http://localhost:8080/workflows/1/editor`

**Layout**:
```
┌─────────────────────────────────────────────────────────────────────────────┐
│  FlowForge    My Workflow Name              [💾 Save Workflow]  [▶ Run]    │
├──────────┬──────────────────────────────────────────────────┬───────────────┤
│          │                                                  │               │
│  Nodes   │  [Ingestion Workflow] [Query Workflow]          │  Configure    │
│          │                                                  │               │
│  ┌─────┐ │  ┌─────────┐    ┌─────────┐    ┌─────────┐    │  Select a     │
│  │→Input│ │  │ → Input │───→│ ▣ Store │───→│ ← Output│    │  node to      │
│  │     │ │  │         │    │         │    │         │    │  configure    │
│  │Provide│ │  │ Provide │    │ Save to │    │ Display │    │               │
│  │text  │ │  │ text    │    │ KB      │    │ result  │    │               │
│  └─────┘ │  └─────────┘    └─────────┘    └─────────┘    │               │
│          │                                                  │               │
│  ┌─────┐ │                                                  │               │
│  │▣Store│ │                                                  │               │
│  │     │ │                                                  │               │
│  │Save  │ │                                                  │               │
│  │to KB │ │                                                  │               │
│  └─────┘ │                                                  │               │
│          │                                                  │               │
│  ┌─────┐ │                                                  │               │
│  │🔍RAG │ │                                                  │               │
│  │     │ │                                                  │               │
│  │Query │ │                                                  │               │
│  │KB    │ │                                                  │               │
│  └─────┘ │                                                  │               │
│          │                                                  │               │
│  ┌─────┐ │                                                  │               │
│  │🧠Mem │ │                                                  │               │
│  │     │ │                                                  │               │
│  │Remem │ │                                                  │               │
│  │ber  │ │                                                  │               │
│  └─────┘ │                                                  │               │
│          │                                                  │               │
│  ┌─────┐ │                                                  │               │
│  │←Out │ │                                                  │               │
│  │     │ │                                                  │               │
│  │Display│ │                                                  │               │
│  │result│ │                                                  │               │
│  └─────┘ │                                                  │               │
│          │                                                  │               │
└──────────┴──────────────────────────────────────────────────┴───────────────┘
```

**Three-Column Layout**:

#### Left Panel: Node Palette
- Draggable node types
- Each node shows:
  - Icon
  - Name
  - Description
- Drag to canvas to add

#### Center Panel: Canvas
- Grid background
- Workflow type tabs
- Nodes displayed with:
  - Icon
  - Label
  - Description
  - Connection points
  - Delete button
- SVG connections between nodes
- Drag nodes to reposition
- Click node to select

#### Right Panel: Configuration
- Two tabs:
  - **Configure**: Node settings
  - **Run**: Execute workflow

**Configure Tab**:
```
Node Type: [INPUT]
Node Label: [Input Document]
Configuration: 
┌────────────────────┐
│ {"type": "text"}   │
│                    │
└────────────────────┘
[Update]
```

**Run Tab**:
```
Ask a question...
┌────────────────────┐
│ What is Spring?    │
│                    │
└────────────────────┘
[▶ Run Workflow]

Results:
┌────────────────────┐
│ Results appear here│
└────────────────────┘

Execution Status:
✓ 1. Input
✓ 2. Memory
✓ 3. RAG
✓ 4. Output
```

**Features**:
- Drag-and-drop node creation
- Visual node connections
- Real-time configuration
- In-editor execution
- Progress tracking

---

### 4. Execution Page (`/executions/{workflowId}/run`)

**URL**: `http://localhost:8080/executions/1/run`

**Layout**:
```
┌─────────────────────────────────────────────────────────┐
│  FlowForge                                               │
├─────────────────────────────────────────────────────────┤
│                                                          │
│  ▶ Execute Workflow                                      │
│                                                          │
│  ┌────────────────────────────────────────────────────┐ │
│  │ Input                                              │ │
│  │                                                    │ │
│  │ Enter your input or question:                      │ │
│  │ ┌────────────────────────────────────────────────┐│ │
│  │ │ What is Spring Boot and how does it work?     ││ │
│  │ │                                                ││ │
│  │ │                                                ││ │
│  │ └────────────────────────────────────────────────┘│ │
│  │                                                    │ │
│  │ Session ID (optional):                             │ │
│  │ ┌────────────────────────────────────────────────┐│ │
│  │ │ abc-123-def-456                                ││ │
│  │ └────────────────────────────────────────────────┘│ │
│  │                                                    │ │
│  │ [▶ Run Workflow]                                   │ │
│  └────────────────────────────────────────────────────┘ │
│                                                          │
│  ┌────────────────────────────────────────────────────┐ │
│  │ ✓ Execution Result                                 │ │
│  │                                                    │ │
│  │ Status: [COMPLETED]                                │ │
│  │ Current Node: OUTPUT (Position: 4)                 │ │
│  │                                                    │ │
│  │ Output:                                            │ │
│  │ ┌────────────────────────────────────────────────┐│ │
│  │ │ Based on the knowledge base, here's what I     ││ │
│  │ │ found: Spring Boot is a Java framework...      ││ │
│  │ └────────────────────────────────────────────────┘│ │
│  └────────────────────────────────────────────────────┘ │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

**Features**:
- Large text input area
- Optional session ID for continuity
- Run button
- Real-time execution feedback
- Result display with:
  - Status badge
  - Current node
  - Output data
  - Error messages (if any)

**Status Badges**:
- 🟢 **COMPLETED** (green)
- 🔴 **FAILED** (red)
- 🟡 **RUNNING** (yellow)

---

### 5. Execution Result (`/executions/{executionId}`)

**URL**: `http://localhost:8080/executions/123`

**Layout**:
```
┌─────────────────────────────────────────────────────────┐
│  FlowForge                                               │
├─────────────────────────────────────────────────────────┤
│                                                          │
│  📊 Execution Result                                     │
│                                                          │
│  ┌────────────────────────────────────────────────────┐ │
│  │ ✓ Status: COMPLETED                                │ │
│  ├────────────────────────────────────────────────────┤ │
│  │                                                    │ │
│  │ Workflow: Question Answering                       │ │
│  │ Started: 2024-11-28 10:30:45                       │ │
│  │ Completed: 2024-11-28 10:30:47                     │ │
│  │                                                    │ │
│  │ Current Node: OUTPUT (Position: 4)                 │ │
│  │ Session ID: abc-123-def-456                        │ │
│  │                                                    │ │
│  │ ─────────────────────────────────────────────────  │ │
│  │                                                    │ │
│  │ Input Data:                                        │ │
│  │ ┌────────────────────────────────────────────────┐│ │
│  │ │ What is Spring Boot?                           ││ │
│  │ └────────────────────────────────────────────────┘│ │
│  │                                                    │ │
│  │ Output Data:                                       │ │
│  │ ┌────────────────────────────────────────────────┐│ │
│  │ │ Based on the knowledge base, here's what I     ││ │
│  │ │ found: Spring Boot is a Java framework that    ││ │
│  │ │ simplifies application development...          ││ │
│  │ └────────────────────────────────────────────────┘│ │
│  │                                                    │ │
│  │ [✏ Edit Workflow] [🔄 Run Again] [📋 Back to List]│ │
│  └────────────────────────────────────────────────────┘ │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

**Features**:
- Detailed execution information
- Timing data
- Input/output display
- Error messages (if failed)
- Action buttons:
  - Edit Workflow
  - Run Again
  - Back to List

---

### 6. Execution History (`/executions/workflow/{workflowId}/history`)

**URL**: `http://localhost:8080/executions/workflow/1/history`

**Layout**:
```
┌─────────────────────────────────────────────────────────────────────────────┐
│  FlowForge                                                                   │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  🕐 Execution History                                                        │
│                                                                              │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │ ID │ Status    │ Started           │ Completed         │ Session  │ │  │
│  ├────┼───────────┼───────────────────┼───────────────────┼──────────┼─┤  │
│  │ 5  │ COMPLETED │ 2024-11-28 10:30  │ 2024-11-28 10:30  │ abc-123  │👁│  │
│  │ 4  │ COMPLETED │ 2024-11-28 10:25  │ 2024-11-28 10:25  │ def-456  │👁│  │
│  │ 3  │ FAILED    │ 2024-11-28 10:20  │ 2024-11-28 10:20  │ ghi-789  │👁│  │
│  │ 2  │ COMPLETED │ 2024-11-28 10:15  │ 2024-11-28 10:15  │ jkl-012  │👁│  │
│  │ 1  │ COMPLETED │ 2024-11-28 10:10  │ 2024-11-28 10:10  │ mno-345  │👁│  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│                                                                              │
│  [← Back to Workflows]                                                       │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

**Features**:
- Table of all executions
- Sortable columns
- Status badges with colors
- Timestamps
- Session IDs
- View button for details
- Back navigation

---

## 🎨 UI Components

### Node Card (in Palette)
```
┌─────────────┐
│ → Input     │
│             │
│ Provide     │
│ text or     │
│ file        │
└─────────────┘
```

### Node on Canvas
```
┌─────────────────┐
│ → Input      [×]│
│                 │
│ Input Document  │
│ Provide text    │
│                 │
│ ● ────────── ●  │
└─────────────────┘
```

### Connection Line
```
┌──────┐        ┌──────┐
│ Node │────────│ Node │
└──────┘        └──────┘
```

### Status Badge
```
[✓ COMPLETED]  (green)
[✗ FAILED]     (red)
[⟳ RUNNING]    (yellow)
```

---

## 🖱️ User Interactions

### Drag and Drop
1. **Hover** over node in palette → Cursor changes to move
2. **Click and hold** → Node follows cursor
3. **Drag** to canvas → Drop zone highlights
4. **Release** → Node appears on canvas

### Node Selection
1. **Click** node on canvas → Border highlights
2. **Configuration panel** updates
3. **Click elsewhere** → Deselects

### Node Configuration
1. **Select** node
2. **Edit** fields in right panel
3. **Click** Update button
4. **Changes** saved

### Workflow Execution
1. **Enter** input text
2. **Click** Run Workflow
3. **Loading** spinner appears
4. **Results** display when complete

---

## 📱 Responsive Design

### Desktop (> 992px)
- Three-column layout
- Full node palette
- Large canvas
- Side-by-side panels

### Tablet (768px - 992px)
- Two-column layout
- Collapsible palette
- Medium canvas
- Stacked panels

### Mobile (< 768px)
- Single column
- Drawer-style palette
- Scrollable canvas
- Tabbed interface

---

## 🎨 Color Scheme

### Primary Colors
- **Primary Blue**: `#0d6efd` (buttons, links, nodes)
- **Success Green**: `#198754` (completed status)
- **Danger Red**: `#dc3545` (failed status, delete)
- **Warning Yellow**: `#ffc107` (running status)
- **Info Cyan**: `#0dcaf0` (information)

### Neutral Colors
- **Background**: `#f8f9fa` (light gray)
- **Card Background**: `#ffffff` (white)
- **Border**: `#dee2e6` (light gray)
- **Text**: `#212529` (dark gray)
- **Muted Text**: `#6c757d` (medium gray)

### Node Colors
- **Input**: Blue border
- **Store**: Blue border
- **RAG**: Blue border
- **Memory**: Blue border
- **Output**: Blue border
- **Selected**: Green border (3px)

---

## 🔤 Typography

### Fonts
- **Primary**: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif
- **Monospace**: 'Courier New', monospace (for code/JSON)

### Sizes
- **H1**: 2.5rem (40px)
- **H2**: 2rem (32px)
- **H3**: 1.75rem (28px)
- **H4**: 1.5rem (24px)
- **H5**: 1.25rem (20px)
- **H6**: 1rem (16px)
- **Body**: 1rem (16px)
- **Small**: 0.875rem (14px)

---

## ✨ Animations

### Hover Effects
- **Cards**: Lift up 5px, add shadow
- **Buttons**: Darken background
- **Nodes**: Scale 1.05, add shadow

### Transitions
- **All**: 0.2s ease
- **Smooth**: 0.3s ease-in-out

### Loading
- **Spinner**: Rotating animation
- **Progress**: Smooth fill

---

## 🎯 Accessibility

### Keyboard Navigation
- **Tab**: Navigate between elements
- **Enter**: Activate buttons
- **Escape**: Close modals
- **Arrow Keys**: Navigate lists

### Screen Readers
- **ARIA labels** on all interactive elements
- **Alt text** on icons
- **Semantic HTML** structure

### Color Contrast
- **WCAG AA** compliant
- **Minimum ratio**: 4.5:1 for text
- **Large text**: 3:1 ratio

---

## 🖼️ Icons

### Font Awesome Icons Used
- `fa-project-diagram`: Logo
- `fa-arrow-right`: Input node
- `fa-database`: Store node
- `fa-search`: RAG node
- `fa-brain`: Memory node
- `fa-arrow-left`: Output node
- `fa-play`: Run button
- `fa-save`: Save button
- `fa-edit`: Edit button
- `fa-trash`: Delete button
- `fa-history`: History button
- `fa-plus`: Add button
- `fa-times`: Close/Delete
- `fa-check-circle`: Success
- `fa-times-circle`: Error
- `fa-spinner`: Loading

---

## 📐 Layout Dimensions

### Workflow Editor
- **Left Panel**: 200px (fixed)
- **Center Panel**: Flexible (remaining space)
- **Right Panel**: 300px (fixed)
- **Canvas Height**: calc(100vh - 56px)

### Node Dimensions
- **Width**: 180px (minimum)
- **Height**: Auto (based on content)
- **Padding**: 15px 20px
- **Border**: 2px solid

### Spacing
- **Grid Gap**: 20px
- **Card Margin**: 15px
- **Section Padding**: 20px
- **Button Padding**: 10px 20px

---

## 🎬 User Flow

### Creating a Workflow
```
Home → Workflows List → Create New → Form → Save → Editor → Build → Save → Run
```

### Executing a Workflow
```
Workflows List → Run → Execution Page → Enter Input → Run → View Result
```

### Viewing History
```
Workflows List → History → Execution History → View Details → Execution Result
```

---

## 💡 UI Tips

### For Best Experience
1. Use Chrome, Firefox, or Edge (latest versions)
2. Enable JavaScript
3. Use desktop for workflow building
4. Use mobile for quick execution
5. Clear cache if issues occur

### Keyboard Shortcuts
- `Ctrl+S`: Save workflow (in editor)
- `Ctrl+Enter`: Run workflow (in execution page)
- `Escape`: Close modals
- `Delete`: Remove selected node

---

## 🎨 Customization

### Changing Colors
Edit `src/main/resources/static/css/style.css`:
```css
:root {
  --primary-color: #0d6efd;
  --success-color: #198754;
  --danger-color: #dc3545;
}
```

### Changing Fonts
Edit `src/main/resources/static/css/style.css`:
```css
body {
  font-family: 'Your Font', sans-serif;
}
```

### Adding Custom Icons
1. Include icon library in templates
2. Update icon classes in JavaScript
3. Add to Font Awesome CDN link

---

**Enjoy building workflows with the visual interface!** 🎨
