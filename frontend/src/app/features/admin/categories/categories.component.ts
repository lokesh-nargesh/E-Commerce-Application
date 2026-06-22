import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { CategoryService } from '../../../core/services/category.service';

@Component({
  selector: 'app-admin-categories',
  templateUrl: './categories.component.html',
  styleUrls: []
})
public class AdminCategoriesComponent implements OnInit {
  categories: any[] = [];
  selectedCategory: any = null;
  subcategories: any[] = [];
  loading: boolean = false;

  // Forms
  categoryForm!: FormGroup;
  subcategoryForm!: FormGroup;
  
  // States
  showCatForm: boolean = false;
  showSubForm: boolean = false;
  editingCategoryId: number | null = null;
  editingSubcategoryId: number | null = null;

  constructor(
    private categoryService: CategoryService,
    private fb: FormBuilder,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadCategories();

    this.categoryForm = this.fb.group({
      name: ['', [Validators.required]],
      description: [''],
      imageUrl: [''],
      status: ['ACTIVE']
    });

    this.subcategoryForm = this.fb.group({
      name: ['', [Validators.required]],
      description: [''],
      status: ['ACTIVE']
    });
  }

  loadCategories(): void {
    this.loading = true;
    this.categoryService.getCategories().subscribe({
      next: (data) => {
        this.categories = data;
        this.loading = false;
        if (data.length > 0 && !this.selectedCategory) {
          this.selectCategory(data[0]);
        }
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Could not load categories list.', 'Close', { duration: 3000 });
      }
    });
  }

  selectCategory(cat: any): void {
    this.selectedCategory = cat;
    this.loadSubcategories(cat.id);
  }

  loadSubcategories(catId: number): void {
    this.categoryService.getSubcategories(catId).subscribe({
      next: (data) => this.subcategories = data
    });
  }

  editCategory(cat: any, event: Event): void {
    event.stopPropagation(); // Stop selectCategory trigger
    this.editingCategoryId = cat.id;
    this.showCatForm = true;
    this.categoryForm.patchValue({
      name: cat.name,
      description: cat.description,
      imageUrl: cat.imageUrl,
      status: cat.status
    });
  }

  saveCategory(): void {
    if (this.categoryForm.invalid) return;

    const payload = this.categoryForm.value;
    if (this.editingCategoryId) {
      this.categoryService.updateCategory(this.editingCategoryId, payload).subscribe({
        next: () => {
          this.snackBar.open('Category updated successfully!', 'OK', { duration: 2000 });
          this.resetCatForm();
          this.loadCategories();
        }
      });
    } else {
      this.categoryService.createCategory(payload).subscribe({
        next: () => {
          this.snackBar.open('Category created successfully!', 'OK', { duration: 2000 });
          this.resetCatForm();
          this.loadCategories();
        }
      });
    }
  }

  deleteCategory(cat: any, event: Event): void {
    event.stopPropagation();
    if (confirm(`Delete category: ${cat.name}? This will cascade delete its subcategories.`)) {
      this.categoryService.deleteCategory(cat.id).subscribe({
        next: () => {
          this.snackBar.open('Category deleted successfully.', 'OK', { duration: 2000 });
          this.selectedCategory = null;
          this.loadCategories();
        }
      });
    }
  }

  editSubcategory(sub: any): void {
    this.editingSubcategoryId = sub.id;
    this.showSubForm = true;
    this.subcategoryForm.patchValue({
      name: sub.name,
      description: sub.description,
      status: sub.status
    });
  }

  saveSubcategory(): void {
    if (this.subcategoryForm.invalid || !this.selectedCategory) return;

    const payload = this.subcategoryForm.value;
    if (this.editingSubcategoryId) {
      this.categoryService.updateSubcategory(this.editingSubcategoryId, payload).subscribe({
        next: () => {
          this.snackBar.open('Subcategory updated!', 'OK', { duration: 2000 });
          this.resetSubForm();
          this.loadSubcategories(this.selectedCategory.id);
        }
      });
    } else {
      this.categoryService.createSubcategory(this.selectedCategory.id, payload).subscribe({
        next: () => {
          this.snackBar.open('Subcategory added!', 'OK', { duration: 2000 });
          this.resetSubForm();
          this.loadSubcategories(this.selectedCategory.id);
        }
      });
    }
  }

  deleteSubcategory(id: number): void {
    if (confirm('Delete this subcategory?')) {
      this.categoryService.deleteSubcategory(id).subscribe({
        next: () => {
          this.snackBar.open('Subcategory deleted.', 'OK', { duration: 2000 });
          this.loadSubcategories(this.selectedCategory.id);
        }
      });
    }
  }

  resetCatForm(): void {
    this.showCatForm = false;
    this.editingCategoryId = null;
    this.categoryForm.reset({ status: 'ACTIVE' });
  }

  resetSubForm(): void {
    this.showSubForm = false;
    this.editingSubcategoryId = null;
    this.subcategoryForm.reset({ status: 'ACTIVE' });
  }
}
