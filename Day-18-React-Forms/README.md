# Day 18 - Composable Components and Form Handling

**Concepts:** reusable form components, controlled and uncontrolled components, validation, composition.

## Run
```bash
npm install
npm run dev        # http://localhost:5173
```

## Exercises
| Exercise | Where |
|---|---|
| 1. Reusable Student Registration Form (Name, Roll Number, Email, Department, Gender) | `components/FormFields.jsx` (`TextField`, `SelectField`, `RadioGroupField`) used by both forms |
| 2. Controlled components | `components/ControlledStudentForm.jsx` |
| 3. Uncontrolled components | `components/UncontrolledStudentForm.jsx` |
| 4. Validation: required fields, valid email, roll number | `utils/validation.js` (one function used by both forms) |
| 5. Display submitted student details | `components/SubmittedStudents.jsx` (table in `App.jsx`) |

Use the two tabs at the top to switch between the forms; both add rows to the same "Registered students" table (the last column shows which form was used).

## Validation rules
| Field | Rule |
|---|---|
| Student Name | required, at least 3 characters, only letters, spaces and dots |
| Roll Number | required, format `23CS001` = 2 digits + 2-3 capital letters + 3 digits (an assumption: change `ROLL_NUMBER_PATTERN` to your college's format) |
| Email | required, must look like `name@example.com` |
| Department | required (select one) |
| Gender | required (select one) |

The forms use `noValidate`, so React shows the messages instead of the browser's own pop-ups.

## Controlled vs uncontrolled
| | Controlled | Uncontrolled |
|---|---|---|
| Who holds the value | React state (`useState`) | the DOM (the browser) |
| Input props | `value` + `onChange` | `defaultValue` (+ a `ref` or `FormData` to read it) |
| When React learns the value | on every keystroke | when you read it, here on submit |
| Live validation / formatting | easy (errors as you type, roll number forced to capital letters) | not possible while typing |
| Re-renders | on every keystroke | only when the errors change |
| Good for | most forms, dependent fields, instant feedback | simple forms, file inputs, integrating non-React code |

## Things to notice in the code
- `FormFields.jsx` is **composable**: the same field components serve both forms; the only difference is which props are passed.
- `validateStudent` is a pure function: easy to test and shared by both forms.
- In the controlled form the **errors are derived** from the current values (`validateStudent(values)` on every render), and a `touched` object decides when to show them.
- The uncontrolled form reads everything at once with `new FormData(formRef.current)`; `formRef.current.reset()` clears it.
- `event.preventDefault()` stops the browser from reloading the page on submit.

## Screenshots to take (`screenshots/`)
1. Controlled form with several error messages (touch the fields and leave them empty, enter `bad` as the email, `23cs1` as the roll number).
2. Controlled form: type `23cs001` in lower case and show it turns into `23CS001`.
3. Uncontrolled form after pressing Register with an empty form (all errors).
4. The table with one row from each form.

## Viva points
- **Controlled vs uncontrolled?** See the table above.
- **Why `noValidate`?** To use our own validation and messages instead of the browser's.
- **Why is `value` without `onChange` a problem?** React makes the input read-only; it warns because the user can no longer type.
- **When would you choose uncontrolled?** Simple forms, file uploads, or when you only need the values at submit time.
- **Why one `validateStudent` for both forms?** No duplicated rules; the validation can later also be reused for the server data.
