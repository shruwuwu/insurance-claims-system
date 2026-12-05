import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService, Session } from './app';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.user()) return true;
  return auth.restore().pipe(
    map((user) => {
      auth.user.set(user);
      return user ? true : router.parseUrl('/login');
    }),
    catchError(() => of(router.parseUrl('/login'))),
  );
};

export const roleGuard = (role: 'ADMIN' | 'CUSTOMER'): CanActivateFn => () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const decide = (user: Session | null) => {
    auth.user.set(user);
    if (!user) return router.parseUrl('/login');
    return user.role === role
      ? true
      : router.parseUrl(user.role === 'ADMIN' ? '/admin/dashboard' : '/customer/dashboard');
  };

  if (auth.user()) return decide(auth.user());
  return auth.restore().pipe(map(decide), catchError(() => of(router.parseUrl('/login'))));
};
