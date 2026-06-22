import { Component, OnInit } from '@angular/core';
import { ProductService } from '../../core/services/product.service';
import { CategoryService } from '../../core/services/category.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: []
})
export class HomeComponent implements OnInit {
  categories: any[] = [];
  featuredProducts: any[] = [];
  newArrivals: any[] = [];
  loadingProducts: boolean = false;

  constructor(
    private productService: ProductService,
    private categoryService: CategoryService
  ) {}

  ngOnInit(): void {
    this.loadCategories();
    this.loadFeaturedProducts();
    this.loadNewArrivals();
  }

  loadCategories(): void {
    this.categoryService.getCategories().subscribe({
      next: (data) => {
        this.categories = data.slice(0, 6);
      }
    });
  }

  loadFeaturedProducts(): void {
    this.loadingProducts = true;
    this.productService.getProducts({ sortBy: 'rating', page: 0, size: 4 }).subscribe({
      next: (page) => {
        this.featuredProducts = page.content;
        this.loadingProducts = false;
      },
      error: () => {
        this.loadingProducts = false;
      }
    });
  }

  loadNewArrivals(): void {
    this.productService.getProducts({ sortBy: 'newest', page: 0, size: 4 }).subscribe({
      next: (page) => {
        this.newArrivals = page.content;
      }
    });
  }
}
