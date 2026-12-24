# Day 16 - React Props and State

**Concepts:** props, `useState`, derived data, controlled inputs, filtering lists.

## Run
```bash
npm install
npm run dev        # http://localhost:5173
```

## Exercises
| Exercise | File | What it shows |
|---|---|---|
| 1. StudentCard with props (ID, Name, Department, Marks) | `src/components/StudentCard.jsx`, used in `App.jsx` | the parent passes `id`, `name`, `department`, `marks` |
| 2. Counter with `useState` | `src/components/Counter.jsx` | increase, decrease (never below 0), reset |
| 3. Marks calculator | `src/components/MarksCalculator.jsx` | enter 5 marks, total, average, Pass or Fail |
| 4. Student search | `src/components/StudentSearch.jsx` | typing filters the list by name or department |

## Rules used in the marks calculator
- 5 subjects, each 0-100 (values outside are cut to 0 or 100).
- **Total** = sum of the marks; **Average** = total / 5 (2 decimals).
- **Pass** only when all 5 marks are entered and **every** subject has at least 35. Otherwise **Fail**. Until all fields are filled, a hint is shown instead.

## Props vs state
| | Props | State |
|---|---|---|
| Who owns it | the parent component | the component itself |
| Can the component change it? | no (read-only) | yes, through the setter (`setCount`) |
| Effect of a change | the child re-renders | the component re-renders |
| Example here | `<StudentCard name="Ravi Kumar" />` | `const [count, setCount] = useState(0)` |

## Good practices shown
- **Never modify state directly** (`count++`); always call the setter. Use `setCount((c) => c + 1)` when the new value depends on the old one.
- **Do not store what you can calculate:** total, average, pass/fail and the filtered list are computed while rendering, only the typed text is state.
- Inputs are **controlled**: `value={...}` + `onChange={...}`, so React state is the single source of truth (more on Day 18).
- Lists use `key`.

## Screenshots to take (`screenshots/`)
1. The three StudentCards (props).
2. Counter after a few clicks.
3. Marks calculator with a passing example and a failing example (for instance a 30 in one subject).
4. Search for "ece" (2 results) and for a text without a match ("No students found").

## Viva points
- **Props vs state?** See the table above.
- **Why can't we change props?** Data flows one way, parent to child, which keeps the app predictable.
- **What happens when `setCount` is called?** React schedules a re-render of the component with the new value.
- **Why `setCount((c) => c + 1)`?** The function form always gets the latest value, which matters when several updates happen together.
- **Why is the total not stored in state?** It is derived data; storing it would risk it getting out of sync.
