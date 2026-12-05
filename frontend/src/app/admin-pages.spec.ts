import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, provideRouter } from '@angular/router';
import { environment } from '../environments/environment';
import { AdminClaimDetailPage, AdminClaimsPage, AdminCustomersPage, AdminDashboardPage, AdminPaymentsPage, AdminPoliciesPage, AdminPolicyDetailPage, AdminProductsPage, AdminSecurityPage } from './admin-pages';

describe('admin page API rendering and actions', () => {
  beforeEach(() => TestBed.configureTestingModule({providers:[provideHttpClient(),provideHttpClientTesting(),provideRouter([]),{provide:ActivatedRoute,useValue:{snapshot:{paramMap:{get:()=> '8'},queryParamMap:{get:()=>null}}}}]}));

  it('renders admin analytics from reports, payments and database audit logs', () => {
    const f=TestBed.createComponent(AdminDashboardPage);f.detectChanges();const h=TestBed.inject(HttpTestingController);
    h.expectOne(`${environment.apiUrl}/reports/summary`).flush({totalCustomers:5,totalPolicies:9,activePolicies:6,submittedClaims:1,underReviewClaims:2,approvedClaims:3});
    h.expectOne(`${environment.apiUrl}/payments`).flush([{paymentId:1}]);
    h.expectOne(`${environment.apiUrl}/security/dashboard`).flush({recentAuditLogs:[{auditId:2,action:'CREATED',entityType:'CUSTOMER',entityId:5,actorUsername:'admin',createdAt:'2026-12-01'}]});
    h.expectOne(`${environment.apiUrl}/customers`).flush([{customerId:5,username:'student',fullName:'Student',email:'s@example.com',phone:'9876543210'}]);
    f.detectChanges();const t=(f.nativeElement as HTMLElement).textContent||'';expect(t).toContain('Total customers');expect(t).toContain('Pending claims');expect(t).toContain('CREATED');h.verify();
  });

  it('renders, searches, and deactivates a customer through the API', () => {
    const f=TestBed.createComponent(AdminCustomersPage);f.detectChanges();const h=TestBed.inject(HttpTestingController);
    h.expectOne(`${environment.apiUrl}/customers`).flush([{customerId:3,fullName:'Test Person',username:'person',email:'p@example.com',phone:'9876543210',active:true}]);f.detectChanges();
    expect((f.nativeElement as HTMLElement).textContent).toContain('Test Person');f.componentInstance.search.set('no match');f.detectChanges();expect((f.nativeElement as HTMLElement).textContent).toContain('No customers found.');
    f.componentInstance.setActive({customerId:3},false);h.expectOne({url:`${environment.apiUrl}/customers/3`,method:'DELETE'}).flush({active:false});h.expectOne(`${environment.apiUrl}/customers`).flush([]);h.verify();
  });

  it('renders products and submits a product status change', () => {
    const f=TestBed.createComponent(AdminProductsPage);f.detectChanges();const h=TestBed.inject(HttpTestingController);
    h.expectOne(`${environment.apiUrl}/products?activeOnly=false`).flush([{productId:4,productName:'Health Plan',category:'HEALTH',description:'Cover',coverageAmount:100000,basePremium:2500,durationMonths:12,status:'ACTIVE'}]);f.detectChanges();
    expect((f.nativeElement as HTMLElement).textContent).toContain('Health Plan');f.componentInstance.activate({productId:4});
    h.expectOne({url:`${environment.apiUrl}/products/4/status?status=ACTIVE`,method:'PUT'}).flush({});h.expectOne(`${environment.apiUrl}/products?activeOnly=false`).flush([]);h.verify();
  });

  it('filters and approves a pending policy', () => {
    const f=TestBed.createComponent(AdminPoliciesPage);f.detectChanges();const h=TestBed.inject(HttpTestingController);
    h.expectOne(`${environment.apiUrl}/policies`).flush([{policyId:4,policyNumber:'POL-4',customerName:'Customer',productName:'Health',coverageAmount:100000,policyStatus:'PENDING'}]);f.detectChanges();
    expect((f.nativeElement as HTMLElement).textContent).toContain('POL-4');f.componentInstance.action({policyId:4},'approve');h.expectOne({url:`${environment.apiUrl}/policies/4/approve`,method:'PUT'}).flush({});h.expectOne(`${environment.apiUrl}/policies`).flush([]);h.verify();
  });

  it('renders policy details using the route id', () => {
    const f=TestBed.createComponent(AdminPolicyDetailPage);f.detectChanges();const h=TestBed.inject(HttpTestingController);
    h.expectOne(`${environment.apiUrl}/policies/8`).flush({policyId:8,policyNumber:'POL-8',customerName:'Customer',productName:'Life',coverageAmount:200000,premiumAmount:5000,policyStatus:'PENDING'});f.detectChanges();
    expect((f.nativeElement as HTMLElement).textContent).toContain('POL-8');expect((f.nativeElement as HTMLElement).textContent).toContain('Approve');h.verify();
  });

  it('renders claims list rows', () => {
    const f=TestBed.createComponent(AdminClaimsPage);f.detectChanges();const h=TestBed.inject(HttpTestingController);
    h.expectOne(`${environment.apiUrl}/claims`).flush([{claimId:8,claimNumber:'CLM-8',customerName:'Customer',policyNumber:'POL-8',incidentDate:'2026-11-01',requestedAmount:5000,claimStatus:'SUBMITTED'}]);f.detectChanges();
    expect((f.nativeElement as HTMLElement).textContent).toContain('CLM-8');expect((f.nativeElement as HTMLElement).textContent).toContain('Review details');h.verify();
  });

  it('requires a rejection reason and sends a valid settlement amount', () => {
    const f=TestBed.createComponent(AdminClaimDetailPage);f.detectChanges();const h=TestBed.inject(HttpTestingController);
    h.expectOne(`${environment.apiUrl}/claims/8`).flush({claimId:8,claimNumber:'CLM-8',claimStatus:'UNDER_REVIEW',requestedAmount:1000,policyCoverageAmount:1500});f.detectChanges();
    f.componentInstance.reject();expect(h.match(`${environment.apiUrl}/claims/8/reject`).length).toBe(0);
    f.componentInstance.rejectForm.controls.rejectionReason.setValue('   ');f.componentInstance.reject();expect(h.match(`${environment.apiUrl}/claims/8/reject`).length).toBe(0);
    f.componentInstance.approveForm.controls.settlementAmount.setValue(2000);f.componentInstance.approve();
    expect(h.match(`${environment.apiUrl}/claims/8/approve`).length).toBe(0);
    f.componentInstance.approveForm.controls.settlementAmount.setValue(800);f.componentInstance.approve();
    h.expectOne({url:`${environment.apiUrl}/claims/8/approve`,method:'PUT'}).flush({claimId:8,claimStatus:'APPROVED',settlementAmount:1200});f.detectChanges();
    expect((f.nativeElement as HTMLElement).textContent).toContain('APPROVED');h.verify();
  });

  it('replaces and deactivates claim documents through the admin API', () => {
    const f=TestBed.createComponent(AdminClaimDetailPage);f.detectChanges();const h=TestBed.inject(HttpTestingController);
    const doc={documentId:31,originalFilename:'bill.pdf',contentType:'application/pdf',fileSize:10,active:true};
    const claim={claimId:8,claimNumber:'CLM-8',claimStatus:'UNDER_REVIEW',requestedAmount:1000,policyCoverageAmount:1500,documents:[doc]};
    h.expectOne(`${environment.apiUrl}/claims/8`).flush(claim);f.detectChanges();
    expect((f.nativeElement as HTMLElement).textContent).toContain('Deactivate document');
    const file=new File(['%PDF'], 'replacement.pdf', {type:'application/pdf'});
    f.componentInstance.replaceDocument(8,doc,{target:{files:[file]}} as unknown as Event);
    const replace=h.expectOne({url:`${environment.apiUrl}/claims/8/documents/31`,method:'PUT'});
    expect(replace.request.body instanceof FormData).toBe(true);replace.flush({...doc,originalFilename:'replacement.pdf'});
    h.expectOne(`${environment.apiUrl}/claims/8`).flush({...claim,documents:[{...doc,originalFilename:'replacement.pdf'}]});
    f.componentInstance.deactivateDocument(8,doc);
    h.expectOne({url:`${environment.apiUrl}/claims/8/documents/31`,method:'DELETE'}).flush({...doc,active:false});
    h.expectOne(`${environment.apiUrl}/claims/8`).flush({...claim,documents:[]});f.detectChanges();
    expect((f.nativeElement as HTMLElement).textContent).toContain('No documents.');h.verify();
  });

  it('renders payment totals from the payment ledger response', () => {
    const f=TestBed.createComponent(AdminPaymentsPage);f.detectChanges();const h=TestBed.inject(HttpTestingController);
    h.expectOne(`${environment.apiUrl}/payments`).flush([{paymentId:1,transactionRef:'TX1',customerName:'A',amount:1000,paymentStatus:'SUCCESS'},{paymentId:2,transactionRef:'TX2',customerName:'B',amount:200,paymentStatus:'FAILED'}]);f.detectChanges();
    const t=(f.nativeElement as HTMLElement).textContent||'';expect(t).toContain('Total payment records');expect(t).toContain('TX1');expect(t).toContain('₹1,000.00');h.verify();
  });

  it('renders security metrics, events, login attempts and audit rows', () => {
    const f=TestBed.createComponent(AdminSecurityPage);f.detectChanges();const h=TestBed.inject(HttpTestingController);
    h.expectOne(`${environment.apiUrl}/security/dashboard`).flush({totalFailedLogins:2,totalSuccessfulLogins:8,suspiciousActivities:1,unauthorizedAccessAttempts:1,uninvestigatedEvents:1,highSeverityEvents:1,recentEvents:[{eventId:1,eventType:'LOGIN_FAILURE',severity:'HIGH',username:'someone',details:'Failed',investigated:false}],recentLoginAttempts:[{attemptId:2,username:'someone',success:false,failureReason:'Bad credentials'}],recentAuditLogs:[{auditId:3,action:'UPDATED',entityType:'POLICY',entityId:1}],lockedUsers:[]});f.detectChanges();
    const t=(f.nativeElement as HTMLElement).textContent||'';expect(t).toContain('LOGIN_FAILURE');expect(t).toContain('Recent login attempts');expect(t).toContain('UPDATED');h.verify();
  });
});
