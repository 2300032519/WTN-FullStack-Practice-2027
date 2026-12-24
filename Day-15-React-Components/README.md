# Day 15 - React Components and JSX

**Concepts:** components, JSX, component composition, reusable components, lists and keys.

## Run
```bash
npm install
npm run dev        # http://localhost:5173
```

## Exercises
| Exercise | Where |
|---|---|
| 1. Create Header, Footer, StudentList, StudentDetails | `src/components/` |
| 2. Display the components inside App.jsx | `src/App.jsx` |
| 3. Reusable StudentCard | `src/components/StudentCard.jsx` (used 5 times) |
| 4. Display 5 student records using composition | `StudentList` renders one `StudentCard` for each of the 5 students in `src/data/students.js` |

## Component tree
```
App
+-- Header
+-- main
|   +-- StudentDetails        (one student in detail)
|   +-- StudentList
|       +-- StudentCard x 5
+-- Footer
```
This is **composition**: small components are combined to build bigger ones. `App` contains no student details itself; it only arranges its children.

## JSX rules practised here
- `{ ... }` embeds JavaScript: `{student.name}`, `{year}`, `{students.length}`.
- `className` instead of `class`; self-closing tags need the slash (`<Header />`).
- Every list item needs a unique `key` (`key={student.id}`) so React can track items when the list changes.
- `condition ? A : B` renders one of two things (Pass / Fail badge).
- A component returns a single root element.
- `array.map()` turns data into components.

## Screenshots to take (`screenshots/`)
1. The whole page in the browser (header, details, 5 cards, footer).
2. The folder structure of `src/components`.
3. Browser DevTools -> Components tab (React Developer Tools extension) showing the component tree, if installed.

## Viva points
- **What is a component?** A reusable function that returns JSX describing a part of the UI.
- **What is composition?** Building complex UIs by nesting simple components instead of one big one.
- **Why `key`?** It gives each list element a stable identity, so React updates only what changed.
- **Why capital letters for components?** JSX treats `<div>` as an HTML tag and `<Div>` as a component.
- **Why does a component return one parent element?** A function can only return one value; use a wrapper element or a fragment `<>...</>`.
