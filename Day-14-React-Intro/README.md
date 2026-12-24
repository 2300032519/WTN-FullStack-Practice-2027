# Day 14 - Introduction to React and Project Setup

**Concepts:** Node.js, npm, Vite, React project structure, components, JSX.

## Exercise 1 - Install Node.js and npm
1. Download the **LTS** version of Node.js from https://nodejs.org and install it (npm is installed with it).
   This Vite version needs Node.js **20.19 or newer** (or 22.12 or newer).
2. Check in a new terminal:
   ```bash
   node -v
   npm -v
   ```
   Take a screenshot of both versions (`screenshots/01-node-npm-versions.png`).

## Exercise 2 - Create a React application
The commands from the exercise create a new project with Vite (Create React App is deprecated):
```bash
npm create vite@latest student-react-app -- --template react
cd student-react-app
npm install
npm run dev
```
Open the address printed by `npm run dev` (normally http://localhost:5173) and take a screenshot of the default page.

This folder is the same kind of project, with the default page replaced by the Welcome component (Exercise 4). To run it:
```bash
npm install
npm run dev
```

## Exercise 3 - Understand the project structure
```
day-14-react-intro/
+-- package.json        project description, scripts and dependencies
+-- package-lock.json   exact versions that were installed (do not edit by hand)
+-- index.html          the ONE html page of the app
+-- vite.config.js      Vite settings (the React plugin)
+-- public/             static files served as they are (favicon.svg)
+-- src/                all application code
|   +-- main.jsx        entry point
|   +-- App.jsx         root component
|   +-- App.css         styles of App
|   +-- index.css       global styles
|   +-- components/
|       +-- Welcome.jsx the component of Exercise 4
+-- node_modules/       installed libraries (created by npm install, never committed to Git)
```
| File / folder | What it is |
|---|---|
| `package.json` | name, `scripts` (`npm run dev` starts the dev server, `npm run build` creates the production files in `dist/`, `npm run lint` checks the code, `npm run preview` serves the build), `dependencies` (`react`, `react-dom`) and `devDependencies` (tools only needed for development: `vite`, the React plugin for Vite, the linter). |
| `src/` | The code you write. Everything starts in `main.jsx`. |
| `public/` | Files that are copied unchanged (icons, robots.txt). Referenced from the root, for example `/favicon.svg`. Files that your code imports (images) go to `src/assets/` instead. (The default Vite template also has an `assets` folder with the logo images; they are not needed here.) |
| `App.jsx` | The root component. Other components are placed inside it, forming a component tree. |
| `main.jsx` | `createRoot(document.getElementById('root')).render(<App />)` connects React to the `<div id="root">` of `index.html`. `StrictMode` is a development helper that warns about unsafe code. |
| `index.html` | Contains `<div id="root"></div>` and `<script type="module" src="/src/main.jsx">`. React fills the root div; the page is never reloaded (single page application). |

How it runs: browser loads `index.html` -> loads `main.jsx` -> `main.jsx` renders `<App />` -> `App` renders `<Welcome />` -> the browser shows the result. During `npm run dev`, a saved change appears in the browser immediately (hot module replacement).

## Exercise 4 - Welcome component
`src/components/Welcome.jsx` displays student information (id, name, roll number, department, year, college, CGPA).
JSX points used in it:
- a component is a function with a **capital first letter** that returns JSX;
- `{ }` insert JavaScript expressions (`{student.name}`, `{today}`, a ternary `? :`);
- `className` instead of `class`;
- JSX comments are written `{/* ... */}`;
- a component must return **one** parent element (here `<section>`; a fragment `<>...</>` also works);
- `export default` + `import` connect files.

## Screenshots to take (`screenshots/`)
1. `node -v` and `npm -v`.
2. The terminal running `npm run dev`.
3. The browser showing the Welcome component.
4. The folder structure in VS Code.

## Viva points
- **What is React?** A JavaScript library for building user interfaces from reusable components.
- **What is JSX?** A syntax extension that looks like HTML; the build tool converts it into JavaScript function calls.
- **Vite vs Create React App?** Vite starts instantly and builds faster; CRA is deprecated.
- **What does `npm install` do?** Reads `package.json` (and the lock file) and downloads the dependencies into `node_modules`.
- **Why is `node_modules` not pushed to GitHub?** It is large and can be recreated with `npm install` (the project's `.gitignore` excludes it).
