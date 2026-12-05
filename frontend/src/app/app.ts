import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, Injectable, inject, signal } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { catchError, Observable, of, timeout } from 'rxjs';
import { environment } from '../environments/environment';

export interface Session {
  authenticated: boolean;
  userId: number;
  customerId?: number;
  username: string;
  fullName: string;
  role: 'ADMIN' | 'CUSTOMER';
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  user = signal<Session | null>(null);

  restore(): Observable<Session | null> {
    return this.http.get<Session>(`${environment.apiUrl}/auth/me`, { withCredentials: true }).pipe(
      timeout({ first: 3000 }),
      catchError(() => of(null)),
    );
  }

  login(data: unknown) {
    return this.http.post<Session>(`${environment.apiUrl}/auth/login`, data, { withCredentials: true });
  }

  register(data: unknown) {
    return this.http.post<Session>(`${environment.apiUrl}/auth/register`, data, { withCredentials: true });
  }

  logout() {
    return this.http.post(`${environment.apiUrl}/auth/logout`, {}, { withCredentials: true });
  }
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  protected http = inject(HttpClient);
  get<T>(path: string) {
    return this.http.get<T>(environment.apiUrl + path, { withCredentials: true });
  }
  post<T>(path: string, body: unknown) {
    return this.http.post<T>(environment.apiUrl + path, body, { withCredentials: true });
  }
  put<T>(path: string, body: unknown = {}) {
    return this.http.put<T>(environment.apiUrl + path, body, { withCredentials: true });
  }
  delete<T>(path: string) {
    return this.http.delete<T>(environment.apiUrl + path, { withCredentials: true });
  }
}

@Injectable({ providedIn: 'root' }) export class CustomerService extends ApiService {}
@Injectable({ providedIn: 'root' }) export class ProductService extends ApiService {}
@Injectable({ providedIn: 'root' }) export class PolicyService extends ApiService {}
@Injectable({ providedIn: 'root' }) export class PaymentService extends ApiService {}
@Injectable({ providedIn: 'root' }) export class ClaimService extends ApiService {
  downloadDocument(claimId: number, documentId: number) {
    return this.http.get(`${environment.apiUrl}/claims/${claimId}/documents/${documentId}`, {
      withCredentials: true,
      responseType: 'blob',
    });
  }
}
@Injectable({ providedIn: 'root' }) export class SecurityService extends ApiService {}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink],
  styleUrl: './app.css',
  template: `
    <div class="shell">
      <aside>
        <a class="brand" routerLink="/products">BMSCE Insurance</a>
        @if (auth.user()?.role === 'CUSTOMER') { <a routerLink="/customer/purchase">Purchase policy</a> }
        <small>{{ auth.user()?.role || 'INSURANCE' }}</small>
        @for (item of links; track item.path) {
          @if ((!item.role && !auth.user()) || (item.role && item.role === auth.user()?.role)) {
            <a [routerLink]="item.path">{{ item.label }}</a>
          }
        }
        @if (auth.user()) { <button class="logout" (click)="logout()">Sign out</button> }
      </aside>
      <section class="main">
        <header>BMSCE Insurance <span>{{ auth.user()?.fullName || auth.user()?.username || 'Welcome' }}</span></header>
        <router-outlet />
      </section>
    </div>
  `,
})
export class App {
  auth = inject(AuthService);
  links = [
    { label: 'Products', path: '/products' },
    { label: 'Dashboard', path: '/customer/dashboard', role: 'CUSTOMER' },
    { label: 'Policies', path: '/customer/policies', role: 'CUSTOMER' },
    { label: 'Payments', path: '/customer/payments', role: 'CUSTOMER' },
    { label: 'Claims', path: '/customer/claims', role: 'CUSTOMER' },
    { label: 'Profile', path: '/customer/profile', role: 'CUSTOMER' },
    { label: 'Admin dashboard', path: '/admin/dashboard', role: 'ADMIN' },
    { label: 'Customers', path: '/admin/customers', role: 'ADMIN' },
    { label: 'Products', path: '/admin/products', role: 'ADMIN' },
    { label: 'Policies', path: '/admin/policies', role: 'ADMIN' },
    { label: 'Claims', path: '/admin/claims', role: 'ADMIN' },
    { label: 'Payments', path: '/admin/payments', role: 'ADMIN' },
    { label: 'Security', path: '/admin/security', role: 'ADMIN' },
  ];

