import { AfterContentChecked, AfterContentInit, AfterViewChecked, AfterViewInit, Component, DoCheck, Input, OnChanges, OnDestroy, OnInit, SimpleChanges } from '@angular/core';

@Component({
  selector: 'app-lifecycle-child',
  template: `<p>Current student: <b>{{ studentName }}</b></p><ng-content />`,
})
export class LifecycleChild implements OnChanges, OnInit, DoCheck, AfterContentInit,
  AfterContentChecked, AfterViewInit, AfterViewChecked, OnDestroy {
  @Input() studentName = '';
  private timer?: ReturnType<typeof setInterval>;

  ngOnChanges(changes: SimpleChanges) {
    const c = changes['studentName'];
    console.log(`ngOnChanges: ${c.previousValue ?? '(none)'} -> ${c.currentValue}`);
  }
  ngOnInit() {
    console.log('ngOnInit');
    this.timer = setInterval(() => console.log('timer running'), 3000);
  }
  ngDoCheck() { console.log('ngDoCheck'); }
  ngAfterContentInit() { console.log('ngAfterContentInit'); }
  ngAfterContentChecked() { console.log('ngAfterContentChecked'); }
  ngAfterViewInit() { console.log('ngAfterViewInit'); }
  ngAfterViewChecked() { console.log('ngAfterViewChecked'); }
  ngOnDestroy() {
    clearInterval(this.timer);
    console.log('ngOnDestroy: timer cleared');
  }
}
