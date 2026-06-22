import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ProductService } from '../../../core/services/product.service';
import { CategoryService } from '../../../core/services/category.service';

@Component({
  selector: 'app-admin-products',
  templateUrl: './products.component.html',
  styleUrls: []
})
export class AdminProductsComponent implements OnInit {
  products: any[] = [];
  categories: any[] = [];
  subcategories: any[] = [];
  loading: boolean = false;
  
  // Pagination
  currentPage: number = 0;
  pageSize: number = 5;
  totalElements: number = 0;

  // Add/Edit toggle variables
  showForm: boolean = false;
  editingProductId: number | null = null;
  productForm!: FormGroup;

  // Image upload
  selectedFiles: File[] = [];
  uploadingImage: boolean = false;

  constructor(
    private productService: ProductService,
    private categoryService: CategoryService,
    private fb: FormBuilder,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadProducts();
    this.loadCategories();

    this.productForm = this.fb.group({
      name: ['', [Validators.required]],
      brand: [''],
      description: [''],
      categoryId: [null, [Validators.required]],
      subcategoryId: [null, [Validators.required]],
      price: [null, [Validators.required, Validators.min(0.01)]],
      discountPrice: [null],
      stockQuantity: [0, [Validators.required, Validators.min(0)]],
      unit: ['pcs', [Validators.required]],
      weight: ['1', [Validators.required]],
      status: ['ACTIVE']
    });
  }

  loadProducts(): void {
    this.loading = true;
    this.productService.getProducts({ page: this.currentPage, size: this.pageSize }).subscribe({
      next: (response) => {
        this.products = response.content;
        this.totalElements = response.totalElements;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Could not load products catalogue.', 'Close', { duration: 3000 });
      }
    });
  }

  loadCategories(): void {
    this.categoryService.getCategories().subscribe({
      next: (data) => this.categories = data
    });
  }

  onCategoryChange(catId: any): void {
    this.subcategories = [];
    this.productForm.patchValue({ subcategoryId: null });
    if (catId) {
      this.categoryService.getSubcategories(catId).subscribe({
        next: (data) => this.subcategories = data
      });
    }
  }

  onPageChange(event: any): void {
    this.currentPage = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadProducts();
  }

  editProduct(prod: any): void {
    this.editingProductId = prod.id;
    this.showForm = true;
    
    // Load subcategories for selected category first
    this.categoryService.getSubcategories(prod.categoryId).subscribe({
      next: (data) => {
        this.subcategories = data;
        this.productForm.patchValue({
          name: prod.name,
          brand: prod.brand,
          description: prod.description,
          categoryId: prod.categoryId,
          subcategoryId: prod.subcategoryId,
          price: prod.price,
          discountPrice: prod.discountPrice,
          stockQuantity: prod.stockQuantity,
          unit: prod.unit,
          weight: prod.weight,
          status: prod.status
        });
      }
    });
  }

  saveProduct(): void {
    if (this.productForm.invalid) return;

    const payload = this.productForm.value;
    if (this.editingProductId) {
      this.productService.updateProduct(this.editingProductId, payload).subscribe({
        next: () => {
          this.snackBar.open('Product updated successfully!', 'OK', { duration: 2500 });
          this.resetForm();
          this.loadProducts();
        }
      });
    } else {
      this.productService.createProduct(payload).subscribe({
        next: () => {
          this.snackBar.open('Product created successfully!', 'OK', { duration: 2500 });
          this.resetForm();
          this.loadProducts();
        }
      });
    }
  }

  deleteProduct(id: number): void {
    if (confirm('Are you sure you want to delete this product? This will remove it from search.')) {
      this.productService.deleteProduct(id).subscribe({
        next: () => {
          this.snackBar.open('Product deleted successfully.', 'OK', { duration: 2000 });
          this.loadProducts();
        }
      });
    }
  }

  // Handle files select
  onFileSelect(event: any): void {
    this.selectedFiles = Array.from(event.target.files);
  }

  uploadImages(productId: number): void {
    if (this.selectedFiles.length === 0) {
      this.snackBar.open('Please select images first.', 'OK', { duration: 2000 });
      return;
    }

    this.uploadingImage = true;
    this.productService.uploadProductImages(productId, this.selectedFiles).subscribe({
      next: () => {
        this.uploadingImage = false;
        this.selectedFiles = [];
        this.snackBar.open('Product images uploaded successfully!', 'OK', { duration: 2000 });
        this.loadProducts();
      },
      error: () => {
        this.uploadingImage = false;
        this.snackBar.open('Image upload failed. Try smaller size.', 'Close', { duration: 3000 });
      }
    });
  }

  resetForm(): void {
    this.showForm = false;
    this.editingProductId = null;
    this.selectedFiles = [];
    this.productForm.reset({ stockQuantity: 0, unit: 'pcs', status: 'ACTIVE' });
    this.subcategories = [];
  }
}
