import { Component, OnInit } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { OrderService } from '../../../core/services/order.service';

@Component({
  selector: 'app-admin-orders',
  templateUrl: './orders.component.html',
  styleUrls: []
})
public class AdminOrdersComponent implements OnInit {
  orders: any[] = [];
  selectedOrder: any = null;
  loading: boolean = false;

  // Pagination
  currentPage: number = 0;
  pageSize: number = 10;
  totalElements: number = 0;

  // Status options flow
  statusOptions: string[] = [
    'PENDING',
    'CONFIRMED',
    'PACKING',
    'SHIPPED',
    'OUT_FOR_DELIVERY',
    'DELIVERED',
    'CANCELLED',
    'RETURNED',
    'REFUNDED'
  ];

  constructor(
    private orderService: OrderService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadOrders();
  }

  loadOrders(): void {
    this.loading = true;
    this.orderService.getAllOrders(this.currentPage, this.pageSize).subscribe({
      next: (response) => {
        this.orders = response.content;
        this.totalElements = response.totalElements;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Failed to load store orders logs.', 'Close', { duration: 3000 });
      }
    });
  }

  onPageChange(event: any): void {
    this.currentPage = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadOrders();
  }

  viewOrderDetails(order: any): void {
    this.selectedOrder = order;
  }

  onStatusChange(orderId: number, event: any): void {
    const newStatus = event.target.value;
    this.orderService.updateOrderStatus(orderId, newStatus).subscribe({
      next: (updatedOrder) => {
        this.snackBar.open(`Order #${orderId} status updated to ${newStatus}`, 'OK', { duration: 2500 });
        this.loadOrders();
        if (this.selectedOrder && this.selectedOrder.id === orderId) {
          this.selectedOrder = updatedOrder;
        }
      },
      error: (err) => {
        this.snackBar.open(err.error?.message || 'Failed to update order status', 'Close', { duration: 3000 });
      }
    });
  }
}
