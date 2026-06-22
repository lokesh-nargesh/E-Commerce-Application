import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Subscription } from 'rxjs';
import { ProductService } from '../../../core/services/product.service';
import { CategoryService } from '../../../core/services/category.service';

@Component({
  selector: 'app-product-list',
  templateUrl: './product-list.component.html',
  styleUrls: []
})
export class ProductListComponent implements OnInit, OnDestroy {
  products: any[] = [];
  categories: any[] = [];
  subcategories: any[] = [];
  
  // Filter variables
  searchQuery: string = '';
  selectedCategoryId: number | null = null;
  selectedSubcategoryId: number | null = null;
  minPrice: number | null = null;
  maxPrice: number | null = null;
  sortBy: string = 'name'; // default
  
  // Pagination
  currentPage: number = 0;
  pageSize: number = 8;
  totalElements: number = 0;
  
  loading: boolean = false;
  private subscriptions: Subscription = new Subscription();

  constructor(
    private productService: ProductService,
    private categoryService: CategoryService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.loadCategories();
    
    // Subscribe to URL query parameters
    this.subscriptions.add(
      this.route.queryParams.subscribe(params => {
        if (params['search']) this.searchQuery = params['search'];
        if (params['categoryId']) this.selectedCategoryId = +params['categoryId'];
        if (params['subcategoryId']) this.selectedSubcategoryId = +params['subcategoryId'];
        if (params['sortBy']) this.sortBy = params['sortBy'];
        
        if (this.selectedCategoryId) {
          this.loadSubcategories(this.selectedCategoryId);
        }
        
        this.fetchProducts();
      })
    );
  }

  loadCategories(): void {
    this.categoryService.getCategories().subscribe({
      next: (data) => this.categories = data
    });
  }

  onCategoryChange(): void {
    this.selectedSubcategoryId = null;
    this.subcategories = [];
    if (this.selectedCategoryId) {
      this.loadSubcategories(this.selectedCategoryId);
    }
    this.currentPage = 0;
    this.fetchProducts();
  }

  loadSubcategories(categoryId: number): void {
    this.categoryService.getSubcategories(categoryId).subscribe({
      next: (data) => this.subcategories = data
    });
  }

  fetchProducts(): void {
    this.loading = true;
    const filters = {
      search: this.searchQuery,
      categoryId: this.selectedCategoryId,
      subcategoryId: this.selectedSubcategoryId,
      minPrice: this.minPrice,
      maxPrice: this.maxPrice,
      sortBy: this.sortBy,
      page: this.currentPage,
      size: this.pageSize
    };

    this.productService.getProducts(filters).subscribe({
      next: (response) => {
        this.products = response.content;
        this.totalElements = response.totalElements;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  onPageChange(event: any): void {
    this.currentPage = event.pageIndex;
    this.pageSize = event.pageSize;
    this.fetchProducts();
  }

  applyFilters(): void {
    this.currentPage = 0;
    this.fetchProducts();
  }

  resetFilters(): void {
    this.searchQuery = '';
    this.selectedCategoryId = null;
    this.selectedSubcategoryId = null;
    this.minPrice = null;
    this.maxPrice = null;
    this.sortBy = 'name';
    this.subcategories = [];
    this.currentPage = 0;
    this.fetchProducts();
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
  }
}
