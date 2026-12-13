import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { RegisterRequest } from '../../../core/model/auth.model';
import { AuthService } from '../../../core/services/auth-service';

@Component({
  selector: 'app-registration',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './registration.html',
  styleUrl: './registration.scss',
})
export class Registration {
  private readonly formBuilder = inject(FormBuilder);
  private readonly authService = inject(AuthService);

  submitted = false;
  isLoading = false;
  successMessage = '';
  errorMessage = '';

  registerForm = this.formBuilder.nonNullable.group({
    firstName: ['', [Validators.required, Validators.maxLength(100)]],
    lastName: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    phoneNumber: ['', [Validators.required, Validators.pattern(/^[0-9+()\-\s]{7,20}$/)]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(100)]]
  });

  get f() {
    return this.registerForm.controls;
  }

  clearFeedback(): void {
    this.successMessage = '';
    this.errorMessage = '';
  }

  onSubmit(): void {
    if (this.isLoading) {
      return;
    }

    this.submitted = true;
    this.clearFeedback();

    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    const request: RegisterRequest = this.registerForm.getRawValue();
    this.isLoading = true;

    this.authService.register(request)
      .pipe(finalize(() => (this.isLoading = false)))
      .subscribe({
        next: () => {
          this.successMessage = 'Your account has been created successfully! You can now log in.';
          this.submitted = false;
        },
        error: (error: HttpErrorResponse) => {
          this.errorMessage = this.getRegistrationError(error);
        }
      });
  }

  private getRegistrationError(error: HttpErrorResponse): string {
    const response = error.error as { message?: unknown; fieldErrors?: Record<string, unknown> } | null;
    const message = typeof response?.message === 'string' ? response.message : '';
    const fieldErrors = response?.fieldErrors
      ? Object.values(response.fieldErrors).filter((value): value is string => typeof value === 'string')
      : [];

    if (fieldErrors.length) {
      return fieldErrors.join(' ');
    }
    if (message) {
      return message;
    }
    if (error.status === 0) {
      return 'We could not reach the registration service. Check your connection and try again.';
    }
    if (error.status === 409) {
      return 'An account already exists with this email address or phone number.';
    }

    return 'We could not create your account. Please review your information and try again.';
  }

}
