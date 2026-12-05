import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, provideRouter } from '@angular/router';
import { environment } from '../environments/environment';
import { CustomerClaimDetailPage, CustomerClaimsPage, CustomerDashboardPage, CustomerPoliciesPage, CustomerPolicyDetailPage, CustomerPaymentsPage, CustomerProfilePage, NewClaimPage, ProductsPage } from './customer-pages';

describe('customer page HTTP rendering', () => {
  beforeEach(() => TestBed.configureTestingModule({
    providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([]), {
      provide: ActivatedRoute, useValue: { snapshot: { paramMap: { get: () => '25' } } },
    }],
  }));

  it('renders public product cards from the API response', async () => {
    const fixture = TestBed.createComponent(ProductsPage);
    fixture.detectChanges();
    const http = TestBed.inject(HttpTestingController);
    http.expectOne(`${environment.apiUrl}/products`).flush([{productId:4,productName:'Health Cover',description:'Hospital costs',category:'HEALTH',coverageAmount:100000,basePremium:2400}]);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Health Cover');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Purchase');
    http.verify();
  });

  it('renders customer policy records after their request returns', () => {
    const fixture = TestBed.createComponent(CustomerPoliciesPage); fixture.detectChanges();
    const http = TestBed.inject(HttpTestingController);
    http.expectOne(`${environment.apiUrl}/policies`).flush([{policyId:25,policyNumber:'POL-TEST-25',productName:'Health Cover',policyStatus:'ACTIVE',coverageAmount:100000,endDate:'2027-06-01'}]);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('POL-TEST-25');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('View policy');
    http.verify();
  });

  it('renders customer claims with View / Track and no review action', () => {
    const fixture = TestBed.createComponent(CustomerClaimsPage); fixture.detectChanges();
    const http = TestBed.inject(HttpTestingController);
    http.expectOne(`${environment.apiUrl}/claims`).flush([{claimId:4,claimNumber:'CLM-TEST-4',claimStatus:'UNDER_REVIEW',policyNumber:'POL-25',incidentDate:'2026-10-01',requestedAmount:5000}]);
    fixture.detectChanges();
    const text=(fixture.nativeElement as HTMLElement).textContent||'';
    expect(text).toContain('CLM-TEST-4'); expect(text).toContain('View / Track'); expect(text).not.toContain('Review');
    http.verify();
  });

  it('renders policy detail from the route parameter request', () => {
    const fixture=TestBed.createComponent(CustomerPolicyDetailPage);fixture.detectChanges();
    const http=TestBed.inject(HttpTestingController);
    http.expectOne(`${environment.apiUrl}/policies/25`).flush({policyId:25,policyNumber:'POL-25',customerName:'Customer',productName:'Health Cover',coverageAmount:100000,premiumAmount:2500,startDate:'2026-01-01',endDate:'2027-01-01',policyStatus:'ACTIVE'});
    fixture.detectChanges();
    const text=(fixture.nativeElement as HTMLElement).textContent||'';
    expect(text).toContain('POL-25');expect(text).toContain('Print / Save as PDF');expect(text).toContain('Renew');expect(text).toContain('Cancel');
    http.verify();
  });

  it('shows statistics populated from the dashboard, payments and policies APIs', () => {
    const fixture=TestBed.createComponent(CustomerDashboardPage);fixture.detectChanges();
    const http=TestBed.inject(HttpTestingController);
    http.expectOne(`${environment.apiUrl}/dashboard/customer`).flush({activePolicies:2,openClaims:1,totalPaid:4200});
    http.expectOne(`${environment.apiUrl}/payments`).flush([{paymentId:1,transactionRef:'TXN-1',amount:4200,paymentStatus:'SUCCESS'}]);
    http.expectOne(`${environment.apiUrl}/policies`).flush([]);
    fixture.detectChanges();
    const text=(fixture.nativeElement as HTMLElement).textContent||'';
    expect(text).toContain('Active policies');expect(text).toContain('TXN-1');expect(text).toContain('₹4,200.00');
    http.verify();
  });

  it('loads the customer profile and uses the profile API to save', () => {
    const fixture=TestBed.createComponent(CustomerProfilePage);fixture.detectChanges();
    const http=TestBed.inject(HttpTestingController);
    http.expectOne(`${environment.apiUrl}/customers/me`).flush({fullName:'Test Customer',email:'test@example.com',phone:'9876543210',address:'Bengaluru'});
    fixture.detectChanges();
    const form=fixture.componentInstance.form;form.controls.dateOfBirth.setValue('2999-01-01');fixture.componentInstance.save();
    expect(form.controls.dateOfBirth.errors?.['futureDate']).toBe(true);
    expect(http.match(`${environment.apiUrl}/customers/me`).length).toBe(0);
    form.controls.dateOfBirth.setValue(null);form.controls.fullName.setValue('Updated Customer');fixture.componentInstance.save();
    const request=http.expectOne(`${environment.apiUrl}/customers/me`);
    expect(request.request.method).toBe('PUT');request.flush({});fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Profile updated.');http.verify();
  });

  it('posts a premium payment and displays the returned status', () => {
    const fixture=TestBed.createComponent(CustomerPaymentsPage);fixture.detectChanges();
    const http=TestBed.inject(HttpTestingController);
    http.expectOne(`${environment.apiUrl}/payments`).flush([]);
    http.expectOne(`${environment.apiUrl}/policies`).flush([{policyId:6,policyNumber:'POL-6',productName:'Health',policyStatus:'ACTIVE'}]);
    fixture.detectChanges();fixture.componentInstance.form.controls.policyId.setValue('6');fixture.componentInstance.pay();
    http.expectOne(`${environment.apiUrl}/payments`).flush({paymentId:9,transactionRef:'TXN-9',amount:3000,paymentStatus:'SUCCESS'});
    fixture.detectChanges();expect((fixture.nativeElement as HTMLElement).textContent).toContain('TXN-9');http.verify();
  });

  it('loads claim tracking details by the route id', () => {
    const fixture=TestBed.createComponent(CustomerClaimDetailPage);fixture.detectChanges();
    const http=TestBed.inject(HttpTestingController);
    http.expectOne(`${environment.apiUrl}/claims/25`).flush({claimId:25,claimNumber:'CLM-25',claimStatus:'REJECTED',createdAt:'2026-10-01',rejectionReason:'Missing records',statusTimeline:['SUBMITTED','REJECTED']});
    fixture.detectChanges();const text=(fixture.nativeElement as HTMLElement).textContent||'';
    expect(text).toContain('SUBMITTED');expect(text).toContain('Missing records');http.verify();
  });

  it('loads active policies for claim submission and presents the date maximum', () => {
    const fixture=TestBed.createComponent(NewClaimPage);fixture.detectChanges();
    const http=TestBed.inject(HttpTestingController);
    http.expectOne(`${environment.apiUrl}/policies`).flush([{policyId:3,policyNumber:'POL-3',productName:'Health',policyStatus:'ACTIVE',coverageAmount:90000,startDate:'2026-01-01',endDate:'2027-01-01'}]);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).querySelector('input[type="date"]')?.getAttribute('max')).toBe(fixture.componentInstance.today);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('POL-3');http.verify();
  });
});
