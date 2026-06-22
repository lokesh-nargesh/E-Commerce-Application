import { Component, OnInit } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { DashboardService } from '../../../core/services/dashboard.service';

@Component({
  selector: 'app-admin-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: []
})
export class AdminDashboardComponent implements OnInit {
  summary: any = null;
  loading: boolean = false;

  constructor(
    private dashboardService: DashboardService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadDashboardSummary();
  }

  loadDashboardSummary(): void {
    this.loading = true;
    this.dashboardService.getDashboardSummary().subscribe({
      next: (data) => {
        this.summary = data;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Failed to load dashboard metrics summary.', 'Close', { duration: 3000 });
      }
    });
  }

  // Get keys of monthly sales for rendering chart bars
  getMonthlyKeys(): string[] {
    return this.summary && this.summary.monthlySales ? Object.keys(this.summary.monthlySales) : [];
  }

  // Calculate percentage height for CSS bar charts
  getBarHeightPercent(revenue: number): string {
    if (!this.summary || !this.summary.monthlySales) return '0%';
    const values = Object.values(this.summary.monthlySales) as number[];
    const max = Math.max(...values, 100); // default max is 100 to avoid divide by zero
    const pct = (revenue / max) * 100;
    return `${Math.max(pct, 5)}%`; // Minimum 5% height so bars are visible
  }
}
