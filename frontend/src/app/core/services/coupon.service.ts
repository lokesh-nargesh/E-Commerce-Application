import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CouponService {
  private apiUrl = `${environment.apiUrl}/coupons`;

  constructor(private http: HttpClient) {}

  getCoupons(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl);
  }

  createCoupon(coupon: any): Observable<any> {
    return this.http.post<any>(this.apiUrl, coupon);
  }

  deleteCoupon(id: number): Observable<any> {
    return this.http.delete<any>(`${this.apiUrl}/${id}`);
  }

  validateCoupon(code: string, amount: number): Observable<any> {
    const params = new HttpParams()
      .set('code', code)
      .set('amount', amount.toString());
    return this.http.get<any>(`${this.apiUrl}/validate`, { params });
  }
}
