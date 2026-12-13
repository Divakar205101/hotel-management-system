import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { AuthService } from '../../../core/services/auth-service';

import { Registration } from './registration';

describe('Registration', () => {
  let component: Registration;
  let fixture: ComponentFixture<Registration>;
  let authService: jasmine.SpyObj<AuthService>;

  beforeEach(async () => {
    authService = jasmine.createSpyObj<AuthService>('AuthService', ['register']);
    authService.register.and.returnValue(of({}));

    await TestBed.configureTestingModule({
      imports: [Registration],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: authService }
      ]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Registration);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should validate required fields before making a registration request', () => {
    component.onSubmit();

    expect(component.registerForm.controls.firstName.touched).toBeTrue();
    expect(authService.register).not.toHaveBeenCalled();
  });

  it('should show success only after the registration API responds successfully', () => {
    component.registerForm.setValue({
      firstName: 'Ada',
      lastName: 'Lovelace',
      email: 'ada@example.com',
      phoneNumber: '+1 555 123 4567',
      password: 'securepass123'
    });

    component.onSubmit();

    expect(authService.register).toHaveBeenCalled();
    expect(component.successMessage).toBe('Your account has been created successfully! You can now log in.');
  });
});
