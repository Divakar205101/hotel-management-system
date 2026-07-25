import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { ErrorHandlingService } from './error-handling.service';

describe('ErrorHandlingService', () => {
  let service: ErrorHandlingService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ErrorHandlingService);
  });

  it('should map 401 responses to an expired session message', () => {
    const response = new HttpErrorResponse({ status: 401 });

    expect(service.getErrorMessage(response)).toContain('expired');
  });

  it('should map network failures to a connection message', () => {
    const response = new HttpErrorResponse({ error: { message: 'Network Error' } });

    expect(service.getErrorMessage(response)).toContain('connection');
  });
});