  constructor() {
    this.auth.restore().subscribe((user) => this.auth.user.set(user));
  }

  logout() {
    this.auth.logout().subscribe(() => {
      this.auth.user.set(null);
      location.href = '/login';
    });
  }
}

@Component({
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <main class="auth-card">
      <h1>{{ register ? 'Create account' : 'Welcome back' }}</h1>
      <p>Insurance Policy &amp; Claims Management</p>
      <form [formGroup]="form" (ngSubmit)="submit()">
        @for (field of fields; track field.name) {
          <label>{{ field.label }}
            <input [type]="field.type || 'text'" [formControlName]="field.name" (blur)="refreshForm()" />
            @if (formVersion() >= 0 && form.controls[field.name].touched && form.controls[field.name].invalid) {
              <small class="invalid">{{ field.error }}</small>
            }
          </label>
        }
        <button [disabled]="busy()">{{ busy() ? 'Please wait…' : register ? 'Register' : 'Sign in' }}</button>
        @if (error()) { <p class="error">{{ error() }}</p> }
      </form>
      <a [routerLink]="register ? '/login' : '/register'">{{ register ? 'Already registered? Sign in' : 'Create an account' }}</a>
      <p><a routerLink="/products">Browse products</a></p>
    </main>
  `,
})
export class AuthPage {
  private fb = inject(FormBuilder);
  private service = inject(AuthService);
  private router = inject(Router);
  register = location.pathname === '/register';
  busy = signal(false);
  error = signal('');
  formVersion = signal(0);
  fields = this.register
    ? [
        { name: 'username', label: 'Username', error: 'Enter at least 3 characters.' },
        { name: 'email', label: 'Email', error: 'Enter a valid email.' },
        { name: 'password', label: 'Password', type: 'password', error: 'Use 6+ characters with a number.' },
        { name: 'fullName', label: 'Full name', error: 'Required.' },
        { name: 'phone', label: 'Phone', error: 'Enter a valid phone number.' },
        { name: 'address', label: 'Address', error: 'Required.' },
      ]
    : [
        { name: 'username', label: 'Username', error: 'Username is required.' },
        { name: 'password', label: 'Password', type: 'password', error: 'Password is required.' },
      ];
  form = this.fb.group(
    Object.fromEntries(
      this.fields.map((field) => [
        field.name,
        [
          '',
          field.name === 'email'
            ? [Validators.required, Validators.email]
            : field.name === 'password' && this.register
              ? [Validators.required, Validators.minLength(6), Validators.pattern('^(?=.*[A-Za-z])(?=.*\\d).+$')]
              : [Validators.required],
        ],
      ]),
    ),
  );

  constructor() {
    this.form.valueChanges.subscribe(() => this.formVersion.update((value) => value + 1));
    this.form.statusChanges.subscribe(() => this.formVersion.update((value) => value + 1));
  }

  refreshForm() {
    this.formVersion.update((value) => value + 1);
  }

  submit() {
    this.form.markAllAsTouched();
    this.formVersion.update((value) => value + 1);
    if (this.form.invalid) return;
    this.busy.set(true);
    this.error.set('');
    const request = this.register ? this.service.register(this.form.value) : this.service.login(this.form.value);
    request.subscribe({
      next: (user) => {
        this.service.user.set(user);
        void this.router.navigateByUrl(user.role === 'ADMIN' ? '/admin/dashboard' : '/customer/dashboard');
      },
      error: (response) => {
        this.error.set(response.error?.message || 'Please check the fields and try again.');
        this.busy.set(false);
      },
    });
  }
}

@Component({
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <main class="container py-4">
      <h1 class="mb-4 text-capitalize">{{ title }}</h1>
      @if (loading()) { <p class="alert alert-info" role="status">Loading…</p> }
      @if (error()) { <p class="alert alert-danger" role="alert">{{ error() }}</p> }
      @if (message()) { <p class="alert alert-success">{{ message() }}</p> }

      @if (path === '/admin/products') { <button class="btn btn-primary mb-3" (click)="newProduct()">Add product</button> }
      @if (form(); as activeForm) {
        <form class="card card-body mb-4" [formGroup]="activeForm" (ngSubmit)="save()">
          @for (field of fields(); track field) {
            <label class="form-label">{{ field }}
              <input class="form-control" [formControlName]="field" [type]="field.toLowerCase().includes('date') ? 'date' : 'text'" [max]="field === 'incidentDate' ? today : null" (blur)="refreshForm()" />
              @if (formVersion() >= 0 && activeForm.get(field)?.touched && activeForm.get(field)?.invalid) {
                <small class="text-danger">{{ activeForm.get(field)?.errors?.['futureDate'] ? 'Incident date cannot be in the future.' : field + ' is required or invalid.' }}</small>
              }
            </label>
          }
          <button class="btn btn-primary align-self-start">Submit</button>
        </form>
      }

      @if (!loading() && !error() && rows().length === 0 && !form()) {
        <p class="alert alert-secondary">No records found.</p>
      }
      @if (rows().length > 0) {
        <div class="row row-cols-1 row-cols-md-2 row-cols-xl-3 g-3">
          @for (row of rows(); track $index) {
            <div class="col">
              <article class="card h-100 shadow-sm">
                <div class="card-body">
                  <h2 class="card-title h5">{{ row.productName || row.policyNumber || row.claimNumber || row.customerName || row.username || row.receiptNumber || row.paymentId || 'Record' }}</h2>
                  @if (row.policyNumber) { <p class="card-text">Policy number: {{ row.policyNumber }}</p> }
                  @if (row.claimNumber) { <p class="card-text">Claim number: {{ row.claimNumber }}</p> }
                  <p class="card-text">{{ row.description || row.summaryLine || row.claimStatus || row.paymentStatus || row.fullName || row.message }}</p>
                  @if (row.coverageAmount) { <p class="mb-1">Coverage: {{ row.coverageAmount | currency:'INR' }}</p> }
                  @if (row.basePremium) { <p>Base premium: {{ row.basePremium | currency:'INR' }}</p> }
                  @if (row.endDate) { <p>Valid until {{ row.endDate }}</p> }
                  @if (row.policyStatus) { <p>Status: {{ row.policyStatus }}</p> }
                  @if (row.claimStatus) { <p>Status: {{ row.claimStatus }}</p> }
                  @if (row.paymentStatus) { <p>Status: {{ row.paymentStatus }}</p> }
                  @if (path === '/products') { <button class="btn btn-primary" (click)="purchase(row)">Purchase policy</button> }
                  @if (path === '/customer/policies') {
                    <button class="btn btn-outline-primary me-2" (click)="pay(row)">Pay premium</button>
                    <button class="btn btn-outline-secondary me-2" (click)="policyAction(row, 'renew')">Renew</button>
                    <button class="btn btn-outline-danger" (click)="policyAction(row, 'cancel')">Cancel</button>
                  }
                  @if (path === '/admin/policies' && row.policyStatus === 'PENDING') {
                    <button class="btn btn-success me-2" (click)="policyAction(row, 'approve')">Approve</button>
                    <button class="btn btn-danger" (click)="policyAction(row, 'reject')">Reject</button>
                  }
                  @if (path === '/admin/claims' && row.claimStatus === 'SUBMITTED') {
                    <button class="btn btn-outline-primary me-2" (click)="policyAction(row, 'review')">Review</button>
                  }
                  @if (path === '/admin/claims' && (row.claimStatus === 'SUBMITTED' || row.claimStatus === 'UNDER_REVIEW')) {
                    <button class="btn btn-success me-2" (click)="reviewClaim(row, 'approve')">Approve</button>
                    <button class="btn btn-danger" (click)="reviewClaim(row, 'reject')">Reject</button>
                  }
                  @if (path === '/admin/customers') { <button class="btn btn-danger" (click)="deactivate(row)">Deactivate</button> }
                  @if (path === '/admin/products') {
                    <button class="btn btn-outline-primary me-2" (click)="editProduct(row)">Edit</button>
                    <button class="btn btn-danger" (click)="deactivateProduct(row)">Deactivate</button>
                  }
                </div>
              </article>
            </div>
          }
        </div>
      }
      @if (path === '/customer/claims') { <a class="btn btn-primary mt-3" routerLink="/customer/claims/new">Submit a claim</a> }
    </main>
  `,
})
export class DataPage {
  private api = inject(ApiService);
  private router = inject(Router);
  path = location.pathname;
  today = this.localDateToday();
  title = decodeURIComponent(this.path.split('/').filter(Boolean).pop() || 'Dashboard').replace(/-/g, ' ');
  loading = signal(true);
  error = signal('');
  message = signal('');
  rows = signal<any[]>([]);
  fields = signal<string[]>([]);
  form = signal<FormGroup | null>(null);
  formVersion = signal(0);

