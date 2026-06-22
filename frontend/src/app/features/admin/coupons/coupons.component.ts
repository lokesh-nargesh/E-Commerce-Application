import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { CouponService } from '../../../core/services/coupon.service';

@Component({
  selector: 'app-admin-coupons',
  templateUrl: './coupons.component.html',
  styleUrls: []
})
export class AdminCouponsComponent implements OnInit {
  coupons: any[] = [];
  loading: boolean = false;
  
  // Forms
  couponForm!: FormGroup;
  showForm: boolean = false;

  constructor(
    private couponService: CouponService,
    private fb: FormBuilder,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadCoupons();

    this.couponForm = this.fb.group({
      code: ['', [Validators.required]],
      type: ['PERCENTAGE', [Validators.required]],
      value: [null, [Validators.required, Validators.min(0.01)]],
      expiryDate: ['', [Validators.required]],
      minOrderAmount: [0, [Validators.required, Validators.min(0)]],
      usageLimit: [1, [Validators.required, Validators.min(1)]]
    });
  }

  loadCoupons(): void {
    this.loading = true;
    this.couponService.getCoupons().subscribe({
      next: (data) => {
        this.coupons = data;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Could not load coupons catalog.', 'Close', { duration: 3000 });
      }
    });
  }

  saveCoupon(): void {
    if (this.couponForm.invalid) return;

    this.couponService.createCoupon(this.couponForm.value).subscribe({
      next: () => {
        this.snackBar.open('Coupon created successfully!', 'OK', { duration: 2000 });
        this.showForm = false;
        this.couponForm.reset({ type: 'PERCENTAGE', minOrderAmount: 0, usageLimit: 1 });
        this.loadCoupons();
      },
      error: (err) => {
        this.snackBar.open(err.error?.message || 'Could not create coupon.', 'Close', { duration: 3000 });
      }
    });
  }

  deleteCoupon(id: number): void {
    if (confirm('Delete this coupon code? Customers will no longer be able to use it.')) {
      this.couponService.deleteCoupon(id).subscribe({
        next: () => {
          this.snackBar.open('Coupon deleted successfully.', 'OK', { duration: 2000 });
          this.loadCoupons();
        }
      });
    }
  }
}
