# Day 19 - Higher Order Components and Render Props

**Concepts:** reusing logic between components: HOC and render props.

## Run
```bash
npm install
npm run dev        # http://localhost:5173
```

## Exercises
| Exercise | Where |
|---|---|
| 1. HOC `withLogger` | `src/hoc/withLogger.jsx` (writes to `src/logger/logStore.js`, displayed by `LogViewer`) |
| 2. Wrap `StudentList` and `CourseList` | `src/App.jsx` (`withLogger(StudentList)`, `withLogger(CourseList)`) |
| 3. Render props example | `src/components/ListFilter.jsx` (list filter) and `MouseTracker.jsx` (mouse position) |
| 4. Compare normal components, HOC and render props | the table below |

## What `withLogger` does
`withLogger(Component)` returns a new component that renders the original one and logs:
- `... mounted` once when it appears,
- `... rendered with students: 3 items` after every render (a log line shows the props),
- `... unmounted` when it disappears.

Try it: click **Show one more student** (the student list is re-rendered, its props changed) and **Remove course list** (unmounted). The same messages are printed to the browser console (`[withLogger] ...`).
`StudentList` and `CourseList` contain **no logging code**; the behaviour was added from outside, once.

## Comparison (Exercise 4)
| | Normal component | Higher Order Component | Render props |
|---|---|---|---|
| What it is | a function that returns JSX | a function that takes a component and returns a new component | a component that receives a function prop and calls it to know what to render |
| Example here | `StudentList`, `CourseList` | `withLogger(StudentList)` | `<ListFilter>{(filtered) => ...}</ListFilter>` |
| Reuses | the UI | **behaviour** around a whole component (logging, auth checks, data loading) | **stateful logic**; the caller chooses the UI |
| Who decides the output | the component itself | the wrapped component (the HOC adds behaviour around it) | the caller, through the function |
| Applied | used directly with `<StudentList />` | at definition time: `const Logged = withLogger(StudentList)` | at use time: pass a function as `children` or `render` |
| Weak points | logic is repeated in every component that needs it | "wrapper hell" with several HOCs; props can clash; harder to read in DevTools | nesting of callbacks; creates a new function on every render |
| Today's alternative | - | custom hooks | custom hooks |

**Custom hooks** (a function starting with `use` that holds reusable stateful logic) now replace most HOCs and render props in new code, but both patterns are still common in existing code, libraries (React Router, Redux `connect`) and interviews.

## Rules to remember
- Create the wrapped component **outside** of render. Calling `withLogger(...)` inside a component creates a brand new component type each time, so React throws the old one away and re-mounts it (state is lost).
- A HOC must pass all props on to the wrapped component: `<WrappedComponent {...props} />`.
- Set a `displayName` so DevTools shows `withLogger(StudentList)` instead of `WithLogger`.
- Do not change the original component inside the HOC; wrap it.

## Screenshots to take (`screenshots/`)
1. The page with both lists and the logger output after the first load (mount and render messages).
2. The logger after "Show one more student" and after "Remove course list" (unmount message).
3. The browser console with the `[withLogger]` lines.
4. The render props section: filtering the list and the count version.

## Viva points
- **What is a HOC?** A function that takes a component and returns an enhanced component.
- **HOC vs render props?** A HOC wraps from outside at definition time; render props pass a function that the component calls at render time.
- **What problem do both solve?** Sharing logic between components without copy and paste.
- **Why are hooks preferred today?** They share logic without extra wrapper components or nested callbacks.
- **What is a "render prop"?** A prop whose value is a function returning JSX (here `children`, or `render`).
