import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ProductService } from '../../../core/services/product.service';
import { CartService } from '../../../core/services/cart.service';
import { ReviewService } from '../../../core/services/review.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-product-detail',
  templateUrl: './product-detail.component.html',
  styleUrls: []
})
export class ProductDetailComponent implements OnInit {
  product: any = null;
  reviews: any[] = [];
  quantity: number = 1;
  loading: boolean = false;
  
  // Review submission
  newRating: number = 5;
  newComment: string = '';
  submittingReview: boolean = false;

  constructor(
    private route: ActivatedRoute,
    private productService: ProductService,
    private cartService: CartService,
    private reviewService: ReviewService,
    public authService: AuthService,
    private snackBar: MatSnackBar,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const id = +params['id'];
      if (id) {
        this.loadProductDetails(id);
      }
    });
  }

  loadProductDetails(id: number): void {
    this.loading = true;
    this.productService.getProductById(id).subscribe({
      next: (data) => {
        this.product = data;
        this.loadReviews(id);
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Product not found.', 'Close', { duration: 3000 });
        this.router.navigate(['/products']);
      }
    });
  }

  loadReviews(productId: number): void {
    this.reviewService.getProductReviews(productId).subscribe({
      next: (data) => this.reviews = data
    });
  }

  incrementQuantity(): void {
    if (this.quantity < this.product.stockQuantity) {
      this.quantity++;
    }
  }

  decrementQuantity(): void {
    if (this.quantity > 1) {
      this.quantity--;
    }
  }

  addToCart(): void {
    if (!this.authService.isLoggedIn()) {
      this.snackBar.open('Please sign in to add items to your cart', 'Sign In', { duration: 3000 })
        .onAction().subscribe(() => this.router.navigate(['/login']));
      return;
    }

    if (this.authService.isAdmin()) {
      this.snackBar.open('Administrators cannot place orders.', 'OK', { duration: 2500 });
      return;
    }

    this.cartService.addItem(this.product.id, this.quantity).subscribe({
      next: () => {
        this.snackBar.open(`${this.product.name} added to cart!`, 'View Cart', { duration: 3000 })
          .onAction().subscribe(() => this.router.navigate(['/cart']));
      },
      error: (err) => {
        this.snackBar.open(err.error?.message || 'Failed to add item to cart', 'Close', { duration: 3000 });
      }
    });
  }

  submitReview(): void {
    if (!this.newComment.trim()) return;

    this.submittingReview = true;
    const reviewData = {
      productId: this.product.id,
      rating: this.newRating,
      comment: this.newComment
    };

    this.reviewService.addReview(reviewData).subscribe({
      next: () => {
        this.submittingReview = false;
        this.newComment = '';
        this.snackBar.open('Review posted successfully!', 'OK', { duration: 2000 });
        this.loadProductDetails(this.product.id); // Reload product details for average ratings
      },
      error: (err) => {
        this.submittingReview = false;
        this.snackBar.open(err.error?.message || 'Could not post review. Have you already reviewed this item?', 'Close', { duration: 3000 });
      }
    });
  }
}