  constructor(private fb: FormBuilder) {
    this.load();
  }

  private localDateToday() {
    const now = new Date();
    now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
    return now.toISOString().slice(0, 10);
  }

  private watchForm(form: FormGroup) {
    form.valueChanges.subscribe(() => this.formVersion.update((value) => value + 1));
    form.statusChanges.subscribe(() => this.formVersion.update((value) => value + 1));
    this.form.set(form);
  }

  refreshForm() {
    this.formVersion.update((value) => value + 1);
  }

  private createClaimForm() {
    this.fields.set(['policyId', 'incidentDate', 'incidentDescription', 'requestedAmount']);
    this.watchForm(this.fb.group({
      policyId: ['', Validators.required],
      incidentDate: ['', [Validators.required, (control) => control.value && control.value > this.today ? { futureDate: true } : null]],
      incidentDescription: ['', Validators.required],
      requestedAmount: ['', [Validators.required, Validators.min(100)]],
    }));
  }

  load() {
    this.loading.set(true);
    this.error.set('');
    this.rows.set([]);
    if (this.path.endsWith('/new')) {
      this.createClaimForm();
      this.loading.set(false);
      return;
    }
    if (this.path === '/customer/payments') {
      this.fields.set(['policyId', 'paymentMethod']);
      this.watchForm(this.fb.group({ policyId: ['', Validators.required], paymentMethod: ['CARD', Validators.required] }));
    }

    let endpoint = this.path.includes('products') ? '/products'
      : this.path.includes('policies') ? '/policies'
        : this.path.includes('payments') ? '/payments'
          : this.path.includes('claims') ? '/claims'
            : this.path.includes('customers') ? '/customers'
              : this.path.includes('security') ? '/security/dashboard'
                : this.path.includes('dashboard') ? (this.path.includes('admin') ? '/reports/summary' : '/dashboard/customer')
                  : this.path.includes('profile') ? '/customers/me' : '';
    if (this.path.includes('/policies/') || this.path.includes('/claims/')) endpoint += `/${this.path.split('/').pop()}`;

    this.api.get<any>(endpoint).subscribe({
      next: (data) => {
        this.rows.set(Array.isArray(data) ? data : data ? [data] : []);
        this.loading.set(false);
        if (this.path.endsWith('/profile') && data) {
          this.fields.set(['fullName', 'phone', 'address', 'email']);
          this.watchForm(this.fb.group(Object.fromEntries(this.fields().map((field) => [field, [data[field] || '', Validators.required]]))));
        }
      },
      error: (response) => {
        this.error.set(response.error?.message || 'Could not load data from the API.');
        this.loading.set(false);
      },
    });
  }

