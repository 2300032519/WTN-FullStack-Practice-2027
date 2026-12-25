# Day 27 - Nested Components and Component Communication

## Run
    cd src/student-angular-app
    npm install
    npx ng serve -o

The new section, "Parent Component", is at the bottom of the page.

## Exercises
1. `app/parent/` and `app/child/`: ParentComponent and ChildComponent (classes `Parent`, `Child`)
2. Parent to child: `[student]` with `@Input`
3. Child to parent: `@Output studentSelected` with `EventEmitter`
4. `app/student-card/`: reusable StudentCard
5. Parent displays one card per student with `@for`

## Screenshots
Add to `screenshots/`: before selecting, and after selecting a card.
