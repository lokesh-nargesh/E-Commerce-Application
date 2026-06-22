import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { CartService } from '../../core/services/cart.service';
import { AddressService } from '../../core/services/address.service';
import { OrderService } from '../../core/services/order.service';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';

@Component({
  selector: 'app-checkout',
  templateUrl: './checkout.component.html',
  styleUrls: []
})
export class CheckoutComponent implements OnInit {
  cart: any = null;
  addresses: any[] = [];
  selectedAddressId: number | null = null;
  loading: boolean = false;
  placingOrder: boolean = false;
  
  // Checkout Wizard steps: 'address' | 'summary' | 'payment'
  currentStep: string = 'address';
  
  // New address form
  showAddressForm: boolean = false;
  addressForm!: FormGroup;

  // Payment variables
  paymentMethod: string = 'COD'; // default
  upiId: string = '';
  cardNumber: string = '';
  cvv: string = '';
  expiryDate: string = '';
  couponCode: string = '';

  constructor(
    private cartService: CartService,
    private addressService: AddressService,
    private orderService: OrderService,
    private fb: FormBuilder,
    private snackBar: MatSnackBar,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadCart();
    this.loadAddresses();
    this.couponCode = localStorage.getItem('checkoutCoupon') || '';

    this.addressForm = this.fb.group({
      houseNumber: ['', [Validators.required]],
      street: ['', [Validators.required]],
      landmark: [''],
      city: ['', [Validators.required]],
      state: ['', [Validators.required]],
      pincode: ['', [Validators.required, Validators.pattern('^[0-9]{6}$')]],
      isDefault: [false]
    });
  }

  loadCart(): void {
    this.cartService.getCart().subscribe({
      next: (data) => {
        this.cart = data;
        if (!data.items || data.items.length === 0) {
          this.snackBar.open('Your cart is empty. Cannot checkout.', 'OK', { duration: 3000 });
          this.router.navigate(['/cart']);
        }
      }
    });
  }

  loadAddresses(): void {
    this.addressService.getAddresses().subscribe({
      next: (data) => {
        this.addresses = data;
        // Auto select default address if it exists
        const defaultAddr = data.find(a => a.isDefault);
        if (defaultAddr) {
          this.selectedAddressId = defaultAddr.id;
        } else if (data.length > 0) {
          this.selectedAddressId = data[0].id;
        }
      }
    });
  }

  saveAddress(): void {
    if (this.addressForm.invalid) return;

    this.addressService.createAddress(this.addressForm.value).subscribe({
      next: (newAddr) => {
        this.snackBar.open('Address saved successfully!', 'OK', { duration: 2000 });
        this.showAddressForm = false;
        this.addressForm.reset({ isDefault: false });
        this.loadAddresses();
        this.selectedAddressId = newAddr.id;
      },
      error: () => {
        this.snackBar.open('Failed to save address.', 'Close', { duration: 2500 });
      }
    });
  }

  nextStep(step: string): void {
    if (step === 'summary' && !this.selectedAddressId) {
      this.snackBar.open('Please select or add a delivery address.', 'OK', { duration: 2500 });
      return;
    }
    this.currentStep = step;
  }

  onSubmitOrder(): void {
    if (!this.selectedAddressId) {
      this.snackBar.open('Delivery address is missing.', 'OK', { duration: 2000 });
      return;
    }

    // Client-side mock payment validation
    if (this.paymentMethod === 'UPI') {
      if (!this.upiId.trim() || !this.upiId.includes('@')) {
        this.snackBar.open('Please enter a valid mock UPI ID containing "@" (e.g. user@okhdfc)', 'OK', { duration: 3000 });
        return;
      }
    } else if (this.paymentMethod === 'CARD') {
      if (this.cardNumber.trim().length !== 16 || this.cvv.trim().length !== 3 || !this.expiryDate.trim()) {
        this.snackBar.open('Please enter a valid 16-digit card number and a 3-digit CVV.', 'OK', { duration: 3000 });
        return;
      }
    }

    this.placingOrder = true;
    const orderRequest = {
      addressId: this.selectedAddressId,
      couponCode: this.couponCode,
      paymentMethod: this.paymentMethod,
      upiId: this.upiId,
      cardNumber: this.cardNumber,
      cvv: this.cvv,
      expiryDate: this.expiryDate
    };

    this.orderService.placeOrder(orderRequest).subscribe({
      next: (order) => {
        this.placingOrder = false;
        localStorage.removeItem('checkoutCoupon');
        this.snackBar.open(`Order #${order.id} placed successfully!`, 'View Order', { duration: 4000 })
          .onAction().subscribe(() => this.router.navigate(['/orders']));
        this.router.navigate(['/orders']);
      },
      error: (err) => {
        this.placingOrder = false;
        this.snackBar.open(err.error?.message || 'Order placement failed. Check items or mock details.', 'Close', { duration: 4000 });
      }
    });
  }
}
