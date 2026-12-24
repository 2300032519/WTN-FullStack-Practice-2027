# Day 21 - Routing Transitions and Node.js

Two parts in this folder:

| Folder | What | Exercises |
|---|---|---|
| `client/` | React app with **nested routing, dynamic routing and navigation** | 1, 2, 3 |
| `node-server/` | **Node.js**: http server, modules, npm, buffers, streams, file system, a JSON students server | 4, 5, 6 |

---

## Part 1 - React routing (`client/`)
Built on the Day 20 app (same navbar, theme and login/dashboard), with the routing extended.
```bash
cd client
npm install
npm run dev        # http://localhost:5173
```

### Exercise 1 - Nested routing (`client/src/App.jsx`)
```jsx
<Route path="students" element={<StudentsLayout />}>          // parent: shows the heading + <Outlet />
  <Route index element={<StudentList />} />                   // /students
  <Route path=":id" element={<StudentDetails />}>             // /students/4
    <Route index element={<StudentProfile />} />              // /students/4        (tab Profile)
    <Route path="marks" element={<StudentMarks />} />         // /students/4/marks  (tab Marks)
  </Route>
</Route>
```
A child route is displayed inside the `<Outlet />` of its parent, so the parent's heading (and here the student's name and the Profile/Marks tabs) stays on screen while only the inner part changes. `courses` is nested in the same way.

### Exercise 2 - Dynamic routing with the student ID
- `path=":id"` is a **URL parameter**: `/students/1`, `/students/2`... all use the same component.
- `const { id } = useParams()` reads it (always a **string**, hence `String(s.id) === id` in the code).
- An id that does not exist (`/students/99`, `/students/abc`) shows a "Student not found" message instead of crashing.
- Courses: `/courses/:courseId`, and its student list links to `/students/:id` (one dynamic page linking to another).

### Exercise 3 - Navigation between pages
| Tool | Used for | Where |
|---|---|---|
| `<Link to="/students/4">` | a link to another page (no page reload) | student list, course details |
| `<NavLink to=... end>` | a link that gets the class `active` when it matches | navbar, Profile / Marks tabs |
| `useNavigate()` | navigation from code: `navigate('/students')`, ``navigate(`/students/${id}`)``, `navigate(-1)` (back in the history) | Previous / Next / All students / Go back buttons |
| `<Navigate to=... replace />` | redirect while rendering | `ProtectedRoute`, `Login` |

### Try it
1. `/students` -> click a name -> the address becomes `/students/4`, the profile shows.
2. Click **Marks** (`/students/4/marks`) and use **Next student**, **Previous student** (disabled at the first and last student).
3. **Go back** uses the browser history. Type `/students/99` in the address bar: "Student not found".
4. `/courses` -> **Java Programming** -> click an enrolled student.

### Screenshots to take (`screenshots/`)
1. Student list. 2. Student details with the Profile tab (address `/students/4`). 3. The Marks tab. 4. "Student not found". 5. Course details.

---

## Part 2 - Node.js (`node-server/`)
Node.js runs JavaScript **outside the browser**, on the server or on your computer. Requirement: Node 20 or newer. These scripts use only built-in modules, so **no `npm install` is needed**.
```bash
cd node-server
```

### Exercise 4 - Basic server with the `http` module
```bash
node 01-http-server.js        # or: npm run http        -> http://localhost:3000
```
`http.createServer((req, res) => ...)` calls the function for every request; `res.writeHead(status, headers)` + `res.end(body)` send the answer. Open http://localhost:3000, `/about` and `/anything` (404). Stop with Ctrl+C.

