import { Routes } from '@angular/router';
import { AuthPage, DataPage, NotFound } from './app';
import { authGuard, roleGuard } from './auth.guards';

export const routes: Routes = [
 {path:'login',component:AuthPage},{path:'register',component:AuthPage},{path:'products',component:DataPage},
 ...['customer/dashboard','customer/profile','customer/policies','customer/policies/:id','customer/payments','customer/claims','customer/claims/:id','customer/claims/new'].map(path=>({path,component:DataPage,canActivate:[authGuard,roleGuard('CUSTOMER')]})),
 ...['admin/dashboard','admin/customers','admin/products','admin/policies','admin/claims','admin/security','admin/payments'].map(path=>({path,component:DataPage,canActivate:[authGuard,roleGuard('ADMIN')]})),
 {path:'',redirectTo:'products',pathMatch:'full'},{path:'**',component:NotFound}
];
