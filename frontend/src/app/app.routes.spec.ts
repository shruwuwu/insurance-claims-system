import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';
import { firstValueFrom, of } from 'rxjs';
import { routes } from './app.routes';
import { AuthService, Session } from './app';
import { authGuard, roleGuard } from './auth.guards';
import { environment } from '../environments/environment';

const customer: Session = {
  authenticated: true,
  userId: 7,
  customerId: 12,
  username: 'customer',
  fullName: 'Test Customer',
  role: 'CUSTOMER',
};

describe('Angular routes and guards', () => {
  beforeEach(() => TestBed.configureTestingModule({
    providers: [
      provideRouter(routes),
      { provide: AuthService, useValue: { user: signal(customer), restore: () => of(customer) } },
    ],
  }));

  it('references functions for every route guard and components for every page route', () => {
    for (const route of routes) {
      if (route.canActivate) {
        expect(route.canActivate.every((guard) => typeof guard === 'function')).toBe(true);
      }
      if (!route.redirectTo) expect(route.component).toBeTruthy();
    }
    expect(typeof authGuard).toBe('function');
    expect(typeof roleGuard).toBe('function');
  });

  it('allows the role that matches the cached session', () => {
    const result = TestBed.runInInjectionContext(() => roleGuard('CUSTOMER')({} as any, {} as any));
    expect(result).toBe(true);
  });

  it('redirects a customer away from an admin route to the customer dashboard', () => {
    const router = TestBed.inject(Router);
    const result = TestBed.runInInjectionContext(() => roleGuard('ADMIN')({} as any, {} as any));
    expect(result instanceof Object && 'root' in result).toBe(true);
    expect(router.serializeUrl(result as ReturnType<Router['parseUrl']>)).toBe('/customer/dashboard');
  });
});

describe('session restoration failure handling', () => {
  beforeEach(() => TestBed.configureTestingModule({
    providers: [provideHttpClient(), provideHttpClientTesting()],
  }));

  it('treats a 401 response as a quiet logged-out result', async () => {
    const auth = TestBed.inject(AuthService);
    const http = TestBed.inject(HttpTestingController);
    const restored = firstValueFrom(auth.restore());
    const request = http.expectOne(`${environment.apiUrl}/auth/me`);
    expect(request.request.withCredentials).toBe(true);
    request.flush({}, { status: 401, statusText: 'Unauthorized' });
    await expect(restored).resolves.toBeNull();
    http.verify();
  });

  it('treats a backend network error as a quiet logged-out result', async () => {
    const auth = TestBed.inject(AuthService);
    const http = TestBed.inject(HttpTestingController);
    const restored = firstValueFrom(auth.restore());
    http.expectOne(`${environment.apiUrl}/auth/me`).error(new ProgressEvent('error'));
    await expect(restored).resolves.toBeNull();
    http.verify();
  });
});
