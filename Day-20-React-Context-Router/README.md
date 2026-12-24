# Day 20 - Context API and React Router

**Concepts:** client-side routing, Context API, authentication context, protected routes.

## Run
```bash
npm install          # installs React and react-router-dom
npm run dev          # http://localhost:5173
```
(React Router was added with `npm install react-router-dom`.)

## Exercises
| Exercise | Where |
|---|---|
| 1. Home, Student, Courses, About pages | `src/pages/` |
| 2. Navigation with React Router | `src/main.jsx` (`BrowserRouter`), `src/App.jsx` (`Routes` / `Route`), `src/components/Layout.jsx` (`NavLink`, `Outlet`) |
| 3. Context API | `src/context/ThemeContext.js`, `ThemeProvider.jsx`, `useTheme.js`: a light / dark theme used by the navbar button and by the CSS |
| 4. User authentication context | `src/context/AuthContext.js`, `AuthProvider.jsx`, `useAuth.js`: `user`, `login()`, `logout()` |
| 5. Protected route for the Student Dashboard | `src/components/ProtectedRoute.jsx`, used in `App.jsx` for `/dashboard` |

## Try it
1. Click **Student**, **Courses**, **About**: the address changes, the page does not reload, and the current link is highlighted.
2. Click **Dashboard** while logged out: you are sent to `/login` ("Please log in to open /dashboard").
3. Log in with `student / student123` (or `admin / admin123`): you land on the dashboard you asked for. A wrong password shows an error.
4. Refresh the page: you are still logged in (the user is kept in `localStorage`). Click **Logout**: back to the home page, and `/dashboard` is closed again.
5. Click **Dark mode**: the whole app changes theme; the button text and the page colours come from the same context.
6. Type a wrong address such as `/xyz`: the 404 page.

## How the pieces fit
```
main.jsx    <BrowserRouter>
App.jsx       <ThemeProvider>            <- context: theme
                <AuthProvider>           <- context: user, login, logout
                  <Routes>
                    <Route element={<Layout />}>   <- navbar + <Outlet/> (the page goes here)
                      index, students, courses, about, login
                      dashboard  -> <ProtectedRoute><Dashboard/></ProtectedRoute>
                      *          -> NotFound
```
- A **context** has three parts: `createContext()` (the channel), a **Provider** (puts a value in it), and `useContext()` (reads it; wrapped here in the hooks `useTheme` and `useAuth`).
- `useAuth()` works in the navbar, the login page, the home page, the dashboard and the route guard without passing props through any component in between.
- `NavLink` (a link that knows if it is active) and `Link` change the address **without** a page reload; a normal `<a href>` would reload the whole app.
- `ProtectedRoute` redirects with `<Navigate>` and remembers the wanted page in `state`; `Login` reads it with `useLocation()` and sends the user there with `useNavigate()`.

## Important: this is not real security
The check happens in the browser, so a user can change it with the developer tools. It only controls what the **interface** shows. Real protection must be on the server (for example Spring Security with JWT); on Day 22 the React app talks to the backend.
Also, the demo passwords in `AuthProvider.jsx` are only for this exercise: never keep passwords in front-end code in a real application.

## Screenshots to take (`screenshots/`)
1. Home page and the navbar with the active link.
2. The login page after clicking Dashboard while logged out (note the address `/login`).
3. The dashboard after logging in.
4. The dark theme.
5. The 404 page.

## Viva points
- **What is the Context API for?** Sharing data (theme, logged in user, language) with many components without passing props through every level (prop drilling).
- **Context vs props vs state?** State lives in one component; props pass it down one level at a time; context makes it available to a whole subtree.
- **Why a `useAuth` hook?** One place for the "must be inside the provider" check and shorter code.
- **What is `Outlet`?** The place in a parent route's element where the matching child route is displayed.
- **Why `Navigate` with `replace`?** The redirect replaces the history entry, so the Back button does not return to the protected page and bounce again.
- **Can a protected route replace server security?** No, see the note above.