### Exercise 5 - Understanding Node.js concepts
Run each script and compare with the output shown (it was produced on Linux: the operating system line and the path separator `\` instead of `/` will differ on your Windows computer).

**Modules** (`node 02-modules/modules.js`): a file is a module; `export` / `import` share code; **core modules** (`node:path`, `node:os`, `node:fs`, `node:http`) come with Node; **third-party** modules come from npm. There are two systems: **ES modules** (`import`, used here because `package.json` has `"type": "module"`) and **CommonJS** (`require`, `module.exports`, files ending `.cjs`; `node 02-modules/commonjs-example.cjs`).
```
Total: 259
Average: 86.33
Pass mark: 35
--- built-in modules ---
path.join: data/students/list.json
file extension: .pdf
operating system: linux
CPU cores > 0: true
Hello, CommonJS - commonjs-example.cjs
```

**npm** (Node Package Manager): installs packages from the npm registry and runs scripts.
| Command | Meaning |
|---|---|
| `npm init -y` | creates `package.json` |
| `npm install lodash` | downloads a package into `node_modules` and records it in `dependencies` |
| `npm install -D vitest` | development-only dependency |
| `npm install` | installs everything listed in `package.json` (after cloning a project) |
| `npm run http` | runs a script from the `scripts` section (`package.json` here has one for each exercise) |
`package-lock.json` pins the exact versions; `node_modules` is never committed to Git.

**Buffers** (`node 03-buffers.js`): raw binary data. Files and network packets arrive as buffers; `toString()` decodes them.
```
<Buffer 53 74 75 64 65 6e 74>
length in bytes: 7
as text: Student
as hex: 53747564656e74
as base64: U3R1ZGVudA==
first byte: 83 = S
alloc + write: <Buffer 48 69 00 00 00> "Hi..."
concat: Hello Node
"A" = 1 byte, "₹" (rupee sign) = 3 bytes
```

**Streams** (`node 04-streams.js`): data processed in chunks instead of all at once, so a 2 GB file needs only a few KB of memory. Types: Readable, Writable, Duplex, Transform; `pipeline` connects them and handles errors. (Chunk size is set to 16 bytes here only to make the chunks visible; the default is 64 KB.)
```
chunk 1: "Anitha Reddy - C"
chunk 2: "SE - 86.33\nRavi "
chunk 3: "Kumar - ECE - 72"
total chunks: 6
written output/sample-upper.txt:
ANITHA REDDY - CSE - 86.33
RAVI KUMAR - ECE - 72
SURESH BABU - IT - 65
PRIYA SHARMA - CSE - 88
```

**File system** (`node 05-fs.js`): read, write, append, list, inspect and delete files. Prefer the **asynchronous** versions (`fs/promises`) in servers because the synchronous ones block everything else while the disk works.
```
readFileSync, lines: 4
readFile, first line: Anitha Reddy - CSE - 86.33
notes.txt: "Line 1\nLine 2\n"
stat: size = 14 bytes, isFile = true , isDirectory = false
files in data/: [ 'sample.txt', 'students.json' ]
CSE students saved: Anitha Reddy, Priya Sharma, Divya Sree
error code: ENOENT (file not found)
notes.txt deleted
```

### Exercise 6 - A server that returns student information as JSON
```bash
node 06-students-server.js    # or: npm run students     -> http://localhost:3001
```
| Request | Result |
|---|---|
| `GET /students` | all 6 students (status 200) |
| `GET /students?department=CSE` | Anitha Reddy, Priya Sharma, Divya Sree |
| `GET /students/3` | one student (below) |
| `GET /students/99` | 404 `{ "error": "Student not found with id: 99" }` |
| any other path | 404 JSON error |
| `POST /students` | 405 JSON error |

`GET /students/3` returns, with the header `Content-Type: application/json; charset=utf-8`:
```json
{
  "id": 3,
  "name": "Suresh Babu",
  "department": "IT",
  "email": "suresh@example.com",
  "averageMarks": 65
}
```
The server sets `Access-Control-Allow-Origin: *` and answers the `OPTIONS` preflight request (204), so a React app running on another port could read it. Open the URLs in the browser or in Postman and take screenshots.

**Why Spring Boot for the real application?** This server shows what frameworks do underneath: parse the URL, pick a route, set headers and status codes, write JSON. Spring Boot (and Express for Node) add routing, validation, security, database access and much more.

### Screenshots to take for the Node part
1. The terminal output of `02-modules/modules.js`, `03-buffers.js`, `04-streams.js`, `05-fs.js`.
2. The browser showing http://localhost:3000.
3. Postman or the browser showing `http://localhost:3001/students` and `/students/3`, and the 404 for `/students/99`.

## Viva points
- **Nested vs dynamic route?** Nested: a child displayed inside its parent's `Outlet`. Dynamic: a path with a parameter (`:id`) read with `useParams`.
- **`Link` vs `<a>`?** `Link` changes the URL in the browser without reloading the page.
- **`navigate(-1)`?** Goes one step back in the history.
- **What is Node.js?** A JavaScript runtime built on Chrome's V8 engine with an event-driven, non-blocking I/O model.
- **Buffer vs stream?** A buffer is a block of bytes in memory; a stream moves data in chunks over time.
- **Synchronous vs asynchronous `fs`?** Synchronous blocks the whole process; asynchronous lets Node serve other requests meanwhile.
- **CommonJS vs ES modules?** `require`/`module.exports` (older, synchronous) vs `import`/`export` (the JavaScript standard).
