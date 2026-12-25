# Day 24 - Angular Overview and Angular CLI

## Run (Node.js required)
    npm install -g @angular/cli@21
    cd src/student-angular-app
    npm install
    ng serve -o        # http://localhost:4200

The project was created with `ng new student-angular-app`.

## Project structure
- `src/`: application source code
- `src/app/`: components, config and routes
- `public/`: static files (newer Angular uses this in place of `src/assets`)
- `angular.json`: build and serve settings
- `package.json`: dependencies and scripts
- `src/main.ts`: entry point, bootstraps the `App` component

## Components
Header, Footer, Home and Student, all standalone and used in `app.html`.
The Student component lists sample records with `@for`.

## Screenshots
Add to `screenshots/`: the `ng serve` terminal and the page in the browser.
