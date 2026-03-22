import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { DEMO_CARDS } from './core/models/demo-cards';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
  protected readonly navigation = [
    { label: 'Overview', path: '/', exact: true },
    { label: 'Authorize', path: '/authorize', exact: false },
    { label: 'Transactions', path: '/transactions', exact: false }
  ];

  protected readonly demoCards = DEMO_CARDS;
}
