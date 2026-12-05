import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { DataPage } from './app';
import { environment } from '../environments/environment';

async function renderPage(path: string) {
  window.history.replaceState({}, '', path);
  await TestBed.configureTestingModule({
    imports: [DataPage],
    providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
  }).compileComponents();
  const fixture = TestBed.createComponent(DataPage);
  fixture.autoDetectChanges();
  return { fixture, http: TestBed.inject(HttpTestingController) };
}

describe('API page rendering', () => {
  it('renders product cards when the products response arrives', async () => {
    const { fixture, http } = await renderPage('/products');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Loading…');
    const request = http.expectOne(`${environment.apiUrl}/products`);
    expect(request.request.withCredentials).toBe(true);
    request.flush([{ productId: 4, productName: 'Health Cover', description: 'Hospital protection', coverageAmount: 150000, basePremium: 2400 }]);
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('.card-title')?.textContent).toContain('Health Cover');
    expect(page.textContent).toContain('Hospital protection');
    expect(page.textContent).toContain('₹150,000.00');
    http.verify();
  });

  it('renders customer policy data when the policy response arrives', async () => {
    const { fixture, http } = await renderPage('/customer/policies');
    const request = http.expectOne(`${environment.apiUrl}/policies`);
    expect(request.request.withCredentials).toBe(true);
    request.flush([{ policyId: 8, policyNumber: 'POL-TEST-008', productName: 'Health Cover', policyStatus: 'ACTIVE', coverageAmount: 90000 }]);
    await fixture.whenStable();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('POL-TEST-008');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('ACTIVE');
    http.verify();
  });

  it('renders admin claim data when the claims response arrives', async () => {
    const { fixture, http } = await renderPage('/admin/claims');
    const request = http.expectOne(`${environment.apiUrl}/claims`);
    expect(request.request.withCredentials).toBe(true);
    request.flush([{ claimId: 3, claimNumber: 'CLM-TEST-003', claimStatus: 'UNDER_REVIEW', requestedAmount: 5500 }]);
    await fixture.whenStable();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('CLM-TEST-003');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('UNDER_REVIEW');
    http.verify();
  });

  it('shows an empty state when a list response has no rows', async () => {
    const { fixture, http } = await renderPage('/products');
    http.expectOne(`${environment.apiUrl}/products`).flush([]);
    await fixture.whenStable();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('No records found.');
    http.verify();
  });

  it('shows the API message when a list request fails', async () => {
    const { fixture, http } = await renderPage('/products');
    http.expectOne(`${environment.apiUrl}/products`).flush({ message: 'Catalog unavailable' }, { status: 503, statusText: 'Unavailable' });
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('[role="alert"]')?.textContent).toContain('Catalog unavailable');
    expect(page.textContent).not.toContain('No records found.');
    http.verify();
  });

  it('sets a date maximum and shows an error for a future claim incident date', async () => {
    const { fixture, http } = await renderPage('/customer/claims/new');
    const page = fixture.nativeElement as HTMLElement;
    const dateInput = page.querySelector<HTMLInputElement>('input[type="date"]');
    expect(dateInput?.getAttribute('max')).toBe(fixture.componentInstance.today);

    const control = fixture.componentInstance.form()?.get('incidentDate');
    control?.setValue('2999-01-01');
    control?.markAsTouched();
    fixture.componentInstance.refreshForm();
    await fixture.whenStable();
    expect(page.textContent).toContain('Incident date cannot be in the future.');
    http.verify();
  });
});
