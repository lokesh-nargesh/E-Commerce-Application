import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private apiUrl = `${environment.apiUrl}/notifications`;

  private unreadCountSubject = new BehaviorSubject<number>(0);
  public unreadCount$ = this.unreadCountSubject.asObservable();

  constructor(private http: HttpClient) {}

  getNotifications(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl);
  }

  getUnreadCount(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/unread-count`).pipe(
      tap(count => this.unreadCountSubject.next(count))
    );
  }

  markRead(id: number): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/${id}/read`, null).pipe(
      tap(() => this.getUnreadCount().subscribe())
    );
  }

  markAllRead(): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/read-all`, null).pipe(
      tap(() => this.unreadCountSubject.next(0))
    );
  }
}
