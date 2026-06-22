import { Component, Input, OnInit } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { CartService } from '../../../core/services/cart.service';
import { WishlistService } from '../../../core/services/wishlist.service';
import { AuthService } from '../../../core/services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-product-card',
  templateUrl: './product-card.component.html',
  styleUrls: []
})
export class ProductCardComponent implements OnInit {
  @Input() product: any;
  inWishlist: boolean = false;

  constructor(
    private cartService: CartService,
    private wishlistService: WishlistService,
    private authService: AuthService,
    private snackBar: MatSnackBar,
    private router: Router
  ) {}

  ngOnInit(): void {
    if (this.authService.isLoggedIn() && !this.authService.isAdmin()) {
      this.wishlistService.checkWishlist(this.product.id).subscribe({
        next: (exists) => this.inWishlist = exists,
        error: () => this.inWishlist = false
      });
    }
  }

  addToCart(event: Event): void {
    event.stopPropagation(); // Prevent product detail navigation
    
    if (!this.authService.isLoggedIn()) {
      this.snackBar.open('Please sign in to add items to your cart', 'Sign In', { duration: 3000 })
        .onAction().subscribe(() => this.router.navigate(['/login']));
      return;
    }

    if (this.authService.isAdmin()) {
      this.snackBar.open('Administrators cannot place orders.', 'OK', { duration: 2500 });
      return;
    }

    this.cartService.addItem(this.product.id, 1).subscribe({
      next: () => {
        this.snackBar.open(`${this.product.name} added to cart!`, 'View Cart', { duration: 3000 })
          .onAction().subscribe(() => this.router.navigate(['/cart']));
      },
      error: (err) => {
        this.snackBar.open(err.error?.message || 'Failed to add item to cart', 'Close', { duration: 3000 });
      }
    });
  }

  toggleWishlist(event: Event): void {
    event.stopPropagation();
    
    if (!this.authService.isLoggedIn()) {
      this.snackBar.open('Please sign in to save items to your wishlist', 'Sign In', { duration: 3000 })
        .onAction().subscribe(() => this.router.navigate(['/login']));
      return;
    }

    if (this.inWishlist) {
      this.wishlistService.removeFromWishlist(this.product.id).subscribe({
        next: () => {
          this.inWishlist = false;
          this.snackBar.open('Removed from wishlist', 'OK', { duration: 2000 });
        }
      });
    } else {
      this.wishlistService.addToWishlist(this.product.id).subscribe({
        next: () => {
          this.inWishlist = true;
          this.snackBar.open('Added to wishlist!', 'View', { duration: 3000 })
            .onAction().subscribe(() => this.router.navigate(['/wishlist']));
        }
      });
    }
  }

  viewProduct(): void {
    this.router.navigate(['/products', this.product.id]);
  }
}
