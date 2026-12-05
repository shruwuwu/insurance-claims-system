import { Routes } from '@angular/router';
import { AuthPage, DataPage, NotFound } from './app';
import { authGuard, roleGuard } from './auth.guards';
import { CustomerClaimDetailPage, CustomerClaimsPage, CustomerDashboardPage, CustomerPoliciesPage, CustomerPolicyDetailPage, CustomerProfilePage, CustomerPaymentsPage, NewClaimPage, ProductsPage, PurchasePolicyPage } from './customer-pages';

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
 ...['admin/dashboard','admin/customers','admin/products','admin/policies','admin/claims','admin/security','admin/payments'].map(path=>({path,component:DataPage,canActivate:[authGuard,roleGuard('ADMIN')]})),
 {path:'',redirectTo:'products',pathMatch:'full'},{path:'**',component:NotFound}
];
