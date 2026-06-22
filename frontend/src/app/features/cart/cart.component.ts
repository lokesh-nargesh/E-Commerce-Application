import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { CartService } from '../../core/services/cart.service';
import { CouponService } from '../../core/services/coupon.service';

@Component({
  selector: 'app-cart',
  templateUrl: './cart.component.html',
  styleUrls: []
})
export class CartComponent implements OnInit {
  cart: any = null;
  loading: boolean = false;
  
  // Coupon variables
  couponCode: string = '';
  appliedCoupon: any = null;
  validatingCoupon: boolean = false;

  constructor(
    private cartService: CartService,
    private couponService: CouponService,
    private snackBar: MatSnackBar,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadCart();
  }

  loadCart(): void {
    this.loading = true;
    this.cartService.getCart().subscribe({
      next: (data) => {
        this.cart = data;
        this.loading = false;
        this.recalculateWithCoupon();
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Could not load cart.', 'Close', { duration: 3000 });
      }
    });
  }

  updateQuantity(item: any, newQty: number): void {
    if (newQty < 1) return;
    if (newQty > item.stockQuantity) {
      this.snackBar.open(`Only ${item.stockQuantity} units available.`, 'OK', { duration: 2000 });
      return;
    }

    this.cartService.updateQuantity(item.cartItemId, newQty).subscribe({
      next: (data) => {
        this.cart = data;
        this.recalculateWithCoupon();
      }
    });
  }

  removeItem(item: any): void {
    this.cartService.removeItem(item.cartItemId).subscribe({
      next: (data) => {
        this.cart = data;
        this.recalculateWithCoupon();
        this.snackBar.open(`${item.productName} removed from cart.`, 'OK', { duration: 2000 });
      }
    });
  }

  clearCart(): void {
    this.cartService.clearCart().subscribe({
      next: () => {
        this.cart = { items: [], subtotal: 0, discount: 0, tax: 0, deliveryCharge: 0, finalAmount: 0 };
        this.appliedCoupon = null;
        this.couponCode = '';
        this.snackBar.open('Shopping cart cleared.', 'OK', { duration: 2000 });
      }
    });
  }

  applyCoupon(): void {
    if (!this.couponCode.trim()) return;

    this.validatingCoupon = true;
    const amountToCheck = this.cart.subtotal - this.cart.discount;

    this.couponService.validateCoupon(this.couponCode.trim(), amountToCheck).subscribe({
      next: (coupon) => {
        this.appliedCoupon = coupon;
        this.validatingCoupon = false;
        this.recalculateWithCoupon();
        this.snackBar.open(`Coupon ${coupon.code} applied successfully!`, 'OK', { duration: 2000 });
      },
      error: (err) => {
        this.validatingCoupon = false;
        this.appliedCoupon = null;
        this.snackBar.open(err.error?.message || 'Invalid coupon code', 'Close', { duration: 3000 });
      }
    });
  }

  removeCoupon(): void {
    this.appliedCoupon = null;
    this.couponCode = '';
    this.recalculateWithCoupon();
  }

  recalculateWithCoupon(): void {
    if (!this.cart || this.cart.items.length === 0) return;

    // Reset pricing with base cart values
    const baseDiscountedSubtotal = this.cart.subtotal - this.cart.discount;
    let couponValue = 0;

    if (this.appliedCoupon) {
      if (this.appliedCoupon.type === 'PERCENTAGE') {
        couponValue = (baseDiscountedSubtotal * this.appliedCoupon.value) / 100;
      } else {
        couponValue = this.appliedCoupon.value;
      }
      if (couponValue > baseDiscountedSubtotal) {
        couponValue = baseDiscountedSubtotal;
      }
    }

    const netSubtotal = baseDiscountedSubtotal - couponValue;
    const tax = netSubtotal * 0.05;
    
    let delivery = 0;
    if (netSubtotal > 0 && netSubtotal < 500) {
      delivery = 40.00;
    }

    this.cart.discountApplied = this.cart.discount + couponValue;
    this.cart.tax = tax;
    this.cart.deliveryCharge = delivery;
    this.cart.finalAmount = netSubtotal + tax + delivery;
  }

  checkout(): void {
    // Save coupon in local storage to access during order placement
    if (this.appliedCoupon) {
      localStorage.setItem('checkoutCoupon', this.appliedCoupon.code);
    } else {
      localStorage.removeItem('checkoutCoupon');
    }
    this.router.navigate(['/checkout']);
  }
}
