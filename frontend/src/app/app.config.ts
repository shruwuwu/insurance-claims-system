import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, CanActivateFn } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService } from './app';
import { routes } from './app.routes';

export const authGuard: CanActivateFn = () => { const a=inject(AuthService),r=inject(Router); return a.user?true:a.restore().pipe(map(u=>{a.user=u;return true;}),catchError(()=>of(r.parseUrl('/login')))); };
export const roleGuard=(role:string):CanActivateFn=>()=>{const a=inject(AuthService),r=inject(Router);const decide=(u:any)=>{a.user=u;return u.role===role?true:r.parseUrl(u.role==='ADMIN'?'/admin/dashboard':'/customer/dashboard');};return a.user?decide(a.user):a.restore().pipe(map(decide),catchError(()=>of(r.parseUrl('/login'))));};
export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes), provideHttpClient()
  ]
};
