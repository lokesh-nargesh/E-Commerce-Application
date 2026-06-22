import { Component, OnInit } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AuthService } from '../../core/services/auth.service';
import { AddressService } from '../../core/services/address.service';
import { NotificationService } from '../../core/services/notification.service';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: []
})
export class ProfileComponent implements OnInit {
  activeTab: string = 'details'; // default
  
  // User profile
  currentUser: any = null;
  profileForm!: FormGroup;
  savingProfile: boolean = false;

  // Addresses
  addresses: any[] = [];
  addressForm!: FormGroup;
  showAddressForm: boolean = false;
  editingAddressId: number | null = null;

  // Notifications
  notifications: any[] = [];

  constructor(
    public authService: AuthService,
    private addressService: AddressService,
    private notificationService: NotificationService,
    private fb: FormBuilder,
    private snackBar: MatSnackBar,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.currentUser = this.authService.currentUserValue;
    
    this.profileForm = this.fb.group({
      name: [this.currentUser?.name || '', [Validators.required]],
      email: [{ value: this.currentUser?.email || '', disabled: true }],
      mobileNumber: [this.currentUser?.mobileNumber || '', [Validators.required, Validators.pattern('^[0-9]{10}$')]]
    });

    this.addressForm = this.fb.group({
      houseNumber: ['', [Validators.required]],
      street: ['', [Validators.required]],
      landmark: [''],
      city: ['', [Validators.required]],
      state: ['', [Validators.required]],
      pincode: ['', [Validators.required, Validators.pattern('^[0-9]{6}$')]],
      isDefault: [false]
    });

    // Check if redirecting directly to a specific tab
    this.route.queryParams.subscribe(params => {
      if (params['tab']) {
        this.activeTab = params['tab'];
      }
    });

    this.loadAddresses();
    this.loadNotifications();
  }

  loadAddresses(): void {
    this.addressService.getAddresses().subscribe({
      next: (data) => this.addresses = data
    });
  }

  loadNotifications(): void {
    this.notificationService.getNotifications().subscribe({
      next: (data) => this.notifications = data
    });
  }

  saveProfile(): void {
    if (this.profileForm.invalid) return;

    this.savingProfile = true;
    // Simulate API save profile
    setTimeout(() => {
      this.savingProfile = false;
      const cached = JSON.parse(localStorage.getItem('currentUser') || '{}');
      cached.name = this.profileForm.value.name;
      cached.mobileNumber = this.profileForm.value.mobileNumber;
      localStorage.setItem('currentUser', JSON.stringify(cached));
      this.snackBar.open('Profile details updated successfully!', 'OK', { duration: 2500 });
    }, 1000);
  }

  editAddress(addr: any): void {
    this.editingAddressId = addr.id;
    this.showAddressForm = true;
    this.addressForm.patchValue({
      houseNumber: addr.houseNumber,
      street: addr.street,
      landmark: addr.landmark,
      city: addr.city,
      state: addr.state,
      pincode: addr.pincode,
      isDefault: addr.isDefault
    });
  }

  saveAddress(): void {
    if (this.addressForm.invalid) return;

    if (this.editingAddressId) {
      this.addressService.updateAddress(this.editingAddressId, this.addressForm.value).subscribe({
        next: () => {
          this.snackBar.open('Address updated successfully!', 'OK', { duration: 2000 });
          this.resetAddressForm();
          this.loadAddresses();
        }
      });
    } else {
      this.addressService.createAddress(this.addressForm.value).subscribe({
        next: () => {
          this.snackBar.open('Address saved successfully!', 'OK', { duration: 2000 });
          this.resetAddressForm();
          this.loadAddresses();
        }
      });
    }
  }

  deleteAddress(id: number): void {
    if (confirm('Delete this shipping address?')) {
      this.addressService.deleteAddress(id).subscribe({
        next: () => {
          this.snackBar.open('Address deleted.', 'OK', { duration: 2000 });
          this.loadAddresses();
        }
      });
    }
  }

  resetAddressForm(): void {
    this.showAddressForm = false;
    this.editingAddressId = null;
    this.addressForm.reset({ isDefault: false });
  }

  markAsRead(nId: number): void {
    this.notificationService.markRead(nId).subscribe({
      next: () => this.loadNotifications()
    });
  }

  markAllAsRead(): void {
    this.notificationService.markAllRead().subscribe({
      next: () => {
        this.snackBar.open('All alerts marked read.', 'OK', { duration: 2000 });
        this.loadNotifications();
      }
    });
  }
}