  save() {
    const form = this.form();
    if (!form) return;
    form.markAllAsTouched();
    this.formVersion.update((value) => value + 1);
    if (form.invalid) return;
    const claim = this.path.endsWith('/new');
    const payment = this.path === '/customer/payments';
    const product = this.path === '/admin/products';
    const body = { ...form.value };
    const productId = body['productId'];
    delete body['productId'];
    const endpoint = claim ? '/claims' : payment ? '/payments' : product ? `/products${productId ? `/${productId}` : ''}` : '/customers/me';
    const request = product && productId ? this.api.put(endpoint, body)
      : claim || payment || product ? this.api.post(endpoint, body)
        : this.api.put(endpoint, body);
    request.subscribe({
      next: () => {
        this.message.set('Saved successfully.');
        this.form.set(null);
        this.load();
      },
      error: (response) => this.error.set(response.error?.message || 'Save failed.'),
    });
  }

  purchase(product: any) {
    this.api.post('/policies', { productId: product.productId, coverageAmount: product.coverageAmount, durationMonths: product.durationMonths })
      .subscribe({ next: () => void this.router.navigateByUrl('/customer/policies'), error: (e) => this.error.set(e.error?.message || 'Purchase failed.') });
  }

  pay(policy: any) {
    this.api.post('/payments', { policyId: policy.policyId, paymentMethod: 'CARD' })
      .subscribe({ next: () => void this.router.navigateByUrl('/customer/payments'), error: (e) => this.error.set(e.error?.message || 'Payment failed.') });
  }

