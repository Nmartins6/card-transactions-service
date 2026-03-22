import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

import { HealthStatus } from '../models/health.model';

@Injectable({ providedIn: 'root' })
export class HealthApiService {
  private readonly http = inject(HttpClient);

  getHealth() {
    return this.http.get<HealthStatus>('/api/v1/health');
  }
}

