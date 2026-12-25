# Day 25 - Angular Components and Data Binding

## Run
    cd src/student-angular-app
    npm install
    npx ng serve -o

## What is covered
- StudentComponent: `app/student/`
- Interpolation: `{{ students.length }}`
- Property binding: `[disabled]`, `[href]`, `[student]`
- Event binding: `(click)="select(s)"`
- Two-way binding: `[(ngModel)]` (needs `FormsModule`)
- Student Profile: `app/student-profile/`, shown for the selected student

## Screenshots
Add to `screenshots/`: the page, a profile after clicking View, and the profile updating while you edit the name.
