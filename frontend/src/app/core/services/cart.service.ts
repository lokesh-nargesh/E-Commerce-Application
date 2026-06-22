import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CartService {
  private apiUrl = `${environment.apiUrl}/cart`;
  
  private cartItemCountSubject = new BehaviorSubject<number>(0);
  public cartItemCount$ = this.cartItemCountSubject.asObservable();

  constructor(private http: HttpClient) {}

  updateCartBadgeCount(cart: any): void {
    const totalCount = cart.items ? cart.items.reduce((sum: number, item: any) => sum + item.quantity, 0) : 0;
    this.cartItemCountSubject.next(totalCount);
  }

  getCart(): Observable<any> {
    return this.http.get<any>(this.apiUrl).pipe(
      tap(cart => this.updateCartBadgeCount(cart))
    );
  }

  addItem(productId: number, quantity: number): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/items`, null, {
      params: { productId: productId.toString(), quantity: quantity.toString() }
    }).pipe(
      tap(cart => this.updateCartBadgeCount(cart))
    );
  }

  updateQuantity(cartItemId: number, quantity: number): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/items/${cartItemId}`, null, {
      params: { quantity: quantity.toString() }
    }).pipe(
      tap(cart => this.updateCartBadgeCount(cart))
    );
  }

  removeItem(cartItemId: number): Observable<any> {
    return this.http.delete<any>(`${this.apiUrl}/items/${cartItemId}`).pipe(
      tap(cart => this.updateCartBadgeCount(cart))
    );
  }

  clearCart(): Observable<any> {
    return this.http.delete<any>(`${this.apiUrl}/clear`).pipe(
      tap(() => this.cartItemCountSubject.next(0))
    );
  }
}
