import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  unit: string;
  imageUrl: string;
  stockQuantity: number;
  status: string;
  origin: string;
  supplierName: string;
  harvestDate: string;
}

@Injectable({ providedIn: 'root' })
export class ProductService {
  private base = `${environment.apiUrl}/api/products`;

  constructor(private http: HttpClient) {}

  getApproved(): Observable<Product[]> {
    return this.http.get<Product[]>(this.base);
  }

  getAll(): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.base}/all`);
  }

  getById(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.base}/${id}`);
  }

  create(product: Partial<Product>): Observable<Product> {
    return this.http.post<Product>(this.base, product);
  }

  update(id: number, product: Partial<Product>): Observable<Product> {
    return this.http.put<Product>(`${this.base}/${id}`, product);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  approve(id: number, auditId: number): Observable<Product> {
    return this.http.patch<Product>(`${this.base}/${id}/approve?auditId=${auditId}`, {});
  }

  reject(id: number, auditId: number): Observable<Product> {
    return this.http.patch<Product>(`${this.base}/${id}/reject?auditId=${auditId}`, {});
  }
}
