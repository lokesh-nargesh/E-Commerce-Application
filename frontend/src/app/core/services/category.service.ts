import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CategoryService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getCategories(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/categories`);
  }

  getCategoryById(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/categories/${id}`);
  }

  createCategory(category: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/categories`, category);
  }

  updateCategory(id: number, category: any): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/categories/${id}`, category);
  }

  deleteCategory(id: number): Observable<any> {
    return this.http.delete<any>(`${this.apiUrl}/categories/${id}`);
  }

  getSubcategories(categoryId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/categories/${categoryId}/subcategories`);
  }

  createSubcategory(categoryId: number, subcategory: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/categories/${categoryId}/subcategories`, subcategory);
  }

  updateSubcategory(subcategoryId: number, subcategory: any): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/subcategories/${subcategoryId}`, subcategory);
  }

  deleteSubcategory(subcategoryId: number): Observable<any> {
    return this.http.delete<any>(`${this.apiUrl}/subcategories/${subcategoryId}`);
  }
}
