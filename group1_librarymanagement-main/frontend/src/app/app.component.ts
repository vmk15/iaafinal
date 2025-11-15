import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

// Root-Komponente
@Component({
    selector: 'app-root',
    standalone: true,
    // Angular-Module und Router-Komponenten
    imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
    // Template und Styles
    templateUrl: './app.component.html',
    styleUrls: ['./app.component.css']
})
export class AppComponent {}