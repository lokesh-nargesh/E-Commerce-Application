import { Component } from '@angular/core';

@Component({
  selector: 'app-footer',
  template: `
    <footer class="bg-dark text-white pt-5 pb-4 mt-auto">
      <div class="container text-center text-md-start">
        <div class="row text-center text-md-start">
          <!-- Col 1: About -->
          <div class="col-md-3 col-lg-3 col-xl-3 mx-auto mt-3">
            <h5 class="text-uppercase mb-4 font-weight-bold text-warning">General Store</h5>
            <p>Your local trusted general store, digitised. Order daily fresh vegetables, grocery staples, household products, snacks, and beverages online. Fast checkout & doorstep delivery.</p>
          </div>

          <!-- Col 2: Categories -->
          <div class="col-md-2 col-lg-2 col-xl-2 mx-auto mt-3">
            <h5 class="text-uppercase mb-4 font-weight-bold text-warning">Products</h5>
            <p><a routerLink="/products" [queryParams]="{categoryId: 1}" class="text-white text-decoration-none">Grocery Staples</a></p>
            <p><a routerLink="/products" [queryParams]="{categoryId: 2}" class="text-white text-decoration-none">Fresh Beverages</a></p>
            <p><a routerLink="/products" [queryParams]="{categoryId: 3}" class="text-white text-decoration-none">Personal Care</a></p>
            <p><a routerLink="/products" [queryParams]="{categoryId: 4}" class="text-white text-decoration-none">Snacks & Foods</a></p>
          </div>

          <!-- Col 3: Quick Links -->
          <div class="col-md-3 col-lg-2 col-xl-2 mx-auto mt-3">
            <h5 class="text-uppercase mb-4 font-weight-bold text-warning">Quick Links</h5>
            <p><a routerLink="/profile" class="text-white text-decoration-none">My Account</a></p>
            <p><a routerLink="/orders" class="text-white text-decoration-none">My Orders</a></p>
            <p><a routerLink="/wishlist" class="text-white text-decoration-none">Wishlist</a></p>
            <p><a routerLink="/cart" class="text-white text-decoration-none">Shopping Cart</a></p>
          </div>

          <!-- Col 4: Contact -->
          <div class="col-md-4 col-lg-3 col-xl-3 mx-auto mt-3">
            <h5 class="text-uppercase mb-4 font-weight-bold text-warning">Contact</h5>
            <p><i class="fas fa-home mr-3"></i> 123 Store Lane, City Centre</p>
            <p><i class="fas fa-envelope mr-3"></i> support&#64;generalstore.com</p>
            <p><i class="fas fa-phone mr-3"></i> +91 99999 99999</p>
          </div>
        </div>

        <hr class="mb-4">

        <div class="row align-items-center">
          <div class="col-md-7 col-lg-8 text-center text-md-start">
            <p class="mb-0">© 2026 General Store. Built for Final Year College Project Demo. All Rights Reserved.</p>
          </div>
          <div class="col-md-5 col-lg-4 text-center text-md-end">
            <span class="badge-custom badge-info">FOSS Tech Stack</span>
          </div>
        </div>
      </div>
    </footer>
  `,
  styles: [`
    footer {
      background-color: #0f172a !important;
      font-size: 0.9rem;
    }
    a:hover {
      color: #ffc107 !important;
    }
  `]
})
export class FooterComponent {}
