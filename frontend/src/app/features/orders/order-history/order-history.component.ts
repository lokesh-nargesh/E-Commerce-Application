import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { OrderService } from '../../../core/services/order.service';

@Component({
  selector: 'app-order-history',
  templateUrl: './order-history.component.html',
  styleUrls: []
})
export class OrderHistoryComponent implements OnInit {
  orders: any[] = [];
  loading: boolean = false;
  
  // Pagination
  currentPage: number = 0;
  pageSize: number = 5;
  totalElements: number = 0;

  // Selected Order for Tracking details modal
  selectedOrder: any = null;

  constructor(
    private orderService: OrderService,
    private snackBar: MatSnackBar,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadOrders();
  }

  loadOrders(): void {
    this.loading = true;
    this.orderService.getMyOrders(this.currentPage, this.pageSize).subscribe({
      next: (response) => {
        this.orders = response.content;
        this.totalElements = response.totalElements;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Failed to load orders history.', 'Close', { duration: 3000 });
      }
    });
  }

  onPageChange(event: any): void {
    this.currentPage = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadOrders();
  }

  trackOrder(order: any): void {
    this.selectedOrder = order;
  }

  cancelOrder(orderId: number): void {
    if (confirm('Are you sure you want to cancel this order?')) {
      this.orderService.cancelOrder(orderId).subscribe({
        next: () => {
          this.snackBar.open('Order cancelled successfully.', 'OK', { duration: 2500 });
          this.loadOrders();
          if (this.selectedOrder && this.selectedOrder.id === orderId) {
            this.selectedOrder = null;
          }
        },
        error: (err) => {
          this.snackBar.open(err.error?.message || 'Cancellation failed', 'Close', { duration: 3000 });
        }
      });
    }
  }

  // Visual order step status indices
  getStatusStepIndex(status: string): number {
    const steps = ['PENDING', 'CONFIRMED', 'PACKING', 'SHIPPED', 'OUT_FOR_DELIVERY', 'DELIVERED'];
    return steps.indexOf(status.toUpperCase());
  }

  downloadInvoice(order: any): void {
    // Generate a mock CSV/TXT invoice file stream in client browser
    const invoiceContent = `
========================================
            GENERAL STORE INVOICE
========================================
Order ID:       #${order.id}
Order Date:     ${order.createdDate}
Payment Method: ${order.paymentMethod}
Payment Status: ${order.paymentStatus}
Order Status:   ${order.status}
----------------------------------------
SHIPPING ADDRESS:
${order.shippingAddress.houseNumber}, ${order.shippingAddress.street}
${order.shippingAddress.city}, ${order.shippingAddress.state} - ${order.shippingAddress.pincode}
----------------------------------------
ITEMS ORDERED:
${order.items.map((i: any) => `- ${i.productName} (${i.weight} ${i.unit}) x${i.quantity} @ Rs.${i.price}`).join('\n')}
----------------------------------------
Subtotal:        Rs. ${order.subtotal}
Savings/Discount Rs. ${order.discount}
GST / Tax (5%):  Rs. ${order.tax}
Delivery Charge: Rs. ${order.deliveryCharge}
========================================
GRAND TOTAL:     Rs. ${order.finalAmount}
========================================
Thank you for shopping at General Store!
`;
    const blob = new Blob([invoiceContent], { type: 'text/plain;charset=utf-8' });
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = `Invoice_Order_${order.id}.txt`;
    link.click();
    this.snackBar.open('Mock invoice downloaded successfully.', 'OK', { duration: 2000 });
  }
}
