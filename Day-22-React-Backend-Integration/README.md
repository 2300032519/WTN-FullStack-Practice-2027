# Day 22 - ReactJS Evaluation and Backend Integration

**Exercises 1, 2 and 3:** connect React to the Spring Boot REST APIs, Student Registration / List / Update / Delete / Search, loading and error messages.
(Exercise 4, the complete mini-project, is Day 23.)

```
React (Vite, port 5173)  --fetch-->  API Gateway :8090  -->  Student Service :8085  (students, departments)
                                      /api/**                 + Eureka, Kafka, MySQL as before
```

| Folder | What |
|---|---|
| `frontend/` | the React application |
| `backend/` | the Day 13 backend **plus** Student Delete, Student Search and the delete event (see `backend/README.md`) |

## Run it
1. **Backend** (follow `backend/README.md`): Kafka, Eureka, Student, Course, Marks, then the gateway on 8090.
2. **Frontend:**
   ```bash
   cd frontend
   npm install
   npm run dev          # http://localhost:5173
   ```
   The API address is in `frontend/.env` (`VITE_API_BASE_URL=http://localhost:8090/api`). CORS for ports 5173, 3000 and 4200 was already enabled in the gateway on Day 10; the browser would block the calls otherwise.

## Exercise 1 - Connecting React to the REST APIs (`fetch`)
| File | Role |
|---|---|
| `src/api/client.js` | **the only place that calls `fetch`**: base URL, JSON headers, 204 handling, and conversion of every failure into an `ApiError` (status, message, field errors) |
| `src/api/studentApi.js`, `departmentApi.js` | one function per REST endpoint (`getAll`, `search`, `create`, `update`, `remove`) |
| `src/hooks/useFetch.js` | custom hook that gives `{ data, loading, error, reload }` for any request |

| REST endpoint (through the gateway) | React function | Used for |
|---|---|---|
| `GET /api/students` | `studentApi.getAll()` | Student List |
| `GET /api/students/search?q=...` | `studentApi.search(text)` | Student Search |
| `POST /api/students` | `studentApi.create(values)` | Student Registration |
| `PUT /api/students/{id}` | `studentApi.update(id, values)` | Student Update |
| `DELETE /api/students/{id}` | `studentApi.remove(id)` | Student Delete |
| `GET /api/departments` | `departmentApi.getAll()` | the Department select box |

**Two things to remember about `fetch`:**
1. It **does not fail on 404 or 500**; it only rejects when no answer arrives (server down, CORS). So the code checks `response.ok` itself.
2. `response.json()` fails on an empty body, so a **204** (the answer of DELETE) is handled separately.

**fetch or Axios?** Both work; this project uses `fetch` because it is built in (no extra package).
| | `fetch` | Axios (`npm install axios`) |
|---|---|---|
| Installation | built into the browser | external package |
| JSON | `JSON.stringify(body)` and `response.json()` yourself | automatic (`axios.post(url, body)`, `response.data`) |
| HTTP errors (404, 500) | not an error, check `response.ok` | the promise rejects automatically |
| Timeouts, interceptors | manual (`AbortController`) | built in |

## Exercise 2 - Features
| Feature | How it works |
|---|---|
| **Student List** | loaded when the page opens with `useFetch`, shown in `StudentTable` |
| **Student Registration** | `StudentForm` -> `POST` -> success message, list reloaded, form cleared |
| **Student Update** | **Edit** puts the student into the same form (title "Update student #2"), **Save changes** -> `PUT`; **Cancel** goes back to registration |
| **Student Delete** | **Delete** asks "Delete X? Confirm / Cancel" in the row, **Confirm** -> `DELETE` |
| **Student Search** | text -> `GET /api/students/search?q=text` (the backend filters); **Clear** shows everybody again |

Validation happens twice: the form checks empty fields in the browser, and the **backend's** answers are displayed too: a 400 with `fieldErrors` appears under the matching field (for example "Email must be a valid email address"), a 409 ("Student already exists with email ...") or 404 appears as a message inside the form.

## Exercise 3 - Loading and error messages
Every request has three states, and the screen shows each one:
| State | What the user sees |
|---|---|
| loading | "Loading students..." with a spinner (`Loading.jsx`) |
| error | a red message with a **Try again** button (`ErrorMessage.jsx`), for example *Cannot reach the server. Check that the API Gateway is running on port 8090.* |
| success | the data, and a green message after a change ("Student X was registered.") |
Departments and students load independently, so each has its own loading and error state.

## Screenshots to take (`screenshots/`) - the "API integration demonstration"
1. The page with the student list loaded from the backend (also open the browser DevTools **Network** tab to show `GET http://localhost:8090/api/students`).
2. A registration: success message, new row in the list; also the MySQL Workbench `students` table with the new row.
3. A validation error from the backend (bad email) and the "already exists" (409) message.
4. Update: the form in update mode, then the changed row.
5. Delete with the confirmation, then the list without that student.
6. Search results.
7. **Loading** (to see it, throttle the network in DevTools: Network -> "Slow 4G") and **error**: stop the API Gateway, reload the page, show the red message; start it again and click **Try again**.
8. The Marks Service log line `Student 7 deleted: removed ... marks` after a delete (Kafka event).

## Viva points
- **Why a separate `api` folder?** The components do not know URLs or `fetch`; changing the backend address or switching to Axios touches one file.
- **Why `useEffect` for loading data?** Fetching is a side effect that must run after the render; the cleanup flag `cancelled` stops an old answer from replacing a newer one.
- **What is CORS?** The browser blocks a page on `localhost:5173` from reading answers of `localhost:8090` unless the server allows it; the gateway sends the allowing headers.
- **Why do we validate in the front end if the backend validates too?** Quick feedback for the user; the backend check is the one that really protects the data.
- **Why does `fetch` not throw for 404?** The request itself worked; deciding what a status code means is the application's job.
- **How does the delete reach the Marks Service?** The Student Service publishes `STUDENT_DELETED` to Kafka; the Marks Service consumes it and removes the marks.
