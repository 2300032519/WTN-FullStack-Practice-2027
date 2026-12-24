# Day 17 - React Events, Refs and Lifecycle

**Concepts:** event handling, `useRef`, class component lifecycle, `useEffect`.

## Run
```bash
npm install
npm run dev        # http://localhost:5173
```

## Exercises
| Exercise | File | What it shows |
|---|---|---|
| 1. onClick, onChange, onSubmit | `components/EventsDemo.jsx` | a click counter, a live text mirror, a form that adds names to a list |
| 2. `useRef`: focus, read a value, access a DOM element | `components/RefsDemo.jsx` | three buttons, one for each use |
| 3. Class lifecycle methods | `components/LifecycleClass.jsx` | `componentDidMount`, `componentDidUpdate`, `componentWillUnmount` |
| 4. Same with `useEffect` | `components/LifecycleHooks.jsx` | the same behaviour in a function component |

`LifecycleDemo.jsx` mounts and unmounts a component with a button and prints every lifecycle message in a black log box, so you can **see** the order of the methods.

## Lifecycle: class methods and their `useEffect` equivalent
| Class component | Function component | When it runs |
|---|---|---|
| `componentDidMount()` | `useEffect(() => { ... }, [])` | once, after the first render |
| `componentDidUpdate(prevProps, prevState)` | `useEffect(() => { ... }, [value])` | after a render in which `value` changed |
| `componentWillUnmount()` | the function **returned** by the effect (cleanup) | just before the component is removed |

In the demo: start with the page loaded -> a "mounted" message appears; click **Count** -> an "updated" message; click **Unmount component** -> the "unmounting / cleanup" message appears and the seconds counter disappears (the timer was stopped, so there is no memory leak).

## Important notes
- **`StrictMode` is removed from `main.jsx` in this project** (see the comment there). In development React runs effects twice to detect missing cleanups, which would print every mount message twice here. Keep `StrictMode` in normal projects.
- The effect for `[count]` also runs after the first render; the code skips that first run so it behaves like `componentDidUpdate`.
- Event handlers receive a **synthetic event** (`event.target.value`, `event.preventDefault()`); React attaches the handlers as `onClick={...}` (camelCase, a function, not a string).
- `useRef` stores a value that survives re-renders **without** triggering one. `ref.current` is the DOM element after the first render. State is for data that changes what is displayed; refs are for direct DOM access (focus, measuring, media players).
- `onSubmit` needs `event.preventDefault()`, otherwise the browser reloads the page.
- An input read with a ref and without `value=` is an **uncontrolled** component (Day 18).

## Screenshots to take (`screenshots/`)
1. EventsDemo after a few clicks, typing, and two names added.
2. RefsDemo: focused input (blue outline), a value read, and the highlighted DOM box with its info text.
3. Class lifecycle log with "mounted", two "updated" lines and the "unmounting" line after pressing **Unmount component**.
4. The same for the `useEffect` version.

## Viva points
- **Why `preventDefault()`?** A form submit normally reloads the page; React apps handle the submit themselves.
- **`useRef` vs `useState`?** Changing a ref does not re-render; changing state does.
- **What is the cleanup function for?** Stopping timers, subscriptions and listeners so they do not keep running after the component is gone.
- **What does the dependency array do?** It lists the values the effect uses; the effect re-runs only when one of them changed. `[]` means once.
- **Why do class lifecycle methods still matter?** Many existing projects and interviews use them, and they explain what `useEffect` replaces.
