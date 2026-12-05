import { Routes } from '@angular/router';
import { AuthPage, NotFound } from './app';
import { authGuard, roleGuard } from './auth.guards';
import { CustomerClaimDetailPage, CustomerClaimsPage, CustomerDashboardPage, CustomerPoliciesPage, CustomerPolicyDetailPage, CustomerProfilePage, CustomerPaymentsPage, NewClaimPage, ProductsPage, PurchasePolicyPage } from './customer-pages';
import { AdminClaimDetailPage, AdminClaimsPage, AdminCustomersPage, AdminDashboardPage, AdminPaymentsPage, AdminPoliciesPage, AdminPolicyDetailPage, AdminProductsPage, AdminSecurityPage } from './admin-pages';

export const routes: Routes = [
 {path:'login',component:AuthPage},{path:'register',component:AuthPage},{path:'products',component:ProductsPage},
 {path:'customer/dashboard',component:CustomerDashboardPage,canActivate:[authGuard,roleGuard('CUSTOMER')]},
 {path:'customer/profile',component:CustomerProfilePage,canActivate:[authGuard,roleGuard('CUSTOMER')]},
 {path:'customer/policies',component:CustomerPoliciesPage,canActivate:[authGuard,roleGuard('CUSTOMER')]},
 {path:'customer/policies/:id',component:CustomerPolicyDetailPage,canActivate:[authGuard,roleGuard('CUSTOMER')]},
 {path:'customer/purchase',component:PurchasePolicyPage,canActivate:[authGuard,roleGuard('CUSTOMER')]},
 {path:'customer/purchase/:productId',component:PurchasePolicyPage,canActivate:[authGuard,roleGuard('CUSTOMER')]},
 {path:'customer/payments',component:CustomerPaymentsPage,canActivate:[authGuard,roleGuard('CUSTOMER')]},
 {path:'customer/claims',component:CustomerClaimsPage,canActivate:[authGuard,roleGuard('CUSTOMER')]},
 {path:'customer/claims/new',component:NewClaimPage,canActivate:[authGuard,roleGuard('CUSTOMER')]},
 {path:'customer/claims/:id',component:CustomerClaimDetailPage,canActivate:[authGuard,roleGuard('CUSTOMER')]},
 {path:'admin/dashboard',component:AdminDashboardPage,canActivate:[authGuard,roleGuard('ADMIN')]},
 {path:'admin/customers',component:AdminCustomersPage,canActivate:[authGuard,roleGuard('ADMIN')]},
 {path:'admin/products',component:AdminProductsPage,canActivate:[authGuard,roleGuard('ADMIN')]},
 {path:'admin/policies',component:AdminPoliciesPage,canActivate:[authGuard,roleGuard('ADMIN')]},
 {path:'admin/policies/:id',component:AdminPolicyDetailPage,canActivate:[authGuard,roleGuard('ADMIN')]},
 {path:'admin/claims',component:AdminClaimsPage,canActivate:[authGuard,roleGuard('ADMIN')]},
 {path:'admin/claims/:id',component:AdminClaimDetailPage,canActivate:[authGuard,roleGuard('ADMIN')]},
 {path:'admin/security',component:AdminSecurityPage,canActivate:[authGuard,roleGuard('ADMIN')]},
 {path:'admin/payments',component:AdminPaymentsPage,canActivate:[authGuard,roleGuard('ADMIN')]},
 {path:'',redirectTo:'products',pathMatch:'full'},{path:'**',component:NotFound}
];
