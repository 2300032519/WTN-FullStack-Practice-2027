# Day 28 - Angular Lifecycle Methods

## Run
    cd src/student-angular-app
    npm install
    npx ng serve -o

Go to "Lifecycle Methods" at the bottom of the page and open the console (F12).

## Hooks
| Hook | Runs |
|---|---|
| ngOnChanges | before ngOnInit, and whenever an input changes |
| ngOnInit | once, after the first inputs are set |
| ngDoCheck | on every change detection run |
| ngAfterContentInit | once, after projected content is initialised |
| ngAfterContentChecked | after each check of projected content |
| ngAfterViewInit | once, after the component's view is initialised |
| ngAfterViewChecked | after each check of the view |
| ngOnDestroy | just before the component is removed |

## Exercises
- `ngOnInit` loads student records (`lifecycle-demo`)
- `ngOnChanges` tracks the `studentName` input (`lifecycle-child`)
- `ngOnDestroy` clears a timer
- Every hook writes to `console.log`

## Screenshots
Add to `screenshots/`: console on load, after "Change student", and after "Destroy child".