  policyAction(policy: any, action: string) {
    const endpoint = this.path.includes('claims') ? `/claims/${policy.claimId}/${action}` : `/policies/${policy.policyId}/${action}`;
    this.api.put(endpoint).subscribe({ next: () => this.load(), error: (e) => this.error.set(e.error?.message || 'Request failed.') });
  }

  newProduct() {
    this.fields.set(['productName', 'category', 'description', 'coverageAmount', 'basePremium', 'durationMonths']);
    this.watchForm(this.fb.group({
      productName: ['', Validators.required], category: ['', Validators.required], description: ['', Validators.required],
      coverageAmount: ['', [Validators.required, Validators.min(1000)]], basePremium: ['', [Validators.required, Validators.min(100)]],
      durationMonths: [12, [Validators.required, Validators.min(1)]],
    }));
  }

  editProduct(product: any) {
    this.newProduct();
    this.form()?.patchValue(product);
    this.form()?.addControl('productId', this.fb.control(product.productId));
  }

  deactivateProduct(product: any) {
    this.api.delete(`/products/${product.productId}`).subscribe({ next: () => this.load(), error: (e) => this.error.set(e.error?.message || 'Could not deactivate product.') });
  }

  deactivate(customer: any) {
    this.api.delete(`/customers/${customer.customerId}`).subscribe({ next: () => this.load(), error: (e) => this.error.set(e.error?.message || 'Could not deactivate customer.') });
  }

  reviewClaim(claim: any, action: string) {
    const value = prompt(action === 'approve' ? 'Settlement amount' : 'Required rejection reason');
    if (!value?.trim()) return;
    const body = action === 'approve' ? { settlementAmount: Number(value) } : { rejectionReason: value };
    this.api.put(`/claims/${claim.claimId}/${action}`, body).subscribe({ next: () => this.load(), error: (e) => this.error.set(e.error?.message || 'Claim review failed.') });
  }
}

@Component({ standalone: true, template: `<main class="container py-4"><h1>Page not found</h1><a routerLink="/products">Browse products</a></main>`, imports: [RouterLink] })
export class NotFound {}
