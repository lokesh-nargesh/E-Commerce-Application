import { Component, OnInit, OnDestroy } from '@angular/core';
import { Router } from '@angular/router';
import { Subscription } from 'rxjs';
import { AuthService } from '../../../core/services/auth.service';
import { CartService } from '../../../core/services/cart.service';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-navbar',
  templateUrl: './navbar.component.html',
  styleUrls: []
})
export class NavbarComponent implements OnInit, OnDestroy {
  searchQuery: string = '';
  cartCount: number = 0;
  notificationCount: number = 0;
  currentUser: any = null;

  private subscriptions: Subscription = new Subscription();

  constructor(
    public authService: AuthService,
    private cartService: CartService,
    private notificationService: NotificationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    // Subscribe to current user context
    this.subscriptions.add(
      this.authService.currentUser$.subscribe(user => {
        this.currentUser = user;
        if (user && user.role === 'CUSTOMER') {
          this.loadCartAndNotifications();
        } else {
          this.cartCount = 0;
          this.notificationCount = 0;
        }
      })
    );

    // Subscribe to cart badge count updates
    this.subscriptions.add(
      this.cartService.cartItemCount$.subscribe(count => {
        this.cartCount = count;
      })
    );

    // Subscribe to notification count updates
    this.subscriptions.add(
      this.notificationService.unreadCount$.subscribe(count => {
        this.notificationCount = count;
      })
    );
  }

  loadCartAndNotifications(): void {
    this.cartService.getCart().subscribe();
    this.notificationService.getUnreadCount().subscribe();
  }

  onSearch(): void {
    if (this.searchQuery.trim()) {
      this.router.navigate(['/products'], { queryParams: { search: this.searchQuery.trim() } });
    }
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
  }
}
